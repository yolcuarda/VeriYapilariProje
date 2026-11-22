package screens;

import javafx.scene.Parent;


public final class Theme {

    private Theme() {
    }


    public static final String BG = "#0F172A";
    public static final String CARD = "#1E293B";
    public static final String PRIMARY = "#6366F1";
    public static final String TEXT = "#E2E8F0";
    public static final String MUTED = "#94A3B8";
    public static final String RED = "#EF4444";
    public static final String AMBER = "#F59E0B";
    public static final String GREEN = "#10B981";
    public static final String BANNER = "linear-gradient(to right, #1E1B4B, #9A4A3A)";


    public static void apply(Parent root) {
        root.setStyle(

                "-bg: " + BG + "; -card: " + CARD + "; -primary: " + PRIMARY + "; -text: " + TEXT + ";"
                        + " -muted: " + MUTED + "; -red: " + RED + "; -amber: " + AMBER + "; -green: " + GREEN + ";"
                        + " -banner: " + BANNER + ";"

                        + " -fx-background-color: " + BG + "; -fx-background: " + BG + "; -fx-base: #334155;"
                        + " -fx-control-inner-background: " + BG + "; -fx-accent: " + PRIMARY + ";"
                        + " -fx-focus-color: " + PRIMARY + "; -fx-faint-focus-color: transparent;"
                        + " -fx-font-family: 'Segoe UI'; -fx-padding: 20;");
    }
}
