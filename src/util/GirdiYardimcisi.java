package util;

import java.util.Scanner;

// Kullanıcıdan girdi alma, metin temizleme ve renkli yazdırma yardımcısı
public final class GirdiYardimcisi {

    // Konsolda renkli çıktı almak için ANSI kodları
    public static final String SIFIRLA = "\u001B[0m";
    public static final String KIRMIZI = "\u001B[31m";
    public static final String YESIL = "\u001B[32m";
    public static final String SARI = "\u001B[33m";
    public static final String MAVI = "\u001B[34m";
    public static final String CAMGOBEGI = "\u001B[36m";
    public static final String KALIN = "\u001B[1m";

    // Dışarıdan nesne üretilmesin diye private
    private GirdiYardimcisi() {
    }

    // Başarı mesajını yeşil basar
    public static void basariYaz(String mesaj) {
        System.out.println(YESIL + "[OK] " + mesaj + SIFIRLA);
    }

    // Hata mesajını kırmızı basar
    public static void hataYaz(String mesaj) {
        System.out.println(KIRMIZI + "[HATA] " + mesaj + SIFIRLA);
    }

    // Uyarı mesajını sarı basar
    public static void uyariYaz(String mesaj) {
        System.out.println(SARI + "[UYARI] " + mesaj + SIFIRLA);
    }

    // Ekran başlığını kalın ve renkli yazdırır
    public static void baslikYaz(String baslik) {
        System.out.println("\n" + KALIN + CAMGOBEGI + "==================================================");
        System.out.println("  " + baslik.toUpperCase());
        System.out.println("==================================================" + SIFIRLA);
    }

    // Boş bırakılmayana kadar metin okur
    public static String metinOku(Scanner scanner, String mesaj) {

        String girdi;
        do {
            System.out.print(mesaj);
            girdi = scanner.nextLine().trim();

            if (girdi.isEmpty()) {
                uyariYaz("Bu alan boş bırakılamaz, lütfen tekrar deneyin.");
            }
        }
        while (girdi.isEmpty());
        return girdi;
    }

    // Verilen aralıkta int okur, hatalı girişte tekrar sorar
    public static int intOku(Scanner scanner, String mesaj, int min, int maks) {
        while (true) {
            System.out.print(mesaj);
            String satir = scanner.nextLine().trim();

            // Harf girilirse program çökmesin diye hatayı yakalayıp tekrar soruyoruz
            try {
                int deger = Integer.parseInt(satir);

                if (deger < min || deger > maks) {
                    uyariYaz("Lütfen " + min + " ile " + maks + " arasında bir sayı giriniz.");
                    continue;
                }
                return deger;
            }
            catch (NumberFormatException e) {
                hataYaz("Geçersiz sayı girdiniz ('" + satir + "'). Lütfen sadece rakam giriniz.");
            }
        }
    }

    // Verilen aralıkta short değer okur
    public static short shortOku(Scanner scanner, String mesaj, short min, short maks) {

        while (true) {
            System.out.print(mesaj);
            String satir = scanner.nextLine().trim();

            try {
                short deger = Short.parseShort(satir);

                if (deger < min || deger > maks) {
                    uyariYaz("Lütfen " + min + " ile " + maks + " arasında bir değer giriniz.");
                    continue;
                }
                return deger;
            }
            catch (NumberFormatException e) {
                hataYaz("Geçersiz yıl/değer girdiniz. Lütfen geçerli bir sayı giriniz.");
            }
        }
    }

    // Verilen aralıkta byte değer okur
    public static byte byteOku(Scanner scanner, String mesaj, byte min, byte maks) {

        while (true) {
            System.out.print(mesaj);
            String satir = scanner.nextLine().trim();

            try {
                byte deger = Byte.parseByte(satir);
                if (deger < min || deger > maks) {
                    uyariYaz("Lütfen " + min + " ile " + maks + " arasında bir değer giriniz.");
                    continue;
                }
                return deger;
            }
            catch (NumberFormatException e) {
                hataYaz("Geçersiz sayı girdiniz. Lütfen " + min + "-" + maks + " arası bir değer giriniz.");
            }
        }
    }

    // Verilen aralıkta double okur
    public static double doubleOku(Scanner scanner, String mesaj, double min, double maks) {

        while (true) {
            System.out.print(mesaj);
            // Kullanıcı ondalık ayırıcı olarak virgül girerse hata vermesin diye noktaya çeviriyoruz
            String satir = scanner.nextLine().trim().replace(",", ".");

            try {
                double deger = Double.parseDouble(satir);
                if (deger < min || deger > maks) {
                    uyariYaz("Lütfen " + min + " ile " + maks + " arasında bir tutar/değer giriniz.");
                    continue;
                }
                return deger;
            }
            catch (NumberFormatException e) {
                hataYaz("Geçersiz ondalıklı sayı girdiniz. Örnek: 1250.50");
            }
        }
    }

    // Verilen aralıkta float değer okur
    public static float floatOku(Scanner scanner, String mesaj, float min, float maks) {

        while (true) {
            System.out.print(mesaj);
            String satir = scanner.nextLine().trim().replace(",", ".");

            try {
                float deger = Float.parseFloat(satir);
                if (deger < min || deger > maks) {
                    uyariYaz("Lütfen " + min + " ile " + maks + " arasında bir değer giriniz.");
                    continue;
                }
                return deger;
            }
            catch (NumberFormatException e) {
                hataYaz("Geçersiz ondalıklı değer girdiniz. Örnek: 1.6");
            }
        }
    }

    // E/H cevabı alıp true/false döner
    public static boolean evetHayirOku(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj + " (E/H): ");
            String yanit = scanner.nextLine().trim().toUpperCase();

            if (yanit.equals("E") || yanit.equals("EVET")) {
                return true;
            }
            else if (yanit.equals("H") || yanit.equals("HAYIR") || yanit.equals("HAYİR")) {
                // İngilizce klavye/dil ayarında "hayır" bazen "HAYİR" olabiliyor
                return false;
            }
            else {
                uyariYaz("Lütfen sadece 'E' (Evet) veya 'H' (Hayır) giriniz.");
            }
        }
    }

    // Sadece izin verilen harflerden tek karakter okur
    public static char charSecimOku(Scanner scanner, String mesaj, String gecerliSecimler) {

        String izinli = gecerliSecimler.toUpperCase();

        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim().toUpperCase();

            if (girdi.length() == 1 && izinli.indexOf(girdi.charAt(0)) != -1) {
                return Character.toUpperCase(girdi.charAt(0));
            }
            uyariYaz("Geçersiz seçim! İzin verilen karakterler: " + izinli);
        }
    }

    // Plakadaki boşluk ve tireleri atıp büyütür
    public static String plakaTemizle(String hamPlaka) {

        if (hamPlaka == null) {
            return "";
        }
        return hamPlaka.trim().toUpperCase().replace(" ", "").replace("-", "");
    }

    // Sadece ilk harfi büyütür, gerisini küçültür
    public static String basHarfBuyut(String metin) {

        if (metin == null || metin.trim().isEmpty()) {
            return "";
        }

        String temiz = metin.trim();

        if (temiz.length() == 1) {
            return temiz.toUpperCase();
        }
        return temiz.substring(0, 1).toUpperCase() + temiz.substring(1).toLowerCase();
    }

    // Büyük-küçük harf bakmadan kelime arar
    public static boolean iceriyorMu(String kaynak, String aranan) {

        if (kaynak == null || aranan == null) {
            return false;
        }
        return kaynak.toLowerCase().contains(aranan.trim().toLowerCase());
    }
}