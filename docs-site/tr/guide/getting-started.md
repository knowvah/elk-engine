---
title: Başlangıç
sourceHash: 421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Başlangıç

Bu sayfadaki örnekler depodaki gerçek dosyalardır. CI bunları çalıştırır ve çıktılarını Eclipse ELK'nın kendi
çıktılarıyla karşılaştırır; bu yüzden gösterildikleri gibi çalışırlar.

## Kurulum

```sh
npm install @knowvah/elk-engine
```

Paketin çalışma zamanı bağımlılığı yoktur; Node 22 veya daha yeni sürümlerde ve tarayıcıda çalışır.

## Grafik oluşturma ve yerleşimini hesaplama

Grafik, tıpkı Eclipse ELK'da olduğu gibi, aralarında `ElkEdge` kenarları bulunan `ElkNode` düğümlerinden oluşan bir
ağaçtır. `ElkGraphUtil` öğeleri oluşturur, `setProperty` yerleşim seçeneklerini ayarlar ve
`RecursiveGraphLayoutEngine` yerleşimi doğrudan kendisine verilen grafiğin içinde hesaplar.

<<< @/../packages/elk-engine/test/docs/examples/build-and-layout.ts

Dikkat edilecek üç nokta:

- **Boyutları siz belirlersiniz.** Motor düğümleri konumlandırır; onları ölçmez. Her düğüme (ve her etikete) bir
  genişlik ve bir yükseklik verin.
- **Algoritmayı kaydedin.** Java ELK, algoritmaları bir `ServiceLoader` ile bulur. Bu taşımada böyle bir şey yoktur:
  kullandığınız her algoritmanın meta veri sağlayıcısını ilk yerleşimden önce bir kez kaydedin. `fixed`, `box` ve
  `random` çekirdek algoritmalarının kaydedilmesi gerekmez.
- **Sonuç grafiğin içindedir.** `layout` sonrasında `node.getX()` ve `node.getY()` değerlerini, güzergâh için de her
  kenarın `getSections()` sonucunu okuyun.

## Kısa yol: `layout`

Elinizde [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html) varsa ve
yerleşiminin hesaplanmasını istiyorsanız, `layout` tek bir çağrıdır. İşlev grafiği nesne veya JSON metni olarak alır,
tüm algoritmaları kendisi kaydeder ve yerleşimi hesaplanmış grafik için bir promise döndürür. Verdiğiniz grafik
değiştirilmez.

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

İkinci bir bağımsız değişken olan `{ layoutOptions: { 'elk.direction': 'DOWN' } }`, kökün `layoutOptions` değerleriyle
birleştirilir ve onlara göre önceliklidir. İş, çağrının içinde yürütülür; kararlı sözleşme promise'dir. `layout`, bu
paketin ELK'nın kendi API'sine eklediği tek işlevdir; diğer her şey Java adını korur. `src/layout.test.ts` testi bu
işlevi Eclipse ELK sonucuna karşı denetler.

## ELK JSON girer, ELK JSON çıkar: nesne modeliyle

Grafiğiniz zaten [ELK JSON](https://eclipse.dev/elk/documentation/tooldevelopers/graphdatastructure/jsonformat.html)
biçimindeyse `ElkGraphJson` onu okur ve yazar. Yerleşim seçenekleri orada düz dizelerdir, bu yüzden hiçbir enum'u içe
aktarmak gerekmez.

<<< @/../packages/elk-engine/test/docs/examples/json-roundtrip.ts

Testin ona verdiği girdi şudur: bir istemci bir sunucuyla konuşur ve sunucu iki düğüm içerir:

<<< @/../packages/elk-engine/test/golden/examples-inputs/json-roundtrip.json

## Başka bir algoritma

Taşınan her algoritma aynı şekilde kullanılır: algoritmanın sağlayıcısını kaydedin ve algoritmayı
`CoreOptions.ALGORITHM` seçeneğinde belirtin. Burada Mr. Tree küçük bir organizasyon ağacının yerleşimini hesaplıyor.

<<< @/../packages/elk-engine/test/docs/examples/tree-layout.ts

Algoritmalar ve onların seçenekler sınıfları [API başvurusunda](/reference/) listelenir.

## Bu örnekler nasıl denetlenir

Yukarıdaki her dosyanın bir ikiz grafiği vardır; bu grafiğin yerleşimini, sabitlenmiş Java kaynağından derlenmiş
Eclipse ELK bir kez hesaplamıştır. `test/docs/examples.test.ts` testi örneği çalıştırır ve aynı kimlikleri, aynı
yapıyı ve Java sonucundan en fazla `1e-6` sapan koordinatları şart koşar. Tam yöntem [uygunluk](/conformance)
sayfasındadır.
