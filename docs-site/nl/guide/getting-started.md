---
title: Aan de slag
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Aan de slag

De voorbeelden op deze pagina zijn echte bestanden in de repository. De CI voert ze uit en vergelijkt hun uitvoer met
die van Eclipse ELK zelf, dus ze werken zoals getoond.

## Installatie

```sh
npm install @knowvah/elk-engine
```

Het pakket heeft geen runtime-afhankelijkheden en draait in Node 22 of nieuwer en in de browser.

## Een graaf opbouwen en de layout berekenen

Een graaf is een boom van `ElkNode`s met `ElkEdge`s ertussen, precies zoals in Eclipse ELK. `ElkGraphUtil` maakt de
elementen aan, `setProperty` stelt layoutopties in en `RecursiveGraphLayoutEngine` berekent de layout rechtstreeks in
de graaf die wordt doorgegeven.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Drie dingen om op te letten:

- **De afmetingen bepaal je zelf.** De engine positioneert knopen; ze meet ze niet op. Geef elke knoop (en elk label)
  een breedte en een hoogte.
- **Registreer het algoritme.** ELK in Java vindt algoritmen met een `ServiceLoader`. Deze portering heeft er geen:
  registreer de metadataprovider van elk algoritme dat je gebruikt, één keer, vóór de eerste layout. De kernalgoritmen
  `fixed`, `box` en `random` hoeven niet te worden geregistreerd.
- **Het resultaat zit in de graaf.** Lees na `layout` de waarden `node.getX()` en `node.getY()` en, voor de route, de
  `getSections()` van elke kant.

## De korte weg: `layout`

Heb je [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) en wil je
daar een layout voor, dan is `layout` één aanroep. De functie neemt de graaf aan als object of als JSON-tekst,
registreert zelf alle algoritmen en geeft een promise van de graaf met layout terug. De graaf die je doorgeeft, wordt
niet gewijzigd.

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

Een tweede argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, wordt over de `layoutOptions` van de wortel
heen samengevoegd; het argument gaat dus voor. Het werk gebeurt binnen de aanroep; de promise is het stabiele
contract. `layout` is de enige functie die dit pakket aan de eigen API van ELK toevoegt; al het andere behoudt zijn
Java-naam. De test `src/layout.test.ts` controleert de functie tegen het resultaat van Eclipse ELK.

## ELK JSON erin, ELK JSON eruit, met het objectmodel

Is je graaf al [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html),
dan leest en schrijft `ElkGraphJson` hem. Layoutopties zijn daar gewone strings, dus er hoeft geen enum te worden
geïmporteerd.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Dit is de invoer die de test eraan geeft: een client die met een server praat, waarbij de server twee knopen bevat:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Een ander algoritme

Elk geporteerd algoritme wordt op dezelfde manier gebruikt: registreer de provider ervan en geef het algoritme op in
`CoreOptions.ALGORITHM`. Hier berekent Mr. Tree de layout van een klein organigram.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

De algoritmen en hun optieklassen staan in de [API-referentie](/reference/).

## Hoe deze voorbeelden worden gecontroleerd

Bij elk bestand hierboven hoort een tweelinggraaf waarvan Eclipse ELK, gebouwd vanuit de vastgepinde Java-broncode,
één keer de layout heeft berekend. De test `test/docs/examples.test.ts` voert het voorbeeld uit en vereist dezelfde
id's, dezelfde structuur en coördinaten binnen `1e-6` van het Java-resultaat. De volledige procedure staat op de
pagina [conformiteit](/conformance).
