// SPDX-License-Identifier: EPL-2.0
import { INJECTED_PARAMETERS, type InjectedParameter } from './config.js';
import { buildImportScope } from './expr.js';
import { ImportCollector, docComment, header, localName, packageOfClass, str, type TypeContext } from './imports.js';
import type { IndexedOption } from './model-index.js';
import { bundleClassName } from './model-names.js';
import type { ResolvedBundle, ResolvedOption } from './model.js';

/** Test-only options of `emitBundle` (emit.ts). */
export interface EmitOptions {
  /** Repository-relative directory the files will live in (default: the AD-7 location), for relative imports. */
  readonly outputDir?: string;
  /** Module path (repository-relative `.ts`) per Java class name, replacing the AD-7 mapping. */
  readonly importOverrides?: ReadonlyMap<string, string>;
  /** The injected-parameter table, replacing {@link INJECTED_PARAMETERS}. */
  readonly injectedParameters?: ReadonlyMap<string, InjectedParameter>;
}

const REGISTRY = 'ILayoutMetaDataProvider.Registry';
const PROVIDER_MODULE = 'src/core/data/ILayoutMetaDataProvider.ts';

/** Per-file state: where unimported names resolve and the imports collected so far. */
export interface FileContext extends TypeContext {
  readonly className: string;
  /** The bundle's injected constructor parameter (D4), or null. */
  readonly injected: InjectedParameter | null;
}

/** The context of a file of `bundle` that declares `className`. */
export function fileContext(className: string, file: string, bundle: ResolvedBundle, opts: EmitOptions): FileContext {
  return {
    className: localName(className),
    scope: buildImportScope(bundle.source.imports),
    defaultPackage: packageOfClass(className),
    imports: new ImportCollector(file, opts.importOverrides),
    injected: (opts.injectedParameters ?? INJECTED_PARAMETERS).get(bundle.bundleClass) ?? null,
  };
}

/** The context in which the declaration of another file's option resolves its type names. */
export function contextOfOption(option: ResolvedOption, context: FileContext): TypeContext {
  return contextOfEntry(option.entry, context);
}

export function contextOfEntry(entry: IndexedOption, context: FileContext): TypeContext {
  return {
    scope: entry.scope,
    defaultPackage: packageOfClass(bundleClassName(entry.file)),
    imports: context.imports,
  };
}

export function constantDeclaration(
  doc: readonly string[],
  modifiers: string,
  name: string,
  type: string,
  initializer: string,
): string {
  const comment = doc.length === 0 ? '' : `${docComment(doc)}\n`;
  return `${comment}${modifiers} ${name}: ${type} = ${initializer};`;
}

/** `.name(value)` as a one-element list, or nothing when the value is absent (the builder's default applies). */
export function clause(name: string, value: string | null): string[] {
  return value === null ? [] : [`.${name}(${value})`];
}

export function quoted(value: string | null): string | null {
  return value === null ? null : str(value);
}

export function heldComment(kind: string, reason: string): string {
  return `// Held back (${kind}): ${reason}.`;
}

export function applyMethod(statements: readonly string[], context: FileContext): string {
  context.imports.useNamed('ILayoutMetaDataProvider', PROVIDER_MODULE, 'type');
  return `apply(registry: ${REGISTRY}): void {\n${statements.join('\n')}\n}`;
}

export function classDeclaration(
  name: string,
  doc: readonly string[],
  members: readonly string[],
  context: FileContext,
): string {
  context.imports.useNamed('ILayoutMetaDataProvider', PROVIDER_MODULE, 'type');
  return `${docComment(doc)}\nexport class ${name} implements ILayoutMetaDataProvider {\n${members.join('\n\n')}\n}`;
}

export function assemble(sourceFile: string, context: FileContext, declarations: readonly string[]): string {
  return `${header(sourceFile)}\n${context.imports.render().join('\n')}\n\n${declarations.join('\n\n')}\n`;
}

/**
 * M12: an option constant of an algorithm class reads another module's binding (`CoreOptions.X`), and
 * `CoreOptions.apply` imports the algorithm classes, so a `static readonly` initializer would hit a temporal dead zone
 * whenever `CoreOptions` is the entry module. Every such constant is therefore a cached static getter, emulating the
 * JVM's lazy class initialization: created on first access, once (identity stable). The private `*_DEFAULT` constants
 * stay eager: their expressions only reference leaf value classes (math, enums, `EnumSet`), never an option class.
 *
 * M16: the `*_DEP_*` constants of every option file use the same form (private), because a dependency's required value
 * may be a constant of a non-leaf enum (`TopdownSizeApproximator` imports `CoreOptions`), and entering through that enum
 * would otherwise read it in its temporal dead zone.
 */
export function lazyConstant(
  doc: readonly string[],
  name: string,
  type: string,
  initializer: string,
  owner: string,
  modifier = '',
): string {
  const comment = doc.length === 0 ? '' : `${docComment(doc)}\n`;
  return `static #${name}: ${type} | undefined;\n\n${comment}${modifier}static get ${name}(): ${type} {\nreturn (${owner}.#${name} ??= ${initializer});\n}`;
}

/**
 * The constructor of a generated class that takes the bundle's injected parameter (D4), as a one-element member list,
 * its type imported type-only; no member for a bundle without one, whose classes keep the implicit constructor.
 */
export function injectedConstructor(parameter: InjectedParameter | null, imports: ImportCollector): string[] {
  if (parameter === null) {
    return [];
  }
  const type = imports.useNamed(parameter.type, parameter.module, 'type');
  return [`constructor(private readonly ${parameter.name}: ${type}) {}`];
}

/**
 * {@link injectedConstructor} with a description of the parameter, for the metadata class: that class is what a consumer
 * constructs, so its comments are public text.
 */
export function documentedConstructor(parameter: InjectedParameter | null, imports: ImportCollector): string[] {
  if (parameter === null) {
    return [];
  }
  const doc = docComment([
    `@param ${parameter.name} handed to the layout provider of each algorithm; see {@link ${parameter.type}}. It is not`,
    'checked here: a value of another type fails in the first layout.',
  ]);
  return injectedConstructor(parameter, imports).map((member) => `${doc}\n${member}`);
}

/** The description of a metadata class that takes the bundle's injected parameter; nothing for the others. */
export function injectedClassDoc(parameter: InjectedParameter | null): string[] {
  return parameter === null
    ? []
    : [`Registers the algorithms of this bundle, which work through the \`${parameter.name}\`, and their options.`, ''];
}

/** The argument list that passes the injected parameter on (`this.runner`); empty for a bundle without one. */
export function injectedArgument(parameter: InjectedParameter | null): string {
  return parameter === null ? '' : `this.${parameter.name}`;
}
