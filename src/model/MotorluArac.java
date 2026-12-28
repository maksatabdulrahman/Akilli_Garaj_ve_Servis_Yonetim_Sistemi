package model;

import exception.GecersizVeriException;
import service.BakimYapilabilir;
import java.time.LocalDate;

// Motorlu araçların ortak motor özellikleri ve bakım işlemlerini tutan üst sınıf
public abstract class MotorluArac extends Arac implements BakimYapilabilir {

    private float motorHacmi;

    // B: Benzin, D: Dizel, E: Elektrik, H: Hibrit
    private char yakitTipi;
    private int beygirGucu;
    private boolean otomatikVitesMi;

    // Temel araç ve motor bilgileriyle motorlu araç oluşturur
    protected MotorluArac(String plaka, String marka, String model, short modelYili, int kilometre,
                          float motorHacmi, char yakitTipi, int beygirGucu, boolean otomatikVitesMi) {
        super(plaka, marka, model, modelYili, kilometre);
        setYakitTipi(yakitTipi);
        setMotorHacmi(motorHacmi);
        setBeygirGucu(beygirGucu);
        setOtomatikVitesMi(otomatikVitesMi);
    }

    // Tüm alanları alarak (dosyadan okuma vb.) motorlu araç oluşturur
    protected MotorluArac(long takipNo, String plaka, String marka, String model, short modelYili,
                          int kilometre, byte oncelikSeviyesi, boolean garantiliMi,
                          AracDurumu durum, LocalDate kabulTarihi,
                          float motorHacmi, char yakitTipi, int beygirGucu, boolean otomatikVitesMi) {
        super(takipNo, plaka, marka, model, modelYili, kilometre, oncelikSeviyesi, garantiliMi, durum, kabulTarihi);
        setYakitTipi(yakitTipi);
        setMotorHacmi(motorHacmi);
        setBeygirGucu(beygirGucu);
        setOtomatikVitesMi(otomatikVitesMi);
    }

    // Alt sınıflar kendi motor kontrol listesini burada döner
    public abstract String motorKontrolListesi();

    // Alt sınıflar yağ ve filtre maliyetini burada hesaplar
    public abstract double yagVeFiltreMaliyeti();

    // Yakıt türüne göre bakım fiyat katsayısını verir
    protected double yakitTipiKatsayisi() {

        switch (yakitTipi) {
            case 'B':
                return 1.00;
            case 'D':
                return 1.20;
            case 'H':
                return 1.15;
            case 'E':
                return 0.85;
            default:
                return 1.00;
        }
    }

    // Yakıt harf kodunu Türkçe adına çevirir
    public String getYakitTipiAdi() {

        switch (yakitTipi) {
            case 'B':
                return "Benzin";
            case 'D':
                return "Dizel";
            case 'E':
                return "Elektrik";
            case 'H':
                return "Hibrit";
            default:
                return "Bilinmiyor";
        }
    }

    // Aracı bakıma alır, işlem notunu kaydeder
    @Override
    public void bakimBaslat(String islemAciklamasi) {
        setDurum(AracDurumu.BAKIMDA);
        setSonIslemAciklamasi(islemAciklamasi);
    }

    // Bakımı bitirip aracı teslime hazır yapar
    @Override
    public void bakimTamamla() {
        setDurum(AracDurumu.HAZIR);
        setSonIslemAciklamasi("Bakım tamamlandı, araç teslime hazır.");
    }

    // Plaka, güncel durum ve son işlem notunu döner
    @Override
    public String bakimDurumuGetir() {
        return getPlaka() + " -> " + getDurum().getAciklama() + " (" + getSonIslemAciklamasi() + ")";
    }

    // Motor hacmini verir
    public float getMotorHacmi() {
        return motorHacmi;
    }

    // 0 ile 12 litre arasındaysa motor hacmini atar
    public void setMotorHacmi(float motorHacmi) {

        if (motorHacmi < 0.0f || motorHacmi > 12.0f) {
            throw new GecersizVeriException("motorHacmi", "Motor hacmi 0.0 ile 12.0 litre arasında olmalıdır.");
        }
        this.motorHacmi = motorHacmi;
    }

    // Yakıt tipi kodunu döner
    public char getYakitTipi() {
        return yakitTipi;
    }

    // Harfi büyütüp geçerli yakıt tiplerinden biri mi diye bakar
    public void setYakitTipi(char yakitTipi) {

        char buyuk = Character.toUpperCase(yakitTipi);

        if (buyuk != 'B' && buyuk != 'D' && buyuk != 'E' && buyuk != 'H') {
            throw new GecersizVeriException("yakitTipi",
                    "Geçersiz yakıt tipi! Sadece B (Benzin), D (Dizel), E (Elektrik), H (Hibrit) girilebilir.");
        }
        this.yakitTipi = buyuk;
    }

    // Beygir gücünü verir
    public int getBeygirGucu() {
        return beygirGucu;
    }

    // 30 ile 1500 arasındaysa beygir gücünü kaydeder
    public void setBeygirGucu(int beygirGucu) {

        if (beygirGucu < 30 || beygirGucu > 1500) {
            throw new GecersizVeriException("beygirGucu", "Beygir gücü 30 ile 1500 arasında olmalıdır.");
        }
        this.beygirGucu = beygirGucu;
    }

    // Otomatik vites olup olmadığını döner
    public boolean isOtomatikVitesMi() {
        return otomatikVitesMi;
    }

    // Vites bilgisini değiştirir
    public void setOtomatikVitesMi(boolean otomatikVitesMi) {
        this.otomatikVitesMi = otomatikVitesMi;
    }

    // Üst sınıf bilgilerine motor, yakıt ve vites detaylarını ekler
    @Override
    public String toString() {
        String vites = otomatikVitesMi ? "Otomatik" : "Manuel";
        return super.toString() + String.format(" | Motor: %.1fL %s %dHP (%s)",
                motorHacmi, getYakitTipiAdi(), beygirGucu, vites);
    }
}