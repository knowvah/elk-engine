// SPDX-License-Identifier: EPL-2.0
import { isDeepStrictEqual } from 'node:util';
import { format, resolveConfig } from 'prettier';
import type { Expr } from './ast.js';
import {
  descriptionLines,
  docComment,
  seeTag,
  str,
  emitBound,
  emitExpression,
  emitOptionClass,
  localName,
  moduleOfClass,
  resolveClass,
  tsTypeOf,
  type TypeContext,
} from './imports.js';
import { definingBundleId, type ResolvedAlgorithm, type ResolvedSupport } from './model-algorithms.js';
import { loadUpstreamPaths, NON_LEAF_DEFAULT_TYPES } from './config.js';
import { referencedClasses, type PendingContext } from './model-pending.js';
import type { ResolvedBundle, ResolvedDependency, ResolvedOption, RegistryCall } from './model.js';
import {
  applyMethod,
  assemble,
  classDeclaration,
  clause,
  constantDeclaration,
  contextOfEntry,
  contextOfOption,
  fileContext,
  heldComment,
  documentedConstructor,
  injectedArgument,
  injectedClassDoc,
  injectedConstructor,
  lazyConstant,
  quoted,
  type EmitOptions,
  type FileContext,
} from './emit-common.js';

const OPTION_DATA = 'src/core/data/LayoutOptionData.ts';
const CATEGORY_DATA = 'src/core/data/LayoutCategoryData.ts';
const ALGORITHM_DATA = 'src/core/data/LayoutAlgorithmData.ts';
const PROPERTY_MODULE = 'src/graph/properties/Property.ts';
const PROPERTY_INTERFACE_MODULE = 'src/graph/properties/IProperty.ts';
const COMPARABLE_MODULE = 'src/java/lang/Comparable.ts';
const GRAPH_FEATURE_FQN = 'org.eclipse.elk.graph.properties.GraphFeature';
const ENUM_SET_FQN = 'java.util.EnumSet';
const IFACTORY_FQN = 'org.eclipse.elk.core.util.IFactory';
const LAYOUT_PROVIDER_FQN = 'org.eclipse.elk.core.AbstractLayoutProvider';

/** What `held back by a pending type` removed, keyed by the model objects the emitter walks. */
interface HeldBack {
  readonly options: ReadonlyMap<ResolvedOption, string>;
  readonly dependencies: ReadonlyMap<ResolvedDependency, string>;
  readonly algorithms: ReadonlyMap<ResolvedAlgorithm, string>;
}

function indexHeldBack(bundle: ResolvedBundle): HeldBack {
  const pending = bundle.heldBack.filter((held) => held.call.call === 'addDependency');
  const options = new Map<ResolvedOption, string>();
  const dependencies = new Map<ResolvedDependency, string>();
  for (const option of bundle.options) {
    const held = bundle.heldBack.find((h) => h.call.call === 'registerOption' && h.call.data === option.data);
    if (held !== undefined) {
      options.set(option, held.reason);
    }
    for (const dependency of option.dependencies) {
      const position = pending.findIndex((h) => isHeldDependency(h.call, option, dependency));
      const taken = pending.splice(position, position < 0 ? 0 : 1)[0];
      if (taken !== undefined) {
        dependencies.set(dependency, taken.reason);
      }
    }
  }
  const algorithms = new Map(
    bundle.algorithms.flatMap((a) => (a.heldBackReason === null ? [] : [[a, a.heldBackReason] as const])),
  );
  return { options, dependencies, algorithms };
}

function isHeldDependency(call: RegistryCall, option: ResolvedOption, dependency: ResolvedDependency): boolean {
  return (
    call.call === 'addDependency' &&
    call.source === option.data.id &&
    call.target === dependency.target.id &&
    isDeepStrictEqual(call.value, dependency.value)
  );
}

function boundConstant(label: string, bound: Expr, name: string, option: ResolvedOption, context: FileContext): string {
  const ownContext = contextOfOption(option, context);
  const comparable = context.imports.useNamed('Comparable', COMPARABLE_MODULE, 'type');
  return constantDeclaration(
    [`${label} bound value for {@link ${option.entry.constantName}}.`],
    'private static readonly',
    name,
    `${comparable}<${tsTypeOf(option.entry.option.type, ownContext)}>`,
    emitBound(bound, ownContext),
  );
}

