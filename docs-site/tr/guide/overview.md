---
title: Genel bakış
sourceHash: 64112d2b56197298b3d681b333d3aaec3a48b09f18972c95cf7440a445509dfa
---

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Genel bakış

`@knowvah/elk-engine`, Java grafik yerleşim kütüphanesi olan [Eclipse Layout
Kernel](https://www.eclipse.org/elk)'in (ELK) aslına sadık bir TypeScript taşımasıdır. Java yok, WASM yok:
yerleşim algoritmaları düz TypeScript ile yeniden uygulanmıştır ve Java uygulamasına karşı doğrulanmıştır.

::: tip Sürüm 1.0
`@knowvah/elk-engine@1.0.0` npm'de yayımlandı. Kapsamdaki tüm ELK yerleşim algoritmaları taşındı ve kaynaktan
derlenmiş ELK'ya karşı denetlendi; sonuçlar [eşdeğerlik raporunda](/parity) yer alır, hâlâ açık olan farklar ise
issue olarak izlenir. Herkese açık API, 72 dışa aktarım, 1.0.0'da dondurulmuştur ve sürümler semver'i izler.
[Başlangıç](/tr/guide/getting-started) ile başlayın; sıradakiler için [yol haritasına](/guide/roadmap) bakın.
:::

## Java belirtimdir

Sabitlenmiş ELK commit'i `6949e704e37c770ea3c08a9769451562286bf88b` üzerindeki Java kaynağı, bağlayıcı
belirtimdir. Taşıma onu yakından izler:

- Algoritmalar ne optimize edilir ne de basitleştirilir. Java gereksiz görünüyorsa, gereksizlik korunur.
- Her dal taşınır ve TypeScript bir değişikliği zorunlu kılmadıkça metot sınırları korunur.
- JUnit testleri, test ettikleri kodla birlikte taşınır.
- ELK'nın dayandığı Java çalışma zamanı davranışı (32 bit tamsayı aritmetiği, `HashMap` yineleme sırası, `Random`
  dizileri) shim'lerle yeniden üretilir. Bkz. [Java temelleri](/tr/guide/java-foundations).

[Çeviri kuralları](/guide/translation-rules), her Java kavramının TypeScript'e nasıl eşlendiğini listeler.

## Bir oracle'a karşı doğrulama

Oracle, sabitlenmiş commit'teki ayrık bir git çalışma ağacında kaynaktan derlenmiş upstream ELK'dır.
Taşımanın çıktıları, oracle'ın çıktılarıyla karşılaştırılır:

- Kimlikler, öğe sayıları, kenar bölümü topolojisi, büküm noktası sayıları ve sayısal olmayan değerler birebir
  eşleşmelidir.
- Sayısal koordinatlar ve boyutlar `1e-6` mutlak toleransı içinde eşleşmelidir.

Seçilmiş oracle çıktıları golden referansları olarak depoya eklenmiştir; bu yüzden testleri çalıştırmak için JVM
gerekmez. Tam yöntem [uygunluk](/conformance) sayfasındadır.

## Herkese açık sözleşme

Herkese açık API, [#90](https://github.com/knowvah/elk-engine/issues/90) numaralı konuda kabul edilen dışa
aktarım yüzeyidir, 72 dışa aktarım: ElkGraph nesne modeli ve `ElkGraphUtil` fabrikaları, yerleşim motoru, her
algoritmanın meta veri sağlayıcısı ile seçenekler sınıfı, çekirdek seçeneklerin değer türleri, ELK JSON
bağdaştırıcısı ve asenkron `layout` işlevi. ELK JSON bir G/Ç bağdaştırıcısıdır, çekirdek model değildir.
[Başlangıç](/tr/guide/getting-started) sayfası bu yüzeyi kullanım halinde gösterir. Yüzey 1.0.0'da dondurulmuştur ve
sürümler semver'i izler: bir dışa aktarımı kaldırmak ana sürümdür.

## Çalışma zamanı kısıtları

- `src/` tarayıcıda güvenle çalışır: Node yerleşikleri yok, `process.env` yok, yalnızca ES modülleri.
- Sıfır çalışma zamanı bağımlılığı vardır.

## Sonraki adımlar

- [Mimari](/tr/guide/architecture): oracle, bundle'lar ve yerleşim motoru nasıl bir araya gelir.
- [Taşıma haritası](/guide/port-map) ve [envanter](/guide/inventory): hangi Java paketleri hangi modüllere
  eşlenir.
- [Katkıda bulunma](/tr/guide/contributing): gate'ler ve iş akışı.
