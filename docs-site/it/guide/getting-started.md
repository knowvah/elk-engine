---
title: Per iniziare
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Per iniziare

Gli esempi di questa pagina sono file reali del repository. La CI li esegue e confronta i loro output con quelli di
Eclipse ELK stesso, quindi funzionano così come sono mostrati.

## Installazione

```sh
npm install @knowvah/elk-engine
```

Il pacchetto non ha dipendenze di runtime e funziona in Node 22 o successivo e nel browser.

## Costruire un grafo e calcolarne il layout

Un grafo è un albero di `ElkNode` collegati da `ElkEdge`, esattamente come in Eclipse ELK. `ElkGraphUtil` crea gli
elementi, `setProperty` imposta le opzioni di layout e `RecursiveGraphLayoutEngine` calcola il layout direttamente nel
grafo che riceve.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Tre cose da notare:

- **Le dimensioni le decidi tu.** Il motore posiziona i nodi; non li misura. Assegna a ogni nodo (e a ogni etichetta)
  una larghezza e un'altezza.
- **Registra l'algoritmo.** L'ELK in Java trova gli algoritmi con un `ServiceLoader`. Questo porting non ne ha uno:
  registra il provider di metadati di ogni algoritmo che usi, una sola volta, prima del primo layout. Gli algoritmi
  centrali `fixed`, `box` e `random` non richiedono registrazione.
- **Il risultato è nel grafo.** Dopo `layout`, leggi `node.getX()`, `node.getY()` e il `getSections()` di ogni arco
  per conoscerne il percorso.

## La via breve: `layout`

Se hai dell'[ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) e vuoi
calcolarne il layout, `layout` è una sola chiamata. La funzione accetta il grafo come oggetto o come testo JSON,
registra da sé tutti gli algoritmi e restituisce una promise del grafo con il layout calcolato. Il grafo che passi non
viene modificato.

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

Un secondo argomento, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, viene unito alle `layoutOptions` della radice
e prevale su di esse. Il lavoro viene svolto all'interno della chiamata; il contratto stabile è la promise. `layout` è
l'unica funzione che questo pacchetto aggiunge all'API propria di ELK; tutto il resto mantiene il suo nome Java. Il
test `src/layout.test.ts` la verifica rispetto al risultato di Eclipse ELK.

## ELK JSON in ingresso, ELK JSON in uscita, con il modello a oggetti

Se il tuo grafo è già in [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` lo
legge e lo scrive. Lì le opzioni di layout sono semplici stringhe, quindi non serve importare alcun enum.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Questo è l'input che il test gli passa, un client che comunica con un server, e il server contiene due nodi:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Un altro algoritmo

Ogni algoritmo portato si usa allo stesso modo: registra il provider dell'algoritmo e indica l'algoritmo in
`CoreOptions.ALGORITHM`. Qui Mr. Tree calcola il layout di un piccolo organigramma.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Gli algoritmi e le rispettive classi delle opzioni sono elencati nel [riferimento API](/reference/).

## Come vengono verificati questi esempi

Ciascuno dei file qui sopra ha un grafo gemello di cui Eclipse ELK, compilato dai sorgenti Java fissati, ha calcolato
il layout una volta. Il test `test/docs/examples.test.ts` esegue l'esempio e richiede gli stessi id, la stessa
struttura e coordinate entro `1e-6` dal risultato Java. La procedura completa è nella pagina
[Conformità](/conformance).
