package service;

import exception.GecersizVeriException;
import exception.ServisKapasiteException;
import model.Arac;
import model.AracDurumu;
import model.BakimKaydi;
import model.Kisi;
import model.MotorluArac;
import model.Musteri;
import model.Otomobil;
import model.ServisPersoneli;
import model.TicariArac;
import util.DosyaIslemleri;
import util.GirdiYardimcisi;
import util.KayitDeposu;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

// Araç, bakım, kişi ve lift işlemlerinin tamamını buradan yönetiyoruz
public class GarajYonetimi {

    public static final int MAKS_KAPASITE = 20;

    public static final String[] STANDART_BAKIM_PAKETLERI = {
            "Periyodik Yağ & Filtre Bakımı",
            "Fren & Balata Değişimi",
            "Motor & Enjektör Onarımı",
            "Elektrik & Akü Kontrolü",
            "Klima & Genel Kontrol"
    };

    private static GarajYonetimi tekilOrnek;

    // Model yılına göre yeniden eskiye sıralar
    public static final Comparator<Arac> MODEL_YILI_SIRALAYICI = new Comparator<Arac>() {
        // İki aracın model yılını karşılaştırır
        @Override
        public int compare(Arac a1, Arac a2) {
            return Short.compare(a2.getModelYili(), a1.getModelYili());
        }
    };

    // Araçları kilometreye göre yüksekten düşüğe sıralamak için
    public static final Comparator<Arac> KILOMETRE_SIRALAYICI =
            (a1, a2) -> Integer.compare(a2.getKilometre(), a1.getKilometre());

    // Araçları öncelik seviyesine göre acilden normale sıralamak için
    public static final Comparator<Arac> ONCELIK_SIRALAYICI =
            (a1, a2) -> Byte.compare(a2.getOncelikSeviyesi(), a1.getOncelikSeviyesi());

    private final KayitDeposu<Arac> aracDeposu;

    // Her aracın kendi bakım geçmişi listesini tutan harita
    private final Map<Arac, List<BakimKaydi>> bakimGecmisi;
    private final List<Kisi> kisiler;
    private final LiftHaritasi liftHaritasi;
    private int tamamlananSimulasyonIsSayisi;

    // Özet rapor ekranı için istatistikleri tutan iç sınıf
    public static class GarajOzeti {
        private final int toplamArac;
        private final int otomobilSayisi;
        private final int ticariSayisi;
        private final int toplamBakimKaydi;
        private final int gecikenBakimSayisi;
        private final double toplamCiro;

        // İstatistik değerlerini alarak özet nesnesi oluşturur
        public GarajOzeti(int toplamArac, int otomobilSayisi, int ticariSayisi,
                          int toplamBakimKaydi, int gecikenBakimSayisi, double toplamCiro) {
            this.toplamArac = toplamArac;
            this.otomobilSayisi = otomobilSayisi;
            this.ticariSayisi = ticariSayisi;
            this.toplamBakimKaydi = toplamBakimKaydi;
            this.gecikenBakimSayisi = gecikenBakimSayisi;
            this.toplamCiro = toplamCiro;
        }

        // Özet bilgilerini okunaklı metne çevirir
        @Override
        public String toString() {
            return String.format(
                    "  Toplam Kayıtlı Araç : %d (Otomobil: %d | Ticari: %d)%n"
                            + "  Toplam Bakım Kaydı  : %d (Geciken Bakım: %d)%n"
                            + "  Toplam Servis Cirosu: %.2f TL (KDV Dahil)",
                    toplamArac, otomobilSayisi, ticariSayisi,
                    toplamBakimKaydi, gecikenBakimSayisi, toplamCiro);
        }
    }

    // Dışarıdan yeni nesne üretilmesini engeller, başlangıç verilerini yükler
    private GarajYonetimi() {
        this.aracDeposu = new KayitDeposu<>();
        this.bakimGecmisi = new HashMap<>();
        this.kisiler = new ArrayList<>();
        this.liftHaritasi = new LiftHaritasi();
        this.tamamlananSimulasyonIsSayisi = 0;

        varsayilanKisileriYukle();
        dosyadanVerileriYukle();
    }

