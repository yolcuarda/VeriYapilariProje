package screens;

import javafx.scene.Node;
import javafx.scene.Parent;


public final class Theme {

    private Theme() {
    }

    public enum Palet { KOYU, MAVI }


    public static final Palet AKTIF = Palet.KOYU;

    private static final boolean MAVI_MI = AKTIF == Palet.MAVI;


    public static final String BG      = MAVI_MI ? "linear-gradient(to bottom right, #34478A, #4A62AE)" : "#050E1F";
    public static final String BANNER  = MAVI_MI ? "linear-gradient(to right, #5B6EE1, #FF6A00)"      : "linear-gradient(to right, #17204A, #3E2F6E, #B8664F)";
    public static final String CARD    = MAVI_MI ? "rgba(255,255,255,0.10)"                            : "#0B1729";
    public static final String INNER   = MAVI_MI ? "#2A3868"                                           : "#13223B";
    public static final String TEXT    = MAVI_MI ? "#FFFFFF"                                           : "#E6EAF2";
    public static final String MUTED   = MAVI_MI ? "#C7D2F0"                                           : "#8B97AD";
    public static final String PRIMARY = MAVI_MI ? "#5BB8F5"                                           : "#6856F8";

    public static final String RED = "#EF4444";
    public static final String AMBER = "#F59E0B";
    public static final String GREEN = "#10B981";


    private static final String BASE = MAVI_MI ? "#3B4C88" : "#1A2740";


    public static void apply(Parent root) {
        root.setStyle(

                "-card: " + CARD + "; -inner: " + INNER + "; -primary: " + PRIMARY + "; -text: " + TEXT + ";"
                        + " -muted: " + MUTED + "; -red: " + RED + "; -amber: " + AMBER + "; -green: " + GREEN + ";"
                        + " -banner: " + BANNER + ";"

                        + " -fx-background-color: " + BG + "; -fx-background: " + INNER + "; -fx-base: " + BASE + ";"
                        + " -fx-control-inner-background: " + INNER + "; -fx-accent: " + PRIMARY + ";"
                        + " -fx-focus-color: " + PRIMARY + "; -fx-faint-focus-color: transparent;"
                        + " -fx-font-family: 'Segoe UI'; -fx-padding: 20;");


        for (Node n : root.lookupAll(".text-input")) {
            n.setStyle(n.getStyle() + " -fx-prompt-text-fill: " + MUTED + ";");
        }
    }
}
