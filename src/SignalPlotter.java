import javax.swing.*;
import java.awt.*;
class SignalPlotter extends JPanel {
    private final short[] samples;
    private final double sampleRate;

    public SignalPlotter(byte[] pcm, int countSamples, double sampleRate) {
        this.sampleRate = sampleRate;
        samples = new short[countSamples];
        for (int i = 0; i < countSamples; i++) {
            int lo = pcm[2 * i] & 0xff;
            int hi = pcm[2 * i + 1];
            samples[i] = (short) ((hi << 8) | lo);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int mid = h / 2;

        // фон
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);

        // оси
        g2.setColor(Color.GRAY);
        g2.drawLine(40, mid, w, mid); // X
        g2.drawLine(40, 0, 40, h);    // Y

        // подписи по Y
        g2.setColor(Color.DARK_GRAY);
        int[] yMarks = {-32767, -16384, 0, 16384, 32767};
        for (int yVal : yMarks) {
            int yPix = mid - yVal * mid / Short.MAX_VALUE;
            g2.drawLine(35, yPix, w, yPix);
            g2.drawString(Integer.toString(yVal), 5, yPix + 5);
        }

        // подписи по X (время в мс)
        int n = samples.length;
        double durationMs = (n / sampleRate) * 1000;
        for (int i = 0; i <= 10; i++) {
            int x = 40 + (i * (w - 50) / 10);
            g2.drawLine(x, mid - 5, x, mid + 5);
            double tMs = durationMs * i / 10.0;
            g2.drawString(String.format("%.1f ms", tMs), x - 15, h - 5);
        }

        // сигнал
        g2.setColor(Color.BLUE);
        int prevX = 40;
        int prevY = mid - samples[0] * mid / Short.MAX_VALUE;
        for (int i = 1; i < samples.length; i++) {
            int x = 40 + i * (w - 50) / samples.length;
            int y = mid - samples[i] * mid / Short.MAX_VALUE;
            g2.drawLine(prevX, prevY, x, y);
            prevX = x;
            prevY = y;
        }
    }

    public static void show(String title, byte[] pcm, double sampleRate) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 400);
        frame.add(new SignalPlotter(pcm, Math.min(2000, pcm.length / 2), sampleRate));
        frame.setVisible(true);
    }
}