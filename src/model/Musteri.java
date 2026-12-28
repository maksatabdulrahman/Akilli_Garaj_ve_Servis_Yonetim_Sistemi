package model;

import exception.GecersizVeriException;

// Müşteri bilgilerini ve VIP durumunu tutan sınıf
public class Musteri extends Kisi {

    private String adres;
    private String birincilPlaka;
    private boolean vipMi;
    private double toplamHarcama;

    // Eksik bilgileri varsayılan değerlerle doldurup diğer yapıcıya yollar
    public Musteri(String kisiId, String ad, String soyad, String telefon, String birincilPlaka) {
        this(kisiId, ad, soyad, telefon, "musteri@ornek.com", "Belirtilmedi", birincilPlaka, false, 0.0);
    }

    // Tüm alanları alarak yeni müşteri oluşturur
    public Musteri(String kisiId, String ad, String soyad, String telefon, String eposta,
                   String adres, String birincilPlaka, boolean vipMi, double toplamHarcama) {
        super(kisiId, ad, soyad, telefon, eposta);
        setAdres(adres);
        setBirincilPlaka(birincilPlaka);
        setVipMi(vipMi);
        setToplamHarcama(toplamHarcama);
    }

    // VIP ise VIP Müşteri, değilse Müşteri döner
    @Override
    public String getRolAdi() {
        return vipMi ? "VIP Müşteri" : "Müşteri";
    }

    // Müşterinin sistemdeki yetkilerini yazar
    @Override
    public String yetkiOzeti() {
        return "Araç servis durumunu sorgulama ve bakım geçmişi/fatura görüntüleme";
    }

    // Harcamayı ekler, toplam 25.000 TL'yi bulursa otomatik VIP yapar
    public void harcamaEkle(double tutar) {

        if (tutar < 0) {
            throw new GecersizVeriException("tutar", "Harcama tutarı negatif olamaz.");
        }
        this.toplamHarcama += tutar;

        if (this.toplamHarcama >= 25_000.0) {
            this.vipMi = true;
        }
    }

    // Adresi verir
    public String getAdres() {
        return adres;
    }

    // Boş değilse kenar boşluklarını temizleyip atar
    public void setAdres(String adres) {

        if (adres == null || adres.trim().isEmpty()) {
            throw new GecersizVeriException("adres", "Adres alanı boş bırakılamaz.");
        }
        this.adres = adres.trim();
    }

    // Kayıtlı plakayı döner
    public String getBirincilPlaka() {
        return birincilPlaka;
    }

    // En az 5 karakterse boşluksuz ve büyük harf olarak kaydeder
    public void setBirincilPlaka(String birincilPlaka) {

        if (birincilPlaka == null || birincilPlaka.trim().length() < 5) {
            throw new GecersizVeriException("birincilPlaka", "Geçerli bir plaka giriniz (en az 5 karakter).");
        }
        this.birincilPlaka = birincilPlaka.trim().toUpperCase().replace(" ", "");
    }

    // VIP olup olmadığını verir
    public boolean isVipMi() {
        return vipMi;
    }

    // VIP durumunu günceller
    public void setVipMi(boolean vipMi) {
        this.vipMi = vipMi;
    }

    // Toplam harcamayı döner
    public double getToplamHarcama() {
        return toplamHarcama;
    }

    // Negatif değilse toplam harcamayı atar
    public void setToplamHarcama(double toplamHarcama) {

        if (toplamHarcama < 0) {
            throw new GecersizVeriException("toplamHarcama", "Toplam harcama negatif olamaz.");
        }
        this.toplamHarcama = toplamHarcama;
    }

    // Üst sınıf bilgilerine plaka, harcama ve adresi ekleyip döner
    @Override
    public String toString() {
        return super.toString() + String.format(" | Plaka: %s | Toplam Harcama: %.2f TL | Adres: %s",
                birincilPlaka, toplamHarcama, adres);
    }
}