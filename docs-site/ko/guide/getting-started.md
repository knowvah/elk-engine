---
title: 시작하기
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# 시작하기

이 페이지의 예제는 저장소에 있는 실제 파일입니다. CI가 예제를 실행하고 그 출력을 Eclipse ELK 자체의 출력과 비교하므로, 보이는 그대로 동작합니다.

## 설치

```sh
npm install @knowvah/elk-engine
```

이 패키지는 런타임 의존성이 없으며 Node 22 이상과 브라우저에서 실행됩니다.

## 그래프를 만들고 레이아웃하기

그래프는 Eclipse ELK와 똑같이 `ElkNode`의 트리이며, 그 사이를 `ElkEdge`가 연결합니다. `ElkGraphUtil`은 요소를 만들고, `setProperty`는 레이아웃 옵션을 설정하며,
`RecursiveGraphLayoutEngine`은 전달받은 그래프 안에서 직접 레이아웃을 계산합니다.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

세 가지에 유의하십시오.

- **크기는 사용자가 정합니다.** 엔진은 노드를 배치할 뿐 노드의 크기를 측정하지 않습니다. 모든 노드(와 모든 레이블)에 너비와 높이를 지정하십시오.
- **알고리즘을 등록하십시오.** Java ELK는 `ServiceLoader`로 알고리즘을 찾습니다. 이 포팅에는 그것이 없습니다. 사용하는 각 알고리즘의 메타데이터 제공자를 첫 레이아웃 전에 한 번
  등록하십시오. 코어 알고리즘 `fixed`, `box`, `random`은 등록할 필요가 없습니다.
- **결과는 그래프 안에 있습니다.** `layout` 이후에 `node.getX()`와 `node.getY()`를 읽고, 경로는 각 엣지의 `getSections()`에서 읽으십시오.

## 간단한 방법: `layout`

[ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)이 있고 이를 레이아웃하려면
`layout`을 한 번 호출하면 됩니다. 이 함수는 그래프를 객체 또는 JSON 텍스트로 받고, 모든 알고리즘을 스스로 등록하며, 레이아웃된 그래프의 프로미스를 반환합니다. 전달한 그래프는 변경되지 않습니다.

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

두 번째 인수 `{ layoutOptions: { 'elk.direction': 'DOWN' } }`는 루트의 `layoutOptions` 위에 병합되며, 겹치는 값은 인수가 우선합니다. 작업은 호출 안에서
실행되지만, 안정적인 계약은 프로미스입니다. `layout`은 이 패키지가 ELK 자체 API에 추가하는 유일한 함수이며, 나머지는 모두 Java 이름을 유지합니다. 테스트 `src/layout.test.ts`가
이 함수를 Eclipse ELK의 결과와 대조하여 검증합니다.

## 객체 모델로 ELK JSON을 읽고 ELK JSON을 쓰기

그래프가 이미 [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)이라면
`ElkGraphJson`이 이를 읽고 씁니다. 여기서 레이아웃 옵션은 일반 문자열이므로 enum을 가져올 필요가 없습니다.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

다음은 테스트가 전달하는 입력입니다. 클라이언트가 서버와 통신하고, 그 서버가 노드 두 개를 포함합니다.

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## 다른 알고리즘

포팅된 알고리즘은 모두 같은 방식으로 사용합니다. 알고리즘의 제공자를 등록하고 `CoreOptions.ALGORITHM`에 알고리즘을 지정합니다. 다음은 Mr. Tree가 작은 조직도를 레이아웃하는 예입니다.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

알고리즘과 해당 옵션 클래스는 [API 레퍼런스](/reference/)(영어)에 나열되어 있습니다.

## 예제 검증 방법

위의 각 파일에는 쌍둥이 그래프가 있으며, 고정된 Java 소스에서 빌드한 Eclipse ELK가 그 그래프의 레이아웃을 한 번 계산해 두었습니다. 테스트 `test/docs/examples.test.ts`는
예제를 실행하고 동일한 ID, 동일한 구조, 그리고 Java 결과와 `1e-6` 이내로 일치하는 좌표를 요구합니다. 전체 절차는 [적합성](/conformance) 페이지에 있습니다.
