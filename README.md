# Iris Veri Seti Üzerinde PCA ve AOP Tabanlı Performans İzleme Uygulaması

Bu proje, **Java** ve **Maven** kullanılarak geliştirilmiş; **Iris** veri seti üzerinde **Temel Bileşenler Analizi (Principal Component Analysis - PCA)** uygulayan ve çalışma adımlarını **Aspect-Oriented Programming (AOP)** yaklaşımıyla izleyen bir masaüstü/konsol uygulamasıdır.

## Kullanılan Teknolojiler ve Kütüphaneler
- **Java (JDK 17)**
- **Apache Maven**
- **Apache Commons Math 3 (`3.6.1`)**: Veri standardizasyonu, kovaryans matrisi ve özdeğer/özvektör (PCA) hesaplamaları
- **JFreeChart (`1.5.4`)**: İki boyutlu PCA dağılım grafiğinin (`iris_pca_sonuc.png`) oluşturulması
- **AspectJ (`1.9.22.1`)**: Metod izleme, girdi doğrulama, hata yakalama ve loglama/performans ölçümü

## Proje Yapısı (`com.odev`)
- `src/main/java/com/odev/Main.java`: Uygulama akışını başlatır, eski log dosyasını temizler, işlem adımlarını sırayla çalıştırır ve performans özet tablosunu yazdırır.
- `src/main/java/com/odev/IrisPCAProcessor.java`: Veri setini (`iris.csv`) okur, ön işleme/standardizasyon uygular, PCA dönüşümünü gerçekleştirir ve scatter grafiği üretir.
- `src/main/java/com/odev/MonitoringAspect.java`: AOP kuralları ile veri doğrulama (`NaN`/boş veri kontrolü), çalışma süresi/bellek ölçümü ve loglama işlemlerini yönetir.
- `src/main/java/com/odev/PerformanceMetric.java`: İzlenen metodlara ait süre (`ms`), bellek kullanımı (`KB`), durum ve saat bilgilerini tutar ve özet tablo olarak raporlar.
- `src/main/resources/iris.csv`: Analizde kullanılan Iris veri seti dosyası.
- `iris_pca_sonuc.png`: PCA sonucunda elde edilen iki boyutlu scatter grafik çıktısı.

## Veri Seti ve PCA Analiz Sonuçları
- **Örnek Sayısı:** 30 satır
- **Öznitelikler (4):** `SepalLength`, `SepalWidth`, `PetalLength`, `PetalWidth`
- **Hedef Sınıflar (3):** `Iris-setosa`, `Iris-versicolor`, `Iris-virginica`
- **PC1 Açıklanan Varyans:** `%71,29`
- **PC2 Açıklanan Varyans:** `%24,71`
- **Toplam Korunan Bilgi (Varyans):** `%96,00`

## Çalıştırma
1. Projeyi IntelliJ IDEA veya Maven destekleyen bir IDE ile açın.
2. `iris.csv` dosyasının `src/main/resources` altında bulunduğundan emin olun.
3. `com.odev.Main` sınıfını çalıştırın.