    // Singleton; iki thread aynı anda nesne üretmesin diye synchronized
    public static synchronized GarajYonetimi getInstance() {

        if (tekilOrnek == null) {
            tekilOrnek = new GarajYonetimi();
        }
        return tekilOrnek;
    }

    // Açılışta boş kalmaması için örnek personel ve müşteriler
    private void varsayilanKisileriYukle() {

        kisiler.add(new ServisPersoneli("PER-01", "Batıncan", "Yurtoğlu", "05442576385",
                "batincan@akilligaraj.com", "Yönetim & Motor", (byte) 14, 550.0, true));
        kisiler.add(new ServisPersoneli("PER-02", "Maksat", "Rahman", "05443548591",
                "maksat@akilligaraj.com", "Elektrik & Mekanik", (byte) 7, 400.0, false));
        kisiler.add(new Musteri("MUS-01", "Mert", "Durna", "05427778899",
                "mert@ornek.com", "Yenimahalle / Ankara", "06MRT1453", false, 6400.0));
        kisiler.add(new Musteri("MUS-02", "Zeynep", "Arslan", "05559990011",
                "zeynep@ornek.com", "Çankaya / Ankara", "06TRK202", true, 28500.0));
    }

    // Kayıtlı dosyaları okur, boşsa örnek veri basar
    private void dosyadanVerileriYukle() {

        List<Arac> dosyadakiAraclar = DosyaIslemleri.araclariYukle();

        if (dosyadakiAraclar.isEmpty()) {
            ornekBaslangicVerileriOlustur();
            return;
        }

        for (Arac arac : dosyadakiAraclar) {
            if (aracDeposu.ekle(arac)) {
                bakimGecmisi.put(arac, new ArrayList<>());
                // Bakımda veya yeni kabul edilmiş araçları açılışta boş liftlere yerleştiriyoruz

                if (arac.getDurum() == AracDurumu.BAKIMDA || arac.getDurum() == AracDurumu.KABUL_EDILDI) {
                    liftHaritasi.ilkBosLifteYerlestir(arac.getPlaka());
                }
            }
        }

        List<BakimKaydi> dosyadakiBakimlar = DosyaIslemleri.bakimlariYukle();

        for (BakimKaydi kayit : dosyadakiBakimlar) {
            Arac ilgiliArac = aracDeposu.plakaIleBul(kayit.getAracPlaka());

            if (ilgiliArac != null) {
                bakimGecmisi.computeIfAbsent(ilgiliArac, k -> new ArrayList<>()).add(kayit);
            }
        }
        GirdiYardimcisi.basariYaz("Dosyadan " + aracDeposu.boyut() + " araç ve "
                + dosyadakiBakimlar.size() + " bakım kaydı yüklendi.");
    }

    // İlk açılışta boş kalmaması için örnek araç ve bakım kayıtları ekler
    private void ornekBaslangicVerileriOlustur() {
        try {
            Otomobil oto1 = new Otomobil(0L, "06MRT1453", "Toyota", "Corolla", (short) 2021, 58400,
                    (byte) 3, true, AracDurumu.BAKIMDA, LocalDate.now().minusDays(2),
                    1.6f, 'H', 122, true, (byte) 4, "Sedan", 470, true);
            Otomobil oto2 = new Otomobil("06KLM854", "Volkswagen", "Golf", (short) 2018, 114200,
                    1.4f, 'B', 150, true);
            TicariArac ticari1 = new TicariArac("06TRK202", "Ford", "Transit", (short) 2020, 142000,
                    2.0f, 'D', 170, false, 3.5);

            aracKabulEt(oto1);
            aracKabulEt(oto2);
            aracKabulEt(ticari1);

            BakimKaydi bakim1 = new BakimKaydi("06MRT1453", STANDART_BAKIM_PAKETLERI[0],
                    "Motor yağı, yağ ve polen filtresi değiştirildi.", "Maksat Rahman", 1850.0, 950.0);
            bakim1.bakimTamamla();
            bakimKaydiEkle("06MRT1453", bakim1);

            // Geciken bakım uyarısını test etmek için tarihi 15 gün geçmiş kayıt
            BakimKaydi bakim2 = new BakimKaydi(0L, "06TRK202", STANDART_BAKIM_PAKETLERI[1],
                    "Ön ve arka fren balataları yenilendi.", "Batıncan Yurtoğlu", 3200.0, 1400.0,
                    LocalDateTime.now().minusDays(200), LocalDate.now().minusDays(15), true);
            bakimKaydiEkle("06TRK202", bakim2);

            verileriKaydet();
        }
        catch (ServisKapasiteException e) {
            GirdiYardimcisi.hataYaz("Örnek veri yüklenemedi: " + e.getMessage());
        }
    }