function optionConstants(option: ResolvedOption, context: FileContext): string[] {
  const { entry } = option;
  const { option: md } = entry;
  const ownContext = contextOfOption(option, context);
  const type = tsTypeOf(md.type, ownContext);
  const lazy = md.defaultValue !== null && referencesNonLeaf(md.defaultValue, ownContext);
  const defaults = defaultConstants(option, type, lazy, context);
  const bounds = [
    md.lowerBound === null
      ? []
      : [boundConstant('Lower', md.lowerBound, option.lowerBoundConstantName, option, context)],
    md.upperBound === null
      ? []
      : [boundConstant('Upper', md.upperBound, option.upperBoundConstantName, option, context)],
  ].flat();
  return [...defaults, ...bounds, propertyConstant(option, type, context, lazy)];
}

/** The `*_DEFAULT` constant of an option, if any; a cached private getter when the default is non-leaf. */
function defaultConstants(option: ResolvedOption, type: string, lazy: boolean, context: FileContext): string[] {
  const { entry } = option;
  const { option: md } = entry;
  if (md.defaultValue === null) {
    return [];
  }
  const defaultType = `${type}${md.defaultValue.kind === 'null' ? ' | null' : ''}`;
  const doc = [`Default value for {@link ${entry.constantName}}.`];
  const expression = emitExpression(md.defaultValue, contextOfOption(option, context));
  // An Xtend `#[...]` literal compiles to Collections.unmodifiableList, which is not Cloneable: a frozen array keeps
  // MapPropertyHolder.getProperty from storing the default, as the JVM does not (mission 7c, C13; ElkReflect.isCloneable).
  const init = md.defaultValue.kind === 'list' ? `Object.freeze(${expression}) as ${type}` : expression;
  const name = option.defaultConstantName;
  return [
    lazy
      ? lazyConstant(doc, name, defaultType, init, context.className, 'private ')
      : constantDeclaration(doc, 'private static readonly', name, defaultType, init),
  ];
}

/** Whether a default expression names a class of {@link NON_LEAF_DEFAULT_TYPES} (mission 7a, T3). */
function referencesNonLeaf(expr: Expr, typeContext: TypeContext): boolean {
  const pending: PendingContext = { ...typeContext, pendingTypes: new Set() };
  return referencedClasses(expr, pending).some((name) => NON_LEAF_DEFAULT_TYPES.includes(name));
}

function propertyArguments(option: ResolvedOption, context: FileContext): string {
  const { option: md } = option.entry;
  const owner = context.className;
  if (md.defaultValue === null && md.lowerBound === null && md.upperBound === null) {
    return str(option.data.id);
  }
  const defaultValue =
    md.defaultValue === null
      ? 'undefined'
      : `${owner}.${option.defaultConstantName}${md.defaultValue.kind === 'null' ? ' ?? undefined' : ''}`;
  const lower = md.lowerBound === null ? 'null' : `${owner}.${option.lowerBoundConstantName}`;
  const upper = md.upperBound === null ? 'null' : `${owner}.${option.upperBoundConstantName}`;
  return [str(option.data.id), defaultValue, lower, upper].join(', ');
}

function propertyConstant(option: ResolvedOption, type: string, context: FileContext, lazy = false): string {
  const { imports } = context;
  const property = imports.useNamed('Property', PROPERTY_MODULE, 'value');
  const iProperty = imports.useNamed('IProperty', PROPERTY_INTERFACE_MODULE, 'type');
  const { option: md } = option.entry;
  const doc = [...descriptionLines(md.description), ...(md.deprecated ? ['@deprecated'] : [])];
  const initializer = `new ${property}<${type}>(${propertyArguments(option, context)})`;
  return lazy
    ? lazyConstant(doc, option.entry.constantName, `${iProperty}<${type}>`, initializer, context.className)
    : constantDeclaration(doc, 'static readonly', option.entry.constantName, `${iProperty}<${type}>`, initializer);
}

