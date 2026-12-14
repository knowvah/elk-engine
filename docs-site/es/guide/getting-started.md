---
title: Primeros pasos
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Primeros pasos

Los ejemplos de esta página son archivos reales del repositorio. La CI los ejecuta y compara sus salidas con las del
propio Eclipse ELK, así que funcionan tal como se muestran.

## Instalación

```sh
npm install @knowvah/elk-engine
```

El paquete no tiene dependencias en tiempo de ejecución y funciona en Node 22 o posterior y en el navegador.

## Construir un grafo y calcular su layout

Un grafo es un árbol de `ElkNode`s con `ElkEdge`s entre ellos, exactamente igual que en Eclipse ELK. `ElkGraphUtil`
crea los elementos, `setProperty` establece las opciones de layout y `RecursiveGraphLayoutEngine` calcula el layout
directamente en el grafo que recibe.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Tres cosas que conviene tener en cuenta:

- **Los tamaños los pones tú.** El motor coloca los nodos; no los mide. Da a cada nodo (y a cada etiqueta) una anchura
  y una altura.
- **Registra el algoritmo.** El ELK de Java encuentra los algoritmos con un `ServiceLoader`. Este portado no tiene
  ninguno: registra el proveedor de metadatos de cada algoritmo que uses, una sola vez, antes del primer layout. Los
  algoritmos centrales `fixed`, `box` y `random` no necesitan registro.
- **El resultado está en el grafo.** Después de `layout`, lee `node.getX()`, `node.getY()` y el `getSections()` de
  cada arista para conocer su recorrido.

## El camino corto: `layout`

Si tienes [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) y
quieres calcular su layout, `layout` es una sola llamada. Recibe el grafo como objeto o como texto JSON, registra por
sí misma todos los algoritmos y devuelve una promesa del grafo con el layout calculado. El grafo que pasas no se
modifica.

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

Un segundo argumento, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, se combina con las `layoutOptions` de la raíz
y prevalece sobre ellas. El trabajo se ejecuta dentro de la llamada; el contrato estable es la promesa. `layout` es la
única función que este paquete añade a la API propia de ELK; todo lo demás conserva su nombre de Java. La prueba
`src/layout.test.ts` la comprueba contra el resultado de Eclipse ELK.

## Entra ELK JSON, sale ELK JSON, con el modelo de objetos

Si tu grafo ya está en [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` lo lee
y lo escribe. Allí las opciones de layout son cadenas simples, así que no hace falta importar ningún enum.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Esta es la entrada que le pasa la prueba, un cliente que habla con un servidor, y el servidor contiene dos nodos:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Otro algoritmo

Todos los algoritmos portados se usan del mismo modo: registra el proveedor del algoritmo e indica el algoritmo en
`CoreOptions.ALGORITHM`. Aquí, Mr. Tree calcula el layout de un pequeño organigrama.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Los algoritmos y sus clases de opciones figuran en la [referencia de la API](/reference/).

## Cómo se comprueban estos ejemplos

Cada uno de los archivos anteriores tiene un grafo gemelo cuyo layout calculó una vez Eclipse ELK, compilado desde el
código fuente de Java fijado. La prueba `test/docs/examples.test.ts` ejecuta el ejemplo y exige los mismos ids, la
misma estructura y coordenadas a no más de `1e-6` del resultado de Java. El procedimiento completo está en la página
de [conformidad](/conformance).
