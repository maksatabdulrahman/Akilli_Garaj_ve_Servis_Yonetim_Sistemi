package model;

import exception.GecersizVeriException;
import service.Faturalandirilabilir;
import java.time.LocalDate;

// Kamyonet, panelvan gibi ticari araçların bilgilerini ve fatura hesaplarını tutan sınıf
public class TicariArac extends MotorluArac implements Faturalandirilabilir {

    private double tasimaKapasitesiTon;
    private byte aksSayisi;
    private boolean sogutuculuMu;
    private String kullanimAmaci;

    // Detaylar verilmezse varsayılan değerlerle asıl yapıcıyı çağırır
    public TicariArac(String plaka, String marka, String model, short modelYili, int kilometre,
                      float motorHacmi, char yakitTipi, int beygirGucu, boolean otomatikVitesMi,
                      double tasimaKapasitesiTon) {
        this(0L, plaka, marka, model, modelYili, kilometre, (byte) 4, false,
                AracDurumu.KABUL_EDILDI, LocalDate.now(),
                motorHacmi, yakitTipi, beygirGucu, otomatikVitesMi,
                tasimaKapasitesiTon, (byte) 2, false, "Kargo/Nakliye");
    }

    // Tüm alanları alarak yeni ticari araç oluşturur
    public TicariArac(long takipNo, String plaka, String marka, String model, short modelYili,
                      int kilometre, byte oncelikSeviyesi, boolean garantiliMi,
                      AracDurumu durum, LocalDate kabulTarihi,
                      float motorHacmi, char yakitTipi, int beygirGucu, boolean otomatikVitesMi,
                      double tasimaKapasitesiTon, byte aksSayisi, boolean sogutuculuMu, String kullanimAmaci) {
        super(takipNo, plaka, marka, model, modelYili, kilometre, oncelikSeviyesi, garantiliMi,
                durum, kabulTarihi, motorHacmi, yakitTipi, beygirGucu, otomatikVitesMi);
        setTasimaKapasitesiTon(tasimaKapasitesiTon);
        setAksSayisi(aksSayisi);
        setSogutuculuMu(sogutuculuMu);
        setKullanimAmaci(kullanimAmaci);
    }

    // Araç tipini döner
    @Override
    public String getAracTipi() {
        return "Ticari Araç";
    }

    // Tonaj, aks sayısı, yaş ve yakıt tipine göre temel servis ücretini bulur
    @Override
    public double temelServisUcreti() {
        double tonajEkUcret = tasimaKapasitesiTon * 400.0;
        double aksEkUcret = (aksSayisi - 2) * 350.0;
        double tabanUcret = 2600.0 + tonajEkUcret + aksEkUcret;
        return tabanUcret * yasKatsayisiHesapla() * yakitTipiKatsayisi();
    }

    // Ticari araç için yapılacak kontrol listesini verir
    @Override
    public String motorKontrolListesi() {
        return "Ağır yük süspansiyon/makas kontrolü, havalı fren hattı, aks rulmanları, "
                + (sogutuculuMu ? "frigorifik soğutucu ünite gaz kontrolü" : "kasa bağlantı kontrolü");
    }

    // Motor hacmi ve soğutucuya göre yağ ve filtre maliyetini hesaplar
    @Override
    public double yagVeFiltreMaliyeti() {
        return 2100.0 + (getMotorHacmi() * 300.0) + (sogutuculuMu ? 600.0 : 0.0);
    }

    // Aks sayısı ve soğutucuya göre tahmini bakım süresini (saat) döner
    @Override
    public int tahminiBakimSuresiSaat() {

        int temelSure = 4 + (aksSayisi - 2);

        if (sogutuculuMu) {
            temelSure += 2;
        }
        return temelSure;
    }

    // Servis ve yağ-filtre ücretini toplayıp KDV hariç tutarı verir
    @Override
    public double temelBakimUcretiHesapla() {
        double toplam = temelServisUcreti() + yagVeFiltreMaliyeti();
        // Garantili ticari araçlara %20 indirim uyguluyoruz
        return isGarantiliMi() ? toplam * 0.80 : toplam;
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
        return String.format("FATURA [Ticari Araç - %s] | Tonaj: %.1ft | KDV Hariç: %.2f TL | KDV Dahil: %.2f TL",
                getPlaka(), tasimaKapasitesiTon, kdvHaric, kdvDahil);
    }

    // Taşıma kapasitesini (ton) verir
    public double getTasimaKapasitesiTon() {
        return tasimaKapasitesiTon;
    }

    // 0.5 ile 50.0 ton arasındaysa taşıma kapasitesini atar
    public void setTasimaKapasitesiTon(double tasimaKapasitesiTon) {

        if (tasimaKapasitesiTon < 0.5 || tasimaKapasitesiTon > 50.0) {
            throw new GecersizVeriException("tasimaKapasitesiTon",
                    "Taşıma kapasitesi 0.5 ile 50.0 ton arasında olmalıdır.");
        }
        this.tasimaKapasitesiTon = tasimaKapasitesiTon;
    }

    // Aks sayısını döner
    public byte getAksSayisi() {
        return aksSayisi;
    }

    // 2 ile 6 arasındaysa aks sayısını kaydeder
    public void setAksSayisi(byte aksSayisi) {

        if (aksSayisi < 2 || aksSayisi > 6) {
            throw new GecersizVeriException("aksSayisi", "Aks sayısı 2 ile 6 arasında olmalıdır.");
        }
        this.aksSayisi = aksSayisi;
    }

    // Soğutucu olup olmadığını verir
    public boolean isSogutuculuMu() {
        return sogutuculuMu;
    }

    // Soğutucu durumunu değiştirir
    public void setSogutuculuMu(boolean sogutuculuMu) {
        this.sogutuculuMu = sogutuculuMu;
    }

    // Kullanım amacını döner
    public String getKullanimAmaci() {
        return kullanimAmaci;
    }

    // Boş değilse kenar boşluklarını silip kullanım amacını atar
    public void setKullanimAmaci(String kullanimAmaci) {

        if (kullanimAmaci == null || kullanimAmaci.trim().isEmpty()) {
            throw new GecersizVeriException("kullanimAmaci", "Kullanım amacı boş bırakılamaz.");
        }
        this.kullanimAmaci = kullanimAmaci.trim();
    }

    // Üst sınıf bilgilerine kapasite, aks, soğutucu ve kullanım amacını ekler
    @Override
    public String toString() {
        return "[TİCARİ] " + super.toString() + String.format(" | Kapasite: %.1f ton | %d Aks | Soğutucu: %s | Amaç: %s",
                tasimaKapasitesiTon, aksSayisi, sogutuculuMu ? "Var" : "Yok", kullanimAmaci);
    }
}