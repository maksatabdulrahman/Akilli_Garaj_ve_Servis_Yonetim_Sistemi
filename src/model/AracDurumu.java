package model;

// Araçların serviste alabileceği durumlar
public enum AracDurumu {
    KABUL_EDILDI("Kabul Edildi"),
    BAKIMDA("Bakımda"),
    PARCA_BEKLIYOR("Parça Bekliyor"),
    HAZIR("Teslime Hazır"),
    TESLIM_EDILDI("Teslim Edildi");

    private final String aciklama;

    // Ekranda gösterilecek Türkçe açıklamayı atar
    AracDurumu(String aciklama) {
        this.aciklama = aciklama;
    }

    // Durumun Türkçe karşılığını verir
    public String getAciklama() {
        return aciklama;
    }

    // Gelen metne uyan durumu bulur, yoksa KABUL_EDILDI döner
    public static AracDurumu metindenBul(String metin) {

        if (metin == null) {
            return KABUL_EDILDI;
        }
        // Enum adı veya açıklama ile eşleşiyor mu diye bakar
        for (AracDurumu d : values()) {

            if (d.name().equalsIgnoreCase(metin.trim()) || d.aciklama.equalsIgnoreCase(metin.trim())) {
                return d;
            }
        }
        return KABUL_EDILDI;
    }
}