package util;

import model.Arac;
import model.AracDurumu;
import model.BakimKaydi;
import model.Otomobil;
import model.TicariArac;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Araç, bakım ve yedek raporlarını dosyalara kaydedip okuduğumuz sınıf
public class DosyaIslemleri {

    public static final String VERI_KLASORU = "data";
    public static final String ARAC_DOSYA_YOLU = VERI_KLASORU + File.separator + "araclar.txt";
    public static final String BAKIM_DOSYA_YOLU = VERI_KLASORU + File.separator + "bakimlar.txt";
    public static final String YEDEK_RAPOR_YOLU = VERI_KLASORU + File.separator + "otomatik_yedek_rapor.txt";

    // data klasörü yoksa oluşturur
    private static void klasoruHazirla() {

        File klasor = new File(VERI_KLASORU);

        if (!klasor.exists()) {
            klasor.mkdirs();
        }
    }

    // Ayraç (|) ve alt satır karakterleri dosyayı bozmasın diye temizler
    private static String guvenliMetin(String metin) {
        return (metin == null) ? "" : metin.replace("|", "-").replace("\n", " ").trim();
    }

    // Araç listesini | ile ayırarak dosyaya yazar
    public static void araclariKaydet(List<Arac> araclar) throws IOException {

        klasoruHazirla();

        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(ARAC_DOSYA_YOLU))) {
            for (Arac arac : araclar) {
                StringBuilder satir = new StringBuilder();

                // Araç türüne göre kendi özel alanlarını da satıra ekliyoruz
                if (arac instanceof Otomobil) {
                    Otomobil oto = (Otomobil) arac;
                    satir.append("OTOMOBIL|")
                            .append(oto.getTakipNo()).append("|")
                            .append(oto.getPlaka()).append("|")
                            .append(guvenliMetin(oto.getMarka())).append("|")
                            .append(guvenliMetin(oto.getModel())).append("|")
                            .append(oto.getModelYili()).append("|")
                            .append(oto.getKilometre()).append("|")
                            .append(oto.getOncelikSeviyesi()).append("|")
                            .append(oto.isGarantiliMi()).append("|")
                            .append(oto.getDurum().name()).append("|")
                            .append(oto.getKabulTarihi().toString()).append("|")
                            .append(oto.getMotorHacmi()).append("|")
                            .append(oto.getYakitTipi()).append("|")
                            .append(oto.getBeygirGucu()).append("|")
                            .append(oto.isOtomatikVitesMi()).append("|")
                            .append(oto.getKapiSayisi()).append("|")
                            .append(guvenliMetin(oto.getKasaTipi())).append("|")
                            .append(oto.getBagajHacmiLitre()).append("|")
                            .append(oto.isSunroofVarMi()).append("|")
                            .append(guvenliMetin(oto.getSonIslemAciklamasi()));
                }
                else if (arac instanceof TicariArac) {
                    TicariArac ticari = (TicariArac) arac;
                    satir.append("TICARI|")
                            .append(ticari.getTakipNo()).append("|")
                            .append(ticari.getPlaka()).append("|")
                            .append(guvenliMetin(ticari.getMarka())).append("|")
                            .append(guvenliMetin(ticari.getModel())).append("|")
                            .append(ticari.getModelYili()).append("|")
                            .append(ticari.getKilometre()).append("|")
                            .append(ticari.getOncelikSeviyesi()).append("|")
                            .append(ticari.isGarantiliMi()).append("|")
                            .append(ticari.getDurum().name()).append("|")
                            .append(ticari.getKabulTarihi().toString()).append("|")
                            .append(ticari.getMotorHacmi()).append("|")
                            .append(ticari.getYakitTipi()).append("|")
                            .append(ticari.getBeygirGucu()).append("|")
                            .append(ticari.isOtomatikVitesMi()).append("|")
                            .append(ticari.getTasimaKapasitesiTon()).append("|")
                            .append(ticari.getAksSayisi()).append("|")
                            .append(ticari.isSogutuculuMu()).append("|")
                            .append(guvenliMetin(ticari.getKullanimAmaci())).append("|")
                            .append(guvenliMetin(ticari.getSonIslemAciklamasi()));
                }
                else {
                    continue;
                }

                yazici.write(satir.toString());
                yazici.newLine();
            }
        }
    }

    // araclar.txt dosyasını okuyup listeye çevirir
    public static List<Arac> araclariYukle() {

        List<Arac> yuklenenler = new ArrayList<>();
        File dosya = new File(ARAC_DOSYA_YOLU);

        if (!dosya.exists()) {
            return yuklenenler;
        }

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
            String satir;
            int satirNo = 0;

            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;

                if (satir.trim().isEmpty()) {
                    continue;
                }

                // Tek bir satır bozuksa tüm okuma patlamasın diye ayrı try-catch açtık
                try {
                    String[] p = satir.split("\\|");

                    if (p.length < 20) {
                        continue;
                    }

                    String tip = p[0];
                    long takipNo = Long.parseLong(p[1]);
                    String plaka = p[2];
                    String marka = p[3];
                    String model = p[4];
                    short modelYili = Short.parseShort(p[5]);
                    int km = Integer.parseInt(p[6]);
                    byte oncelik = Byte.parseByte(p[7]);
                    boolean garanti = Boolean.parseBoolean(p[8]);
                    AracDurumu durum = AracDurumu.metindenBul(p[9]);
                    LocalDate kabulTarihi = LocalDate.parse(p[10]);
                    float motorHacmi = Float.parseFloat(p[11]);
                    char yakit = p[12].charAt(0);
                    int beygir = Integer.parseInt(p[13]);
                    boolean otomatik = Boolean.parseBoolean(p[14]);
                    String sonIslem = p[19];

                    Arac arac;
                    if (tip.equals("OTOMOBIL")) {
                        byte kapi = Byte.parseByte(p[15]);
                        String kasa = p[16];
                        int bagaj = Integer.parseInt(p[17]);
                        boolean sunroof = Boolean.parseBoolean(p[18]);
                        arac = new Otomobil(takipNo, plaka, marka, model, modelYili, km, oncelik,
                                garanti, durum, kabulTarihi, motorHacmi, yakit, beygir, otomatik,
                                kapi, kasa, bagaj, sunroof);
                    }
                    else if (tip.equals("TICARI")) {
                        double tonaj = Double.parseDouble(p[15]);
                        byte aks = Byte.parseByte(p[16]);
                        boolean sogutucu = Boolean.parseBoolean(p[17]);
                        String amac = p[18];
                        arac = new TicariArac(takipNo, plaka, marka, model, modelYili, km, oncelik,
                                garanti, durum, kabulTarihi, motorHacmi, yakit, beygir, otomatik,
                                tonaj, aks, sogutucu, amac);
                    }
                    else {
                        continue;
                    }
                    arac.setSonIslemAciklamasi(sonIslem);
                    yuklenenler.add(arac);
                }
                catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    GirdiYardimcisi.uyariYaz("araclar.txt satır " + satirNo + " bozuk olduğu için atlandı: " + e.getMessage());
                }
                catch (Exception e) {
                    GirdiYardimcisi.uyariYaz("araclar.txt satır " + satirNo + " okunamadı: " + e.getMessage());
                }
            }
        }
        catch (IOException e) {
            GirdiYardimcisi.hataYaz("Araç dosyası okunurken hata çıktı: " + e.getMessage());
        }
        return yuklenenler;
    }

    // Bakım kayıtlarını dosyaya kaydeder
    public static void bakimlariKaydet(Map<Arac, List<BakimKaydi>> bakimHaritasi) throws IOException {
        klasoruHazirla();
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(BAKIM_DOSYA_YOLU))) {
            for (Map.Entry<Arac, List<BakimKaydi>> giris : bakimHaritasi.entrySet()) {
                for (BakimKaydi kayit : giris.getValue()) {

                    String satir = kayit.getKayitNo() + "|"
                            + kayit.getAracPlaka() + "|"
                            + guvenliMetin(kayit.getIslemTuru()) + "|"
                            + guvenliMetin(kayit.getAciklama()) + "|"
                            + guvenliMetin(kayit.getSorumluPersonel()) + "|"
                            + kayit.getParcaUcreti() + "|"
                            + kayit.getIscilikUcreti() + "|"
                            + kayit.getIslemTarihi().toString() + "|"
                            + kayit.getSonrakiBakimTarihi().toString() + "|"
                            + kayit.isTamamlandiMi();
                    yazici.write(satir);
                    yazici.newLine();
                }
            }
        }
    }

    // bakimlar.txt dosyasını Scanner ile okuyup döndürür
    public static List<BakimKaydi> bakimlariYukle() {

        List<BakimKaydi> kayitlar = new ArrayList<>();
        File dosya = new File(BAKIM_DOSYA_YOLU);

        if (!dosya.exists()) {
            return kayitlar;
        }

        Scanner dosyaTarayici = null;

        try {
            dosyaTarayici = new Scanner(dosya);
            while (dosyaTarayici.hasNextLine()) {
                String satir = dosyaTarayici.nextLine().trim();
                if (satir.isEmpty()) {
                    continue;
                }

                // Hatalı veya eksik satır olursa sadece o satırı atlayıp devam ediyoruz
                try {
                    String[] p = satir.split("\\|");
                    if (p.length < 10) {
                        continue;
                    }

                    long kayitNo = Long.parseLong(p[0]);
                    String plaka = p[1];
                    String tur = p[2];
                    String aciklama = p[3];
                    String personel = p[4];
                    double parca = Double.parseDouble(p[5]);
                    double iscilik = Double.parseDouble(p[6]);
                    LocalDateTime islemTarihi = LocalDateTime.parse(p[7]);
                    LocalDate sonrakiTarih = LocalDate.parse(p[8]);
                    boolean tamamlandi = Boolean.parseBoolean(p[9]);

                    kayitlar.add(new BakimKaydi(kayitNo, plaka, tur, aciklama, personel,
                            parca, iscilik, islemTarihi, sonrakiTarih, tamamlandi));
                }
                catch (NumberFormatException e) {
                    GirdiYardimcisi.uyariYaz("bakimlar.txt içinde hatalı sayısal satır atlandı: " + e.getMessage());
                }
                catch (Exception e) {
                    GirdiYardimcisi.uyariYaz("bakimlar.txt içindeki bir satır okunamadı: " + e.getMessage());
                }
            }
        }
        catch (FileNotFoundException e) {
            GirdiYardimcisi.uyariYaz("Bakım dosyası henüz oluşturulmamış: " + e.getMessage());
        }
        finally {
            // Hata çıksa bile açık kalan Scanner'ı kapatıyoruz
            if (dosyaTarayici != null) {
                dosyaTarayici.close();
            }
        }
        return kayitlar;
    }

    // Otomatik yedek raporunu dosyaya yazar
    public static void yedekRaporYaz(String raporIcerigi) throws IOException {

        klasoruHazirla();

        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(YEDEK_RAPOR_YOLU))) {
            yazici.write(raporIcerigi);
        }
    }
}