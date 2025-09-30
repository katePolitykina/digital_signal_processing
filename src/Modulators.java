import java.util.function.Function;

public class Modulators {
    // Синус
    public static final Function<Double, Double> SINE =
            t -> Math.sin(2 * Math.PI * t);

    // Импульс (скважность 0.5)
    public static final Function<Double, Double> PULSE =
            t -> (t % 1.0 < 0.5 ? 1.0 : -1.0);

    // Треугольный
    public static final Function<Double, Double> TRIANGLE =
            t -> 2 * Math.abs(2 * (t % 1.0) - 1) - 1;

    // Пилообразный
    public static final Function<Double, Double> SAW =
            t -> 2 * (t % 1.0) - 1;
}
