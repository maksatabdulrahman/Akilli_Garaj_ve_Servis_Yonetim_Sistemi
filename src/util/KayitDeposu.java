package util;

import model.Arac;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

// Araçları hem liste hem set olarak tutan generic depo
public class KayitDeposu<T extends Arac> {

    private final List<T> kayitListesi;

    // Aynı plakalı aracın tekrar eklenmesini engellemek için tutuyoruz
    private final Set<T> benzersizKume;

    // Boş liste ve küme ile depoyu başlatır
    public KayitDeposu() {
        this.kayitListesi = new ArrayList<>();
        this.benzersizKume = new HashSet<>();
    }

    // Araç zaten yoksa listeye ve kümeye ekler
    public boolean ekle(T eleman) {

        if (eleman == null || benzersizKume.contains(eleman)) {
            return false;
        }
        benzersizKume.add(eleman);
        kayitListesi.add(eleman);
        return true;
    }

    // Aracı hem listeden hem kümeden siler
    public boolean sil(T eleman) {

        if (eleman == null) {
            return false;
        }
        benzersizKume.remove(eleman);
        return kayitListesi.remove(eleman);
    }

    // Verilen indeksteki aracı yenisiyle değiştirir
    public boolean guncelle(int indeks, T yeniDeger) {

        if (yeniDeger == null || indeks < 0 || indeks >= kayitListesi.size()) {
            return false;
        }
        // Liste ile küme uyumlu kalsın diye eski kaydı kümeden çıkarıp yenisini ekliyoruz
        T eski = kayitListesi.get(indeks);
        benzersizKume.remove(eski);
        benzersizKume.add(yeniDeger);
        kayitListesi.set(indeks, yeniDeger);
        return true;
    }

    // Aracın listedeki sırasını döndürür
    public int indeksBul(T eleman) {
        return kayitListesi.indexOf(eleman);
    }

    // Plakadan araç arar, bulamazsa null döner
    public T plakaIleBul(String plaka) {

        if (plaka == null) {
            return null;
        }
        // Boşlukları silip büyük harfe çevirerek karşılaştırıyoruz
        String hedef = plaka.trim().toUpperCase().replace(" ", "");

        for (T arac : kayitListesi) {
            if (arac.getPlaka().equalsIgnoreCase(hedef)) {
                return arac;
            }
        }
        return null;
    }

    // Listeyi plakaya göre sıralar
    public void dogalSirala() {
        Collections.sort(kayitListesi);
    }

    // Gelen Comparator'a göre listeyi sıralar
    public void ozelSirala(Comparator<? super T> karsilastirici) {
        kayitListesi.sort(karsilastirici);
    }

    // Dışarıdan bozulmasın diye listenin kopyasını verir
    public List<T> tumunuGetir() {
        return new ArrayList<>(kayitListesi);
    }

    // Depodaki araç sayısını döndürür
    public int boyut() {
        return kayitListesi.size();
    }

    // Tüm kayıtları sıfırlar
    public void temizle() {
        kayitListesi.clear();
        benzersizKume.clear();
    }

    // Herhangi bir listeyi başlıkla ve numaralı şekilde basar
    public static <E> void listeyiYazdir(List<E> liste, String baslik) {

        System.out.println("\n--- " + baslik + " (" + liste.size() + " kayıt) ---");

        if (liste.isEmpty()) {
            System.out.println("  (Kayıt bulunamadı)");
            return;
        }

        for (int i = 0; i < liste.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + liste.get(i));
        }
    }

    // Verilen şarta uyan ilk elemanı bulup döner
    public static <E> E ilkEsleseniBul(List<E> liste, Predicate<E> kosul) {

        for (E eleman : liste) {
            if (kosul.test(eleman)) {
                return eleman;
            }
        }
        return null;
    }

    // Map içindeki tüm listelerin toplam eleman sayısını verir
    public static <K, V> int icIceHaritaElemanSayisi(Map<K, List<V>> harita) {

        int toplam = 0;

        for (List<V> altListe : harita.values()) {
            if (altListe != null) {
                toplam += altListe.size();
            }
        }
        return toplam;
    }

    // Sayı listesinin elemanlarını toplayıp double döner
    public static double sayisalToplamHesapla(List<? extends Number> sayilar) {

        double toplam = 0.0;

        for (Number sayi : sayilar) {
            if (sayi != null) {
                toplam += sayi.doubleValue();
            }
        }
        return toplam;
    }

    // Herhangi bir listenin eleman sayısını ekrana yazar
    public static void genelListeOzetle(List<?> liste) {
        System.out.println("Liste özeti -> Eleman sayısı: " + (liste == null ? 0 : liste.size()));
    }
}