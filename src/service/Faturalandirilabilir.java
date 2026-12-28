package service;

// Ücret hesaplanan ve fatura kesilen sınıfların arayüzü
public interface Faturalandirilabilir {

    float KDV_ORANI = 0.20f;

    // KDV hariç bakım tutarını hesaplar
    double temelBakimUcretiHesapla();

    // KDV dahil toplam tutarı döner
    double kdvDahilTutarHesapla();

    // Fatura özetini metin olarak hazırlar
    String faturaOzetiOlustur();
}