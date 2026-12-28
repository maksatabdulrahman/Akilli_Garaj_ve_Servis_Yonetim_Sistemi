package exception;

// Garaj dolduğunda veya boş lift yoksa fırlatılan hata
public class ServisKapasiteException extends Exception {

    private final int mevcutDoluluk;

    private final int maksKapasite;

    // Sadece mesajla hata üretir, sayılar 0 kalır
    public ServisKapasiteException(String mesaj) {
        super(mesaj);
        this.mevcutDoluluk = 0;
        this.maksKapasite = 0;
    }

    // Doluluk ve kapasite bilgisini de mesaja ekler
    public ServisKapasiteException(String mesaj, int mevcutDoluluk, int maksKapasite) {
        super(mesaj + " (Doluluk: " + mevcutDoluluk + "/" + maksKapasite + ")");
        this.mevcutDoluluk = mevcutDoluluk;
        this.maksKapasite = maksKapasite;
    }

    // O anki araç sayısı
    public int getMevcutDoluluk() {
        return mevcutDoluluk;
    }

    // Garajın alabileceği en fazla araç sayısı
    public int getMaksKapasite() {
        return maksKapasite;
    }
}