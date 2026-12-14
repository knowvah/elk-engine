---
title: Primeiros passos
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Primeiros passos

Os exemplos desta página são arquivos reais do repositório. A CI os executa e compara suas saídas com as do próprio
Eclipse ELK, portanto eles funcionam como mostrado.

## Instalação

```sh
npm install @knowvah/elk-engine
```

O pacote não tem dependências de runtime e roda no Node 22 ou mais recente e no navegador.

## Construir um grafo e calcular seu layout

Um grafo é uma árvore de `ElkNode`s com `ElkEdge`s entre eles, exatamente como no Eclipse ELK. `ElkGraphUtil` cria os
elementos, `setProperty` define as opções de layout e `RecursiveGraphLayoutEngine` calcula o layout diretamente no
grafo que recebe.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Três pontos a observar:

- **Os tamanhos são por sua conta.** O motor posiciona os nós; ele não os mede. Dê a cada nó (e a cada rótulo) uma
  largura e uma altura.
- **Registre o algoritmo.** O ELK em Java encontra algoritmos com um `ServiceLoader`. Este port não tem nenhum:
  registre o provedor de metadados de cada algoritmo que você usar, uma única vez, antes do primeiro layout. Os
  algoritmos centrais `fixed`, `box` e `random` não precisam de registro.
- **O resultado está no grafo.** Depois de `layout`, leia `node.getX()`, `node.getY()` e o `getSections()` de cada
  aresta para obter o trajeto dela.

## O caminho curto: `layout`

Se você tem [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) e quer
calcular o layout dele, `layout` é uma única chamada. A função recebe o grafo como objeto ou como texto JSON, registra
ela mesma todos os algoritmos e retorna uma promise do grafo com o layout calculado. O grafo que você passa não é
alterado.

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

Um segundo argumento, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, é mesclado às `layoutOptions` da raiz e
prevalece sobre elas. O trabalho é executado dentro da chamada; o contrato estável é a promise. `layout` é a única
função que este pacote acrescenta à API do próprio ELK; todo o resto mantém seu nome Java. O teste
`src/layout.test.ts` a verifica contra o resultado do Eclipse ELK.

## ELK JSON na entrada, ELK JSON na saída, com o modelo de objetos

Se o seu grafo já está em [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` o lê e
o grava. Nesse formato as opções de layout são strings simples, então nenhum enum precisa ser importado.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Esta é a entrada que o teste fornece, um cliente conversando com um servidor, e o servidor contém dois nós:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Outro algoritmo

Todo algoritmo portado é usado da mesma forma: registre o provedor do algoritmo e indique o algoritmo em
`CoreOptions.ALGORITHM`. Aqui, o Mr. Tree calcula o layout de um pequeno organograma.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Os algoritmos e suas classes de opções estão listados na [referência da API](/reference/).

## Como estes exemplos são verificados

Cada arquivo acima tem um grafo gêmeo cujo layout o Eclipse ELK, compilado a partir do código-fonte Java fixado,
calculou uma vez. O teste `test/docs/examples.test.ts` executa o exemplo e exige os mesmos ids, a mesma estrutura e
coordenadas a no máximo `1e-6` do resultado em Java. O procedimento completo está na página de
[conformidade](/conformance).
