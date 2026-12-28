package exception;

// Geçersiz ya da eksik veri girişlerinde kullandığımız hata sınıfı
public class GecersizVeriException extends RuntimeException {

    private final String hataliAlan;

    // Alan adı verilmezse varsayılan değerle asıl yapıcıya yollar
    public GecersizVeriException(String mesaj) {
        this("Bilinmeyen Alan", mesaj);
    }

    // Hatalı alan ve mesaj bilgisiyle hata oluşturur
    public GecersizVeriException(String hataliAlan, String mesaj) {
        super(mesaj);
        this.hataliAlan = hataliAlan;
    }

    // Hatanın hangi alandan çıktığını verir
    public String getHataliAlan() {
        return hataliAlan;
    }
}