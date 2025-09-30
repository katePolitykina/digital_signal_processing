import java.util.function.Function;

public class Modulator {
    private static final float SAMPLE_RATE = 44100.0f;
    // Амплитудная модуляция
    public static byte[] generateAM(double carrierFreq, double modFreq, double duration, Function<Double, Double> modulator) {
        int samples = (int) (SAMPLE_RATE * duration);
        byte[] buffer = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double carrier = Math.sin(2 * Math.PI * carrierFreq * t);
            double mod = modulator.apply(t * modFreq); // модулятор (в норме [-1;1])
            double sample = (1 + 0.5 * mod) * carrier; // АМ, глубина модуляции = 0.5
            short s = (short) (sample * Short.MAX_VALUE);
            buffer[2 * i] = (byte) (s & 0xff);
            buffer[2 * i + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    // Частотная модуляция
    public static byte[] generateFM(double carrierFreq, double modFreq, double duration, Function<Double, Double> modulator) {
        int samples = (int) (SAMPLE_RATE * duration);
        byte[] buffer = new byte[samples * 2];
        double k = 50; // коэффициент девиации частоты
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double mod = modulator.apply(t * modFreq); // [-1;1]
            double instantaneousFreq = carrierFreq + k * mod;
            double sample = Math.sin(2 * Math.PI * instantaneousFreq * t);
            short s = (short) (sample * Short.MAX_VALUE);
            buffer[2 * i] = (byte) (s & 0xff);
            buffer[2 * i + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

}
