<!-- SPDX-License-Identifier: EPL-2.0 -->

# stack-depth-ruling: data flow

What a 100,002-deep input does after the mission, in the oracle and in the port, at one site (the layered DFS cycle
breaker as the example).

```plantuml
@startuml
participant "caller (layout or test)" as C
participant "oracle JVM\nDepthFirstCycleBreaker.dfs" as J
participant "port loop\nDepthFirstCycleBreaker.dfs" as P
participant "StackDepth.checkStackDepth" as S

C -> J : path of 100,002 nodes
J -> J : recurse, one frame per node
J --> C : StackOverflowError before 100,001 frames (D5 probe)

C -> P : the same path
loop each frame push
  P -> S : checkStackDepth(stack.length)
  S --> P : returns while depth <= 100,000
end
S --> C : RangeError("Maximum call stack size exceeded") at depth 100,001
note over C : both throw: classify pairs StackOverflowError with RangeError
@enduml
```
