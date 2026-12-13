---
title: はじめに
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# はじめに

このページの例は、リポジトリにある実際のファイルです。CI がこれらを実行し、その出力を Eclipse ELK 自体の出力と比較しているため、ここに示すとおりに動作します。

## インストール

```sh
npm install @knowvah/elk-engine
```

このパッケージにランタイム依存はなく、Node 22 以降とブラウザで動作します。

## グラフを作成してレイアウトする

グラフは、Eclipse ELK とまったく同じように、`ElkNode` の木と、それらを結ぶ `ElkEdge` からなります。`ElkGraphUtil` が要素を作成し、`setProperty` がレイアウトオプションを設定し、`RecursiveGraphLayoutEngine` が渡されたグラフそのものに対してレイアウトを計算し、結果を書き込みます。

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

注意する点が 3 つあります。

- **サイズは利用者が決めます。** エンジンはノードを配置しますが、ノードの大きさは測りません。すべてのノード（とすべてのラベル）に幅と高さを指定してください。
- **アルゴリズムを登録します。** Java 版の ELK は `ServiceLoader` でアルゴリズムを見つけます。この移植にはそれがありません。使用する各アルゴリズムのメタデータプロバイダーを、最初のレイアウトの前に 1 回だけ登録してください。コアアルゴリズムの `fixed`、`box`、`random` は登録不要です。
- **結果はグラフの中にあります。** `layout` の後に、`node.getX()` と `node.getY()` を読み取ります。経路は各エッジの `getSections()` で得られます。

## 簡単な方法: `layout`

[ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) があり、それをレイアウトしたい場合は、`layout` を 1 回呼び出すだけです。この関数はグラフをオブジェクトまたは JSON テキストとして受け取り、すべてのアルゴリズムを自ら登録し、レイアウト済みグラフの Promise を返します。渡したグラフは変更されません。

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

2 番目の引数 `{ layoutOptions: { 'elk.direction': 'DOWN' } }` は、ルートの `layoutOptions` に上書きマージされます。処理は呼び出しの中で実行されますが、安定したコントラクトは Promise のほうです。`layout` は、このパッケージが ELK 本来の API に追加する唯一の関数です。それ以外はすべて Java の名前のままです。テスト `src/layout.test.ts` が、この関数を Eclipse ELK の結果に対して検証します。

## オブジェクトモデルで ELK JSON を読み込み、ELK JSON を書き出す

グラフがすでに [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) であれば、`ElkGraphJson` で読み書きできます。そこではレイアウトオプションは単なる文字列なので、enum をインポートする必要はありません。

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

テストが渡す入力は次のとおりです。クライアントがサーバーと通信し、そのサーバーが 2 つのノードを含んでいます。

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## 別のアルゴリズム

移植済みのアルゴリズムは、どれも同じ方法で使います。そのプロバイダーを登録し、`CoreOptions.ALGORITHM` にアルゴリズムを指定します。次の例では、Mr. Tree が小さな組織図をレイアウトします。

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

アルゴリズムとそのオプションクラスの一覧は、[API リファレンス](/reference/)（英語）にあります。

## これらの例の検証方法

上の各ファイルには、双子のグラフがあります。そのレイアウトは、固定された Java ソースからビルドした Eclipse ELK で一度だけ計算し、記録したものです。テスト `test/docs/examples.test.ts` は例を実行し、ID と構造が同じであること、座標が Java の結果から `1e-6` 以内であることを要求します。完全な手順は[適合性](/conformance)のページにあります。
