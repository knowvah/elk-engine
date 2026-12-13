---
title: Prise en main
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Prise en main

Les exemples de cette page sont de vrais fichiers du dépôt. La CI les exécute et compare leurs sorties à celles
d’Eclipse ELK lui-même : ils fonctionnent donc tels quels.

## Installation

```sh
npm install @knowvah/elk-engine
```

Le paquet n’a aucune dépendance d’exécution et fonctionne avec Node 22 ou une version ultérieure, ainsi que dans le
navigateur.

## Construire un graphe et calculer son layout

Un graphe est un arbre de `ElkNode`s reliés par des `ElkEdge`s, exactement comme dans Eclipse ELK. `ElkGraphUtil` crée
les éléments, `setProperty` définit les options de layout et `RecursiveGraphLayoutEngine` calcule le layout
directement dans le graphe qu’il reçoit.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Trois points à noter :

- **Les tailles, c’est à vous de les fournir.** Le moteur positionne les nœuds ; il ne les mesure pas. Donnez à chaque
  nœud (et à chaque étiquette) une largeur et une hauteur.
- **Enregistrez l’algorithme.** L’ELK en Java trouve les algorithmes avec un `ServiceLoader`. Ce portage n’en a pas :
  enregistrez le fournisseur de métadonnées de chaque algorithme que vous utilisez, une seule fois, avant le premier
  layout. Les algorithmes centraux `fixed`, `box` et `random` n’ont pas besoin d’être enregistrés.
- **Le résultat est dans le graphe.** Après `layout`, lisez `node.getX()`, `node.getY()` et le `getSections()` de
  chaque arête pour connaître son tracé.

## La voie rapide : `layout`

Si vous avez de l’[ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)
et souhaitez en calculer le layout, `layout` est un appel unique. La fonction prend le graphe sous forme d’objet ou de
texte JSON, enregistre elle-même tous les algorithmes et renvoie une promesse du graphe avec son layout calculé. Le
graphe que vous passez n’est pas modifié.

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

Un second argument, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, est fusionné avec les `layoutOptions` de la
racine et l’emporte sur elles. Le travail s’exécute pendant l’appel ; c’est la promesse qui est le contrat stable.
`layout` est la seule fonction que ce paquet ajoute à l’API propre d’ELK ; tout le reste garde son nom Java. Le test
`src/layout.test.ts` la vérifie par rapport au résultat d’Eclipse ELK.

## ELK JSON en entrée, ELK JSON en sortie, avec le modèle d’objets

Si votre graphe est déjà en [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` le lit
et l’écrit. Les options de layout y sont de simples chaînes, il n’y a donc aucun enum à importer.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Voici l’entrée que le test lui fournit, un client qui communique avec un serveur, lequel contient deux nœuds :

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Un autre algorithme

Tous les algorithmes portés s’utilisent de la même façon : enregistrez le fournisseur de l’algorithme et indiquez
l’algorithme dans `CoreOptions.ALGORITHM`. Ici, Mr. Tree calcule le layout d’un petit organigramme.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Les algorithmes et leurs classes d’options sont répertoriés dans la [référence d’API](/reference/) (en anglais).

## Comment ces exemples sont vérifiés

Chaque fichier ci-dessus a un graphe jumeau dont le layout a été calculé une fois par Eclipse ELK, compilé depuis les
sources Java épinglées. Le test `test/docs/examples.test.ts` exécute l’exemple et exige les mêmes identifiants, la
même structure et des coordonnées à `1e-6` près du résultat Java. La procédure complète se trouve sur la page
[Conformité](/conformance).
