package app;

import exception.GecersizVeriException;
import exception.ServisKapasiteException;
import model.Arac;
import model.AracDurumu;
import model.BakimKaydi;
import model.Kisi;
import model.Musteri;
import model.Otomobil;
import model.ServisPersoneli;
import model.TicariArac;
import service.Faturalandirilabilir;
import service.GarajYonetimi;
import service.OtomatikYedeklemeThread;
import service.ServisSimulasyonGorevi;
import util.GirdiYardimcisi;
import util.KayitDeposu;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Projenin ana sınıfı, konsol menüleri burada
public class SmartGarage {

    // Giriş noktası; döngü bitince verileri kaydedip kapatır
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        GarajYonetimi garaj = GarajYonetimi.getInstance();

        GirdiYardimcisi.baslikYaz("AKILLI GARAJ (SMARTGARAGE) OTO TAKİP SİSTEMİ");
        System.out.println("  Kayıtlı Araç Sayısı: " + garaj.tumAraclariGetir().size()
                + " / " + GarajYonetimi.MAKS_KAPASITE);

        int secim;

        try {
            do {
                anaMenuyuYazdir();
                secim = GirdiYardimcisi.intOku(scanner, "Seçiminiz (0-9): ", 0, 9);

                switch (secim) {
                    case 1:
                        aracKabulEkrani(scanner, garaj);
                        break;
                    case 2:
                        araclariListeleVeSirala(scanner, garaj);
                        break;
                    case 3:
                        aracDurumVeKmGuncelleEkrani(scanner, garaj);
                        break;
                    case 4:
                        bakimKaydiEkleEkrani(scanner, garaj);
                        break;
                    case 5:
                        bakimGecmisiVeGecikenlerEkrani(scanner, garaj);
                        break;
                    case 6:
                        liftHaritasiEkrani(scanner, garaj);
                        break;
                    case 7:
                        personelVeMusteriEkrani(scanner, garaj);
                        break;
                    case 8:
                        aramaVeIstatistikEkrani(scanner, garaj);
                        break;
                    case 9:
                        esZamanliSimulasyonVeYedeklemeEkrani(garaj);
                        break;
                    case 0:
                        garaj.verileriKaydet();
                        GirdiYardimcisi.basariYaz("Veriler kaydedildi, program kapatılıyor.");
                        break;
                    default:
                        GirdiYardimcisi.uyariYaz("Geçersiz menü seçimi!");
                        break;
                }
            } while (secim != 0);
        }

