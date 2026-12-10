<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the red test, then the row that turns it green

T1 writes the new assertions first, which are red on today's ref. T2 vendors the model, records its rows with the
oracle, and makes T1 green. T2 needs T1's test to show the change from red to green.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T1](T1-ptolemy-assert-test.md) | D5: the ptolemy block asserts that a row runs `testValidNodeOrder`'s assertions (red) | inline | `src/alg/layered/intermediate/InvertedPortProcessorTest.test.ts` | — | [x] |
| [T2](T2-vendor-cookies.md) | D1-D4: vendor `ptango_cookies_Cookies`, add it to the order recorder, regenerate `layered-order.json`, R1 pins | inline | input, manifest, recorder + script, ref, `algorithm-refs.test.ts`, `InvertedPortProcessor.test.ts`, other R1 pins | T1 | [x] |
