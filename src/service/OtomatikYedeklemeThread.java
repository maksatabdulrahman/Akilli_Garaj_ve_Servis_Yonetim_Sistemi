package service;

import util.DosyaIslemleri;
import util.GirdiYardimcisi;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Arka planda verileri yedekleyip özet rapor yazan thread
public class OtomatikYedeklemeThread extends Thread {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private final GarajYonetimi garajYonetimi;

    // Thread adını verip garaj referansını alır
    public OtomatikYedeklemeThread(GarajYonetimi garajYonetimi) {
        super("Otomatik-Yedekleme-Thread");
        this.garajYonetimi = garajYonetimi;
    }

    // Kayıtları alır ve tarihli yedek raporunu dosyaya yazar
    @Override
    public void run() {

        System.out.println("  [" + getName() + "] Yedekleme ve rapor oluşturma başladı...");

        try {
            // Yedekleme simülasyonu için yarım saniye beklemeyi sağlar
            Thread.sleep(500);
            garajYonetimi.verileriKaydet();

            String rapor = "=== AKILLI GARAJ OTOMATİK YEDEK RAPORU ===\n"
                    + "Oluşturulma Zamanı: " + LocalDateTime.now().format(FORMAT) + "\n"
                    + garajYonetimi.ozetRaporOlustur().toString() + "\n\n"
                    + garajYonetimi.liftHaritasiGetir();

            DosyaIslemleri.yedekRaporYaz(rapor);
            GirdiYardimcisi.basariYaz("[" + getName() + "] Veriler yedeklendi ve rapor yazıldı -> "
                    + DosyaIslemleri.YEDEK_RAPOR_YOLU);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            GirdiYardimcisi.uyariYaz("[" + getName() + "] Yedekleme işlemi kesintiye uğradı.");
        }
        catch (IOException e) {
            GirdiYardimcisi.hataYaz("[" + getName() + "] Rapor dosyası yazılamadı: " + e.getMessage());
        }
    }
}