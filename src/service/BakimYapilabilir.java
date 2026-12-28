package service;

// Bakıma alınabilen sınıfların ortak arayüzü
public interface BakimYapilabilir {

    // Bakımı başlatır, işlem açıklamasını kaydeder
    void bakimBaslat(String islemAciklamasi);

    // Bakımı bitti olarak işaretler
    void bakimTamamla();

    // Şu anki bakım durumunu metin olarak döner
    String bakimDurumuGetir();

    // Tahmini bakım süresini saat cinsinden verir
    int tahminiBakimSuresiSaat();
}