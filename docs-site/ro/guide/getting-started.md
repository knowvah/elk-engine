---
title: Primii pași
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Primii pași

Exemplele de pe această pagină sunt fișiere reale din depozit. CI le rulează și compară ieșirile lor cu cele ale
Eclipse ELK însuși, deci funcționează așa cum sunt prezentate.

## Instalare

```sh
npm install @knowvah/elk-engine
```

Pachetul nu are dependențe de runtime și rulează în Node 22 sau mai nou și în browser.

## Construirea unui graf și calcularea layoutului

Un graf este un arbore de `ElkNode`-uri cu `ElkEdge`-uri între ele, exact ca în Eclipse ELK. `ElkGraphUtil` creează
elementele, `setProperty` setează opțiunile de layout, iar `RecursiveGraphLayoutEngine` calculează layoutul direct în
graful pe care îl primește.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Trei lucruri de reținut:

- **Dimensiunile le stabiliți dumneavoastră.** Motorul poziționează nodurile; nu le măsoară. Dați fiecărui nod (și
  fiecărei etichete) o lățime și o înălțime.
- **Înregistrați algoritmul.** ELK în Java găsește algoritmii cu un `ServiceLoader`. Această portare nu are unul:
  înregistrați furnizorul de metadate al fiecărui algoritm pe care îl folosiți, o singură dată, înainte de primul
  layout. Algoritmii de bază `fixed`, `box` și `random` nu necesită înregistrare.
- **Rezultatul se află în graf.** După `layout`, citiți `node.getX()`, `node.getY()` și `getSections()` al fiecărei
  muchii pentru traseul ei.

## Calea scurtă: `layout`

Dacă aveți [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) și
doriți să îi calculați layoutul, `layout` este un singur apel. Funcția primește graful ca obiect sau ca text JSON,
înregistrează singură toți algoritmii și returnează un promise pentru graful cu layoutul calculat. Graful pe care îl
transmiteți nu este modificat.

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

Un al doilea argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, este îmbinat cu `layoutOptions` ale rădăcinii
și are prioritate față de ele. Calculul se execută în interiorul apelului; contractul stabil este promise-ul. `layout`
este singura funcție pe care acest pachet o adaugă la API-ul propriu al ELK; tot restul își păstrează numele din Java.
Testul `src/layout.test.ts` o verifică față de rezultatul Eclipse ELK.

## ELK JSON la intrare, ELK JSON la ieșire, cu modelul de obiecte

Dacă graful este deja în [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` îl
citește și îl scrie. Acolo opțiunile de layout sunt șiruri simple, deci nu trebuie importat niciun enum.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Aceasta este intrarea pe care i-o dă testul, un client care comunică cu un server, iar serverul conține două noduri:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Un alt algoritm

Fiecare algoritm portat se folosește la fel: înregistrați furnizorul algoritmului și indicați algoritmul în
`CoreOptions.ALGORITHM`. Aici, Mr. Tree calculează layoutul unei mici organigrame.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmii și clasele lor de opțiuni sunt enumerate în [referința API](/reference/).

## Cum sunt verificate aceste exemple

Fiecare fișier de mai sus are un graf geamăn al cărui layout a fost calculat o dată de Eclipse ELK, compilat din
sursele Java fixate. Testul `test/docs/examples.test.ts` rulează exemplul și cere aceleași id-uri, aceeași structură
și coordonate care diferă cu cel mult `1e-6` de rezultatul Java. Procedura completă se găsește pe pagina
[Conformitate](/conformance).