    // Kapasite varsa aracı ekleyip ilk boş lifte çeker
    public synchronized void aracKabulEt(Arac arac) throws ServisKapasiteException {

        if (arac == null) {
            throw new GecersizVeriException("arac", "Eklenecek araç null olamaz.");
        }

        if (aracDeposu.boyut() >= MAKS_KAPASITE) {
            throw new ServisKapasiteException("Garaj kapasitesi dolu! Yeni araç kabul edilemiyor.",
                    aracDeposu.boyut(), MAKS_KAPASITE);
        }

        if (!aracDeposu.ekle(arac)) {
            throw new GecersizVeriException("plaka",
                    arac.getPlaka() + " plakalı araç zaten sistemde kayıtlı!");
        }
        bakimGecmisi.put(arac, new ArrayList<>());
        liftHaritasi.ilkBosLifteYerlestir(arac.getPlaka());
    }

    // Aracı depodan, bakım geçmişinden ve liftten siler
    public synchronized boolean aracSil(String plaka) {

        Arac arac = aracDeposu.plakaIleBul(plaka);

        if (arac == null) {
            return false;
        }

        liftHaritasi.lifttenCikar(arac.getPlaka());
        bakimGecmisi.remove(arac);
        return aracDeposu.sil(arac);
    }

    // Durumu ve notu günceller teslim edildiyse liftten indirir
    public synchronized boolean aracDurumGuncelle(String plaka, AracDurumu yeniDurum, String notBilgisi) {

        Arac arac = aracDeposu.plakaIleBul(plaka);

        if (arac == null) {
            return false;
        }

        if (arac instanceof BakimYapilabilir) {
            BakimYapilabilir bakimAraci = (BakimYapilabilir) arac;

            if (yeniDurum == AracDurumu.BAKIMDA) {
                bakimAraci.bakimBaslat(notBilgisi);
            }
            else if (yeniDurum == AracDurumu.HAZIR) {
                bakimAraci.bakimTamamla();
            }
            else {
                arac.setDurum(yeniDurum);
                arac.setSonIslemAciklamasi(notBilgisi);
            }
        }
        else {
            arac.setDurum(yeniDurum);
            arac.setSonIslemAciklamasi(notBilgisi);
        }

        if (yeniDurum == AracDurumu.TESLIM_EDILDI) {
            liftHaritasi.lifttenCikar(arac.getPlaka());
        }
        return true;
    }

    // Seçilen plakalı araca yeni bakım kaydı ekler
    public synchronized void bakimKaydiEkle(String plaka, BakimKaydi kayit) {

        Arac arac = aracDeposu.plakaIleBul(plaka);

        if (arac == null) {
            throw new GecersizVeriException("plaka", plaka + " plakalı araç bulunamadı.");
        }

        bakimGecmisi.computeIfAbsent(arac, k -> new ArrayList<>()).add(kayit);
        arac.setSonIslemAciklamasi(kayit.getIslemTuru() + " - " + kayit.getAciklama());
    }

