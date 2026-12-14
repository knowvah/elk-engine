---
title: Začínáme
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Začínáme

Příklady na této stránce jsou skutečné soubory v repozitáři. CI je spouští a porovnává jejich výstupy s výstupy
samotného Eclipse ELK, takže fungují tak, jak jsou uvedeny.

## Instalace

```sh
npm install @knowvah/elk-engine
```

Balíček nemá žádné závislosti za běhu a funguje v Node 22 nebo novějším i v prohlížeči.

## Sestavení grafu a výpočet rozvržení

Graf je strom prvků `ElkNode`, mezi kterými vedou `ElkEdge`, přesně jako v Eclipse ELK. `ElkGraphUtil` vytváří prvky,
`setProperty` nastavuje volby rozvržení a `RecursiveGraphLayoutEngine` počítá rozvržení přímo v předaném grafu.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Tři věci, kterých je dobré si všimnout:

- **Velikosti určujete vy.** Engine uzly umisťuje, ale neměří je. Zadejte každému uzlu (a každému popisku) šířku a
  výšku.
- **Zaregistrujte algoritmus.** ELK v Javě nachází algoritmy pomocí třídy `ServiceLoader`. Toto portování nic takového
  nemá: zaregistrujte poskytovatele metadat každého algoritmu, který používáte, a to jednou, před prvním rozvržením.
  Základní algoritmy `fixed`, `box` a `random` registraci nepotřebují.
- **Výsledek je v grafu.** Po `layout` přečtěte `node.getX()`, `node.getY()` a u každé hrany `getSections()`, kde
  najdete její trasu.

## Krátká cesta: `layout`

Pokud máte [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) a
chcete pro něj spočítat rozvržení, stačí jediné volání `layout`. Funkce přijímá graf jako objekt nebo jako text JSON,
sama zaregistruje všechny algoritmy a vrací promise s rozvrženým grafem. Graf, který předáte, se nezmění.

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

Druhý argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, se sloučí s `layoutOptions` kořene a má před nimi
přednost. Práce proběhne uvnitř volání; stabilním kontraktem je promise. `layout` je jediná funkce, kterou tento
balíček přidává k vlastnímu API ELK; vše ostatní si ponechává název z Javy. V testu `src/layout.test.ts` se ověřuje
proti výsledku Eclipse ELK.

## ELK JSON dovnitř, ELK JSON ven, s objektovým modelem

Pokud už je váš graf ve formátu [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` ho
načte i zapíše. Volby rozvržení jsou v něm obyčejné řetězce, takže není třeba importovat žádný enum.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Toto je vstup, který test předává: klient komunikuje se serverem a server obsahuje dva uzly:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Jiný algoritmus

Každý portovaný algoritmus se používá stejně: zaregistrujte jeho poskytovatele a algoritmus uveďte v
`CoreOptions.ALGORITHM`. Zde Mr. Tree počítá rozvržení malého organizačního stromu.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmy a jejich třídy voleb jsou uvedeny v [referenci API](/reference/).

## Jak se tyto příklady ověřují

Ke každému z výše uvedených souborů existuje dvojče, graf, jehož rozvržení jednou spočítalo Eclipse ELK sestavené ze
zafixovaných zdrojů v Javě. V testu `test/docs/examples.test.ts` se příklad spustí a vyžadují se stejná ID, stejná
struktura a souřadnice, které se od výsledku Javy liší nejvýše o `1e-6`. Úplný postup najdete na stránce
[Shoda](/conformance).
