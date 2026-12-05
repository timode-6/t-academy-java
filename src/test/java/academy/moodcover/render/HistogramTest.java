package academy.moodcover.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HistogramTest {

    private static final int PIXEL_COUNT = 10;
    private static final int PIXEL_INDEX = 3;
    private static final int FIRST_COLOR = 0x123456;
    private static final int SECOND_COLOR = 0x654321;

    @Test
    @DisplayName("Создаёт гистограмму с заданным количеством пикселей")
    void createsHistogramWithValidSize() {
        Histogram histogram = new Histogram(PIXEL_COUNT);

        assertEquals(PIXEL_COUNT, histogram.size());
        assertEquals(0, histogram.getMaxHits());
    }

    @Test
    @DisplayName("Отклоняет нулевой размер гистограммы")
    void rejectsZeroSize() {
        assertThrows(IllegalArgumentException.class, () -> new Histogram(0));
    }

    @Test
    @DisplayName("Отклоняет отрицательный размер гистограммы")
    void rejectsNegativeSize() {
        assertThrows(IllegalArgumentException.class, () -> new Histogram(-1));
    }

    @Test
    @DisplayName("Добавляет попадание в пиксель")
    void addsHitToPixel() {
        Histogram histogram = new Histogram(PIXEL_COUNT);

        histogram.add(PIXEL_INDEX, FIRST_COLOR);

        assertEquals(1, histogram.getHits(PIXEL_INDEX));
        assertEquals(1, histogram.getMaxHits());
    }

    @Test
    @DisplayName("Сохраняет цветовые каналы пикселя")
    void accumulatesColorChannels() {
        Histogram histogram = new Histogram(PIXEL_COUNT);

        histogram.add(PIXEL_INDEX, FIRST_COLOR);

        assertEquals(0x12, histogram.getRed(PIXEL_INDEX));
        assertEquals(0x34, histogram.getGreen(PIXEL_INDEX));
        assertEquals(0x56, histogram.getBlue(PIXEL_INDEX));
    }

    @Test
    @DisplayName("Накапливает несколько попаданий в один пиксель")
    void accumulatesMultipleHits() {
        Histogram histogram = new Histogram(PIXEL_COUNT);

        histogram.add(PIXEL_INDEX, FIRST_COLOR);
        histogram.add(PIXEL_INDEX, SECOND_COLOR);

        assertEquals(2, histogram.getHits(PIXEL_INDEX));
        assertEquals(0x12 + 0x65, histogram.getRed(PIXEL_INDEX));
        assertEquals(0x34 + 0x43, histogram.getGreen(PIXEL_INDEX));
        assertEquals(0x56 + 0x21, histogram.getBlue(PIXEL_INDEX));
        assertEquals(2, histogram.getMaxHits());
    }

    @Test
    @DisplayName("Отклоняет индекс пикселя за пределами гистограммы")
    void rejectsInvalidPixelIndex() {
        Histogram histogram = new Histogram(PIXEL_COUNT);

        assertThrows(IllegalArgumentException.class, () -> histogram.add(-1, FIRST_COLOR));

        assertThrows(IllegalArgumentException.class, () -> histogram.add(PIXEL_COUNT, FIRST_COLOR));
    }

    @Test
    @DisplayName("Объединяет попадания и цветовые компоненты гистограмм")
    void mergesHistograms() {
        Histogram first = new Histogram(PIXEL_COUNT);
        Histogram second = new Histogram(PIXEL_COUNT);

        first.add(PIXEL_INDEX, FIRST_COLOR);
        first.add(PIXEL_INDEX, FIRST_COLOR);

        second.add(PIXEL_INDEX, SECOND_COLOR);
        second.add(PIXEL_INDEX, SECOND_COLOR);
        second.add(PIXEL_INDEX, SECOND_COLOR);

        first.merge(second);

        assertEquals(5, first.getHits(PIXEL_INDEX));
        assertEquals(2 * 0x12 + 3 * 0x65, first.getRed(PIXEL_INDEX));
        assertEquals(2 * 0x34 + 3 * 0x43, first.getGreen(PIXEL_INDEX));
        assertEquals(2 * 0x56 + 3 * 0x21, first.getBlue(PIXEL_INDEX));
        assertEquals(5, first.getMaxHits());
    }

    @Test
    @DisplayName("Пересчитывает максимум при объединении гистограмм")
    void recalculatesMaxHitsAfterMerge() {
        Histogram first = new Histogram(PIXEL_COUNT);
        Histogram second = new Histogram(PIXEL_COUNT);

        first.add(1, FIRST_COLOR);
        first.add(1, FIRST_COLOR);

        second.add(1, SECOND_COLOR);
        second.add(1, SECOND_COLOR);
        second.add(1, SECOND_COLOR);

        second.add(2, SECOND_COLOR);

        first.merge(second);

        assertEquals(5, first.getMaxHits());
        assertEquals(5, first.getHits(1));
    }

    @Test
    @DisplayName("Отклоняет гистограмму другого размера")
    void rejectsDifferentHistogramSizes() {
        Histogram first = new Histogram(PIXEL_COUNT);
        Histogram second = new Histogram(PIXEL_COUNT + 1);

        assertThrows(IllegalArgumentException.class, () -> first.merge(second));
    }

    @Test
    @DisplayName("Не суммирует максимумы гистограмм для разных пикселей")
    void doesNotSumMaxHitsForDifferentPixels() {
        Histogram first = new Histogram(PIXEL_COUNT);
        Histogram second = new Histogram(PIXEL_COUNT);

        int otherPixelIndex = PIXEL_INDEX + 1;

        for (int i = 0; i < 5; i++) {
            first.add(PIXEL_INDEX, FIRST_COLOR);
        }

        for (int i = 0; i < 4; i++) {
            second.add(otherPixelIndex, SECOND_COLOR);
        }

        first.merge(second);

        assertEquals(5, first.getHits(PIXEL_INDEX));
        assertEquals(4, first.getHits(otherPixelIndex));
        assertEquals(5, first.getMaxHits());
    }
}
