---
title: Aloitusopas
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Aloitusopas

Tämän sivun esimerkit ovat oikeita tiedostoja repositoriossa. CI ajaa ne ja vertaa niiden tulosteita Eclipse ELKin
omiin tulosteisiin, joten ne toimivat sellaisina kuin ne on esitetty.

## Asennus

```sh
npm install @knowvah/elk-engine
```

Paketilla ei ole ajonaikaisia riippuvuuksia, ja se toimii Node 22:ssa tai uudemmassa sekä selaimessa.

## Graafin rakentaminen ja asettelun laskeminen

Graafi on `ElkNode`-solmujen puu, jossa solmujen välillä on `ElkEdge`-särmiä, täsmälleen kuten Eclipse ELKissä.
`ElkGraphUtil` luo elementit, `setProperty` asettaa asetteluasetukset ja `RecursiveGraphLayoutEngine` laskee asettelun
suoraan sille annettuun graafiin.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Kolme huomioitavaa asiaa:

- **Sinä määrität koot.** Moottori sijoittaa solmut; se ei mittaa niitä. Anna jokaiselle solmulle (ja jokaiselle
  nimiölle) leveys ja korkeus.
- **Rekisteröi algoritmi.** Javan ELK löytää algoritmit `ServiceLoader`-luokan avulla. Tässä porttauksessa sellaista
  ei ole: rekisteröi jokaisen käyttämäsi algoritmin metatietojen tarjoaja kerran ennen ensimmäistä asettelua.
  Ydinalgoritmeja `fixed`, `box` ja `random` ei tarvitse rekisteröidä.
- **Tulos on graafissa.** Lue `layout`-kutsun jälkeen `node.getX()`, `node.getY()` ja kunkin särmän reitti sen
  `getSections()`-metodilla.

## Lyhyt tie: `layout`

Jos sinulla on [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)
-muotoinen graafi ja haluat sille asettelun, `layout` on yksi kutsu. Funktio ottaa graafin oliona tai JSON-tekstinä,
rekisteröi itse kaikki algoritmit ja palauttaa promisen, joka tuottaa asetellun graafin. Antamaasi graafia ei muuteta.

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

Toinen argumentti, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, yhdistetään juuren `layoutOptions`-asetuksiin ja
menee niiden edelle. Työ tehdään kutsun sisällä; vakaa sopimus on promise. `layout` on ainoa funktio, jonka tämä
paketti lisää ELKin omaan APIin; kaikki muu säilyttää Java-nimensä. Testi `src/layout.test.ts` tarkistaa sen Eclipse
ELKin tulosta vasten.

## ELK JSON sisään, ELK JSON ulos, oliomallilla

Jos graafisi on jo [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)
-muodossa, `ElkGraphJson` lukee ja kirjoittaa sen. Asetteluasetukset ovat siinä tavallisia merkkijonoja, joten yhtään
enumia ei tarvitse tuoda.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Tämä on syöte, jonka testi sille antaa: asiakas keskustelee palvelimen kanssa, ja palvelin sisältää kaksi solmua:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Toinen algoritmi

Jokaista portattua algoritmia käytetään samalla tavalla: rekisteröi algoritmin tarjoaja ja nimeä algoritmi
`CoreOptions.ALGORITHM`-asetuksessa. Tässä Mr. Tree laskee pienen organisaatiopuun asettelun.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmit ja niiden asetusluokat on lueteltu [API-viitteessä](/reference/).

## Miten nämä esimerkit tarkistetaan

Jokaisella yllä olevalla tiedostolla on kaksoisgraafi, jonka asettelun kiinnitetystä Java-lähdekoodista käännetty
Eclipse ELK on laskenut kerran. Testi `test/docs/examples.test.ts` ajaa esimerkin ja vaatii samat tunnisteet, saman
rakenteen ja koordinaatit, jotka poikkeavat Java-tuloksesta enintään `1e-6`. Koko menettely on
[yhdenmukaisuus](/conformance)-sivulla.
