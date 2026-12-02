package screens;

import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

// Uygulama logosu: zirvesinde bayrak olan dağ, yani ulaşılan hedef.
// Resim dosyası yerine kodla çizilir; menüde de pencere simgesinde de aynı çizim net kalır.
public final class Logo {

    // Çizim 64x64'lük kareye göre yapılır, istenen boyuta oranlanır
    private static final double BASE = 64;

    private Logo() {
    }

    public static Group create(double size) {
        double k = size / BASE;

        Rectangle tile = new Rectangle(size, size);
        tile.setArcWidth(30 * k);
        tile.setArcHeight(30 * k);
        tile.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8B7BFF")), new Stop(1, Color.web("#4A2FC4"))));

        Polygon mountain = shape(k, 8, 51, 27, 23, 36, 36, 42, 29, 56, 51);
        mountain.setFill(Color.WHITE);
        Polygon pole = shape(k, 25.5, 9, 28.5, 9, 28.5, 27, 25.5, 27);
        pole.setFill(Color.WHITE);
        Polygon flag = shape(k, 28.5, 9, 44, 14.5, 28.5, 20);
        flag.setFill(Color.web("#FF9A3D"));

        return new Group(tile, mountain, pole, flag);
    }

    public static Image icon(double size) {
        SnapshotParameters transparent = new SnapshotParameters();
        transparent.setFill(Color.TRANSPARENT);
        return create(size).snapshot(transparent, null);
    }

    private static Polygon shape(double scale, double... points) {
        Polygon polygon = new Polygon();
        for (double point : points) {
            polygon.getPoints().add(point * scale);
        }
        return polygon;
    }
}
