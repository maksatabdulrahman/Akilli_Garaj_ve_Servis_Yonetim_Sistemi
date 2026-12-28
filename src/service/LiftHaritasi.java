package service;

// Servis bölümlerini ve lift doluluklarını 2D dizide tutar
class LiftHaritasi {

    static final String[] BOLUM_ADLARI = {"Mekanik Bölümü", "Elektrik Bölümü", "Kaporta & Boya"};
    static final int BOLUM_BASINA_LIFT = 4;
    private static final String BOS_PERON = "BOŞ";

    // Satırlar bölümleri, sütunlar ise o bölümdeki liftleri tutuyor
    private final String[][] liftMatrisi;

    // Açılışta bütün liftleri boş işaretler
    LiftHaritasi() {

        this.liftMatrisi = new String[BOLUM_ADLARI.length][BOLUM_BASINA_LIFT];

        for (int bolum = 0; bolum < liftMatrisi.length; bolum++) {
            for (int lift = 0; lift < liftMatrisi[bolum].length; lift++) {
                liftMatrisi[bolum][lift] = BOS_PERON;
            }
        }
    }

    // İstenen bölümde boş lift varsa aracı koyar
    synchronized String liftTahsisEt(String plaka, int bolumIndex) {

        if (bolumIndex < 0 || bolumIndex >= liftMatrisi.length) {
            return null;
        }
        // Araç zaten başka bir liftteyse tekrar yerleştirmeden mevcut yerini döndürüyoruz
        String mevcut = aracKonumuBul(plaka);

        if (mevcut != null) {
            return mevcut;
        }

        for (int lift = 0; lift < liftMatrisi[bolumIndex].length; lift++) {
            if (liftMatrisi[bolumIndex][lift].equals(BOS_PERON)) {
                liftMatrisi[bolumIndex][lift] = plaka;
                return BOLUM_ADLARI[bolumIndex] + " - Lift " + (lift + 1);
            }
        }
        return null;
    }

    // Bölümleri gezip bulduğu ilk boş lifte aracı yerleştirir
    synchronized String ilkBosLifteYerlestir(String plaka) {
        String mevcut = aracKonumuBul(plaka);
        if (mevcut != null) {
            return mevcut;
        }

        for (int b = 0; b < liftMatrisi.length; b++) {
            for (int l = 0; l < liftMatrisi[b].length; l++) {
                if (!liftMatrisi[b][l].equals(BOS_PERON)) {
                    continue;
                }
                liftMatrisi[b][l] = plaka;
                return BOLUM_ADLARI[b] + " - Lift " + (l + 1);
            }
        }
        return null;
    }

    // Aracı bulunduğu liftten silip yeri boşaltır
    synchronized boolean lifttenCikar(String plaka) {

        for (int b = 0; b < liftMatrisi.length; b++) {
            for (int l = 0; l < liftMatrisi[b].length; l++) {
                if (liftMatrisi[b][l].equalsIgnoreCase(plaka)) {
                    liftMatrisi[b][l] = BOS_PERON;
                    return true;
                }
            }
        }
        return false;
    }

    // Aracın hangi liftte olduğunu bulur, yoksa null döner
    synchronized String aracKonumuBul(String plaka) {

        for (int b = 0; b < liftMatrisi.length; b++) {
            for (int l = 0; l < liftMatrisi[b].length; l++) {
                if (liftMatrisi[b][l].equalsIgnoreCase(plaka)) {
                    return BOLUM_ADLARI[b] + " - Lift " + (l + 1);
                }
            }
        }
        return null;
    }

    // Toplam kaç liftin dolu olduğunu sayar
    synchronized int doluLiftSayisi() {

        int dolu = 0;

        for (String[] satir : liftMatrisi) {
            for (String hucre : satir) {
                if (!hucre.equals(BOS_PERON)) {
                    dolu++;
                }
            }
        }
        return dolu;
    }

    // Konsolda göstermek için doluluk tablosu hazırlar
    synchronized String haritaMetniOlustur() {

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-18s | %-12s | %-12s | %-12s | %-12s%n",
                "BÖLÜM", "LİFT 1", "LİFT 2", "LİFT 3", "LİFT 4"));
        sb.append("------------------------------------------------------------------------------\n");

        for (int b = 0; b < liftMatrisi.length; b++) {
            sb.append(String.format("%-18s", BOLUM_ADLARI[b]));
            for (int l = 0; l < liftMatrisi[b].length; l++) {
                sb.append(String.format(" | %-12s", liftMatrisi[b][l]));
            }
            sb.append("\n");
        }

        int toplamLift = BOLUM_ADLARI.length * BOLUM_BASINA_LIFT;
        sb.append(String.format("Toplam Doluluk: %d / %d lift%n", doluLiftSayisi(), toplamLift));
        return sb.toString();
    }
}