        // Hata olsa bile program kapanırken scanner'ı kapatıyoruz
        finally {
            scanner.close();
        }
    }

    // Ana menüyü konsola yazdırır
    private static void anaMenuyuYazdir() {
        System.out.println("\n" + GirdiYardimcisi.MAVI + "-------------------- ANA MENÜ --------------------" + GirdiYardimcisi.SIFIRLA);
        System.out.println("  1. Yeni Araç Kabul Et (Otomobil / Ticari Araç)");
        System.out.println("  2. Araçları Listele ve Sırala");
        System.out.println("  3. Araç Durumu / Kilometre Güncelle veya Araç Sil");
        System.out.println("  4. Araca Bakım Kaydı Ekle & Fatura Hesapla");
        System.out.println("  5. Bakım Geçmişi ve Geciken Bakımları Görüntüle");
        System.out.println("  6. Lift Doluluk Haritası ve İşlemleri");
        System.out.println("  7. Servis Personeli ve Müşteri İşlemleri");
        System.out.println("  8. Araç Arama ve İstatistikler");
        System.out.println("  9. Servis Simülasyonu ve Yedekleme");
        System.out.println("  0. Verileri Kaydet ve Çık");
        System.out.println(GirdiYardimcisi.MAVI + "--------------------------------------------------" + GirdiYardimcisi.SIFIRLA);
    }

    // Yeni otomobil veya ticari araç ekleme ekranı
    private static void aracKabulEkrani(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("YENİ ARAÇ KABUL");
        System.out.println("  1. Otomobil");
        System.out.println("  2. Ticari Araç");
        int tur = GirdiYardimcisi.intOku(scanner, "Araç türü seçiniz (1-2): ", 1, 2);

        String plaka = GirdiYardimcisi.plakaTemizle(GirdiYardimcisi.metinOku(scanner, "Plaka (ör. 34ABC123): "));
        String marka = GirdiYardimcisi.basHarfBuyut(GirdiYardimcisi.metinOku(scanner, "Marka: "));
        String model = GirdiYardimcisi.basHarfBuyut(GirdiYardimcisi.metinOku(scanner, "Model: "));
        short maksYil = (short) (LocalDate.now().getYear() + 1);
        short modelYili = GirdiYardimcisi.shortOku(scanner, "Model Yılı (1950-" + maksYil + "): ",
                Arac.MIN_MODEL_YILI, maksYil);
        int km = GirdiYardimcisi.intOku(scanner, "Kilometre: ", 0, Arac.MAKS_KILOMETRE);
        byte oncelik = GirdiYardimcisi.byteOku(scanner, "Öncelik Seviyesi (1:Normal - 5:Acil): ", (byte) 1, (byte) 5);
        boolean garantili = GirdiYardimcisi.evetHayirOku(scanner, "Araç servis garantili mi?");

        char yakit = GirdiYardimcisi.charSecimOku(scanner,
                "Yakıt Tipi [B:Benzin, D:Dizel, E:Elektrik, H:Hibrit]: ", "BDEH");

        // Elektrikli araçlarda motor hacmi sorulmadan 0 atanıyor
        float motorHacmi = (yakit == 'E')
                ? 0.0f
                : GirdiYardimcisi.floatOku(scanner, "Motor Hacmi (ör. 1.6): ", 0.5f, 12.0f);
        int beygir = GirdiYardimcisi.intOku(scanner, "Beygir Gücü (30-1500): ", 30, 1500);
        boolean otomatik = GirdiYardimcisi.evetHayirOku(scanner, "Otomatik vites mi?");

        try {
            Arac yeniArac;

            if (tur == 1) {
                byte kapi = GirdiYardimcisi.byteOku(scanner, "Kapı Sayısı (2-5): ", (byte) 2, (byte) 5);
                String kasa = GirdiYardimcisi.basHarfBuyut(
                        GirdiYardimcisi.metinOku(scanner, "Kasa Tipi (Sedan/Hatchback/SUV): "));
                int bagaj = GirdiYardimcisi.intOku(scanner, "Bagaj Hacmi (50-2500 L): ", 50, 2500);
                boolean sunroof = GirdiYardimcisi.evetHayirOku(scanner, "Sunroof var mı?");

                yeniArac = new Otomobil(0L, plaka, marka, model, modelYili, km, oncelik, garantili,
                        AracDurumu.KABUL_EDILDI, LocalDate.now(), motorHacmi, yakit, beygir, otomatik,
                        kapi, kasa, bagaj, sunroof);
            }
            else {
                double tonaj = GirdiYardimcisi.doubleOku(scanner, "Taşıma Kapasitesi (0.5-50.0 ton): ", 0.5, 50.0);
                byte aks = GirdiYardimcisi.byteOku(scanner, "Aks Sayısı (2-6): ", (byte) 2, (byte) 6);
                boolean sogutucu = GirdiYardimcisi.evetHayirOku(scanner, "Soğutuculu (frigorifik) kasa mı?");
                String amac = GirdiYardimcisi.metinOku(scanner, "Kullanım Amacı (Kargo/Nakliye/Servis): ");

                yeniArac = new TicariArac(0L, plaka, marka, model, modelYili, km, oncelik, garantili,
                        AracDurumu.KABUL_EDILDI, LocalDate.now(), motorHacmi, yakit, beygir, otomatik,
                        tonaj, aks, sogutucu, amac);
            }

            garaj.aracKabulEt(yeniArac);
            garaj.verileriKaydet();
            GirdiYardimcisi.basariYaz("Araç servise kabul edildi -> " + yeniArac.kisaOzet());
        }
        catch (ServisKapasiteException e) {
            GirdiYardimcisi.hataYaz("Kapasite Hatası: " + e.getMessage());
        }
        catch (GecersizVeriException e) {
            GirdiYardimcisi.hataYaz("Veri Doğrulama Hatası (" + e.getHataliAlan() + "): " + e.getMessage());
        }
        catch (Exception e) {
            GirdiYardimcisi.hataYaz("Beklenmeyen hata: " + e.getMessage());
        }
    }

    // Seçilen kritere göre araçları listeler
    private static void araclariListeleVeSirala(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("ARAÇ LİSTESİ VE SIRALAMA");
        System.out.println("  1. Plakaya Göre (A-Z)");
        System.out.println("  2. Model Yılına Göre (Yeniden Eskiye)");
        System.out.println("  3. Kilometreye Göre (Yüksekten Düşüğe)");
        System.out.println("  4. Öncelik Seviyesine Göre (Acilden Normale)");
        int kriter = GirdiYardimcisi.intOku(scanner, "Sıralama ölçütü seçiniz (1-4): ", 1, 4);

        List<Arac> siraliListe = garaj.siraliAraclariGetir(kriter);
        KayitDeposu.listeyiYazdir(siraliListe, "GARAJDAKİ ARAÇLAR");
    }

    // Durum/km güncelleme ve araç silme menüsü
    private static void aracDurumVeKmGuncelleEkrani(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("ARAÇ DURUM / KİLOMETRE GÜNCELLEME & SİLME");
        System.out.println("  1. Servis Durumu Güncelle");
        System.out.println("  2. Kilometre Güncelle");
        System.out.println("  3. Aracı Sistemden Sil");
        int islem = GirdiYardimcisi.intOku(scanner, "İşlem seçiniz (1-3): ", 1, 3);

        String plaka = GirdiYardimcisi.plakaTemizle(GirdiYardimcisi.metinOku(scanner, "Araç Plakası: "));
        Arac arac = garaj.aracBul(plaka);

        if (arac == null) {
            GirdiYardimcisi.uyariYaz(plaka + " plakalı araç bulunamadı.");
            return;
        }

        System.out.println("  Seçilen Araç: " + arac.kisaOzet());

        try {
            if (islem == 1) {
                AracDurumu[] durumlar = AracDurumu.values();

                for (int i = 0; i < durumlar.length; i++) {
                    System.out.println("  " + (i + 1) + ". " + durumlar[i].getAciklama());
                }

                int dSecim = GirdiYardimcisi.intOku(scanner, "Yeni durum (1-" + durumlar.length + "): ",
                        1, durumlar.length);
                String not = GirdiYardimcisi.metinOku(scanner, "İşlem notu: ");
                garaj.aracDurumGuncelle(plaka, durumlar[dSecim - 1], not);
                garaj.verileriKaydet();
                GirdiYardimcisi.basariYaz("Araç durumu güncellendi -> " + durumlar[dSecim - 1].getAciklama());
            }
            else if (islem == 2) {
                boolean eklemeMi = GirdiYardimcisi.evetHayirOku(scanner,
                        "Mevcut kilometrenin üzerine ekleme mi yapılsın? (Hayır = yeni toplam km gir)");
                int deger = GirdiYardimcisi.intOku(scanner,
                        eklemeMi ? "Eklenecek km: " : "Yeni toplam km: ", 0, Arac.MAKS_KILOMETRE);
                arac.kilometreGuncelle(deger, eklemeMi);
                garaj.verileriKaydet();
                GirdiYardimcisi.basariYaz("Kilometre güncellendi -> " + arac.getKilometre() + " km");
            }
            else {
                if (GirdiYardimcisi.evetHayirOku(scanner, plaka + " plakalı araç silinsin mi?")) {
                    garaj.aracSil(plaka);
                    garaj.verileriKaydet();
                    GirdiYardimcisi.basariYaz(plaka + " plakalı araç sistemden silindi.");
                }
            }
        }
        catch (GecersizVeriException e) {
            GirdiYardimcisi.hataYaz("Güncelleme hatası: " + e.getMessage());
        }
    }

    // Seçilen araca bakım ekleyip fatura özetini basar
    private static void bakimKaydiEkleEkrani(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("BAKIM KAYDI EKLE & FATURA HESAPLA");
        String plaka = GirdiYardimcisi.plakaTemizle(GirdiYardimcisi.metinOku(scanner, "Araç Plakası: "));
        Arac arac = garaj.aracBul(plaka);

        if (arac == null) {
            GirdiYardimcisi.uyariYaz(plaka + " plakalı araç bulunamadı.");
            return;
        }

        System.out.println("  Standart Bakım Paketleri:");

        for (int i = 0; i < GarajYonetimi.STANDART_BAKIM_PAKETLERI.length; i++) {
            System.out.println("  " + (i + 1) + ". " + GarajYonetimi.STANDART_BAKIM_PAKETLERI[i]);
        }

        int paketNo = GirdiYardimcisi.intOku(scanner,
                "Bakım paketi seçiniz (1-" + GarajYonetimi.STANDART_BAKIM_PAKETLERI.length + "): ",
                1, GarajYonetimi.STANDART_BAKIM_PAKETLERI.length);

        String islemTuru = GarajYonetimi.STANDART_BAKIM_PAKETLERI[paketNo - 1];
        String aciklama = GirdiYardimcisi.metinOku(scanner, "Yapılan işlem detayı: ");
        String personel = GirdiYardimcisi.metinOku(scanner, "Sorumlu personel adı: ");
        double parca = GirdiYardimcisi.doubleOku(scanner, "Parça ücreti (TL): ", 0.0, 500_000.0);
        double iscilik = GirdiYardimcisi.doubleOku(scanner, "İşçilik ücreti (TL): ", 0.0, 200_000.0);
        boolean tamamlandi = GirdiYardimcisi.evetHayirOku(scanner, "Bakım tamamlandı mı?");

        try {
            BakimKaydi kayit = new BakimKaydi(plaka, islemTuru, aciklama, personel, parca, iscilik);

            if (tamamlandi) {
                kayit.bakimTamamla();
                garaj.aracDurumGuncelle(plaka, AracDurumu.HAZIR, islemTuru + " tamamlandı.");
            }
            else {
                garaj.aracDurumGuncelle(plaka, AracDurumu.BAKIMDA, islemTuru + " devam ediyor.");
            }
            garaj.bakimKaydiEkle(plaka, kayit);
            garaj.verileriKaydet();

            // Arayüz üzerinden fatura özetini alıyoruz
            Faturalandirilabilir fatura = kayit;
            GirdiYardimcisi.basariYaz("Bakım kaydı eklendi!");
            System.out.println("  " + fatura.faturaOzetiOlustur());
            System.out.println("  Önerilen Sonraki Bakım Tarihi: "
                    + kayit.getSonrakiBakimTarihi().format(BakimKaydi.TARIH_FORMATI));
        }
        catch (GecersizVeriException e) {
            GirdiYardimcisi.hataYaz("Bakım kaydı oluşturulamadı: " + e.getMessage());
        }
    }

    // Bakım geçmişi, gecikenler ve tarih erteleme ekranı
    private static void bakimGecmisiVeGecikenlerEkrani(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("BAKIM GEÇMİŞİ VE GECİKEN BAKIMLAR");
        System.out.println("  1. Belirli Aracın Bakım Geçmişini Görüntüle");
        System.out.println("  2. Tüm Geciken Bakımları Listele");
        int secim = GirdiYardimcisi.intOku(scanner, "Seçiminiz (1-2): ", 1, 2);

        if (secim == 1) {
            String plaka = GirdiYardimcisi.plakaTemizle(GirdiYardimcisi.metinOku(scanner, "Araç Plakası: "));
            List<BakimKaydi> gecmis = garaj.aracBakimGecmisiniGetir(plaka);
            KayitDeposu.listeyiYazdir(gecmis, plaka + " BAKIM GEÇMİŞİ");

            if (!gecmis.isEmpty() && GirdiYardimcisi.evetHayirOku(scanner,
                    "Son kaydın sonraki bakım tarihini gün ekleyerek/çıkararak güncellemek ister misiniz?")) {
                int gun = GirdiYardimcisi.intOku(scanner, "Gün farkı (ör. +30 veya -15): ", -365, 365);
                BakimKaydi sonKayit = gecmis.get(gecmis.size() - 1);
                sonKayit.sonrakiBakimiErteleVeyaOneCek(gun);
                garaj.verileriKaydet();
                GirdiYardimcisi.basariYaz("Yeni sonraki bakım tarihi: "
                        + sonKayit.getSonrakiBakimTarihi().format(BakimKaydi.TARIH_FORMATI));
            }
        }
        else {
            List<BakimKaydi> gecikenler = garaj.gecikenBakimlariBul();
            KayitDeposu.listeyiYazdir(gecikenler, "GECİKEN BAKIM KAYITLARI");
        }
    }

    // Lift haritasını gösterir, araç alıp çıkarmayı sağlar
    private static void liftHaritasiEkrani(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("GARAJ LİFT / PERON HARİTASI");
        System.out.println(garaj.liftHaritasiGetir());
        System.out.println("  1. Aracı Belirli Bir Bölümde Lifte Al");
        System.out.println("  2. Aracı Liftten Çıkar");
        System.out.println("  0. Ana Menüye Dön");
        int islem = GirdiYardimcisi.intOku(scanner, "Seçiminiz (0-2): ", 0, 2);

        if (islem == 1) {
            String plaka = GirdiYardimcisi.plakaTemizle(GirdiYardimcisi.metinOku(scanner, "Araç Plakası: "));
            String[] bolumler = garaj.bolumAdlariniGetir();

            for (int i = 0; i < bolumler.length; i++) {
                System.out.println("  " + (i + 1) + ". " + bolumler[i]);
            }

            int bolumSecim = GirdiYardimcisi.intOku(scanner, "Bölüm seçiniz (1-" + bolumler.length + "): ",
                    1, bolumler.length);
            String konum = garaj.lifteAl(plaka, bolumSecim - 1);

            if (konum != null) {
                GirdiYardimcisi.basariYaz(plaka + " -> " + konum + " konumuna yerleştirildi.");
            }
            else {
                GirdiYardimcisi.uyariYaz("Araç bulunamadı veya seçilen bölümde boş lift yok.");
            }
        }
        else if (islem == 2) {
            String plaka = GirdiYardimcisi.plakaTemizle(GirdiYardimcisi.metinOku(scanner, "Liftten çıkarılacak plaka: "));

            if (garaj.lifttenCikar(plaka)) {
                GirdiYardimcisi.basariYaz(plaka + " liftten çıkarıldı.");
            }
            else {
                GirdiYardimcisi.uyariYaz(plaka + " herhangi bir liftte bulunamadı.");
            }
        }
    }

    // Personel ve müşteri listeleme/ekleme kısmı
    private static void personelVeMusteriEkrani(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("SERVİS PERSONELİ VE MÜŞTERİ YÖNETİMİ");
        System.out.println("  1. Tüm Personel ve Müşterileri Listele");
        System.out.println("  2. Yeni Servis Personeli Ekle");
        System.out.println("  3. Yeni Müşteri Ekle");
        int secim = GirdiYardimcisi.intOku(scanner, "Seçiminiz (1-3): ", 1, 3);

        try {
            if (secim == 1) {
                List<Kisi> kisiler = garaj.kisileriGetir();

                for (Kisi kisi : kisiler) {
                    System.out.println("  - " + kisi);
                    System.out.println("    Yetki: " + kisi.yetkiOzeti());
                }
            }
            else if (secim == 2) {
                String id = GirdiYardimcisi.metinOku(scanner, "Personel ID (ör. PER-03): ");
                String ad = GirdiYardimcisi.basHarfBuyut(GirdiYardimcisi.metinOku(scanner, "Ad: "));
                String soyad = GirdiYardimcisi.basHarfBuyut(GirdiYardimcisi.metinOku(scanner, "Soyad: "));
                String tel = GirdiYardimcisi.metinOku(scanner, "Telefon (ör. 05321234567): ");
                String uzmanlik = GirdiYardimcisi.metinOku(scanner, "Uzmanlık Alanı: ");
                byte deneyim = GirdiYardimcisi.byteOku(scanner, "Deneyim Yılı (0-50): ", (byte) 0, (byte) 50);

                ServisPersoneli personel = new ServisPersoneli(id, ad, soyad, tel, uzmanlik, deneyim);
                garaj.kisiEkle(personel);
                GirdiYardimcisi.basariYaz("Personel eklendi -> " + personel);
            }
            else {
                String id = GirdiYardimcisi.metinOku(scanner, "Müşteri ID (ör. MUS-03): ");
                String ad = GirdiYardimcisi.basHarfBuyut(GirdiYardimcisi.metinOku(scanner, "Ad: "));
                String soyad = GirdiYardimcisi.basHarfBuyut(GirdiYardimcisi.metinOku(scanner, "Soyad: "));
                String tel = GirdiYardimcisi.metinOku(scanner, "Telefon (ör. 05421234567): ");
                String plaka = GirdiYardimcisi.plakaTemizle(GirdiYardimcisi.metinOku(scanner, "Araç Plakası: "));

                Musteri musteri = new Musteri(id, ad, soyad, tel, plaka);
                garaj.kisiEkle(musteri);
                GirdiYardimcisi.basariYaz("Müşteri eklendi -> " + musteri);
            }
        }
        catch (GecersizVeriException e) {
            GirdiYardimcisi.hataYaz("Kayıt hatası: " + e.getMessage());
        }
    }

    // Arama, filtreleme ve genel garaj özeti
    private static void aramaVeIstatistikEkrani(Scanner scanner, GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("ARAMA VE İSTATİSTİK");
        System.out.println("  1. Plaka / Marka / Model ile Ara");
        System.out.println("  2. Duruma Göre Filtrele");
        System.out.println("  3. Genel Özet ve Fatura Analizi");
        int secim = GirdiYardimcisi.intOku(scanner, "Seçiminiz (1-3): ", 1, 3);

        if (secim == 1) {
            String sorgu = GirdiYardimcisi.metinOku(scanner, "Aranacak plaka, marka veya model: ");
            List<Arac> sonuclar = garaj.aracAra(sorgu);
            KayitDeposu.listeyiYazdir(sonuclar, "'" + sorgu + "' ARAMA SONUÇLARI");
            KayitDeposu.genelListeOzetle(sonuclar);
        }
        else if (secim == 2) {
            AracDurumu[] durumlar = AracDurumu.values();

            for (int i = 0; i < durumlar.length; i++) {
                System.out.println("  " + (i + 1) + ". " + durumlar[i].getAciklama());
            }
            int dSecim = GirdiYardimcisi.intOku(scanner, "Filtrelenecek durum (1-" + durumlar.length + "): ",
                    1, durumlar.length);
            List<Arac> filtrelenen = garaj.durumaGoreFiltrele(durumlar[dSecim - 1]);
            KayitDeposu.listeyiYazdir(filtrelenen, durumlar[dSecim - 1].getAciklama() + " ARAÇLAR");
        }
        else {
            System.out.println("\n[GENEL GARAJ ÖZETİ]");
            System.out.println(garaj.ozetRaporOlustur());

            // Garajda hiç araç yoksa sıfıra bölme hatası almamak için try-catch kullandık
            List<Arac> tumAraclar = garaj.tumAraclariGetir();
            try {
                int toplamKm = 0;
                int istanbulPlaka = 0;

                for (Arac a : tumAraclar) {
                    toplamKm += a.getKilometre();

                    if (a.getPlaka().startsWith("34")) {
                        istanbulPlaka++;
                    }
                }
                int ortalamaKm = toplamKm / tumAraclar.size();
                System.out.println("  Ortalama Araç Kilometresi: " + ortalamaKm + " km");
                System.out.println("  34 (İstanbul) Plakalı Araç: " + istanbulPlaka);
            }
            catch (ArithmeticException e) {
                GirdiYardimcisi.uyariYaz("Ortalama hesaplamak için kayıtlı araç bulunmuyor.");
            }

            Arac ilkGarantili = KayitDeposu.ilkEsleseniBul(tumAraclar, Arac::isGarantiliMi);
            System.out.println("  İlk Garantili Araç  : "
                    + (ilkGarantili != null ? ilkGarantili.getPlaka() : "Yok"));
            System.out.println("  Kayıtlı Plakalar    : " + garaj.tumPlakalariGetir());
            System.out.println("\n[BAKIM VE FATURA ANALİZİ]");
            System.out.println(garaj.polimorfikBakimAnalizi());
        }
    }

    // Yedekleme ve iki ekibi ayrı thread'lerde çalıştırıp bekler
    private static void esZamanliSimulasyonVeYedeklemeEkrani(GarajYonetimi garaj) {
        GirdiYardimcisi.baslikYaz("EŞ ZAMANLI SERVİS SİMÜLASYONU & YEDEKLEME");
        List<Arac> araclar = garaj.tumAraclariGetir();

        if (araclar.isEmpty()) {
            GirdiYardimcisi.uyariYaz("Simülasyon için sistemde en az bir araç olmalıdır.");
            return;
        }

        garaj.simulasyonSayaciniSifirla();

        // Araçları tek ve çift indekse göre iki ekibe bölüyoruz
        List<Arac> ekip1Araclari = new ArrayList<>();
        List<Arac> ekip2Araclari = new ArrayList<>();

        for (int i = 0; i < araclar.size(); i++) {

            if (i % 2 == 0) {
                ekip1Araclari.add(araclar.get(i));
            }
            else {
                ekip2Araclari.add(araclar.get(i));
            }
        }

        // Yedekleme ve ekip görevlerini ayrı thread olarak hazırlıyoruz
        OtomatikYedeklemeThread yedekThread = new OtomatikYedeklemeThread(garaj);

        Thread ekip1Thread = new Thread(
                new ServisSimulasyonGorevi("Mekanik-Ekip-1", 0, garaj, ekip1Araclari));
        Thread ekip2Thread = new Thread(
                new ServisSimulasyonGorevi("Elektrik-Ekip-2", 1, garaj, ekip2Araclari));

        System.out.println("  Yedekleme ve iki servis ekibi aynı anda başlatılıyor...");
        yedekThread.start();
        ekip1Thread.start();
        ekip2Thread.start();

        try {
            // Menüye dönmeden önce tüm thread'lerin işini bitirmesini bekliyoruz
            yedekThread.join();
            ekip1Thread.join();
            ekip2Thread.join();
            GirdiYardimcisi.basariYaz("Tüm eş zamanlı işlemler tamamlandı! İşlenen toplam araç: "
                    + garaj.getTamamlananSimulasyonIsSayisi());
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            GirdiYardimcisi.hataYaz("Ana iş parçacığı bekleme sırasında kesintiye uğradı.");
        }
    }
}