function dependencyConstant(source: ResolvedOption, dependency: ResolvedDependency, context: FileContext): string[] {
  if (dependency.expression === null) {
    return [];
  }
  const type = tsTypeOf(dependency.target.option.type, contextOfEntry(dependency.target, context));
  const own: TypeContext = {
    scope: source.entry.scope,
    defaultPackage: context.defaultPackage,
    imports: context.imports,
  };
  return [
    lazyConstant(
      [
        `Required value for dependency between {@link ${source.entry.constantName}} and {@link ${dependency.target.constantName}}.`,
      ],
      dependency.constantName,
      type,
      emitExpression(dependency.expression, own),
      context.className,
      'private ',
    ),
  ];
}

// ---- apply ----

function optionRegistration(option: ResolvedOption, context: FileContext): string {
  const { entry, data } = option;
  const { option: md } = entry;
  const { imports } = context;
  const layoutOptionData = imports.useNamed('LayoutOptionData', OPTION_DATA, 'value');
  const owner = context.className;
  const constant = (expr: Expr | null, name: string): string | null => (expr === null ? null : `${owner}.${name}`);
  const enumSet = md.targets.length === 0 ? null : imports.useClass(ENUM_SET_FQN, 'value');
  const targets = md.targets.map((t) => `${layoutOptionData}.Target.${t.toUpperCase()}`).join(', ');
  const chain = [
    ...clause('id', str(data.id)),
    ...clause('group', str(data.group)),
    ...clause('name', str(data.name)),
    ...clause('description', quoted(data.description)),
    ...clause('defaultValue', constant(md.defaultValue, option.defaultConstantName)),
    ...clause('lowerBound', constant(md.lowerBound, option.lowerBoundConstantName)),
    ...clause('upperBound', constant(md.upperBound, option.upperBoundConstantName)),
    ...clause('type', `${layoutOptionData}.Type.${data.type}`),
    ...clause('optionClass', emitOptionClass(data.optionClass, md.type, contextOfOption(option, context))),
    ...clause('targets', enumSet === null ? null : `${enumSet}.of(${targets})`),
    ...clause('visibility', `${layoutOptionData}.Visibility.${data.visibility}`),
    ...clause('legacyIds', data.legacyIds === null ? null : data.legacyIds.map(str).join(', ')),
  ];
  return `registry.register(new ${layoutOptionData}.Builder()${chain.join('')}.create());`;
}

function dependencyRegistration(source: ResolvedOption, dependency: ResolvedDependency, context: FileContext): string {
  const value = dependency.expression === null ? 'null' : `${context.className}.${dependency.constantName}`;
  return `registry.addDependency(${str(source.data.id)}, ${str(dependency.target.id)}, ${value});`;
}

function categoryRegistrations(bundle: ResolvedBundle, context: FileContext): string[] {
  return bundle.calls.flatMap((call) => {
    if (call.call !== 'registerCategory') {
      return [];
    }
    const builder = context.imports.useNamed('LayoutCategoryData', CATEGORY_DATA, 'value');
    const description = call.data.description === null ? '' : `.description(${str(call.data.description)})`;
    return [
      `registry.register(new ${builder}.Builder().id(${str(call.data.id)}).name(${str(call.data.name)})${description}.create());`,
    ];
  });
}

function optionStatements(bundle: ResolvedBundle, held: HeldBack, context: FileContext): string[] {
  return bundle.options.flatMap((option) => {
    const heldOption = held.options.get(option);
    const registration =
      heldOption === undefined
        ? optionRegistration(option, context)
        : heldComment(`option ${option.data.id}`, heldOption);
    const dependencies = option.dependencies.map((dependency) => {
      const reason = held.dependencies.get(dependency);
      return reason === undefined
        ? dependencyRegistration(option, dependency, context)
        : heldComment(`dependency ${option.data.id} -> ${dependency.target.id}`, reason);
    });
    return [registration, ...dependencies];
  });
}

function algorithmStatements(bundle: ResolvedBundle, held: HeldBack, context: FileContext): string[] {
  return bundle.algorithms.map((algorithm) => {
    const reason = held.algorithms.get(algorithm);
    if (reason !== undefined) {
      return heldComment(`algorithm ${algorithm.id}`, reason);
    }
    const name = context.imports.useClass(algorithm.className, 'value');
    return `new ${name}(${injectedArgument(context.injected)}).apply(registry);`;
  });
}

