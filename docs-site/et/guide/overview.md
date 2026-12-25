---
title: Ülevaade
sourceHash: 64112d2b56197298b3d681b333d3aaec3a48b09f18972c95cf7440a445509dfa
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Ülevaade

`@knowvah/elk-engine` on [Eclipse Layout Kernel'i](https://www.eclipse.org/elk) (ELK), Java graafipaigutuse teegi,
truu TypeScripti portimine. Javat ega WASM-i pole: paigutusalgoritmid on lihtsas TypeScriptis uuesti realiseeritud
ja Java realisatsiooni vastu kontrollitud.

::: tip Versioon 1.0
`@knowvah/elk-engine@1.0.0` on npm-is. Kõik ELK-i paigutusalgoritmid, mis projekti ulatusse kuuluvad, on portitud ja
lähtekoodist ehitatud ELK-iga kontrollitud; tulemused leiate [pariteediaruandest](/parity) ja veel avatud erinevusi
jälgitakse issue'dena. Avalik API, 72 eksporti, on versioonis 1.0.0 külmutatud ja versioonid järgivad semver'it.
Alustage jaotisest [Alustamine](/et/guide/getting-started); mis tuleb järgmisena, leiate [teekaardilt](/guide/roadmap).
:::

## Java on spetsifikatsioon

Java lähtekood fikseeritud ELK-i commit'il `6949e704e37c770ea3c08a9769451562286bf88b` on kanooniline
spetsifikatsioon. Portimine järgib seda täpselt:

- Algoritme ei optimeerita ega lihtsustata. Kui Java tundub koondunud liigsena, jääb liiasus alles.
- Iga haru porditakse ja meetodipiirid säilivad, kui TypeScript ei sunni muutma.
- JUnit-testid porditakse koos koodiga, mida need testivad.
- Java käitusaja käitumine, millele ELK toetub (32-bitine täisarvuaritmeetika, `HashMap`i läbimisjärjekord,
  `Random`i jadad), taastatakse shimidega. Vt [Java alused](/et/guide/java-foundations).

[Tõlkereeglid](/guide/translation-rules) loetlevad, kuidas iga Java kontseptsioon TypeScriptile vastab.

## Kontroll oraakli vastu

Oraakel on lähtekoodist ehitatud algne ELK, eraldatud git worktree's fikseeritud commit'il.
Portimise väljundeid võrreldakse oraakli väljunditega:

- Id-d, elementide arvud, servasektsioonide topoloogia, murdepunktide arvud ja mittenumbrilised väärtused peavad
  ühtima täpselt.
- Numbrilised koordinaadid ja suurused peavad ühtima absoluutse tolerantsi `1e-6` piires.

Valitud oraakli väljundid on sisse commit'itud golden-viidetena, nii et testide käitamiseks pole JVM-i vaja.
Täielik protseduur on lehel [Vastavus](/conformance).

## Avalik leping

Avalik API on ekspordipind, mis kiideti heaks ülesandes
[#90](https://github.com/knowvah/elk-engine/issues/90), 72 eksporti: ElkGraphi objektimudel ja
`ElkGraphUtil`i fabrikud, paigutusmootor, iga algoritmi metaandmete pakkuja ja valikute klass, põhivalikute
väärtusetüübid, ELK JSON-i adapter ja asünkroonne `layout` funktsioon. ELK JSON on I/O adapter, mitte põhimudel.
[Alustamine](/et/guide/getting-started) näitab pinda kasutuses. Pind on versioonis 1.0.0 külmutatud ja versioonid
järgivad semver'it: ekspordi eemaldamine on suur versioon.

## Käitusaja piirangud

- `src/` on brauseriohutu: ei mingeid Node'i sisseehitatud mooduleid, ei `process.env`-i, ainult ES-moodulid.
- Käitusaja sõltuvusi pole.

## Kuhu edasi

- [Arhitektuur](/et/guide/architecture): kuidas oraakel, bundle'id ja paigutusmootor kokku sobivad.
- [Portimiskaart](/guide/port-map) ja [inventuur](/guide/inventory): millised Java paketid millistele moodulitele
  vastavad.
- [Kaasalöömine](/et/guide/contributing): väravad ja töövoog.
