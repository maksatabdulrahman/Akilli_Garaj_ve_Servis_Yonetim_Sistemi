package model;

import exception.GecersizVeriException;
import service.BakimYapilabilir;
import service.Faturalandirilabilir;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Araca yapılan bakım işlemlerini ve fatura bilgilerini tutan sınıf
public class BakimKaydi implements BakimYapilabilir, Faturalandirilabilir {

    public static final DateTimeFormatter TARIH_SAAT_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static long kayitNoSayaci = 5000L;
    private static int toplamKayitSayisi = 0;
    private final long kayitNo;
    private final String aracPlaka;
    private String islemTuru;
    private String aciklama;
    private String sorumluPersonel;
    private double parcaUcreti;
    private double iscilikUcreti;
    private LocalDateTime islemTarihi;
    private LocalDate sonrakiBakimTarihi;
    private boolean tamamlandiMi;

    // Yeni bakım kaydı açar, sonraki bakımı 180 gün sonraya atar
    public BakimKaydi(String aracPlaka, String islemTuru, String aciklama,
                      String sorumluPersonel, double parcaUcreti, double iscilikUcreti) {
        this(0L, aracPlaka, islemTuru, aciklama, sorumluPersonel,
                parcaUcreti, iscilikUcreti, LocalDateTime.now(),
                LocalDate.now().plusDays(180), false);
    }

    // Tüm alanları alarak (dosyadan okuma vb.) bakım kaydı oluşturur
    public BakimKaydi(long kayitNo, String aracPlaka, String islemTuru, String aciklama,
                      String sorumluPersonel, double parcaUcreti, double iscilikUcreti,
                      LocalDateTime islemTarihi, LocalDate sonrakiBakimTarihi, boolean tamamlandiMi) {

        if (aracPlaka == null || aracPlaka.trim().isEmpty()) {
            throw new GecersizVeriException("aracPlaka", "Araç plakası boş olamaz.");
        }

        // Plakadaki boşlukları silip büyük harfe çeviriyoruz
        this.aracPlaka = aracPlaka.trim().toUpperCase().replace(" ", "");

        // Kayıt no 0 veya küçük gelirse sıradaki numarayı otomatik veriyoruz
        if (kayitNo <= 0) {
            this.kayitNo = ++kayitNoSayaci;
        }
        else {
            this.kayitNo = kayitNo;
            kayitSayaciGuncelle(kayitNo);
        }

        setIslemTuru(islemTuru);
        setAciklama(aciklama);
        setSorumluPersonel(sorumluPersonel);
        setParcaUcreti(parcaUcreti);
        setIscilikUcreti(iscilikUcreti);
        setIslemTarihi(islemTarihi != null ? islemTarihi : LocalDateTime.now());
        setSonrakiBakimTarihi(sonrakiBakimTarihi != null ? sonrakiBakimTarihi : LocalDate.now().plusDays(180));
        setTamamlandiMi(tamamlandiMi);
        toplamKayitSayisi++;
    }

    // Sonraki bakım tarihi bugünden önce mi diye bakar
    public boolean bakimGeciktiMi() {
        return sonrakiBakimTarihi.isBefore(LocalDate.now());
    }

    // Verilen gün sayısına göre sonraki bakım tarihini ileri/geri alır
    public void sonrakiBakimiErteleVeyaOneCek(int gunFarki) {

        if (gunFarki >= 0) {
            this.sonrakiBakimTarihi = this.sonrakiBakimTarihi.plusDays(gunFarki);
        }
        else {
            this.sonrakiBakimTarihi = this.sonrakiBakimTarihi.minusDays(Math.abs(gunFarki));
        }
    }

    // Toplam oluşturulan bakım kaydı sayısını verir
    public static int getToplamKayitSayisi() {
        return toplamKayitSayisi;
    }

    // Dosyadan okurken kayıt numaraları çakışmasın diye sayacı günceller
    public static void kayitSayaciGuncelle(long yuklenenNo) {

        if (yuklenenNo > kayitNoSayaci) {
            kayitNoSayaci = yuklenenNo;
        }
    }

    // Bakımı başlatır, yeni açıklamayı kaydeder
    @Override
    public void bakimBaslat(String islemAciklamasi) {
        setAciklama(islemAciklamasi);
        this.tamamlandiMi = false;
    }

    // Bakımı bitti olarak işaretler
    @Override
    public void bakimTamamla() {
        this.tamamlandiMi = true;
    }

    // Bakımın güncel durumunu metin olarak döner
    @Override
    public String bakimDurumuGetir() {
        return tamamlandiMi ? "Tamamlandı" : "İşlem Devam Ediyor";
    }

    // İşçilik ücretine göre tahmini bakım süresini (saat) verir
    @Override
    public int tahminiBakimSuresiSaat() {
        return (iscilikUcreti >= 2000.0) ? 5 : 2;
    }

    // Parça ve işçiliği toplayıp KDV hariç tutarı bulur
    @Override
    public double temelBakimUcretiHesapla() {
        return parcaUcreti + iscilikUcreti;
    }

