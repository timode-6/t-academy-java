package academy.moodcover.render;

import org.jspecify.annotations.Nullable;

/**
 * Набор вариаций, к-е применяются при генерации фрактального изображения
 *
 * <p>Вариация преобразует координаты точки после применения аффинного преобразования. Различные вариации позволяют
 * получать разные геометрические формы фрактала.
 *
 * <p>В формулах {@code r} обозначает расстояние от точки до начала координат, а {@code theta} -- угол, вычисляемый как
 * {@code atan2(x, y)}
 */
public enum Variation {
    /** Оставляет координаты точки без изменений */
    LINEAR {
        @Override
        public Point apply(Point point) {
            return point;
        }
    },
    /** Применяет синус к каждой координате точки */
    SINUSOIDAL {
        @Override
        public Point apply(Point point) {
            return new Point(Math.sin(point.x()), Math.sin(point.y()));
        }
    },
    /** Масштабирует координаты обратно пропорционально квадрату расстояния до начала координат */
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
    /** Закручивает точки вокруг начала координат в зависимости от расстояния до него */
    SWIRL {
        @Override
        public Point apply(Point point) {
            double r2 = point.x() * point.x() + point.y() * point.y();

            return new Point(
                    point.x() * Math.sin(r2) - point.y() * Math.cos(r2),
                    point.x() * Math.cos(r2) + point.y() * Math.sin(r2));
        }
    },
    /** Удваивает полярный угол точки с сохранением расстояния до начала координат */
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
    /** Преобразует угол и радиус точки в декартовы координаты */
    POLAR {
        @Override
        public Point apply(Point point) {
            double theta = Math.atan2(point.x(), point.y());
            double r = Math.hypot(point.x(), point.y());

            return new Point(theta / Math.PI, r - 1);
        }
    },
    /** Преобразует точку в зависимости от произведения её радиуса и полярного угла */
    HEART {
        @Override
        public Point apply(Point point) {
            double theta = Math.atan2(point.x(), point.y());
            double r = Math.hypot(point.x(), point.y());

            return new Point(r * Math.sin(theta * r), -r * Math.cos(theta * r));
        }
    },
    /** Преобразует точку с использованием периодических функций радиуса и нормализованного угла */
    DISK {
        @Override
        public Point apply(Point point) {
            double theta = Math.atan2(point.x(), point.y());
            double r = Math.hypot(point.x(), point.y());

            return new Point(theta / Math.PI * Math.sin(Math.PI * r), theta / Math.PI * Math.cos(Math.PI * r));
        }
    };

    private static final double EPSILON = 1e-12;

    /**
     * Определяет вариацию по её названию без учёта регистра.
     *
     * @param name название вариации
     * @return соответствующая вариация
     * @throws IllegalArgumentException если название пустое или неизвестное
     */
    public static Variation parse(@Nullable String name) {
        return EnumParser.parse(Variation.class, name, "unknown transformation: ");
    }
    /**
     * Применяет выбранную вариацию к текущей точке
     *
     * @param point исходная точка
     * @return результат преобразования
     */
    public abstract Point apply(Point point);
}
