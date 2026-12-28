============================================================
         AKILLI GARAJ (SMARTGARAGE) OTO TAKİP SİSTEMİ
============================================================
Maksat Abdul Rahman Youtube Linki   : https://youtu.be/n0jmkLSWdh0
Batıncan Yurtoğlu Youtube linki     : https://youtu.be/9TJTfxXxzOE

1. PROJE HAKKINDA
Akıllı Garaj; otomotiv servislerindeki araç kabul, durum izleme,
bakım geçmişi takibi, faturalandırma ve lift/peron yönetimini
dijital ortama taşıyan konsol tabanlı bir Java uygulamasıdır.
Hedef kullanıcıları servis personelleri ve dükkan yöneticileridir.

2. GEREKSİNİMLER
- Java JDK 11 veya üzeri (JDK 17 / JDK 21 önerilir)
- Harici kütüphane gerektirmez (Saf Java projesi)

3. INTELLIJ IDEA İLE ÇALIŞTIRMA
1) Projeyi IntelliJ IDEA ile açınız.
2) "src/app/SmartGarage.java" dosyasını açınız.
3) Sağ tıklayıp "Run 'SmartGarage.main()'" seçeneğine tıklayınız.

4. TERMİNAL (KOMUT SATIRI) İLE DERLEME VE ÇALIŞTIRMA
Proje kök klasöründe (src klasörünün bulunduğu dizinde) şu komutları çalıştırınız:

Derleme:
  mkdir out
  javac -encoding UTF-8 -d out src/exception/*.java src/service/*.java src/model/*.java src/util/*.java src/app/*.java

Çalıştırma:
  java -cp out app.SmartGarage

5. VERİ DOSYALARI
Program ilk çalıştırıldığında proje dizini altında göreli olarak
"data/" klasörünü oluşturur ve örnek başlangıç verilerini yükler:
- data/araclar.txt               : Kayıtlı araç bilgileri
- data/bakimlar.txt              : Araç bakım geçmişi kayıtları
- data/otomatik_yedek_rapor.txt  : Menü 9 (Thread) yedekleme raporu

6. PAKET YAPISI
- app       : SmartGarage (ana sınıf ve 10 maddeli konsol menüsü)
- model     : Arac, MotorluArac, Otomobil, TicariArac, Kisi,
              ServisPersoneli, Musteri, BakimKaydi, AracDurumu (Enum)
- service   : GarajYonetimi (Singleton), LiftHaritasi (paket içi),
              BakimYapilabilir, Faturalandirilabilir,
              OtomatikYedeklemeThread, ServisSimulasyonGorevi
- util      : KayitDeposu (Generic), DosyaIslemleri, GirdiYardimcisi (final)
- exception : GecersizVeriException (Unchecked), ServisKapasiteException (Checked)
