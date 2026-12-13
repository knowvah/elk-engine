---
title: 快速入門
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# 快速入門

本頁的範例是儲存庫中的真實檔案。CI 會執行它們，並將其輸出與 Eclipse ELK 本身的輸出比較，因此它們能如所示運作。

## 安裝

```sh
npm install @knowvah/elk-engine
```

此套件沒有任何執行階段相依，可在 Node 22 或更新版本以及瀏覽器中執行。

## 建立圖形並計算版面配置

圖形是由 `ElkNode` 構成的樹，節點之間以 `ElkEdge` 相連，與 Eclipse ELK 完全相同。`ElkGraphUtil` 建立元素，`setProperty` 設定版面配置選項，`RecursiveGraphLayoutEngine` 則直接在傳入的圖形上計算版面配置。

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

有三點需要注意：

- **尺寸由您提供。** 引擎只會放置節點，不會測量節點。請為每個節點（以及每個標籤）指定寬度與高度。
- **註冊演算法。** Java 版 ELK 透過 `ServiceLoader` 尋找演算法。本移植沒有這項機制：請在第一次版面配置之前，將您使用的每個演算法的中繼資料提供者註冊一次。核心演算法 `fixed`、`box` 與 `random` 不需要註冊。
- **結果就在圖形中。** 在 `layout` 之後，讀取 `node.getX()`、`node.getY()`，並透過每條邊的 `getSections()` 取得其路徑。

## 簡便方式：`layout`

如果您有 [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) 並想為它計算版面配置，只需呼叫一次 `layout`。此函式接受物件或 JSON 文字形式的圖形，自行註冊所有演算法，並傳回一個 Promise，其結果為已完成版面配置的圖形。您傳入的圖形不會被修改。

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

第二個引數 `{ layoutOptions: { 'elk.direction': 'DOWN' } }` 會合併到根節點的 `layoutOptions` 之上，並以該引數為準。運算在呼叫期間執行；穩定的契約是 Promise。`layout` 是此套件在 ELK 自身 API 之外新增的唯一函式；其他一切都保留其 Java 名稱。測試 `src/layout.test.ts` 對照 Eclipse ELK 的結果檢查此函式。

## 使用物件模型：輸入 ELK JSON，輸出 ELK JSON

如果您的圖形已經是 [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)，`ElkGraphJson` 可以讀取與寫入它。其中的版面配置選項是一般字串，因此不需要匯入任何列舉。

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

以下是測試傳給它的輸入：一個用戶端與一個伺服器通訊，該伺服器包含兩個節點：

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## 另一種演算法

每個已移植的演算法都以相同方式使用：註冊其提供者，並在 `CoreOptions.ALGORITHM` 中指定該演算法。以下是 Mr. Tree 為一個小型組織樹計算版面配置的範例。

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

各演算法及其選項類別列於 [API 參考](/reference/)（英文）。

## 如何檢查這些範例

上面的每個檔案都有一個孿生圖形，由從固定的 Java 原始碼建置的 Eclipse ELK 計算過一次版面配置。測試 `test/docs/examples.test.ts` 會執行範例，並要求 id 相同、結構相同，且座標與 Java 結果相差不超過 `1e-6`。完整流程請見[一致性](/conformance)頁面。
