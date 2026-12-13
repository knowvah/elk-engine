---
title: Začíname
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Začíname

Príklady na tejto stránke sú skutočné súbory v repozitári. CI ich spúšťa a porovnáva ich výstupy s výstupmi samotného
Eclipse ELK, takže fungujú tak, ako sú uvedené.

## Inštalácia

```sh
npm install @knowvah/elk-engine
```

Balík nemá žiadne runtime závislosti a funguje v Node 22 alebo novšom aj v prehliadači.

## Zostavenie grafu a výpočet rozloženia

Graf je strom prvkov `ElkNode`, medzi ktorými vedú `ElkEdge`, presne ako v Eclipse ELK. `ElkGraphUtil` vytvára prvky,
`setProperty` nastavuje voľby rozloženia a `RecursiveGraphLayoutEngine` počíta rozloženie priamo v odovzdanom grafe.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Tri veci, ktoré si treba všimnúť:

- **Veľkosti určujete vy.** Engine uzly umiestňuje, ale nemeria ich. Zadajte každému uzlu (a každému popisku) šírku a
  výšku.
- **Zaregistrujte algoritmus.** ELK v Jave nachádza algoritmy pomocou triedy `ServiceLoader`. Tento port nič také
  nemá: zaregistrujte poskytovateľa metadát každého algoritmu, ktorý používate, a to raz, pred prvým rozložením.
  Základné algoritmy `fixed`, `box` a `random` registráciu nepotrebujú.
- **Výsledok je v grafe.** Po `layout` prečítajte `node.getX()`, `node.getY()` a pri každej hrane `getSections()`, kde
  nájdete jej trasu.

## Krátka cesta: `layout`

Ak máte [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) a chcete
preň vypočítať rozloženie, stačí jediné volanie `layout`. Funkcia prijíma graf ako objekt alebo ako text JSON, sama
zaregistruje všetky algoritmy a vracia promise s rozloženým grafom. Graf, ktorý odovzdáte, sa nezmení.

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

Druhý argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, sa zlúči s `layoutOptions` koreňa a má pred nimi
prednosť. Práca prebehne vnútri volania; stabilným kontraktom je promise. `layout` je jediná funkcia, ktorú tento
balík pridáva k vlastnému API ELK; všetko ostatné si ponecháva názov z Javy. V teste `src/layout.test.ts` sa overuje
voči výsledku Eclipse ELK.

## ELK JSON dnu, ELK JSON von, s objektovým modelom

Ak je váš graf už vo formáte [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` ho
načíta aj zapíše. Voľby rozloženia sú v ňom obyčajné reťazce, takže netreba importovať žiadny enum.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Toto je vstup, ktorý test odovzdáva: klient komunikuje so serverom a server obsahuje dva uzly:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Iný algoritmus

Každý portovaný algoritmus sa používa rovnako: zaregistrujte jeho poskytovateľa a algoritmus uveďte v
`CoreOptions.ALGORITHM`. Tu Mr. Tree počíta rozloženie malého organizačného stromu.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmy a ich triedy volieb sú uvedené v [referencii API](/reference/).

## Ako sa tieto príklady overujú

Ku každému z vyššie uvedených súborov existuje dvojča, graf, ktorého rozloženie raz vypočítalo Eclipse ELK zostavené z
pripnutých zdrojov v Jave. V teste `test/docs/examples.test.ts` sa príklad spustí a vyžadujú sa rovnaké
identifikátory, rovnaká štruktúra a súradnice, ktoré sa od výsledku Javy líšia najviac o `1e-6`. Úplný postup je na
stránke [Zhoda](/conformance).
