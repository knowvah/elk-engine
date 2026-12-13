---
title: Fyrstu skref
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Fyrstu skref

Dæmin á þessari síðu eru raunverulegar skrár í hugbúnaðarsafninu. CI keyrir þau og ber úttak þeirra saman við úttak
Eclipse ELK sjálfs, svo þau virka eins og sýnt er.

## Uppsetning

```sh
npm install @knowvah/elk-engine
```

Pakkinn hefur engin keyrsluháðindi og keyrir í Node 22 eða nýrri og í vafranum.

## Að smíða graf og raða því upp

Graf er tré af `ElkNode`-hnútum með `ElkEdge`-leggjum á milli þeirra, nákvæmlega eins og í Eclipse ELK. `ElkGraphUtil`
býr til einingarnar, `setProperty` stillir uppröðunarvalkosti og `RecursiveGraphLayoutEngine` reiknar uppröðunina
beint inn í grafið sem það fær.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Þrennt þarf að hafa í huga:

- **Þú ákveður stærðirnar.** Vélin staðsetur hnúta; hún mælir þá ekki. Gefðu hverjum hnút (og hverju merki) breidd og
  hæð.
- **Skráðu algrímið.** ELK í Java finnur algrím með `ServiceLoader`. Þessi yfirfærsla hefur engan slíkan: skráðu
  lýsigagnaveitu hvers algríms sem þú notar, einu sinni, áður en fyrsta uppröðunin er reiknuð. Kjarnaalgrímin `fixed`,
  `box` og `random` þarf ekki að skrá.
- **Niðurstaðan er í grafinu.** Eftir `layout` lestu `node.getX()`, `node.getY()` og `getSections()` á hverjum legg
  til að fá leið hans.

## Stutta leiðin: `layout`

Ef þú ert með [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) og
vilt fá því raðað upp er `layout` eitt kall. Fallið tekur við grafinu sem hlut eða sem JSON-texta, skráir sjálft öll
algrímin og skilar loforði (promise) um uppraðaða grafið. Grafinu sem þú sendir inn er ekki breytt.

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

Annað viðfang, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, er sameinað `layoutOptions` rótarinnar og hefur
forgang fram yfir þau. Vinnan fer fram innan kallsins; loforðið er hinn stöðugi samningur. `layout` er eina fallið sem
þessi pakki bætir við eigið API ELK; allt annað heldur Java-heiti sínu. Prófið `src/layout.test.ts` ber það saman við
niðurstöðu Eclipse ELK.

## ELK JSON inn, ELK JSON út, með hlutalíkaninu

Ef grafið þitt er þegar á [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)-sniði les
`ElkGraphJson` það og skrifar. Uppröðunarvalkostir eru þar venjulegir strengir, svo ekki þarf að flytja inn neitt
enum.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Þetta er inntakið sem prófið gefur því, biðlari sem talar við þjón, og þjónninn inniheldur tvo hnúta:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Annað algrím

Öll yfirfærð algrím eru notuð á sama hátt: skráðu veitu algrímsins og tilgreindu það í `CoreOptions.ALGORITHM`. Hér
raðar Mr. Tree upp litlu skipuriti.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algrímin og valkostaflokkar þeirra eru talin upp í [API-tilvísuninni](/reference/).

## Hvernig þessi dæmi eru prófuð

Hver skrá hér að ofan á sér tvíburagraf sem Eclipse ELK, byggt úr fasta Java-frumkóðanum, raðaði upp einu sinni.
Prófið `test/docs/examples.test.ts` keyrir dæmið og krefst sömu auðkenna, sömu uppbyggingar og hnita innan `1e-6` frá
Java-niðurstöðunni. Fullt verklag er á síðunni um [samræmi](/conformance).
