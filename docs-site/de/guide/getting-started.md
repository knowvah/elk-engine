---
title: Erste Schritte
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Erste Schritte

Die Beispiele auf dieser Seite sind echte Dateien im Repository. Die CI führt sie aus und vergleicht ihre Ausgaben mit
denen von Eclipse ELK selbst; sie funktionieren also wie gezeigt.

## Installation

```sh
npm install @knowvah/elk-engine
```

Das Paket hat keine Laufzeitabhängigkeiten und läuft in Node 22 oder neuer sowie im Browser.

## Einen Graphen aufbauen und das Layout berechnen

Ein Graph ist ein Baum aus `ElkNode`s mit `ElkEdge`s dazwischen, genau wie in Eclipse ELK. `ElkGraphUtil` erzeugt die
Elemente, `setProperty` setzt Layoutoptionen, und `RecursiveGraphLayoutEngine` berechnet das Layout direkt im
übergebenen Graphen.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Drei Dinge sind zu beachten:

- **Die Größen geben Sie vor.** Die Engine positioniert Knoten; sie misst sie nicht aus. Geben Sie jedem Knoten (und
  jeder Beschriftung) eine Breite und eine Höhe.
- **Registrieren Sie den Algorithmus.** Das Java-ELK findet Algorithmen mit einem `ServiceLoader`. Diese Portierung
  hat keinen: Registrieren Sie den Metadaten-Provider jedes Algorithmus, den Sie verwenden, einmal vor dem ersten
  Layout. Die Kernalgorithmen `fixed`, `box` und `random` brauchen keine Registrierung.
- **Das Ergebnis steht im Graphen.** Lesen Sie nach `layout` die Werte `node.getX()` und `node.getY()` sowie
  `getSections()` jeder Kante für deren Verlauf.

## Der kurze Weg: `layout`

Wenn Sie [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) haben und
dafür ein Layout brauchen, ist `layout` ein einziger Aufruf. Die Funktion nimmt den Graphen als Objekt oder als
JSON-Text entgegen, registriert alle Algorithmen selbst und gibt ein Promise zurück, das den Graphen mit Layout
liefert. Der übergebene Graph wird nicht verändert.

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

Ein zweites Argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, wird mit den `layoutOptions` der Wurzel
zusammengeführt und hat dabei Vorrang. Die Arbeit läuft innerhalb des Aufrufs; der stabile Vertrag ist das Promise.
`layout` ist die einzige Funktion, die dieses Paket der API von ELK hinzufügt; alles andere behält seinen Java-Namen.
Der Test `src/layout.test.ts` prüft sie gegen das Ergebnis von Eclipse ELK.

## ELK JSON hinein, ELK JSON heraus, mit dem Objektmodell

Wenn Ihr Graph bereits als [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) vorliegt, liest und
schreibt `ElkGraphJson` ihn. Layoutoptionen sind dort einfache Strings, es muss also kein Enum importiert werden.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Das ist die Eingabe, die der Test übergibt, ein Client, der mit einem Server kommuniziert, wobei der Server zwei
Knoten enthält:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Ein anderer Algorithmus

Jeder portierte Algorithmus wird auf dieselbe Weise verwendet: Registrieren Sie seinen Provider und geben Sie den
Algorithmus in `CoreOptions.ALGORITHM` an. Hier berechnet Mr. Tree das Layout eines kleinen Organigramms.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Die Algorithmen und ihre Optionsklassen sind in der [API-Referenz](/reference/) aufgeführt.

## Wie diese Beispiele geprüft werden

Zu jeder der obigen Dateien gibt es einen Zwillingsgraphen, dessen Layout das aus den fixierten Java-Quellen gebaute
Eclipse ELK einmal berechnet hat. Der Test `test/docs/examples.test.ts` führt das Beispiel aus und verlangt dieselben
IDs, dieselbe Struktur und Koordinaten, die höchstens um `1e-6` vom Java-Ergebnis abweichen. Das vollständige
Verfahren steht auf der Seite [Konformität](/conformance).
