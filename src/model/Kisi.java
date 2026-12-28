package model;

import exception.GecersizVeriException;
import java.util.Objects;

// Personel, yönetici ve müşterilerin ortak özelliklerini tutan üst sınıf
public abstract class Kisi {

    private final String kisiId;
    private String ad;
    private String soyad;
    private String telefon;
    private String eposta;

    // E-posta verilmezse varsayılan adresle diğer yapıcıyı çağırır
    protected Kisi(String kisiId, String ad, String soyad, String telefon) {
        this(kisiId, ad, soyad, telefon, "belirtilmedi@akilligaraj.com");
    }

    // Tüm bilgileri doğrulayıp kişi nesnesi oluşturur
    protected Kisi(String kisiId, String ad, String soyad, String telefon, String eposta) {

        if (kisiId == null || kisiId.trim().isEmpty()) {
            throw new GecersizVeriException("kisiId", "Kişi ID boş bırakılamaz.");
        }

        this.kisiId = kisiId.trim().toUpperCase();
        setAd(ad);
        setSoyad(soyad);
        setTelefon(telefon);
        setEposta(eposta);
    }

    // Alt sınıflar kendi rol adını burada döner
    public abstract String getRolAdi();

    // Alt sınıflar yetki özetini burada döner
    public abstract String yetkiOzeti();

    // Ad ve soyadı birleştirip verir
    public String getTamAd() {
        return ad + " " + soyad;
    }

    // Gizlilik için telefonun ortasını yıldızlar
    protected String maskeliTelefon() {

        if (telefon.length() >= 7) {
            return telefon.substring(0, 4) + "***" + telefon.substring(telefon.length() - 3);
        }
        return telefon;
    }

    // Kişi ID'sini verir
    public String getKisiId() {
        return kisiId;
    }

    // Ad bilgisini döner
    public String getAd() {
        return ad;
    }

    // En az 2 karakterse başındaki/sonundaki boşluğu silip atar
    public void setAd(String ad) {

        if (ad == null || ad.trim().length() < 2) {
            throw new GecersizVeriException("ad", "Ad en az 2 karakter olmalıdır.");
        }
        this.ad = ad.trim();
    }

    // Soyad bilgisini döner
    public String getSoyad() {
        return soyad;
    }

    // En az 2 karakterse temizleyip kaydeder
    public void setSoyad(String soyad) {

        if (soyad == null || soyad.trim().length() < 2) {
            throw new GecersizVeriException("soyad", "Soyad en az 2 karakter olmalıdır.");
        }
        this.soyad = soyad.trim();
    }

    // Telefon numarasını verir
    public String getTelefon() {
        return telefon;
    }

    // Boşluk ve tireleri atıp uzunluğu 10-13 arası mı diye bakar
    public void setTelefon(String telefon) {

        if (telefon == null || telefon.trim().isEmpty()) {
            throw new GecersizVeriException("telefon", "Telefon numarası boş olamaz.");
        }
        String temiz = telefon.trim().replace(" ", "").replace("-", "");

        if (temiz.length() < 10 || temiz.length() > 13) {
            throw new GecersizVeriException("telefon", "Telefon numarası 10 ile 13 karakter arasında olmalıdır.");
        }
        this.telefon = temiz;
    }

    // E-posta adresini döner
    public String getEposta() {
        return eposta;
    }

    // İçinde @ ve nokta var mı kontrol edip küçük harfe çevirir
    public void setEposta(String eposta) {

        if (eposta == null || !eposta.contains("@") || eposta.indexOf('.') == -1) {
            throw new GecersizVeriException("eposta", "Geçerli bir e-posta adresi giriniz (ör: ad@site.com).");
        }
        this.eposta = eposta.trim().toLowerCase();
    }

    // ID'leri aynıysa iki kişiyi eşit sayar
    @Override
    public boolean equals(Object o) {

        if (this == o) return true;
        if (!(o instanceof Kisi)) return false;
        Kisi diger = (Kisi) o;
        return Objects.equals(this.kisiId, diger.kisiId);
    }

    // ID üzerinden hash kodu üretir
    @Override
    public int hashCode() {
        return Objects.hash(kisiId);
    }

    // Kişi bilgilerini tek satır özet olarak döndürür
    @Override
    public String toString() {
        return String.format("[%s - %s] %s | Tel: %s | E-posta: %s",
                kisiId, getRolAdi(), getTamAd(), maskeliTelefon(), eposta);
    }
}