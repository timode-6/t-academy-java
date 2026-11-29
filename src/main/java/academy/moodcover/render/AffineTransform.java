package academy.moodcover.render;

public record AffineTransform(double a, double b, double c, double d, double e, double f) {

    public Point apply(Point point) {
        double xNew = a * point.x() + b * point.y() + c;
        double yNew = d * point.x() + e * point.y() + f;

        return new Point(xNew, yNew);
    }
}
