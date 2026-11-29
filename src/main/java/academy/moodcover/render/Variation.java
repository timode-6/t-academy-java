package academy.moodcover.render;

public enum Variation {
    LINEAR {
        @Override
        public Point apply(Point point) {
            return point;
        }
    },
    SINUSOIDAL {
        @Override
        public Point apply(Point point) {
            return new Point(Math.sin(point.x()), Math.sin(point.y()));
        }
    },
    SPHERICAL {
        @Override
        public Point apply(Point point) {
            double r2 = point.x() * point.x() + point.y() * point.y();

            if (r2 < EPSILON) {
                return new Point(0, 0);
            }

            return new Point(point.x() / r2, point.y() / r2);
        }
    },
    SWIRL {
        @Override
        public Point apply(Point point) {
            double r2 = point.x() * point.x() + point.y() * point.y();

            return new Point(
                    point.x() * Math.sin(r2) - point.y() * Math.cos(r2),
                    point.x() * Math.cos(r2) + point.y() * Math.sin(r2));
        }
    },
    HORSESHOE {
        @Override
        public Point apply(Point point) {
            double r = Math.hypot(point.x(), point.y());

            if (r < EPSILON) {
                return new Point(0, 0);
            }

            return new Point((point.x() - point.y()) * (point.x() + point.y()) / r, 2 * point.x() * point.y() / r);
        }
    },
    POLAR {
        @Override
        public Point apply(Point point) {
            double theta = Math.atan2(point.x(), point.y());
            double r = Math.hypot(point.x(), point.y());

            return new Point(theta / Math.PI, r - 1);
        }
    },
    HEART {
        @Override
        public Point apply(Point point) {
            double theta = Math.atan2(point.x(), point.y());
            double r = Math.hypot(point.x(), point.y());

            return new Point(r * Math.sin(theta * r), -r * Math.cos(theta * r));
        }
    },
    DISK {
        @Override
        public Point apply(Point point) {
            double theta = Math.atan2(point.x(), point.y());
            double r = Math.hypot(point.x(), point.y());

            return new Point(theta / Math.PI * Math.sin(Math.PI * r), theta / Math.PI * Math.cos(Math.PI * r));
        }
    };

    private static final double EPSILON = 1e-12;

    public abstract Point apply(Point point);
}
