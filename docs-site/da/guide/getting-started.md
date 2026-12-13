---
title: Kom i gang
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Kom i gang

Eksemplerne på denne side er rigtige filer i repositoryet. CI kører dem og sammenligner deres uddata med Eclipse ELK
selv, så de virker som vist.

## Installation

```sh
npm install @knowvah/elk-engine
```

Pakken har ingen runtime-afhængigheder og kører i Node 22 eller nyere og i browseren.

## Byg en graf, og beregn dens layout

En graf er et træ af `ElkNode`s med `ElkEdge`s imellem dem, præcis som i Eclipse ELK. `ElkGraphUtil` opretter
elementerne, `setProperty` sætter layoutindstillinger, og `RecursiveGraphLayoutEngine` beregner layoutet direkte i den
graf, du giver den.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Tre ting at lægge mærke til:

- **Størrelserne bestemmer du.** Motoren placerer knuder; den måler dem ikke. Giv hver knude (og hver label) en bredde
  og en højde.
- **Registrér algoritmen.** ELK i Java finder algoritmer med en `ServiceLoader`. Denne portering har ingen: registrér
  metadataudbyderen for hver algoritme, du bruger, én gang før det første layout. Kernealgoritmerne `fixed`, `box` og
  `random` behøver ingen registrering.
- **Resultatet ligger i grafen.** Efter `layout` læser du `node.getX()`, `node.getY()` og hver kants `getSections()`
  for at få dens rute.

## Den korte vej: `layout`

Hvis du har [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) og vil
have beregnet layoutet, er `layout` et enkelt kald. Funktionen tager grafen som et objekt eller som JSON-tekst,
registrerer selv alle algoritmer og returnerer et promise, der giver grafen med layout. Den graf, du giver den, bliver
ikke ændret.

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

Et andet argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, flettes ind over rodens `layoutOptions`, så
argumentet vinder. Arbejdet udføres inde i kaldet; det er promiset, der er den stabile kontrakt. `layout` er den
eneste funktion, som denne pakke føjer til ELK's egen API; alt andet beholder sit Java-navn. Testen
`src/layout.test.ts` kontrollerer den mod resultatet fra Eclipse ELK.

## ELK JSON ind, ELK JSON ud, med objektmodellen

Hvis din graf allerede er [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), læser og skriver
`ElkGraphJson` den. Layoutindstillinger er almindelige strenge dér, så ingen enum skal importeres.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Dette er det input, testen giver den: en klient, der taler med en server, og serveren indeholder to knuder:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## En anden algoritme

Alle porterede algoritmer bruges på samme måde: registrér algoritmens udbyder, og angiv algoritmen i
`CoreOptions.ALGORITHM`. Her beregner Mr. Tree layoutet af et lille organisationstræ.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmerne og deres indstillingsklasser er opført i [API-referencen](/reference/).

## Sådan kontrolleres eksemplerne

Hver fil ovenfor har en tvillingegraf, hvis layout Eclipse ELK, bygget fra den fastlåste Java-kildekode, har beregnet
én gang. Testen `test/docs/examples.test.ts` kører eksemplet og kræver de samme id'er, den samme struktur og
koordinater inden for `1e-6` af Java-resultatet. Den fulde fremgangsmåde står på siden om
[overensstemmelse](/conformance).
