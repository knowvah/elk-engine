---
title: Pierwsze kroki
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Pierwsze kroki

Przykłady na tej stronie to prawdziwe pliki z repozytorium. CI uruchamia je i porównuje ich wyniki z wynikami samego
Eclipse ELK, więc działają tak, jak pokazano.

## Instalacja

```sh
npm install @knowvah/elk-engine
```

Pakiet nie ma zależności uruchomieniowych i działa w Node 22 lub nowszym oraz w przeglądarce.

## Zbuduj graf i oblicz jego layout

Graf to drzewo elementów `ElkNode` połączonych krawędziami `ElkEdge`, dokładnie tak jak w Eclipse ELK. `ElkGraphUtil`
tworzy elementy, `setProperty` ustawia opcje layoutu, a `RecursiveGraphLayoutEngine` oblicza layout bezpośrednio w
przekazanym grafie.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Trzy rzeczy, na które warto zwrócić uwagę:

- **Rozmiary określasz ty.** Silnik rozmieszcza węzły; nie mierzy ich. Nadaj każdemu węzłowi (i każdej etykiecie)
  szerokość i wysokość.
- **Zarejestruj algorytm.** ELK w Javie znajduje algorytmy za pomocą `ServiceLoader`. Ten port go nie ma: zarejestruj
  dostawcę metadanych każdego algorytmu, którego używasz, jeden raz, przed pierwszym layoutem. Algorytmy rdzenia
  `fixed`, `box` i `random` nie wymagają rejestracji.
- **Wynik jest w grafie.** Po `layout` odczytaj `node.getX()`, `node.getY()` oraz `getSections()` każdej krawędzi, aby
  poznać jej przebieg.

## Krótka droga: `layout`

Jeśli masz [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) i
chcesz obliczyć jego layout, `layout` to jedno wywołanie. Funkcja przyjmuje graf jako obiekt lub jako tekst JSON, sama
rejestruje wszystkie algorytmy i zwraca promise z grafem po obliczeniu layoutu. Przekazany graf nie jest zmieniany.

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

Drugi argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, jest scalany z `layoutOptions` korzenia i ma nad
nimi pierwszeństwo. Praca odbywa się wewnątrz wywołania; stabilnym kontraktem jest promise. `layout` to jedyna
funkcja, którą ten pakiet dodaje do własnego API ELK; wszystko inne zachowuje nazwę z Javy. W teście
`src/layout.test.ts` jest ona sprawdzana względem wyniku Eclipse ELK.

## ELK JSON na wejściu, ELK JSON na wyjściu, z modelem obiektowym

Jeśli twój graf jest już w formacie [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` go
odczytuje i zapisuje. Opcje layoutu są tam zwykłymi ciągami znaków, więc nie trzeba importować żadnego enuma.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Oto dane wejściowe, które podaje test: klient komunikuje się z serwerem, a serwer zawiera dwa węzły:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Inny algorytm

Każdego zportowanego algorytmu używa się tak samo: zarejestruj jego dostawcę i wskaż algorytm w
`CoreOptions.ALGORITHM`. Tutaj Mr. Tree oblicza layout małego schematu organizacyjnego.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algorytmy i ich klasy opcji są wymienione w [referencji API](/reference/).

## Jak sprawdzane są te przykłady

Każdy z powyższych plików ma bliźniaczy graf, którego layout został raz obliczony przez Eclipse ELK zbudowany z
przypiętych źródeł Javy. W teście `test/docs/examples.test.ts` przykład jest uruchamiany i wymagane są te same
identyfikatory, ta sama struktura oraz współrzędne różniące się od wyniku Javy o najwyżej `1e-6`. Pełna procedura
znajduje się na stronie [Zgodność](/conformance).