function bundleSource(bundle: ResolvedBundle, file: string, opts: EmitOptions): string {
  const context = fileContext(bundle.bundleClass, file, bundle, opts);
  const held = indexHeldBack(bundle);
  const constants = bundle.options.filter((o) => !held.options.has(o)).flatMap((o) => optionConstants(o, context));
  const dependencyConstants = bundle.options.flatMap((o) =>
    o.dependencies.filter((d) => !held.dependencies.has(d)).flatMap((d) => dependencyConstant(o, d, context)),
  );
  const statements = [
    ...optionStatements(bundle, held, context),
    ...categoryRegistrations(bundle, context),
    ...algorithmStatements(bundle, held, context),
  ];
  const upstream = loadUpstreamPaths().get(bundle.file);
  const doc = [...injectedClassDoc(context.injected), seeTag(definingBundleId(upstream), bundle.bundleClass)];
  const members = [
    ...constants,
    ...dependencyConstants,
    ...documentedConstructor(context.injected, context.imports),
    applyMethod(statements, context),
  ];
  return assemble(bundle.file, context, [classDeclaration(localName(bundle.bundleClass), doc, members, context)]);
}

// ---- algorithm classes ----

function supportInitializer(support: ResolvedSupport, context: FileContext): string {
  const bundleName = context.imports.useClass(support.bundleClass, 'value');
  if (support.defaultConstantName === null) {
    return `${bundleName}.${support.constantName}`;
  }
  const property = context.imports.useNamed('Property', PROPERTY_MODULE, 'value');
  return `${property}.withDefault(${bundleName}.${support.constantName}, ${context.className}.${support.defaultConstantName})`;
}

function supportConstants(algorithm: ResolvedAlgorithm, support: ResolvedSupport, context: FileContext): string[] {
  const type = tsTypeOf(support.option.entry.option.type, contextOfOption(support.option, context));
  const iProperty = context.imports.useNamed('IProperty', PROPERTY_INTERFACE_MODULE, 'type');
  const defaults =
    support.expression === null || support.defaultConstantName === null
      ? []
      : [
          constantDeclaration(
            [`Default value for {@link ${support.constantName}} with algorithm "${algorithm.data.name}".`],
            'private static readonly',
            support.defaultConstantName,
            type,
            emitExpression(support.expression, context),
          ),
        ];
  const constant = lazyConstant(
    descriptionLines(support.option.entry.option.description),
    support.constantName,
    `${iProperty}<${type}>`,
    supportInitializer(support, context),
    context.className,
  );
  return [...defaults, constant];
}

function algorithmRegistration(algorithm: ResolvedAlgorithm, context: FileContext): string {
  const { data } = algorithm;
  const { imports } = context;
  const builder = imports.useNamed('LayoutAlgorithmData', ALGORITHM_DATA, 'value');
  const enumSet = data.supportedFeatures.length === 0 ? null : imports.useClass(ENUM_SET_FQN, 'value');
  const feature = enumSet === null ? '' : imports.useClass(GRAPH_FEATURE_FQN, 'value');
  const features = data.supportedFeatures.map((f) => `${feature}.${f}`).join(', ');
  const validator = algorithm.algorithm.validator;
  const validatorClass =
    validator === null ? null : imports.useClass(resolveClass(validator.name.split('.'), context), 'value');
  const chain = [
    ...clause('id', str(data.id)),
    ...clause('name', str(data.name)),
    ...clause('description', quoted(data.description)),
    ...clause('providerFactory', `new ${algorithm.factoryName}(${injectedArgument(context.injected)})`),
    ...clause('category', quoted(data.category)),
    ...clause('melkBundleName', quoted(data.bundleName)),
    ...clause('definingBundleId', quoted(data.definingBundleId)),
    ...clause('imagePath', quoted(data.previewImagePath)),
    ...clause('supportedFeatures', enumSet === null ? null : `${enumSet}.of(${features})`),
    ...clause('validatorClass', validatorClass),
  ];
  return `registry.register(new ${builder}.Builder()${chain.join('')}.create());`;
}

function supportRegistrations(algorithm: ResolvedAlgorithm, context: FileContext): string[] {
  return algorithm.supports.map((support) => {
    const value =
      support.defaultConstantName === null
        ? `${context.className}.${support.constantName}.getDefault()`
        : `${context.className}.${support.defaultConstantName}`;
    return `registry.addOptionSupport(${str(algorithm.id)}, ${str(support.option.data.id)}, ${value});`;
  });
}

