// SPDX-License-Identifier: EPL-2.0
/**
 * Locale registry for the documentation site.
 *
 * English is served at the root. Every other language is a URL prefix
 * (`/de/…`), and the set of languages follows the Knowvah docs sites'
 * convention (the 23 non-English locales dot-atlassian ships).
 *
 * ## Locales are discovered, not hand-listed
 *
 * Each translated language is a module at
 * `docs-site/.vitepress/locales/<prefix>.ts` that default-exports a single
 * `DocsLocale`. This file discovers every such module by reading the
 * `locales/` directory and dynamically importing each entry — adding a
 * language means adding its module, with no edit here or in `config.ts`.
 *
 * This is not `import.meta.glob`. VitePress (and Vite) load `.vitepress/
 * config.ts` through `loadConfigFromFile` → `bundleConfigFile`, which
 * bundles the config's entire relative-import graph with plain esbuild and
 * runs the result directly under Node — that path never enters Vite's own
 * plugin container, which is what implements the `import.meta.glob` macro.
 * A glob call anywhere in this file's import graph is therefore an
 * undefined property access at runtime (`TypeError: ... .glob is not a
 * function`) — established against the same toolchain in dot-atlassian's
 * docs site, whose registry this one ports. Because `config.ts` runs only in
 * Node at build time — never shipped to a browser — a `readdirSync` plus a
 * dynamic `import()` of the resulting path carries none of the "can't be
 * statically analyzed for a client bundle" risk that pattern normally warns
 * about; Node resolves it directly, and (as of Node 22.18+/24) loads the
 * `.ts` module natively. The repo pins node 26.3.1.
 *
 * Consequently a locale module must be loadable by Node's type stripping on
 * its own: data only, and `import type` for anything it names from here.
 *
 * ## Only complete locales are registered
 *
 * VitePress does **not** fall back to the default locale for a missing page —
 * a registered locale with a missing page gives the reader a 404 from the
 * language switcher. So a locale module belongs in `locales/` only once all
 * of its pages exist, and translations land one language at a time.
 * `assertLocaleComplete` (called from `config.ts`) enforces this at build
 * time. A half-finished language is worse than an absent one.
 *
 * ## This module is build-side only
 *
 * It reads the filesystem, so theme components must never import it. They
 * receive each locale's component strings through `themeConfig`
 * (`componentsByLang`) and resolve them with `pickStrings` from
 * `theme/strings.ts`.
 */

import fs from 'node:fs';
import path from 'node:path';
import { EN_COMPONENTS, pickStrings, type ComponentStrings } from './theme/strings.js';

/** Nav and sidebar labels — one field per text in the English config. */
export interface NavLabels {
  overview: string;
  guide: string;
  gettingStarted: string;
  reference: string;
  /** The generated TypeDoc pages under `/reference/`; `reference` is the group of reference pages. */
  apiReference: string;
  showcase: string;
  conformance: string;
  parity: string;
  /** Sidebar group holding Conformance and Parity. */
  verification: string;
  architecture: string;
  javaFoundations: string;
  contributing: string;
  translationRules: string;
  collectionsRules: string;
  portMap: string;
  inventory: string;
  roadmap: string;
  goldenCorpus: string;
  /** Appended to the label of every English-only page in a non-root locale. */
  englishOnly: string;
}

export interface DocsLocale {
  /** Shown in the language switcher, written in that language. */
  label: string;
  /** `lang` attribute on `<html>`, e.g. `de-DE`. */
  lang: string;
  /** Nav and sidebar labels. */
  ui: NavLabels;
  /** Diagram viewer / stale-banner strings. */
  components: ComponentStrings;
}

/**
 * Every prefix a translation may live under, registered or not. The
 * completeness walk skips these directories when collecting the English page
 * set, so a half-written (or quarantined) locale's pages are never mistaken
 * for English ones.
 */
export const ALL_LOCALE_PREFIXES: readonly string[] = [
  'cs',
  'da',
  'de',
  'es',
  'et',
  'fi',
  'fr',
  'hu',
  'is',
  'it',
  'ja',
  'ko',
  'nl',
  'no',
  'pl',
  'pt-br',
  'ro',
  'ru',
  'sk',
  'sv',
  'tr',
  'zh-cn',
  'zh-tw',
];

/**
 * English pages no locale translates (paths relative to `docs-site/`; a
 * trailing `/` names a directory, `*` matches within one path segment).
 * The conformance and parity reports and the generated reference pages stay
 * English and are linked unprefixed; `showcase/` is generated.
 */
/** The site's own tests and their fixtures (`docs-site/test/`, AD-18 D3): not pages, never built or translated. */
export const SITE_TEST_DIR = 'test';

export const TRANSLATABLE_EXCLUDES: readonly string[] = [
  'conformance.md',
  'parity.md',
  'guide/translation-rules.md',
  'guide/collections-rules.md',
  'guide/port-map.md',
  'guide/inventory.md',
  'guide/roadmap.md',
  'showcase/',
  'reference/',
];

