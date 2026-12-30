package academy.moodcover.render;

/**
 * Класс преобразует математические координаты фрактала в координаты пикселей
 *
 * <p>Для сохранения пропорций используется единый коэффициент масштабирования по обеим осям. Дополнительные смещения
 * позволяют расположить область фрактала по центру изображения
 *
 * <p>Направление оси y инвертируется, поскольку в математической системе координат она направлена вверх, а в
 * изображении -- вниз
 */
public final class Viewport {

    private final int width;
    private final int height;
    private final double minX;
    private final double minY;
    private final double scale;
    private final double offsetX;
    private final double offsetY;

    public Viewport(int width, int height, double minX, double maxX, double minY, double maxY) {

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Размеры изображения должны быть положительными");
        }

        if (!Double.isFinite(minX)
                || !Double.isFinite(maxX)
                || !Double.isFinite(minY)
                || !Double.isFinite(maxY)
                || maxX <= minX
                || maxY <= minY) {
            throw new IllegalArgumentException("Некорректные границы области");
        }

        this.width = width;
        this.height = height;
        this.minX = minX;
        this.minY = minY;

        double scaleX = (width - 1.0) / (maxX - minX);
        double scaleY = (height - 1.0) / (maxY - minY);

        this.scale = Math.min(scaleX, scaleY);

        this.offsetX = (width - 1.0 - (maxX - minX) * scale) / 2.0;
        this.offsetY = (height - 1.0 - (maxY - minY) * scale) / 2.0;
    }

    /**
     * Преобразует математическую координату x в координату пикселя
     *
     * @param x математическая координата
     * @return горизонтальная координата пикселя
     */
    public int toPixelX(double x) {
        return (int) Math.round(offsetX + (x - minX) * scale);
    }

    /**
     * Преобразует математическую координату y в координату пикселя с учётом противоположного направления вертикальной
     * оси изображения
     *
     * @param y математическая координата
     * @return вертикальная координата пикселя
     */
    public int toPixelY(double y) {
        return height - 1 - (int) Math.round(offsetY + (y - minY) * scale);
    }

    public boolean contains(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    /**
     * Преобразует двумерные координаты пикселя в индекс одномерного массива
     *
     * <p>Пиксели располагаются последовательно по строкам изображения
     *
     * @param x горизонтальная координата пикселя
     * @param y вертикальная координата пикселя
     * @return индекс пикселя в гистограмме
     * @throws IllegalArgumentException если пиксель находится вне изображения
     */
    public int toPixelIndex(int x, int y) {
        if (!contains(x, y)) {
            throw new IllegalArgumentException("Координаты пикселя находятся вне изображения");
        }

        return y * width + x;
    }
}
