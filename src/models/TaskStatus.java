package models;

// Görev aynı anda tek bir durumda olabilir, bu yüzden ayrı boolean alanlar yerine enum
public enum TaskStatus {
    BEKLIYOR("Bekliyor"),
    DEVAM_EDIYOR("Devam Ediyor"),
    TAMAMLANDI("Tamamlandı"),
    GECIKTI("Gecikti");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
