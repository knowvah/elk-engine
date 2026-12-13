---
title: Начало работы
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Начало работы

Примеры на этой странице — настоящие файлы из репозитория. CI запускает их и сравнивает их результаты с результатами
самого Eclipse ELK, поэтому они работают так, как показано.

## Установка

```sh
npm install @knowvah/elk-engine
```

У пакета нет зависимостей времени выполнения; он работает в Node 22 и новее, а также в браузере.

## Построение графа и расчёт компоновки

Граф — это дерево узлов `ElkNode`, соединённых рёбрами `ElkEdge`, в точности как в Eclipse ELK. `ElkGraphUtil` создаёт
элементы, `setProperty` задаёт параметры компоновки, а `RecursiveGraphLayoutEngine` рассчитывает компоновку прямо в
переданном графе.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Обратите внимание на три момента:

- **Размеры задаёте вы.** Движок размещает узлы, но не измеряет их. Задайте каждому узлу (и каждой метке) ширину и
  высоту.
- **Зарегистрируйте алгоритм.** ELK на Java находит алгоритмы с помощью `ServiceLoader`. В этой портированной
  версии его нет: зарегистрируйте поставщик метаданных каждого используемого алгоритма один раз, до первой компоновки.
  Основные алгоритмы `fixed`, `box` и `random` регистрировать не нужно.
- **Результат находится в графе.** После `layout` прочитайте `node.getX()`, `node.getY()`, а для маршрута каждого
  ребра — его `getSections()`.

## Короткий путь: `layout`

Если у вас есть [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) и
нужно рассчитать его компоновку, достаточно одного вызова `layout`. Функция принимает граф как объект или как текст
JSON, сама регистрирует все алгоритмы и возвращает promise с графом, для которого рассчитана компоновка. Переданный
граф не изменяется.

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

Второй аргумент, `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, объединяется с `layoutOptions` корня и имеет
приоритет над ними. Работа выполняется внутри вызова; стабильным контрактом является promise. `layout` — единственная
функция, которую этот пакет добавляет к собственному API ELK; всё остальное сохраняет свои имена из Java. В тесте
`src/layout.test.ts` она проверяется относительно результата Eclipse ELK.

## ELK JSON на входе, ELK JSON на выходе, с объектной моделью

Если ваш граф уже представлен в формате [ELK
JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html), `ElkGraphJson` читает
и записывает его. Параметры компоновки там — обычные строки, поэтому импортировать enum не нужно.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Вот входные данные, которые передаёт тест: клиент обращается к серверу, а сервер содержит два узла:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Другой алгоритм

Все портированные алгоритмы используются одинаково: зарегистрируйте поставщик алгоритма и укажите алгоритм в
`CoreOptions.ALGORITHM`. Здесь Mr. Tree рассчитывает компоновку небольшой организационной структуры.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Алгоритмы и их классы параметров перечислены в [справочнике API](/reference/).

## Как проверяются эти примеры

У каждого из приведённых выше файлов есть граф-двойник, компоновку которого один раз рассчитал Eclipse ELK, собранный
из зафиксированных исходников Java. В тесте `test/docs/examples.test.ts` пример запускается, и требуются те же
идентификаторы, та же структура и координаты, отличающиеся от результата Java не более чем на `1e-6`. Полная процедура
описана на странице [Соответствие](/conformance).
