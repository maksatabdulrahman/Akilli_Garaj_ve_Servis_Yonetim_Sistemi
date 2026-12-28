package model;

import exception.GecersizVeriException;
import java.time.LocalDate;
import java.util.Objects;

// Tüm araçların ortak özellik ve metotlarını tutan üst sınıf
public abstract class Arac implements Comparable<Arac> {

    public static final short MIN_MODEL_YILI = 1950;
    public static final int MAKS_KILOMETRE = 2_000_000;
    private static long takipNoSayaci;
    private static int toplamAracSayisi;

    // Sınıf ilk yüklendiğinde sayaçları başlatır
    static {
        takipNoSayaci = 1000L;
        toplamAracSayisi = 0;
    }

    private final long takipNo;
    private final String plaka;
    private String marka;
    private String model;
    private short modelYili;
    private int kilometre;

    // 1 en düşük, 5 en acil öncelik
    private byte oncelikSeviyesi;
    private boolean garantiliMi;
    private AracDurumu durum;
    private String sonIslemAciklamasi;
    private final LocalDate kabulTarihi;

    // Sadece temel bilgilerle gelirse varsayılan değerlerle asıl yapıcıyı çağırır
    protected Arac(String plaka, String marka, String model, short modelYili, int kilometre) {
        this(0L, plaka, marka, model, modelYili, kilometre, (byte) 3, false, AracDurumu.KABUL_EDILDI, LocalDate.now());
    }

    // Tüm bilgileri kontrol edip yeni araç oluşturur
    protected Arac(long takipNo, String plaka, String marka, String model, short modelYili,
                   int kilometre, byte oncelikSeviyesi, boolean garantiliMi,
                   AracDurumu durum, LocalDate kabulTarihi) {

        if (plaka == null || plaka.trim().isEmpty()) {
            throw new GecersizVeriException("plaka", "Plaka boş bırakılamaz.");
        }
        // Plakadaki boşlukları atıp büyük harfe çeviriyoruz
        String duzenliPlaka = plaka.trim().toUpperCase().replace(" ", "");

        if (duzenliPlaka.length() < 5 || duzenliPlaka.length() > 12) {
            throw new GecersizVeriException("plaka", "Plaka 5 ile 12 karakter arasında olmalıdır.");
        }
        this.plaka = duzenliPlaka;

        // Takip no 0 veya negatifse sıradaki numarayı otomatik atıyoruz
        if (takipNo <= 0) {
            this.takipNo = ++takipNoSayaci;
        }
        else {
            this.takipNo = takipNo;
            takipNoSayaciGuncelle(takipNo);
        }

        this.kabulTarihi = (kabulTarihi != null) ? kabulTarihi : LocalDate.now();
        setMarka(marka);
        setModel(model);
        setModelYili(modelYili);
        setKilometre(kilometre);
        setOncelikSeviyesi(oncelikSeviyesi);
        setGarantiliMi(garantiliMi);
        setDurum(durum);
        this.sonIslemAciklamasi = "Araç servise kabul edildi.";
        toplamAracSayisi++;
    }

    // Alt sınıflar kendi araç tipini burada döner
    public abstract String getAracTipi();

    // Alt sınıflar temel servis ücretini burada hesaplar
    public abstract double temelServisUcreti();

    // Aracın yaşına göre bakım fiyat katsayısını verir
    protected double yasKatsayisiHesapla() {
        int mevcutYil = LocalDate.now().getYear();
        int aracYasi = Math.max(0, mevcutYil - this.modelYili);

        if (aracYasi <= 3) {
            return 1.0;
        }
        else if (aracYasi <= 8) {
            return 1.15;
        }
        else {
            return 1.30;
        }
    }

    // Bir sonraki 15.000 km bakımına kaç km kaldığını hesaplar
    public int sonrakiBakimaKalanKm() {

        int periyot = 15000;
        int kalan = periyot - (this.kilometre % periyot);
        // 0 hariç tam 15.000 katlarındaysa bakım zamanı gelmiş sayıp 0 döndürüyoruz
        return (kalan == periyot && this.kilometre > 0) ? 0 : kalan;
    }

    // Mevcut km'den küçük değilse yeni değeri atar
    public void kilometreGuncelle(int yeniKilometre) {

        if (yeniKilometre < this.kilometre) {
            throw new GecersizVeriException("kilometre",
                    "Yeni kilometre mevcut kilometreden (" + this.kilometre + ") küçük olamaz.");
        }
        setKilometre(yeniKilometre);
    }

    // eklemeMi true ise mevcut km'ye ekler, değilse direkt günceller
    public void kilometreGuncelle(int deger, boolean eklemeMi) {

        if (eklemeMi) {
            if (deger < 0) {
                throw new GecersizVeriException("kilometre", "Eklenecek kilometre negatif olamaz.");
            }
            setKilometre(this.kilometre + deger);
        }
        else {
            kilometreGuncelle(deger);
        }
    }

    // Listelerde göstermek için tek satırlık özet döner
    public String kisaOzet() {
        return String.format("[#%d] %-10s | %-12s | %s %s (%d) | %,d km | %s",
                takipNo, plaka, getAracTipi(), marka, model, modelYili, kilometre, durum.getAciklama());
    }