function factoryClass(algorithm: ResolvedAlgorithm, context: FileContext, definingBundle: string | null): string {
  const { imports } = context;
  const factory = imports.useClass(IFACTORY_FQN, 'type');
  const layoutProvider = imports.useClass(LAYOUT_PROVIDER_FQN, 'type');
  const provider = imports.useClass(algorithm.providerType, 'value');
  const doc = docComment(['Layouter-specific algorithm factory.', seeTag(definingBundle, algorithm.className)]);
  const constructor = injectedConstructor(context.injected, imports).map((member) => `  ${member}\n\n`);
  return `${doc}
export class ${algorithm.factoryName} implements ${factory}<${layoutProvider}> {
${constructor.join('')}  create(): ${layoutProvider} {
    const provider: ${layoutProvider} = new ${provider}(${injectedArgument(context.injected)});
    provider.initialize(${str(algorithm.parameter ?? '')});
    return provider;
  }

  destroy(obj: ${layoutProvider}): void {
    obj.dispose();
  }
}`;
}

/** The members of an algorithm class; a held-back one has no factory static and only the held-back comment. */
function algorithmMembers(algorithm: ResolvedAlgorithm, context: FileContext): string[] {
  const idDoc = docComment([`The id of the ${algorithm.algorithm.label ?? algorithm.algorithm.name} algorithm.`]);
  const held = algorithm.heldBackReason;
  const factory = `${docComment(['Layouter-specific algorithm factory.'])}\nstatic readonly ${algorithm.factoryName}: typeof ${algorithm.factoryName} = ${algorithm.factoryName};`;
  const statements =
    held === null
      ? [algorithmRegistration(algorithm, context), ...supportRegistrations(algorithm, context)]
      : [heldComment(`algorithm ${algorithm.id}`, held)];
  return [
    `${idDoc}\nstatic readonly ALGORITHM_ID: string = ${str(algorithm.id)};`,
    ...algorithm.supports.flatMap((support) => supportConstants(algorithm, support, context)),
    ...(held === null ? [factory] : []),
    ...injectedConstructor(context.injected, context.imports),
    applyMethod(statements, context),
  ];
}

function algorithmSource(
  bundle: ResolvedBundle,
  algorithm: ResolvedAlgorithm,
  file: string,
  opts: EmitOptions,
): string {
  const context = fileContext(algorithm.className, file, bundle, opts);
  const held = algorithm.heldBackReason;
  const members = algorithmMembers(algorithm, context);
  const upstream = loadUpstreamPaths().get(bundle.file);
  const definingBundle = definingBundleId(upstream);
  const declarations = [
    ...(held === null ? [factoryClass(algorithm, context, definingBundle)] : []),
    classDeclaration(localName(algorithm.className), [seeTag(definingBundle, algorithm.className)], members, context),
  ];
  return assemble(bundle.file, context, declarations);
}

async function formatSource(text: string, file: string): Promise<string> {
  const config = await resolveConfig(file);
  return format(text, { ...config, filepath: file, parser: 'typescript' });
}

function fileFor(className: string, opts: EmitOptions): string {
  return opts.outputDir === undefined ? moduleOfClass(className) : `${opts.outputDir}/${localName(className)}.ts`;
}

/**
 * Emits TypeScript for a resolved bundle: the bundle class and one class per algorithm. A held-back algorithm's class
 * keeps its id and option constants but has no factory, and its `apply` holds only the held-back comment (mission 7a,
 * X3: callers read the constants before the provider is ported). The result maps repository-relative output paths to
 * prettier-formatted text.
 */
export async function emitBundle(bundle: ResolvedBundle, opts: EmitOptions = {}): Promise<Map<string, string>> {
  const files = new Map<string, string>();
  const bundleFile = fileFor(bundle.bundleClass, opts);
  files.set(bundleFile, await formatSource(bundleSource(bundle, bundleFile, opts), bundleFile));
  for (const algorithm of bundle.algorithms) {
    const file = fileFor(algorithm.className, opts);
    files.set(file, await formatSource(algorithmSource(bundle, algorithm, file, opts), file));
  }
  return files;
}
