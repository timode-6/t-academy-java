package academy.moodcover.render;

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
