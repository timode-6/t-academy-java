package academy.moodcover.render;

public final class Rgb {

    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int CHANNEL_MASK = 0xFF;

    private Rgb() {}

    public static int pack(int red, int green, int blue) {
        return (red << RED_SHIFT) | (green << GREEN_SHIFT) | blue;
    }

    public static int red(int color) {
        return (color >> RED_SHIFT) & CHANNEL_MASK;
    }

    public static int green(int color) {
        return (color >> GREEN_SHIFT) & CHANNEL_MASK;
    }

    public static int blue(int color) {
        return color & CHANNEL_MASK;
    }
}