    // Toplam oluşturulan araç sayısını verir
    public static int getToplamAracSayisi() {
        return toplamAracSayisi;
    }

    // Dosyadan okurken takip numaraları çakışmasın diye sayacı günceller
    public static void takipNoSayaciGuncelle(long yuklenenTakipNo) {

        if (yuklenenTakipNo > takipNoSayaci) {
            takipNoSayaci = yuklenenTakipNo;
        }
    }

    // Takip numarasını döner
    public long getTakipNo() {
        return takipNo;
    }

    // Plakayı verir (alt sınıflar değiştiremesin diye final)
    public final String getPlaka() {
        return plaka;
    }

    // Markayı verir
    public String getMarka() {
        return marka;
    }

    // Boş değilse kenar boşluklarını silip markayı atar
    public void setMarka(String marka) {
        if (marka == null || marka.trim().isEmpty()) {
            throw new GecersizVeriException("marka", "Marka alanı boş bırakılamaz.");
        }
        this.marka = marka.trim();
    }

    // Modeli verir
    public String getModel() {
        return model;
    }

    // Boş değilse temizleyip modeli kaydeder
    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new GecersizVeriException("model", "Model alanı boş bırakılamaz.");
        }
        this.model = model.trim();
    }

    // Model yılını döner
    public short getModelYili() {
        return modelYili;
    }

    // 1950 ile gelecek yıl arasındaysa model yılını atar
    public void setModelYili(short modelYili) {

        // Bir sonraki yılın araçları erken çıkabildiği için +1 ekledik
        int maksYil = LocalDate.now().getYear() + 1;

        if (modelYili < MIN_MODEL_YILI || modelYili > maksYil) {
            throw new GecersizVeriException("modelYili",
                    "Model yılı " + MIN_MODEL_YILI + " ile " + maksYil + " arasında olmalıdır.");
        }
        this.modelYili = modelYili;
    }

    // Kilometreyi verir
    public int getKilometre() {
        return kilometre;
    }

    // 0 ile 2.000.000 arasındaysa kilometreyi kaydeder
    public void setKilometre(int kilometre) {

        if (kilometre < 0 || kilometre > MAKS_KILOMETRE) {
            throw new GecersizVeriException("kilometre",
                    "Kilometre 0 ile " + MAKS_KILOMETRE + " arasında olmalıdır.");
        }
        this.kilometre = kilometre;
    }

    // Öncelik seviyesini döner
    public byte getOncelikSeviyesi() {
        return oncelikSeviyesi;
    }

    // 1-5 arasındaysa öncelik seviyesini atar
    public void setOncelikSeviyesi(byte oncelikSeviyesi) {

        if (oncelikSeviyesi < 1 || oncelikSeviyesi > 5) {
            throw new GecersizVeriException("oncelikSeviyesi", "Öncelik seviyesi 1 ile 5 arasında olmalıdır.");
        }
        this.oncelikSeviyesi = oncelikSeviyesi;
    }

    // Garanti durumunu verir
    public boolean isGarantiliMi() {
        return garantiliMi;
    }

    // Garanti durumunu günceller
    public void setGarantiliMi(boolean garantiliMi) {
        this.garantiliMi = garantiliMi;
    }

    // Güncel servis durumunu döner
    public AracDurumu getDurum() {
        return durum;
    }

    // Null değilse araç durumunu değiştirir
    public void setDurum(AracDurumu durum) {

        if (durum == null) {
            throw new GecersizVeriException("durum", "Araç durumu null olamaz.");
        }
        this.durum = durum;
    }

    // Son işlem notunu verir
    public String getSonIslemAciklamasi() {
        return sonIslemAciklamasi;
    }

    // Boş değilse son işlem açıklamasını kaydeder
    public void setSonIslemAciklamasi(String sonIslemAciklamasi) {

        if (sonIslemAciklamasi == null || sonIslemAciklamasi.trim().isEmpty()) {
            throw new GecersizVeriException("sonIslemAciklamasi", "İşlem açıklaması boş olamaz.");
        }
        this.sonIslemAciklamasi = sonIslemAciklamasi.trim();
    }

    // Servise kabul tarihini döner
    public LocalDate getKabulTarihi() {
        return kabulTarihi;
    }

    // Plakaya göre alfabetik sıralama yapar
    @Override
    public int compareTo(Arac diger) {
        return this.plaka.compareTo(diger.plaka);
    }

    // Plakaları aynıysa iki aracı eşit sayar
    @Override
    public boolean equals(Object o) {

        if (this == o) return true;
        if (!(o instanceof Arac)) return false;
        Arac diger = (Arac) o;
        return Objects.equals(this.plaka, diger.plaka);
    }

    // Plaka üzerinden hash kodu üretir
    @Override
    public int hashCode() {
        return Objects.hash(plaka);
    }

    // Aracın tüm bilgilerini tek satır metin olarak döner
    @Override
    public String toString() {
        String garantiMetni = garantiliMi ? "Evet" : "Hayır";
        return String.format("TakipNo: %d | Plaka: %s | %s %s (%d) | %,d km | Öncelik: %d | Garanti: %s | Durum: %s | Kabul: %s",
                takipNo, plaka, marka, model, modelYili, kilometre, oncelikSeviyesi, garantiMetni,
                durum.getAciklama(), kabulTarihi);
    }
}