const localesDir = path.join(import.meta.dirname, 'locales');

/** Every `locales/<prefix>.ts` module, sorted for a deterministic switcher order. */
const localeFiles = fs.existsSync(localesDir)
  ? fs
      .readdirSync(localesDir)
      .filter((name) => name.endsWith('.ts'))
      .sort()
  : [];

/**
 * Translated locales, keyed by their URL prefix (`de` → `/de/…`), discovered
 * from `docs-site/.vitepress/locales/*.ts`. Order here is the order of the
 * language switcher.
 */
export const LOCALES: Record<string, DocsLocale> = Object.fromEntries(
  await Promise.all(
    localeFiles.map(async (fileName) => {
      const prefix = fileName.slice(0, -'.ts'.length);
      // Build-time only: the path comes from a directory listing of this
      // repo's own locales folder, never from user input.
      const mod = (await import(path.join(localesDir, fileName))) as {
        default: DocsLocale;
      };
      return [prefix, mod.default] as const;
    }),
  ),
);

/** `lang` → component strings for every registered locale (root excluded). */
export const COMPONENTS_BY_LANG: Readonly<Record<string, ComponentStrings>> = Object.fromEntries(
  Object.values(LOCALES).map((loc) => [loc.lang, loc.components] as const),
);

/** Component strings for `lang`; English for the root or an unknown `lang`. */
export function stringsForLang(lang: string): ComponentStrings {
  return pickStrings(lang, COMPONENTS_BY_LANG);
}

export { EN_COMPONENTS };

/** A nav or sidebar link — structurally a VitePress `DefaultTheme` item. */
export interface NavLink {
  text: string;
  link: string;
}

/** A sidebar group of links. */
export interface SidebarGroup {
  text: string;
  items: NavLink[];
}

/**
 * True when `relPath` (relative to `docs-site/`, `/`-separated) is excluded
 * by one of `excludes` — a trailing `/` names a directory and everything
 * under it, `*` matches within one path segment.
 */
function isExcluded(relPath: string, excludes: readonly string[]): boolean {
  return excludes.some((pattern) => {
    if (pattern.endsWith('/')) return relPath.startsWith(pattern);
    const escaped = pattern.replace(/[.+?^${}()|[\]\\]/g, '\\$&');
    return new RegExp(`^${escaped.replace(/\*/g, '[^/]*')}$`).test(relPath);
  });
}

/** Every translatable English page under `root`, relative and sorted. */
function englishPages(root: string, excludes: readonly string[], localeDirs: readonly string[]): string[] {
  const pages: string[] = [];
  // VitePress internals, static assets, the site's tests, every locale's own tree, and excluded directories.
  const skipDir = (name: string, rel: string, relPath: string): boolean =>
    name.startsWith('.') ||
    name === 'public' ||
    (rel === '' && (name === SITE_TEST_DIR || localeDirs.includes(name))) ||
    isExcluded(`${relPath}/`, excludes);
  const walk = (dir: string, rel: string): void => {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      const relPath = rel ? `${rel}/${entry.name}` : entry.name;
      if (entry.isDirectory()) {
        if (!skipDir(entry.name, rel, relPath)) walk(path.join(dir, entry.name), relPath);
      } else if (entry.name.endsWith('.md') && !isExcluded(relPath, excludes)) {
        pages.push(relPath);
      }
    }
  };
  walk(root, '');
  return pages.sort();
}

/**
 * Fails the build if locale `prefix` is missing any translatable page.
 *
 * VitePress does not check this and does not fall back: with a locale
 * registered but a page absent, the build **succeeds**, the language switcher
 * offers the page, and the link 404s. The English page set is the `root`
 * tree minus dot-dirs, `public/`, every locale directory (`localeDirs`), and
 * `excludes` — so a new hand-written English page fails every locale that
 * lacks it, by design.
 */
export function assertLocaleComplete(
  root: string,
  prefix: string,
  excludes: readonly string[],
  localeDirs: readonly string[] = ALL_LOCALE_PREFIXES,
): void {
  const pages = englishPages(root, excludes, localeDirs);
  const missing = pages.filter((rel) => !fs.existsSync(path.join(root, prefix, rel)));
  if (missing.length === 0) return;
  throw new Error(
    `Locale "${prefix}" is registered via ` +
      `docs-site/.vitepress/locales/${prefix}.ts but is missing ` +
      `${missing.length} of ${pages.length} pages:\n` +
      missing.map((m) => `  docs-site/${prefix}/${m}`).join('\n') +
      `\n\nVitePress does not fall back to English for a missing page — it ` +
      `would ship a language switcher whose links 404. Either write the ` +
      `pages or delete docs-site/.vitepress/locales/${prefix}.ts until they ` +
      `exist.`,
  );
}

