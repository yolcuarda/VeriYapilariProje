package models;

// String yerine enum: yanlış yazılan öncelik daha derlenirken yakalanır.
// Sıra küçükten büyüğe; Task.compareTo bu sırayı kullanır.
public enum Priority {
    DUSUK("Düşük"),
    ORTA("Orta"),
    YUKSEK("Yüksek"),
    ACIL("Acil");

    // Kodda ve dosyada enum adı, ekranda Türkçe etiket kullanılır
    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // Ekrandaki buton yazısını enum'a çevirir, eşleşme yoksa null döndürür
    public static Priority fromLabel(String label) {
        for (Priority p : values()) {
            if (p.label.equals(label)) {
                return p;
            }
        }
        return null;
    }
}
