package academy.moodcover.render;

/** Добавляет повёрнутые копии попаданий вокруг центра изображения. */
final class RotationalSymmetry {

    private static final int HALF_TURN = 2;
    private static final int QUARTER_TURN_COUNT = 4;

    private final int width;
    private final int height;
    private final int level;

    private final double centerX;
    private final double centerY;

    private final double[] cosines;
    private final double[] sines;

    RotationalSymmetry(int width, int height, int level) {
        this.width = width;
        this.height = height;
        this.level = level;

        centerX = (width - 1) / 2.0;
        centerY = (height - 1) / 2.0;

        cosines = new double[level];
        sines = new double[level];

        for (int i = 1; i < level; i++) {
            double angle = 2.0 * Math.PI * i / level;

            cosines[i] = Math.cos(angle);
            sines[i] = Math.sin(angle);
        }
    }

    /** Добавляет исходное попадание и его повёрнутые копии. */
    void add(Histogram histogram, int x, int y, int color) {
        histogram.add(y * width + x, color);

        if (level == 1) {
            return;
        }

        if (level == HALF_TURN) {
            histogram.add((height - 1 - y) * width + width - 1 - x, color);
            return;
        }

        if (level == QUARTER_TURN_COUNT && width == height) {
            addQuarterTurns(histogram, x, y, color);
            return;
        }

        double dx = x - centerX;
        double dy = y - centerY;

        for (int i = 1; i < level; i++) {
            int rotatedX = (int) Math.round(centerX + dx * cosines[i] - dy * sines[i]);

            int rotatedY = (int) Math.round(centerY + dx * sines[i] + dy * cosines[i]);

            if (rotatedX >= 0 && rotatedX < width && rotatedY >= 0 && rotatedY < height) {
                histogram.add(rotatedY * width + rotatedX, color);
            }
        }
    }

    private void addQuarterTurns(Histogram histogram, int x, int y, int color) {

        int rotatedX = x;
        int rotatedY = y;

        for (int i = 1; i < QUARTER_TURN_COUNT; i++) {
            int nextX = width - 1 - rotatedY;
            rotatedY = rotatedX;
            rotatedX = nextX;

            histogram.add(rotatedY * width + rotatedX, color);
        }
    }
}
