package service;

import model.Arac;
import util.GirdiYardimcisi;
import java.util.List;

// Servis ekibinin araçları sırayla kontrol etmesini simüle eder
public class ServisSimulasyonGorevi implements Runnable {

    private final String ekipAdi;
    private final int bolumIndex;
    private final GarajYonetimi garajYonetimi;
    private final List<Arac> araclar;

    // Ekip adı, bölüm ve bakılacak araç listesini alır
    public ServisSimulasyonGorevi(String ekipAdi, int bolumIndex,
                                  GarajYonetimi garajYonetimi, List<Arac> araclar) {
        this.ekipAdi = ekipAdi;
        this.bolumIndex = bolumIndex;
        this.garajYonetimi = garajYonetimi;
        this.araclar = araclar;
    }

    // Araçları sırayla kontrol edip ilgili bölümde lifte alır
    @Override
    public void run() {

        for (Arac arac : araclar) {
            try {
                // Kontrol süresi için kısa beklemeyi sağlıyor
                Thread.sleep(350);
                garajYonetimi.esZamanliServisKontrolu(arac, bolumIndex, ekipAdi);
            }
            catch (InterruptedException e) {
                // Kesinti olursa durumu koruyup döngüden çık
                Thread.currentThread().interrupt();
                GirdiYardimcisi.uyariYaz("[" + ekipAdi + "] Simülasyon görevi durduruldu.");
                break;
            }
        }
    }
}