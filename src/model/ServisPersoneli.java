package model;

import exception.GecersizVeriException;

// Teknisyen ve yöneticilerin bilgilerini tutan personel sınıfı
public class ServisPersoneli extends Kisi {

    private String uzmanlikAlani;
    private byte deneyimYili;
    private double saatlikUcret;
    private boolean yoneticiMi;

    // Eksik alanları varsayılan değerlerle doldurup asıl yapıcıya yollar
    public ServisPersoneli(String kisiId, String ad, String soyad, String telefon,
                           String uzmanlikAlani, byte deneyimYili) {
        this(kisiId, ad, soyad, telefon, "personel@akilligaraj.com",
                uzmanlikAlani, deneyimYili, 350.0, false);
    }

    // Tüm bilgileri alarak personel veya yönetici oluşturur
    public ServisPersoneli(String kisiId, String ad, String soyad, String telefon, String eposta,
                           String uzmanlikAlani, byte deneyimYili, double saatlikUcret, boolean yoneticiMi) {
        super(kisiId, ad, soyad, telefon, eposta);
        setUzmanlikAlani(uzmanlikAlani);
        setDeneyimYili(deneyimYili);
        setSaatlikUcret(saatlikUcret);
        setYoneticiMi(yoneticiMi);
    }

    // Yöneticiyse Dükkan Yöneticisi, değilse Servis Personeli döner
    @Override
    public String getRolAdi() {
        return yoneticiMi ? "Dükkan Yöneticisi" : "Servis Personeli";
    }

    // Yönetici olup olmamasına göre yetkilerini yazar
    @Override
    public String yetkiOzeti() {
        return yoneticiMi
                ? "Tüm araç kabul, fiyatlandırma, raporlama, yedekleme ve personel yönetimi"
                : "Araç kabul, bakım durumu güncelleme ve lift kontrolü";
    }

    // Çalışma saati ile saatlik ücreti çarpıp işçiliği bulur
    public double iscilikHesapla(int saat) {

        if (saat <= 0) {
            throw new GecersizVeriException("saat", "Çalışma saati 0'dan büyük olmalıdır.");
        }
        return saat * saatlikUcret;
    }

    // Uzmanlık alanını döndürür
    public String getUzmanlikAlani() {
        return uzmanlikAlani;
    }

    // Uzmanlık alanı boş değilse kenar boşluklarını silip atar
    public void setUzmanlikAlani(String uzmanlikAlani) {

        if (uzmanlikAlani == null || uzmanlikAlani.trim().isEmpty()) {
            throw new GecersizVeriException("uzmanlikAlani", "Uzmanlık alanı boş bırakılamaz.");
        }
        this.uzmanlikAlani = uzmanlikAlani.trim();
    }

    // Deneyim yılını döndürür
    public byte getDeneyimYili() {
        return deneyimYili;
    }

    // Deneyim yılını 0 ile 50 arasında kontrol edip atar
    public void setDeneyimYili(byte deneyimYili) {

        if (deneyimYili < 0 || deneyimYili > 50) {
            throw new GecersizVeriException("deneyimYili", "Deneyim yılı 0 ile 50 arasında olmalıdır.");
        }
        this.deneyimYili = deneyimYili;
    }

    // Saatlik ücreti verir
    public double getSaatlikUcret() {
        return saatlikUcret;
    }

    // 0'dan büyük ve en fazla 10.000 TL ise saatlik ücreti atar
    public void setSaatlikUcret(double saatlikUcret) {

        if (saatlikUcret <= 0 || saatlikUcret > 10_000) {
            throw new GecersizVeriException("saatlikUcret", "Saatlik ücret 0 ile 10.000 TL arasında olmalıdır.");
        }
        this.saatlikUcret = saatlikUcret;
    }

    // Yönetici olup olmadığını döner
    public boolean isYoneticiMi() {
        return yoneticiMi;
    }

    // Yönetici yetkisini değiştirir
    public void setYoneticiMi(boolean yoneticiMi) {
        this.yoneticiMi = yoneticiMi;
    }

    // Üst sınıf bilgilerine uzmanlık, deneyim ve saatlik ücreti ekler
    @Override
    public String toString() {
        return super.toString() + String.format(" | Uzmanlık: %s | Deneyim: %d yıl | Saatlik: %.2f TL",
                uzmanlikAlani, deneyimYili, saatlikUcret);
    }
}