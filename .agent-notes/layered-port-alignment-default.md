<!-- SPDX-License-Identifier: EPL-2.0 -->

# layered-port-alignment-default (#142): observations

## Observation: an algorithm's declared option default reaches only code that reads its `*Options` property

- **Context**: proving why layered's `portAlignment.default = JUSTIFIED` (`Layered.melk:144`) has no effect.
  Superseded example: eclipse-elk/elk#1274 removed that default, and the port follows it since the `6949e704` pin (#248).
  The finding below still holds for any other declared default.
- **Finding**: a `supports X = Y` line generates a `Property` in `LayeredOptions` with default `Y` and registers `Y`
  in the option registry, but `getProperty(CoreOptions.X)` on an unset holder returns the core default. Shared sizing
  code in `alg.common` (`NodeContext.getPortAlignment`) reads `CoreOptions`, so layered's declared default never
  applies there. This is the class of eclipse-elk/elk#104 (not elk-engine #104, the pin move); the port reproduces it
  because it reads the same property.
- **Impact**: when a port test or a doc expects an algorithm's declared default, check which property the reader
  uses before trusting the `*Options` value (or the generated option docs). Other such defaults are not audited.
- **Confidence**: High (one case proven on the oracle: knowvah/elk#33)

## Observation: in `.elkt`, a node's properties follow its `layout [...]` block, and `portAlignment.default` acts on the node

- **Context**: building the #142 repro variants by inserting `portAlignment.^default: JUSTIFIED` into a node.
- **Finding**: a property line before the node's `layout [ size: … ]` line fails to parse
  (`ElkTextException: mismatched input 'layout' expecting '}'`); after it, it parses. The option needs the `^default`
  escape (`default` is a keyword). Set on the root graph instead of the node, it changes nothing, since the option
  targets nodes and `NodeContext` reads the node.
- **Impact**: scripted `.elkt` variants insert node properties after the `layout` line; alignment repros set the
  option per node.
- **Confidence**: High

## Observation: a bare Java identifier is a working ast-grep pattern for a constant

- **Context**: the reader proof for `PORT_ALIGNMENT_DEFAULT` (confirms `rectpacking-next-row-arm.md`'s note on `X.Y`).
- **Finding**: `$X.PORT_ALIGNMENT_DEFAULT` and its control `$X.PORT_ALIGNMENT_NORTH` match nothing, but the bare
  identifiers `PORT_ALIGNMENT_DEFAULT` and `PORT_ALIGNMENT_NORTH` match every use (`NodeContext.java:237`; `:211-212`).
- **Impact**: enumerate a constant's readers with the bare identifier plus a control that must hit, not with `$X.K`.
- **Confidence**: High
