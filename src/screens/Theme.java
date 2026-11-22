package screens;

import javafx.scene.Parent;


public final class Theme {

    private Theme() {
    }

    public enum Palet { KOYU, MAVI }


    public static final Palet AKTIF = Palet.MAVI;

    private static final boolean MAVI_MI = AKTIF == Palet.MAVI;


    public static final String BG      = MAVI_MI ? "linear-gradient(to bottom right, #34478A, #4A62AE)" : "#0F172A";
    public static final String BANNER  = MAVI_MI ? "linear-gradient(to right, #5B6EE1, #FF6A00)"      : "linear-gradient(to right, #1E1B4B, #9A4A3A)";
    public static final String CARD    = MAVI_MI ? "rgba(255,255,255,0.10)"                            : "#1E293B";
    public static final String INNER   = MAVI_MI ? "#2A3868"                                           : "#0F172A";
    public static final String TEXT    = MAVI_MI ? "#FFFFFF"                                           : "#E2E8F0";
    public static final String MUTED   = MAVI_MI ? "#C7D2F0"                                           : "#94A3B8";
    public static final String PRIMARY = MAVI_MI ? "#5BB8F5"                                           : "#6366F1";

    public static final String RED = "#EF4444";
    public static final String AMBER = "#F59E0B";
    public static final String GREEN = "#10B981";


    private static final String BASE = MAVI_MI ? "#3B4C88" : "#334155";


    public static void apply(Parent root) {
        root.setStyle(

                "-card: " + CARD + "; -inner: " + INNER + "; -primary: " + PRIMARY + "; -text: " + TEXT + ";"
                        + " -muted: " + MUTED + "; -red: " + RED + "; -amber: " + AMBER + "; -green: " + GREEN + ";"
                        + " -banner: " + BANNER + ";"

                        + " -fx-background-color: " + BG + "; -fx-background: " + INNER + "; -fx-base: " + BASE + ";"
                        + " -fx-control-inner-background: " + INNER + "; -fx-accent: " + PRIMARY + ";"
                        + " -fx-focus-color: " + PRIMARY + "; -fx-faint-focus-color: transparent;"
                        + " -fx-font-family: 'Segoe UI'; -fx-padding: 20;");
    }
}