    // Ara toplama KDV ekleyip net tutarı hesaplar
    @Override
    public double kdvDahilTutarHesapla() {
        double araToplam = temelBakimUcretiHesapla();
        return araToplam + (araToplam * KDV_ORANI);
    }

    // Ekrana basılacak tek satırlık fatura özetini hazırlar
    @Override
    public String faturaOzetiOlustur() {
        return String.format("Kayıt #%d [%s] | Parça: %.2f TL + İşçilik: %.2f TL | KDV Dahil: %.2f TL",
                kayitNo, aracPlaka, parcaUcreti, iscilikUcreti, kdvDahilTutarHesapla());
    }

    // Kayıt numarasını verir
    public long getKayitNo() {
        return kayitNo;
    }

    // Araç plakasını döner
    public String getAracPlaka() {
        return aracPlaka;
    }

    // İşlem türünü verir
    public String getIslemTuru() {
        return islemTuru;
    }

    // Boş değilse kenar boşluklarını silip işlem türünü atar
    public void setIslemTuru(String islemTuru) {

        if (islemTuru == null || islemTuru.trim().isEmpty()) {
            throw new GecersizVeriException("islemTuru", "İşlem türü boş bırakılamaz.");
        }
        this.islemTuru = islemTuru.trim();
    }

    // İşlem açıklamasını döner
    public String getAciklama() {
        return aciklama;
    }

    // Boş değilse temizleyip açıklamayı kaydeder
    public void setAciklama(String aciklama) {

        if (aciklama == null || aciklama.trim().isEmpty()) {
            throw new GecersizVeriException("aciklama", "Bakım açıklaması boş bırakılamaz.");
        }
        this.aciklama = aciklama.trim();
    }

    // Sorumlu personel adını verir
    public String getSorumluPersonel() {
        return sorumluPersonel;
    }

    // Boş değilse temizleyip personel adını atar
    public void setSorumluPersonel(String sorumluPersonel) {

        if (sorumluPersonel == null || sorumluPersonel.trim().isEmpty()) {
            throw new GecersizVeriException("sorumluPersonel", "Sorumlu personel boş bırakılamaz.");
        }
        this.sorumluPersonel = sorumluPersonel.trim();
    }

    // Parça ücretini döner
    public double getParcaUcreti() {
        return parcaUcreti;
    }

    // 0 ile 500.000 TL arasındaysa parça ücretini kaydeder
    public void setParcaUcreti(double parcaUcreti) {

        if (parcaUcreti < 0 || parcaUcreti > 500_000) {
            throw new GecersizVeriException("parcaUcreti", "Parça ücreti 0 ile 500.000 TL arasında olmalıdır.");
        }
        this.parcaUcreti = parcaUcreti;
    }

    // İşçilik ücretini verir
    public double getIscilikUcreti() {
        return iscilikUcreti;
    }

    // 0 ile 200.000 TL arasındaysa işçilik ücretini atar
    public void setIscilikUcreti(double iscilikUcreti) {

        if (iscilikUcreti < 0 || iscilikUcreti > 200_000) {
            throw new GecersizVeriException("iscilikUcreti", "İşçilik ücreti 0 ile 200.000 TL arasında olmalıdır.");
        }
        this.iscilikUcreti = iscilikUcreti;
    }

    // İşlem tarih ve saatini döner
    public LocalDateTime getIslemTarihi() {
        return islemTarihi;
    }

    // Null değilse işlem tarihini atar
    public void setIslemTarihi(LocalDateTime islemTarihi) {

        if (islemTarihi == null) {
            throw new GecersizVeriException("islemTarihi", "İşlem tarihi null olamaz.");
        }
        this.islemTarihi = islemTarihi;
    }

    // Sonraki bakım tarihini verir
    public LocalDate getSonrakiBakimTarihi() {
        return sonrakiBakimTarihi;
    }

    // Null değilse sonraki bakım tarihini atar
    public void setSonrakiBakimTarihi(LocalDate sonrakiBakimTarihi) {

        if (sonrakiBakimTarihi == null) {
            throw new GecersizVeriException("sonrakiBakimTarihi", "Sonraki bakım tarihi null olamaz.");
        }
        this.sonrakiBakimTarihi = sonrakiBakimTarihi;
    }

    // Bakımın bitip bitmediğini döner
    public boolean isTamamlandiMi() {
        return tamamlandiMi;
    }

    // Bakım durumunu değiştirir
    public void setTamamlandiMi(boolean tamamlandiMi) {
        this.tamamlandiMi = tamamlandiMi;
    }

    // Bakım kaydının tüm detaylarını tek satır metin olarak döner
    @Override
    public String toString() {
        String gecikmeNotu = bakimGeciktiMi() ? " [GECİKMİŞ!]" : "";
        return String.format("[Kayıt #%d] %s | %s: %s | Personel: %s | Tutar (KDV Dahil): %.2f TL | Tarih: %s | Sonraki Bakım: %s%s | %s",
                kayitNo, aracPlaka, islemTuru, aciklama, sorumluPersonel,
                kdvDahilTutarHesapla(),
                islemTarihi.format(TARIH_SAAT_FORMATI),
                sonrakiBakimTarihi.format(TARIH_FORMATI),
                gecikmeNotu,
                bakimDurumuGetir());
    }
}