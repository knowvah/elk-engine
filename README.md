<!-- SPDX-License-Identifier: EPL-2.0 -->

# elk-engine

A faithful TypeScript port of [Eclipse ELK](https://github.com/eclipse-elk/elk), the Eclipse Layout Kernel: automatic
layout of node-link diagrams that runs in the browser and in Node, with zero runtime dependencies.

This repository is an npm-workspaces monorepo. Its root is private and is never published.

## Packages

| Path                                                    | Package                                                                    | What it is                                        |
| ------------------------------------------------------- | -------------------------------------------------------------------------- | ------------------------------------------------- |
| [`packages/elk-engine/`](packages/elk-engine/README.md) | [`@knowvah/elk-engine`](https://www.npmjs.com/package/@knowvah/elk-engine) | The ELK port: layout engine, options and ELK JSON |

## More

- Documentation site: [elk-engine.knowvah.com](https://elk-engine.knowvah.com/), built from [`docs-site/`](docs-site/)
- Contributing, the repository layout and the quality gates: [CONTRIBUTING.md](CONTRIBUTING.md)
- Releases: [PUBLISHING.md](PUBLISHING.md)
- Architecture: [docs/architecture/overview.md](docs/architecture/overview.md); conformance:
  [docs/conformance.md](docs/conformance.md)

## License

[EPL-2.0](LICENSE), the same as upstream ELK. See [NOTICE.md](NOTICE.md).
