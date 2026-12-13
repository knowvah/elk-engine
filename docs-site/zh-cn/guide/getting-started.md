---
title: 快速开始
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# 快速开始

本页的示例是仓库中的真实文件。CI 会运行它们，并将其输出与 Eclipse ELK 本身的输出进行比较，因此它们能按所示方式工作。

## 安装

```sh
npm install @knowvah/elk-engine
```

该包没有运行时依赖，可在 Node 22 或更高版本以及浏览器中运行。

## 构建图并计算布局

图是由 `ElkNode` 构成的树，节点之间以 `ElkEdge` 相连，与 Eclipse ELK 完全相同。`ElkGraphUtil` 创建元素，`setProperty` 设置布局选项，`RecursiveGraphLayoutEngine` 直接在传入的图上计算布局。

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

有三点需要注意：

- **尺寸由您提供。** 引擎只放置节点，不测量节点。请为每个节点（以及每个标签）设置宽度和高度。
- **注册算法。** Java 版 ELK 通过 `ServiceLoader` 查找算法。本移植没有这一机制：请在首次布局之前，将您使用的每个算法的元数据提供者注册一次。核心算法 `fixed`、`box` 和 `random` 无需注册。
- **结果就在图中。** 在 `layout` 之后，读取 `node.getX()`、`node.getY()`，并通过每条边的 `getSections()` 获取其路径。

## 简便方式：`layout`

如果您有 [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) 并希望为其计算布局，只需调用一次 `layout`。该函数接受对象或 JSON 文本形式的图，自行注册所有算法，并返回一个 Promise，其结果为完成布局的图。您传入的图不会被修改。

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

第二个参数 `{ layoutOptions: { 'elk.direction': 'DOWN' } }` 会合并到根节点的 `layoutOptions` 之上，以该参数为准。计算在调用期间执行；稳定的契约是 Promise。`layout` 是本包在 ELK 自身 API 之外添加的唯一函数；其他一切都保留其 Java 名称。测试 `src/layout.test.ts` 对照 Eclipse ELK 的结果检查该函数。

## 使用对象模型：输入 ELK JSON，输出 ELK JSON

如果您的图已经是 [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)，`ElkGraphJson` 可以读取和写入它。其中的布局选项是普通字符串，因此无需导入任何枚举。

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

以下是测试传给它的输入：一个客户端与一个服务器通信，该服务器包含两个节点：

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## 另一种算法

每个已移植的算法都以相同方式使用：注册其提供者，并在 `CoreOptions.ALGORITHM` 中指定该算法。以下是 Mr. Tree 为一个小型组织结构树计算布局的示例。

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

各算法及其选项类列于 [API 参考](/reference/)。

## 如何检查这些示例

上面的每个文件都有一个孪生图，由从固定的 Java 源代码构建的 Eclipse ELK 计算过一次布局。测试 `test/docs/examples.test.ts` 运行示例，并要求 ID 相同、结构相同，且坐标与 Java 结果相差不超过 `1e-6`。完整流程见[一致性](/conformance)页面。
