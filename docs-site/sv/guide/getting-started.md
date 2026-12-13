---
title: Kom igång
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Kom igång

Exemplen på den här sidan är riktiga filer i repositoryt. CI kör dem och jämför deras utdata med Eclipse ELK självt,
så de fungerar som de visas.

## Installation

```sh
npm install @knowvah/elk-engine
```

Paketet har inga körtidsberoenden och körs i Node 22 eller nyare och i webbläsaren.

## Bygg en graf och beräkna layouten

En graf är ett träd av `ElkNode`s med `ElkEdge`s mellan dem, precis som i Eclipse ELK. `ElkGraphUtil` skapar
elementen, `setProperty` sätter layoutalternativ och `RecursiveGraphLayoutEngine` beräknar layouten direkt i den graf
som den får.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Tre saker att lägga märke till:

- **Storlekarna bestämmer du.** Motorn placerar noder; den mäter dem inte. Ge varje nod (och varje etikett) en bredd
  och en höjd.
- **Registrera algoritmen.** ELK i Java hittar algoritmer med en `ServiceLoader`. Den här porteringen har ingen:
  registrera metadataleverantören för varje algoritm du använder, en gång, före den första layouten. Kärnalgoritmerna
  `fixed`, `box` och `random` behöver ingen registrering.
- **Resultatet finns i grafen.** Efter `layout` läser du `node.getX()`, `node.getY()` och varje kants `getSections()`
  för att få dess väg.

## Den korta vägen: `layout`

Om du har [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) och vill
få layouten beräknad är `layout` ett enda anrop. Funktionen tar grafen som ett objekt eller som JSON-text, registrerar
själv alla algoritmer och returnerar ett promise som ger grafen med layout. Grafen som du skickar in ändras inte.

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

Ett andra argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, slås samman ovanpå rotens `layoutOptions`, så
att argumentet vinner. Arbetet utförs inne i anropet; det är promiset som är det stabila kontraktet. `layout` är den
enda funktion som det här paketet lägger till i ELK:s eget API; allt annat behåller sitt Java-namn. Testet
`src/layout.test.ts` kontrollerar den mot resultatet från Eclipse ELK.

## ELK JSON in, ELK JSON ut, med objektmodellen

Om din graf redan är [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) läser och skriver
`ElkGraphJson` den. Layoutalternativ är vanliga strängar där, så ingen enum behöver importeras.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Det här är de indata som testet ger den: en klient som talar med en server, där servern innehåller två noder:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## En annan algoritm

Alla portade algoritmer används på samma sätt: registrera algoritmens leverantör och ange algoritmen i
`CoreOptions.ALGORITHM`. Här beräknar Mr. Tree layouten för ett litet organisationsträd.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmerna och deras alternativklasser listas i [API-referensen](/reference/).

## Så kontrolleras exemplen

Varje fil ovan har en tvillinggraf vars layout Eclipse ELK, byggt från den fastlåsta Java-källkoden, har beräknat en
gång. Testet `test/docs/examples.test.ts` kör exemplet och kräver samma id:n, samma struktur och koordinater inom
`1e-6` från Java-resultatet. Hela proceduren finns på sidan [överensstämmelse](/conformance).
