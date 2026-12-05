package academy.moodcover.render;

/**
 * Гистограмма попаданий точек в пиксели изображения
 *
 * <p>Для каждого пикселя хранится количество попаданий и отдельные суммы красного, зелёного и синего цветовых
 * компонентов Это позволяет вычислить средний цвет и плотность попаданий при построении итогового изображения
 *
 * <p>Максимальное количество попаданий хранится отдельно для последующей нормализации яркости
 */
public final class Histogram {

    private final long[] hits;
    private final long[] red;
    private final long[] green;
    private final long[] blue;

    private long maxHits;

    public Histogram(int pixelCount) {
        if (pixelCount <= 0) {
            throw new IllegalArgumentException("Размер гистограммы должен быть положительным");
        }

        hits = new long[pixelCount];
        red = new long[pixelCount];
        green = new long[pixelCount];
        blue = new long[pixelCount];
    }

    /**
     * Регистрирует попадание точки в заданный пиксель
     *
     * <p>Увеличивает счётчик попаданий, добавляет цветовые компоненты к накопленным суммам и обновляет максимальное
     * количество попаданий
     *
     * @param pixelIndex индекс пикселя в гистограмме
     * @param color цвет точки в упакованном формате rgb
     * @throws IllegalArgumentException если индекс находится вне гистограммы
     * @throws ArithmeticException если происходит переполнение счётчика или суммы
     */
    public void add(int pixelIndex, int color) {
        if (pixelIndex < 0 || pixelIndex >= hits.length) {
            throw new IllegalArgumentException("Индекс пикселя находится вне гистограммы");
        }

        hits[pixelIndex] = Math.addExact(hits[pixelIndex], 1);
        red[pixelIndex] = Math.addExact(red[pixelIndex], Rgb.red(color));
        green[pixelIndex] = Math.addExact(green[pixelIndex], Rgb.green(color));
        blue[pixelIndex] = Math.addExact(blue[pixelIndex], Rgb.blue(color));

        maxHits = Math.max(maxHits, hits[pixelIndex]);
    }

    /**
     * Объединяет данные другой гистограммы с текущей.
     *
     * <p>Количество попаданий и суммы цветовых компонентов складываются с проверкой переполнения.
     *
     * @param other гистограмма для объединения
     * @throws IllegalArgumentException если гистограмма равна null или имеет другой размер
     * @throws ArithmeticException если происходит переполнение
     */
    public void merge(Histogram other) {
        if (other == null) {
            throw new IllegalArgumentException("Гистограмма не должна быть null");
        }

        if (other.size() != size()) {
            throw new IllegalArgumentException("Размеры гистограмм должны совпадать");
        }

        for (int i = 0; i < hits.length; i++) {
            hits[i] = Math.addExact(hits[i], other.hits[i]);
            red[i] = Math.addExact(red[i], other.red[i]);
            green[i] = Math.addExact(green[i], other.green[i]);
            blue[i] = Math.addExact(blue[i], other.blue[i]);

            maxHits = Math.max(maxHits, hits[i]);
        }
    }

    public int size() {
        return hits.length;
    }

    public long getHits(int index) {
        return hits[index];
    }

    public long getRed(int index) {
        return red[index];
    }

    public long getGreen(int index) {
        return green[index];
    }

    public long getBlue(int index) {
        return blue[index];
    }

    public long getMaxHits() {
        return maxHits;
    }
}
