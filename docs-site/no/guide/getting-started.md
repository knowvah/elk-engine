---
title: Kom i gang
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Kom i gang

Eksemplene på denne siden er ekte filer i repoet. CI kjører dem og sammenligner utdataene med Eclipse ELK selv, så de
virker slik de er vist.

## Installasjon

```sh
npm install @knowvah/elk-engine
```

Pakken har ingen kjøretidsavhengigheter og kjører i Node 22 eller nyere og i nettleseren.

## Bygg en graf og beregn layouten

En graf er et tre av `ElkNode`-er med `ElkEdge`-er mellom dem, akkurat som i Eclipse ELK. `ElkGraphUtil` oppretter
elementene, `setProperty` setter layoutalternativer, og `RecursiveGraphLayoutEngine` beregner layouten direkte i
grafen den får.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Tre ting å merke seg:

- **Størrelsene bestemmer du.** Motoren plasserer noder; den måler dem ikke. Gi hver node (og hver etikett) en bredde
  og en høyde.
- **Registrer algoritmen.** ELK i Java finner algoritmer med en `ServiceLoader`. Denne porteringen har ingen:
  registrer metadataleverandøren for hver algoritme du bruker, én gang, før den første layouten. Kjernealgoritmene
  `fixed`, `box` og `random` trenger ingen registrering.
- **Resultatet ligger i grafen.** Etter `layout` leser du `node.getX()`, `node.getY()` og `getSections()` for hver
  kant for å få ruten.

## Den korte veien: `layout`

Har du [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) og vil ha
beregnet layouten, er `layout` ett enkelt kall. Funksjonen tar grafen som et objekt eller som JSON-tekst, registrerer
alle algoritmene selv og returnerer et promise som gir grafen med layout. Grafen du sender inn, blir ikke endret.

```ts
import { layout } from '@knowvah/elk-engine';

const laidOut = await layout({
  id: 'root',
  layoutOptions: { 'elk.algorithm': 'layered' },
  children: [
    { id: 'a', width: 40, height: 20 },
    { id: 'b', width: 40, height: 20 },
  ],
  edges: [{ id: 'e', sources: ['a'], targets: ['b'] }],
});
// laidOut.children[0].x, .y; laidOut.edges[0].sections[0].startPoint, .endPoint
```

Et andre argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, flettes inn over `layoutOptions` i roten, slik at
argumentet vinner. Arbeidet kjøres inne i kallet; det er promiset som er den stabile kontrakten. `layout` er den
eneste funksjonen denne pakken legger til i ELKs eget API; alt annet beholder Java-navnet sitt. Testen
`src/layout.test.ts` sjekker den mot resultatet fra Eclipse ELK.

## ELK JSON inn, ELK JSON ut, med objektmodellen

Hvis grafen din allerede er [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), leser og skriver
`ElkGraphJson` den. Layoutalternativer er vanlige strenger der, så ingen enum må importeres.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Dette er inndataene testen gir den: en klient som snakker med en server, der serveren inneholder to noder:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## En annen algoritme

Alle porterte algoritmer brukes på samme måte: registrer leverandøren til algoritmen, og angi algoritmen i
`CoreOptions.ALGORITHM`. Her beregner Mr. Tree layouten til et lite organisasjonskart.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmene og alternativklassene deres er listet opp i [API-referansen](/reference/).

## Slik sjekkes eksemplene

Hver fil ovenfor har en tvillinggraf med en layout som Eclipse ELK, bygd fra den festede Java-kildekoden, har beregnet
én gang. Testen `test/docs/examples.test.ts` kjører eksempelet og krever de samme id-ene, den samme strukturen og
koordinater innenfor `1e-6` av Java-resultatet. Hele fremgangsmåten står på siden [Samsvar](/conformance).
