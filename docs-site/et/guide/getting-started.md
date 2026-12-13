---
title: Alustamine
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Alustamine

Selle lehe näited on päris failid hoidlas. CI käivitab need ja võrdleb nende väljundeid Eclipse ELK-i enda omadega,
seega töötavad need nii, nagu näidatud.

## Paigaldamine

```sh
npm install @knowvah/elk-engine
```

Paketil pole käitusaja sõltuvusi ning see töötab Node 22-s või uuemas ja brauseris.

## Graafi loomine ja paigutuse arvutamine

Graaf on `ElkNode`ide puu, mille sõlmede vahel on `ElkEdge`id, täpselt nagu Eclipse ELK-is. `ElkGraphUtil` loob
elemendid, `setProperty` määrab paigutusvalikud ja `RecursiveGraphLayoutEngine` arvutab paigutuse otse etteantud
graafis.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Kolm asja, mida tähele panna:

- **Suurused määrate teie.** Mootor paigutab sõlmi; see ei mõõda neid. Andke igale sõlmele (ja igale sildile) laius ja
  kõrgus.
- **Registreerige algoritm.** Java ELK leiab algoritmid `ServiceLoader`iga. Sellel portimisel seda pole: registreerige
  iga kasutatava algoritmi metaandmete pakkuja üks kord, enne esimest paigutust. Põhialgoritmid `fixed`, `box` ja
  `random` registreerimist ei vaja.
- **Tulemus on graafis.** Pärast `layout`i lugege `node.getX()` ja `node.getY()` ning serva teekonna saamiseks iga
  serva `getSections()`.

## Lühike tee: `layout`

Kui teil on [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) ja
soovite sellele paigutust, piisab ühest `layout`i väljakutsest. Funktsioon võtab graafi vastu objektina või
JSON-tekstina, registreerib ise kõik algoritmid ja tagastab promise'i paigutatud graafiga. Teie antud graafi ei
muudeta.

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

Teine argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, liidetakse juure `layoutOptions`iga ja see on nende
suhtes ülimuslik. Töö tehakse väljakutse sees; stabiilne leping on promise. `layout` on ainus funktsioon, mille see
pakett ELK-i enda API-le lisab; kõik muu säilitab oma Java nime. Test `src/layout.test.ts` kontrollib seda Eclipse
ELK-i tulemuse vastu.

## ELK JSON sisse, ELK JSON välja, objektimudeliga

Kui teie graaf on juba [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), siis `ElkGraphJson`
loeb ja kirjutab seda. Paigutusvalikud on seal tavalised stringid, seega pole vaja ühtegi enumi importida.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

See on sisend, mille test sellele annab: klient suhtleb serveriga ja server sisaldab kahte sõlme:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Teine algoritm

Kõiki porditud algoritme kasutatakse samamoodi: registreerige algoritmi pakkuja ja määrake algoritm valikus
`CoreOptions.ALGORITHM`. Siin arvutab Mr. Tree väikese organisatsioonipuu paigutuse.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmid ja nende valikute klassid on loetletud [API viites](/reference/).

## Kuidas neid näiteid kontrollitakse

Igal ülaltoodud failil on kaksikgraaf, mille paigutuse arvutas fikseeritud Java lähtekoodist ehitatud Eclipse ELK ühe
korra. Test `test/docs/examples.test.ts` käivitab näite ja nõuab samu id-sid, sama struktuuri ja koordinaate, mis
erinevad Java tulemusest kuni `1e-6` võrra. Täielik protseduur on lehel [Vastavus](/conformance).
