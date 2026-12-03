package academy.moodcover.render;

/**
 * Двумерное аффинное преобразование точки
 *
 * <p>Новые координаты вычисляются по формулам:
 *
 * <pre>
 * x' = a * x + b * y + c
 * y' = d * x + e * y + f
 * </pre>
 *
 * <p>Коэффициенты a, b, d и e определяют линейную часть преобразования, а c и f задают смещение точки
 *
 * @param a коэффициент при x для новой координаты x
 * @param b коэффициент при y для новой координаты x
 * @param c смещение по оси x
 * @param d коэффициент при x для новой координаты y
 * @param e коэффициент при y для новой координаты y
 * @param f смещение по оси y
 */
public record AffineTransform(double a, double b, double c, double d, double e, double f) {

    /**
     * Вычисляет новые координаты точки с использованием коэффициентов аффинного преобразования.
     *
     * @param point исходная точка
     * @return преобразованная точка
     */
    public Point apply(Point point) {
        double xNew = a * point.x() + b * point.y() + c;
        double yNew = d * point.x() + e * point.y() + f;

        return new Point(xNew, yNew);
    }
}