/** English labels. The root locale, and the shape every other one fills in. */
export const EN: NavLabels = {
  overview: 'Overview',
  guide: 'Guide',
  gettingStarted: 'Getting started',
  reference: 'Reference',
  apiReference: 'API reference',
  showcase: 'Showcase',
  conformance: 'Conformance',
  parity: 'Parity',
  verification: 'Verification',
  architecture: 'Architecture',
  javaFoundations: 'Java foundations',
  contributing: 'Contributing',
  translationRules: 'Translation rules',
  collectionsRules: 'Collections rules',
  portMap: 'Port map',
  inventory: 'Inventory',
  roadmap: 'Roadmap',
  goldenCorpus: 'The golden corpus',
  englishOnly: '(English)',
};

/** `group` + key for every key of `english` that `actual` lacks or leaves blank, and every key only `actual` has. */
function stringProblems(group: string, actual: object | undefined, english: object): string[] {
  const texts = new Map<string, unknown>(Object.entries(actual ?? {}));
  const isText = (text: unknown): boolean => typeof text === 'string' && text.trim() !== '';
  const missing = Object.keys(english).filter((key) => !isText(texts.get(key)));
  const unknown = [...texts.keys()].filter((key) => !(key in english));
  return [...missing, ...unknown].map((key) => `${group}${key}`);
}

/**
 * Fails the build if the module of locale `prefix` lacks a string of `DocsLocale`, leaves one blank, or has one nobody
 * reads. The compiler does not check this: no tsconfig includes the modules, and `LOCALES` imports them dynamically.
 * Without this check the nav would show an entry without text, or "undefined (English)" for an English-only page.
 */
export function assertLocaleStrings(prefix: string, locale: DocsLocale): void {
  const problems = [
    ...stringProblems('', { label: locale.label, lang: locale.lang }, { label: '', lang: '' }),
    ...stringProblems('ui.', locale.ui, EN),
    ...stringProblems('components.', locale.components, EN_COMPONENTS),
  ];
  if (problems.length === 0) return;
  throw new Error(
    `docs-site/.vitepress/locales/${prefix}.ts has missing, blank or unknown strings:\n` +
      problems.map((key) => `  ${key}`).join('\n') +
      `\n\nGive it exactly the keys of NavLabels (i18n.ts) and ComponentStrings (theme/strings.ts).`,
  );
}

/** Algorithms that have goldens, hence a `/showcase/<id>` page. */
const SHOWCASE_ALGORITHMS: readonly string[] = ['layered'];

/**
 * Builds nav/sidebar items for one locale. VitePress does **not** prefix a
 * locale's themeConfig links, hence the explicit `prefix` (`''` for root,
 * `/de` for German). English-only pages — generated reports and TypeDoc —
 * keep their unprefixed link and, outside the root, say they are English.
 */
function linker(
  prefix: string,
  ui: NavLabels,
): {
  page: (text: string, link: string) => NavLink;
  english: (text: string, link: string) => NavLink;
} {
  return {
    page: (text: string, link: string) => ({ text, link: `${prefix}${link}` }),
    english: (text: string, link: string) => ({
      text: prefix === '' ? text : `${text} ${ui.englishOnly}`,
      link,
    }),
  };
}

export function navFor(prefix: string, ui: NavLabels): NavLink[] {
  const { page, english } = linker(prefix, ui);
  return [
    page(ui.guide, '/guide/overview'),
    page(ui.gettingStarted, '/guide/getting-started'),
    english(ui.apiReference, '/reference/'),
    english(ui.reference, '/guide/translation-rules'),
    english(ui.conformance, '/conformance'),
    english(ui.parity, '/parity'),
    page(ui.showcase, '/showcase/'),
  ];
}

function guideAndReferenceGroups(prefix: string, ui: NavLabels): SidebarGroup[] {
  const { page, english } = linker(prefix, ui);
  return [
    {
      text: ui.guide,
      items: [
        page(ui.gettingStarted, '/guide/getting-started'),
        page(ui.overview, '/guide/overview'),
        page(ui.architecture, '/guide/architecture'),
        page(ui.javaFoundations, '/guide/java-foundations'),
        page(ui.contributing, '/guide/contributing'),
      ],
    },
    {
      text: ui.reference,
      items: [
        english(ui.apiReference, '/reference/'),
        english(ui.translationRules, '/guide/translation-rules'),
        english(ui.collectionsRules, '/guide/collections-rules'),
        english(ui.portMap, '/guide/port-map'),
        english(ui.inventory, '/guide/inventory'),
        english(ui.roadmap, '/guide/roadmap'),
      ],
    },
  ];
}

function verificationAndShowcaseGroups(prefix: string, ui: NavLabels): SidebarGroup[] {
  const { page, english } = linker(prefix, ui);
  return [
    {
      text: ui.verification,
      items: [english(ui.conformance, '/conformance'), english(ui.parity, '/parity')],
    },
    {
      text: ui.showcase,
      items: [page(ui.goldenCorpus, '/showcase/'), ...SHOWCASE_ALGORITHMS.map((id) => page(id, `/showcase/${id}`))],
    },
  ];
}

export function sidebarFor(prefix: string, ui: NavLabels): SidebarGroup[] {
  return [...guideAndReferenceGroups(prefix, ui), ...verificationAndShowcaseGroups(prefix, ui)];
}
