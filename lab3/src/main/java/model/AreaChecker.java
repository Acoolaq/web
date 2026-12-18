package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

public class AreaChecker {
    private static final Set<Double> ALLOWED_X = Set.of(-3.0, -2.0, -1.0, 0.0, 1.0, 2.0, 3.0, 4.0, 5.0);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public static void validateFormParams(double x, double y, double r) {
        if (!ALLOWED_X.contains(x)) {
            throw new IllegalArgumentException("Недопустимое значение координаты X.");
        }
        if (y <= -3.0 || y >= 3.0) {
            throw new IllegalArgumentException("Координата Y должна быть в интервале (-3; 3).");
        }
        validateR(r);
    }

    public static void validateR(double r) {
        if (r <= 2.0 || r >= 5.0) {
            throw new IllegalArgumentException("Радиус R должен быть в интервале (2; 5).");
        }
    }

    public static boolean checkHit(double x, double y, double r) {
        if (r <= 0) return false;

        boolean inRect = (x >= -r && x <= 0.0) && (y >= 0.0 && y <= r / 2.0);

        boolean inSector = (x >= 0.0 && y >= 0.0) && (x * x + y * y <= r * r);

        boolean inTriangle = (x <= 0.0 && y <= 0.0)
                && (x >= -r / 2.0)
                && (y >= -r / 2.0)
                && (y >= -x - r / 2.0);

        return inRect || inSector || inTriangle;
    }

    public static String nowFormatted() {
        return LocalDateTime.now().format(FORMATTER);
    }
}
