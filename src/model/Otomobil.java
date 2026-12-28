package model;

import exception.GecersizVeriException;
import service.Faturalandirilabilir;
import java.time.LocalDate;

// Binek otomobil bilgilerini ve fatura hesaplarını tutan sınıf
public class Otomobil extends MotorluArac implements Faturalandirilabilir {

    private byte kapiSayisi;
    private String kasaTipi;
    private int bagajHacmiLitre;
    private boolean sunroofVarMi;

    // Gövde detayları verilmezse varsayılan değerlerle asıl yapıcıyı çağırır
    public Otomobil(String plaka, String marka, String model, short modelYili, int kilometre,
                    float motorHacmi, char yakitTipi, int beygirGucu, boolean otomatikVitesMi) {
        this(0L, plaka, marka, model, modelYili, kilometre, (byte) 3, false,
                AracDurumu.KABUL_EDILDI, LocalDate.now(),
                motorHacmi, yakitTipi, beygirGucu, otomatikVitesMi,
                (byte) 4, "Sedan", 450, false);
    }

    // Tüm alanları alarak yeni otomobil oluşturur
    public Otomobil(long takipNo, String plaka, String marka, String model, short modelYili,
                    int kilometre, byte oncelikSeviyesi, boolean garantiliMi,
                    AracDurumu durum, LocalDate kabulTarihi,
                    float motorHacmi, char yakitTipi, int beygirGucu, boolean otomatikVitesMi,
                    byte kapiSayisi, String kasaTipi, int bagajHacmiLitre, boolean sunroofVarMi) {
        super(takipNo, plaka, marka, model, modelYili, kilometre, oncelikSeviyesi, garantiliMi,
                durum, kabulTarihi, motorHacmi, yakitTipi, beygirGucu, otomatikVitesMi);
        setKapiSayisi(kapiSayisi);
        setKasaTipi(kasaTipi);
        setBagajHacmiLitre(bagajHacmiLitre);
        setSunroofVarMi(sunroofVarMi);
    }

    // Araç tipini döner
    @Override
    public String getAracTipi() {
        return "Otomobil";
    }

    // Motor hacmi, yaş ve yakıt tipine göre temel servis ücretini bulur
    @Override
    public double temelServisUcreti() {
        double tabanUcret = 1800.0 + (getMotorHacmi() * 350.0);
        return tabanUcret * yasKatsayisiHesapla() * yakitTipiKatsayisi();
    }

    // Otomobil için yapılacak kontrol listesini verir
    @Override
    public String motorKontrolListesi() {
        return "Buji/enjektör kontrolü, klima polen filtresi, fren balataları, akü ve "
                + (sunroofVarMi ? "sunroof tahliye kanalı kontrolü" : "genel elektrik kontrolü");
    }

    // Yağ ve filtre bakım maliyetini hesaplar
    @Override
    public double yagVeFiltreMaliyeti() {
        // Elektrikli araçlarda motor yağı olmadığı için sabit düşük ücret alıyoruz
        return (getYakitTipi() == 'E') ? 450.0 : 1250.0 + (getMotorHacmi() * 200.0);
    }

    // Vites ve kilometreye göre tahmini bakım süresini (saat) döner
    @Override
    public int tahminiBakimSuresiSaat() {

        int temelSure = 2;

        if (isOtomatikVitesMi()) {
            temelSure += 1;
        }

        if (getKilometre() > 100_000) {
            temelSure += 1;
        }
        return temelSure;
    }

    // Servis ve yağ-filtre ücretini toplayıp KDV hariç tutarı verir
    @Override
    public double temelBakimUcretiHesapla() {
        double toplam = temelServisUcreti() + yagVeFiltreMaliyeti();
        // Garantili araçlara %25 indirim yapıyoruz
        return isGarantiliMi() ? toplam * 0.75 : toplam;
    }

    // Ekstra parça/işçilik varsa temel bakım ücretine ekler
    public double temelBakimUcretiHesapla(double ekstraParcaUcreti) {

        if (ekstraParcaUcreti < 0) {
            throw new GecersizVeriException("ekstraParcaUcreti", "Ekstra parça ücreti negatif olamaz.");
        }
        return temelBakimUcretiHesapla() + ekstraParcaUcreti;
    }

    // KDV dahil toplam tutarı hesaplar
    @Override
    public double kdvDahilTutarHesapla() {
        double kdvHaric = temelBakimUcretiHesapla();
        return kdvHaric + (kdvHaric * KDV_ORANI);
    }

    // Ekrana basılacak tek satırlık fatura özetini hazırlar
    @Override
    public String faturaOzetiOlustur() {
        double kdvHaric = temelBakimUcretiHesapla();
        double kdvDahil = kdvDahilTutarHesapla();

        // Yaklaşık tam tutarı göstermek için en yakın tam sayıya yuvarlıyoruz
        int tamTutar = (int) Math.round(kdvDahil);
        return String.format("FATURA [Otomobil - %s] | KDV Hariç: %.2f TL | KDV (%%%.0f): %.2f TL | Genel Toplam: %.2f TL (~%d TL)",
                getPlaka(), kdvHaric, KDV_ORANI * 100, kdvHaric * KDV_ORANI, kdvDahil, tamTutar);
    }

    // Kapı sayısını verir
    public byte getKapiSayisi() {
        return kapiSayisi;
    }

    // 2 ile 5 arasındaysa kapı sayısını atar
    public void setKapiSayisi(byte kapiSayisi) {

        if (kapiSayisi < 2 || kapiSayisi > 5) {
            throw new GecersizVeriException("kapiSayisi", "Kapı sayısı 2 ile 5 arasında olmalıdır.");
        }
        this.kapiSayisi = kapiSayisi;
    }

    // Kasa tipini döner
    public String getKasaTipi() {
        return kasaTipi;
    }

    // Boş değilse kenar boşluklarını silip kasa tipini kaydeder
    public void setKasaTipi(String kasaTipi) {

        if (kasaTipi == null || kasaTipi.trim().isEmpty()) {
            throw new GecersizVeriException("kasaTipi", "Kasa tipi boş bırakılamaz.");
        }
        this.kasaTipi = kasaTipi.trim();
    }

    // Bagaj hacmini verir
    public int getBagajHacmiLitre() {
        return bagajHacmiLitre;
    }

    // 50 ile 2500 litre arasındaysa bagaj hacmini atar
    public void setBagajHacmiLitre(int bagajHacmiLitre) {

        if (bagajHacmiLitre < 50 || bagajHacmiLitre > 2500) {
            throw new GecersizVeriException("bagajHacmiLitre", "Bagaj hacmi 50 ile 2500 litre arasında olmalıdır.");
        }
        this.bagajHacmiLitre = bagajHacmiLitre;
    }

    // Sunroof olup olmadığını döner
    public boolean isSunroofVarMi() {
        return sunroofVarMi;
    }

    // Sunroof bilgisini değiştirir
    public void setSunroofVarMi(boolean sunroofVarMi) {
        this.sunroofVarMi = sunroofVarMi;
    }

    // Üst sınıf bilgilerine kasa, kapı, bagaj ve sunroof detaylarını ekler
    @Override
    public String toString() {
        return "[OTOMOBİL] " + super.toString() + String.format(" | Kasa: %s | %d Kapı | Bagaj: %dL | Sunroof: %s",
                kasaTipi, kapiSayisi, bagajHacmiLitre, sunroofVarMi ? "Var" : "Yok");
    }
}