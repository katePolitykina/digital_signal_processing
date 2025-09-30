import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Random;

public class WaveGeneratorWithPlot {

    private static final float SAMPLE_RATE = 44100.0f;
    private static final int SAMPLE_SIZE_BITS = 16;
    private static final int CHANNELS = 1;
    private static final boolean SIGNED = true;

    // ===== Генерация сигналов =====
    public static byte[] generateSine(double freqHz, double durationSeconds) {
        int frames = (int) (durationSeconds * SAMPLE_RATE);
        byte[] data = new byte[frames * 2];
        double amp = 0.8 * Short.MAX_VALUE;
        int idx = 0;
        for (int i = 0; i < frames; i++) {
            double t = i / SAMPLE_RATE;
            double sample = Math.sin(2 * Math.PI * freqHz * t);
            short s = (short) (sample * amp);
            data[idx++] = (byte) (s & 0xff);
            data[idx++] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    public static byte[] generatePulse(double freqHz, double duty, double durationSeconds) {
        int frames = (int) (durationSeconds * SAMPLE_RATE);
        byte[] data = new byte[frames * 2];
        double amp = 0.8 * Short.MAX_VALUE;
        double period = SAMPLE_RATE / freqHz;
        int idx = 0;
        for (int i = 0; i < frames; i++) {
            double phase = (i % (int) period) / period;
            double sample = (phase < duty) ? 1.0 : -1.0;
            short s = (short) (sample * amp);
            data[idx++] = (byte) (s & 0xff);
            data[idx++] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    public static byte[] generateTriangle(double freqHz, double durationSeconds) {
        int frames = (int) (durationSeconds * SAMPLE_RATE);
        byte[] data = new byte[frames * 2];
        double amp = 0.8 * Short.MAX_VALUE;
        double period = SAMPLE_RATE / freqHz;
        int idx = 0;
        for (int i = 0; i < frames; i++) {
            double phase = (i % (int) period) / period;
            double sample;
            if (phase < 0.25) sample = 4 * phase;
            else if (phase < 0.75) sample = 2 - 4 * phase;
            else sample = -4 + 4 * phase;
            short s = (short) (sample * amp);
            data[idx++] = (byte) (s & 0xff);
            data[idx++] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    public static byte[] generateSawtooth(double freqHz, double durationSeconds) {
        int frames = (int) (durationSeconds * SAMPLE_RATE);
        byte[] data = new byte[frames * 2];
        double amp = 0.8 * Short.MAX_VALUE;
        double period = SAMPLE_RATE / freqHz;
        int idx = 0;
        for (int i = 0; i < frames; i++) {
            double phase = (i % (int) period) / period;
            double sample = 2 * phase - 1;
            short s = (short) (sample * amp);
            data[idx++] = (byte) (s & 0xff);
            data[idx++] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    public static byte[] generateNoise(double durationSeconds) {
        int frames = (int) (durationSeconds * SAMPLE_RATE);
        byte[] data = new byte[frames * 2];
        double amp = 0.8 * Short.MAX_VALUE;
        Random rnd = new Random();
        int idx = 0;
        for (int i = 0; i < frames; i++) {
            double sample = 2 * rnd.nextDouble() - 1;
            short s = (short) (sample * amp);
            data[idx++] = (byte) (s & 0xff);
            data[idx++] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    public static byte[] mixSignals(byte[]... signals) {
        int length = signals[0].length;
        for (byte[] sig : signals) {
            if (sig.length != length) throw new IllegalArgumentException("Все сигналы должны быть одинаковой длины!");
        }

        byte[] result = new byte[length];
        int samplesCount = length / 2;
        for (int i = 0; i < samplesCount; i++) {
            int sum = 0;
            for (byte[] sig : signals) {
                int lo = sig[2 * i] & 0xFF;
                int hi = sig[2 * i + 1];
                short s = (short) ((hi << 8) | lo);
                sum += s;
            }

            int max = signals.length;
            sum /= max;

            short sFinal = (short) Math.max(Math.min(sum, Short.MAX_VALUE), Short.MIN_VALUE);
            result[2 * i] = (byte) (sFinal & 0xff);
            result[2 * i + 1] = (byte) ((sFinal >> 8) & 0xff);
        }
        return result;
    }

    // ===== Запись WAV =====
    public static void writeWav(byte[] pcm, File outFile) throws IOException {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, SAMPLE_SIZE_BITS, CHANNELS, SIGNED, false);
        try (ByteArrayInputStream bais = new ByteArrayInputStream(pcm);
             AudioInputStream ais = new AudioInputStream(bais, format, pcm.length / 2)) {
            AudioSystem.write(ais, AudioFileFormat.Type.WAVE, outFile);
        }
    }

    // ===== main =====
    public static void main(String[] args) throws Exception {
        double duration = 2.0;

        byte[] sine = generateSine(440, duration);
        writeWav(sine, new File("sine.wav"));
        SignalPlotter.show("Sine wave", sine, SAMPLE_RATE);

        byte[] pulse = generatePulse(440, 0.5, duration);
        writeWav(pulse, new File("pulse.wav"));
        SignalPlotter.show("Pulse 30%", pulse, SAMPLE_RATE);

        byte[] triangle = generateTriangle(440, duration);
        writeWav(triangle, new File("triangle.wav"));
        SignalPlotter.show("Triangle", triangle, SAMPLE_RATE);

        byte[] saw = generateSawtooth(440, duration);
        writeWav(saw, new File("saw.wav"));
        SignalPlotter.show("Sawtooth", saw, SAMPLE_RATE);

        byte[] noise = generateNoise(duration);
        writeWav(noise, new File("noise.wav"));
        SignalPlotter.show("Noise", noise, SAMPLE_RATE);

        byte[] poly = mixSignals(sine, triangle, saw);
        writeWav(poly, new File("poly.wav"));
        SignalPlotter.show("Polyphonic Signal", poly, SAMPLE_RATE);

        byte[] am = Modulator.generateAM(440.0, 5.0, duration, Modulators.PULSE);
        writeWav(am, new File("am_sine_modulated.wav"));

    }
}