    // Belirtilen aracın tüm bakım kayıtlarını liste olarak döndürür
    public List<BakimKaydi> aracBakimGecmisiniGetir(String plaka) {

        Arac arac = aracDeposu.plakaIleBul(plaka);

        if (arac == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(bakimGecmisi.getOrDefault(arac, new ArrayList<>()));
    }

    // Bakım tarihi geçmiş tüm kayıtları toplayıp döndürür
    public List<BakimKaydi> gecikenBakimlariBul() {

        List<BakimKaydi> gecikenler = new ArrayList<>();

        for (Map.Entry<Arac, List<BakimKaydi>> giris : bakimGecmisi.entrySet()) {
            for (BakimKaydi kayit : giris.getValue()) {
                if (kayit.bakimGeciktiMi()) {
                    gecikenler.add(kayit);
                }
            }
        }
        return gecikenler;
    }

    // Plakaya göre aracı bulup döndürür
    public Arac aracBul(String plaka) {
        return aracDeposu.plakaIleBul(plaka);
    }

    // Menüden gelen seçime göre listeyi sıralayıp döndürür
    public List<Arac> siraliAraclariGetir(int siralamaSecimi) {

        if (siralamaSecimi == 1) {
            // TreeSet kullanarak plakaya göre otomatik sıralıyoruz
            Set<Arac> treeSet = new TreeSet<>(aracDeposu.tumunuGetir());
            return new ArrayList<>(treeSet);
        }

        List<Arac> kopya = aracDeposu.tumunuGetir();

        switch (siralamaSecimi) {
            case 2:
                kopya.sort(MODEL_YILI_SIRALAYICI);
                break;
            case 3:
                kopya.sort(KILOMETRE_SIRALAYICI);
                break;
            case 4:
                kopya.sort(ONCELIK_SIRALAYICI);
                break;
            default:
                aracDeposu.dogalSirala();
                return aracDeposu.tumunuGetir();
        }
        return kopya;
    }

    // Araçları istenen servis durumuna göre filtreler
    public List<Arac> durumaGoreFiltrele(AracDurumu durum) {
        return aracDeposu.tumunuGetir().stream()
                .filter(a -> a.getDurum() == durum)
                .collect(Collectors.toList());
    }

    // Plaka, marka veya model içinde girilen kelimeyi arar
    public List<Arac> aracAra(String anahtarKelime) {
        return aracDeposu.tumunuGetir().stream()
                .filter(a -> GirdiYardimcisi.iceriyorMu(a.getPlaka(), anahtarKelime)
                        || GirdiYardimcisi.iceriyorMu(a.getMarka(), anahtarKelime)
                        || GirdiYardimcisi.iceriyorMu(a.getModel(), anahtarKelime))
                .collect(Collectors.toList());
    }

    // Sistemdeki tüm kayıtlı plakaları liste olarak döndürür
    public List<String> tumPlakalariGetir() {

        List<String> plakalar = new ArrayList<>();

        for (Arac arac : bakimGecmisi.keySet()) {
            plakalar.add(arac.getPlaka());
        }
        return plakalar;
    }

    // Yeni personel veya müşteri kaydı ekler
    public void kisiEkle(Kisi kisi) {

        if (kisi == null) {
            throw new GecersizVeriException("kisi", "Kişi bilgisi null olamaz.");
        }
        kisiler.add(kisi);
    }

    // Tüm kişilerin listesini döndürür
    public List<Kisi> kisileriGetir() {
        return new ArrayList<>(kisiler);
    }

    // Aracı seçilen bölümdeki boş bir lifte yerleştirir
    public String lifteAl(String plaka, int bolumIndex) {

        Arac arac = aracDeposu.plakaIleBul(plaka);

        if (arac == null) {
            return null;
        }
        return liftHaritasi.liftTahsisEt(arac.getPlaka(), bolumIndex);
    }

    // Aracı bulunduğu liftten çıkarır
    public boolean lifttenCikar(String plaka) {
        return liftHaritasi.lifttenCikar(GirdiYardimcisi.plakaTemizle(plaka));
    }

    // Lift doluluk haritasını metin olarak döndürür
    public String liftHaritasiGetir() {
        return liftHaritasi.haritaMetniOlustur();
    }

    // Servis bölüm adlarını döndürür
    public String[] bolumAdlariniGetir() {
        return LiftHaritasi.BOLUM_ADLARI;
    }

    // Garajdaki araç sayısı, bakım sayısı ve toplam ciro gibi istatistikleri hesaplar
    public GarajOzeti ozetRaporOlustur() {

        List<Arac> tumAraclar = aracDeposu.tumunuGetir();
        int otoSayisi = 0;
        int ticariSayisi = 0;

        for (Arac arac : tumAraclar) {
            if (arac instanceof Otomobil) {
                otoSayisi++;
            }
            else if (arac instanceof TicariArac) {
                ticariSayisi++;
            }
        }

        // Tüm KDV dahil fatura tutarlarını bir listede toplayıp genel toplama gönderiyoruz
        List<Double> faturaTutarlari = new ArrayList<>();
        for (List<BakimKaydi> liste : bakimGecmisi.values()) {
            for (BakimKaydi kayit : liste) {
                Faturalandirilabilir fatura = kayit;
                faturaTutarlari.add(fatura.kdvDahilTutarHesapla());
            }
        }
        double toplamCiro = KayitDeposu.sayisalToplamHesapla(faturaTutarlari);
        int toplamBakim = KayitDeposu.icIceHaritaElemanSayisi(bakimGecmisi);
        int geciken = gecikenBakimlariBul().size();

        return new GarajOzeti(tumAraclar.size(), otoSayisi, ticariSayisi,
                toplamBakim, geciken, toplamCiro);
    }

    // Tüm araçların baz servis ücretini, kontrol listesini ve tahmini faturasını metin olarak hazırlar
    public String polimorfikBakimAnalizi() {

        StringBuilder sb = new StringBuilder();
        List<Arac> araclar = aracDeposu.tumunuGetir();

        for (Arac arac : araclar) {
            sb.append("- ").append(arac.getPlaka())
                    .append(" (").append(arac.getAracTipi()).append(")")
                    .append(" | Baz Servis Ücreti: ").append(String.format("%.2f TL", arac.temelServisUcreti()))
                    .append(" | Sonraki Bakıma Kalan: ").append(arac.sonrakiBakimaKalanKm()).append(" km\n");

            if (arac instanceof MotorluArac) {
                MotorluArac motorlu = (MotorluArac) arac;
                sb.append("    Kontrol: ").append(motorlu.motorKontrolListesi()).append("\n");
            }

            if (arac instanceof Faturalandirilabilir) {
                Faturalandirilabilir faturalik = (Faturalandirilabilir) arac;
                sb.append("    ").append(faturalik.faturaOzetiOlustur()).append("\n");
            }
        }
        return sb.toString();
    }

    // İki ekip aynı lifte veya sayaca aynı anda girmesin diye kilitli
    public synchronized void esZamanliServisKontrolu(Arac arac, int bolumIndex, String gorevAdi) {

        String konum = liftHaritasi.liftTahsisEt(arac.getPlaka(), bolumIndex);
        tamamlananSimulasyonIsSayisi++;
        System.out.println("  [" + gorevAdi + "] " + arac.getPlaka()
                + " kontrol edildi -> Konum: " + (konum != null ? konum : "Bekleme Alanı")
                + " | Toplam Eş Zamanlı İşlem: " + tamamlananSimulasyonIsSayisi);
    }

    // Simülasyon işlem sayacını sıfırlar
    public synchronized void simulasyonSayaciniSifirla() {
        this.tamamlananSimulasyonIsSayisi = 0;
    }

    // Tamamlanan simülasyon işlem sayısını döndürür
    public synchronized int getTamamlananSimulasyonIsSayisi() {
        return tamamlananSimulasyonIsSayisi;
    }

    // Araç ve bakım listesini txt dosyalarına yazar
    public synchronized void verileriKaydet() {

        try {
            DosyaIslemleri.araclariKaydet(aracDeposu.tumunuGetir());
            DosyaIslemleri.bakimlariKaydet(bakimGecmisi);
        }
        catch (IOException e) {
            GirdiYardimcisi.hataYaz("Veriler dosyaya kaydedilirken hata oluştu: " + e.getMessage());
        }
    }

    // Tüm araçların listesini döndürür
    public List<Arac> tumAraclariGetir() {
        return aracDeposu.tumunuGetir();
    }
}