---
title: Első lépések
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Első lépések

Az oldalon szereplő példák valódi fájlok a repositoryban. A CI lefuttatja őket, és a kimenetüket magának az Eclipse
ELK-nak a kimenetével veti össze, így úgy működnek, ahogy itt láthatók.

## Telepítés

```sh
npm install @knowvah/elk-engine
```

A csomagnak nincs futásidejű függősége, és Node 22-ben vagy újabban, valamint böngészőben fut.

## Gráf felépítése és elrendezése

A gráf `ElkNode`-ok fája, amelyek között `ElkEdge`-ek vannak, pontosan úgy, mint az Eclipse ELK-ban. Az `ElkGraphUtil`
hozza létre az elemeket, a `setProperty` állítja be az elrendezési opciókat, a `RecursiveGraphLayoutEngine` pedig
közvetlenül az átadott gráfban számítja ki az elrendezést.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Három dologra érdemes figyelni:

- **A méreteket Ön adja meg.** A motor elhelyezi a csomópontokat, de nem méri meg őket. Adjon minden csomópontnak (és
  minden címkének) szélességet és magasságot.
- **Regisztrálja az algoritmust.** A Java ELK egy `ServiceLoader` segítségével találja meg az algoritmusokat. Ebben a
  portolásban ilyen nincs: regisztrálja minden használt algoritmus metaadat-szolgáltatóját egyszer, az első elrendezés
  előtt. A `fixed`, a `box` és a `random` magalgoritmust nem kell regisztrálni.
- **Az eredmény a gráfban van.** A `layout` után olvassa ki a `node.getX()` és a `node.getY()` értékét, az egyes élek
  útvonalához pedig az él `getSections()` metódusát.

## A rövid út: `layout`

Ha [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) formátumú
gráfja van, és annak elrendezésére van szüksége, a `layout` egyetlen hívás. A függvény objektumként vagy
JSON-szövegként fogadja a gráfot, maga regisztrálja az összes algoritmust, és egy promise-t ad vissza, amely az
elrendezett gráfot szolgáltatja. Az átadott gráf nem változik meg.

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

A második argumentum, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, összeolvad a gyökér `layoutOptions`
értékeivel, és elsőbbséget élvez velük szemben. A munka a híváson belül fut le; a stabil szerződés a promise. A
`layout` az egyetlen függvény, amelyet ez a csomag az ELK saját API-jához hozzáad; minden más megtartja a Java-beli
nevét. A `src/layout.test.ts` teszt az Eclipse ELK eredményével szemben ellenőrzi.

## ELK JSON be, ELK JSON ki, az objektummodellel

Ha a gráfja már [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)
formátumú, az `ElkGraphJson` beolvassa és kiírja. Az elrendezési opciók ott egyszerű karakterláncok, így egyetlen
enumot sem kell importálni.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Ezt a bemenetet adja át neki a teszt: egy kliens kommunikál egy szerverrel, és a szerver két csomópontot tartalmaz:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Egy másik algoritmus

Minden portolt algoritmus ugyanúgy használható: regisztrálja az algoritmus szolgáltatóját, és adja meg az algoritmust
a `CoreOptions.ALGORITHM` opcióban. Itt a Mr. Tree egy kis szervezeti fa elrendezését számítja ki.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Az algoritmusokat és opcióosztályaikat az [API-referencia](/reference/) sorolja fel.

## Hogyan ellenőrizzük ezeket a példákat

A fenti fájlok mindegyikéhez tartozik egy ikergráf, amelynek elrendezését a rögzített Java-forrásból fordított Eclipse
ELK egyszer kiszámította. A `test/docs/examples.test.ts` teszt lefuttatja a példát, és ugyanazokat az azonosítókat,
ugyanazt a struktúrát, valamint a Java-eredménytől legfeljebb `1e-6` értékkel eltérő koordinátákat követel meg. A
teljes eljárás a [megfelelőség](/conformance) oldalon található.
