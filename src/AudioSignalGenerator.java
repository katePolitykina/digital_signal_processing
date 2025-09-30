import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.sound.sampled.*;
import java.util.Random;

public class AudioSignalGenerator extends JFrame {
    private static final int SAMPLE_RATE = 44100;
    private static final double DURATION = 10.0; // секунды

    private JPanel waveformPanel;
    private JComboBox<String> signalTypeBox;
    private JSlider frequencySlider;
    private JSlider dutySlider;
    private JSlider amplitudeSlider;
    private JButton playButton;
    private JButton generatePolyButton;
    private JButton modulationButton;

    private double[] currentSignal;
    private Clip audioClip;

    public AudioSignalGenerator() {
        setTitle("Генератор звуковых сигналов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        initializeComponents();
        layoutComponents();
        addListeners();

        // Генерируем начальный сигнал
        generateSignal();
    }
    private void generateFM(double[] signal, String carrierType, double carrierFreq,
                            double modFreq, double amplitude, double modDepth, double dutyCycle) {
        double phase = 0; // накопленная фаза для FM
        int samples = signal.length;

        // Генератор несущей с произвольной формой, отрезки 0..1
        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLE_RATE;

            // Модулирующий сигнал (от -1 до 1)
            double mod = 0;
            double modPhase = (modFreq * t) % 1.0;
            switch ("Синусоида") { // можно добавить выбор формы модульного сигнала
                case "Синусоида": mod = Math.sin(2 * Math.PI * modFreq * t); break;
                case "Импульс": mod = (modPhase < 0.5 ? 1 : -1); break;
                case "Треугольная": mod = (modPhase < 0.5 ? 4 * modPhase - 1 : 3 - 4 * modPhase); break;
                case "Пилообразная": mod = 2 * modPhase - 1; break;
            }

            // Текущая частота с учётом модуляции
            double currentFreq = carrierFreq + modDepth * mod * carrierFreq;

            // Накопление фазы
            phase += 2 * Math.PI * currentFreq / SAMPLE_RATE;

            // Несущая любой формы (от -1 до 1)
            double carrierValue = 0;
            double carrierPhase = (phase / (2 * Math.PI)) % 1.0;
            switch (carrierType) {
                case "Синусоида": carrierValue = Math.sin(phase); break;
                case "Импульс": carrierValue = (carrierPhase < dutyCycle ? 1 : -1); break;
                case "Треугольная": carrierValue = (carrierPhase < 0.5 ? 4 * carrierPhase - 1 : 3 - 4 * carrierPhase); break;
                case "Пилообразная": carrierValue = 2 * carrierPhase - 1; break;
            }

            signal[i] = amplitude * carrierValue;
        }
    }


    private void initializeComponents() {
        // Панель для отображения сигнала
        waveformPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawWaveform(g);
            }
        };
        waveformPanel.setBackground(Color.BLACK);
        waveformPanel.setPreferredSize(new Dimension(800, 300));

        // Элементы управления
        signalTypeBox = new JComboBox<>(new String[]{
                "Синусоида", "Импульс", "Треугольная", "Пилообразная", "Шум"
        });

        frequencySlider = new JSlider(50, 2000, 440);
        frequencySlider.setMajorTickSpacing(500);
        frequencySlider.setPaintTicks(true);
        frequencySlider.setPaintLabels(true);

        dutySlider = new JSlider(10, 90, 50);
        dutySlider.setMajorTickSpacing(20);
        dutySlider.setPaintTicks(true);
        dutySlider.setPaintLabels(true);

        amplitudeSlider = new JSlider(1, 100, 50);
        amplitudeSlider.setMajorTickSpacing(25);
        amplitudeSlider.setPaintTicks(true);
        amplitudeSlider.setPaintLabels(true);

        playButton = new JButton("Воспроизвести");
        generatePolyButton = new JButton("Полифонический сигнал");
        modulationButton = new JButton("Модуляция");
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());

        // Панель с осциллограммой
        add(waveformPanel, BorderLayout.CENTER);

        // Панель управления
        JPanel controlPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Тип сигнала
        gbc.gridx = 0; gbc.gridy = 0;
        controlPanel.add(new JLabel("Тип сигнала:"), gbc);
        gbc.gridx = 1;
        controlPanel.add(signalTypeBox, gbc);

        // Частота
        gbc.gridx = 0; gbc.gridy = 1;
        controlPanel.add(new JLabel("Частота (Гц):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        controlPanel.add(frequencySlider, gbc);

        // Скважность (для импульса)
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        controlPanel.add(new JLabel("Скважность (%):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        controlPanel.add(dutySlider, gbc);

        // Амплитуда
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        controlPanel.add(new JLabel("Амплитуда (%):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        controlPanel.add(amplitudeSlider, gbc);

        // Кнопки
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1;
        controlPanel.add(playButton, gbc);
        gbc.gridx = 1;
        controlPanel.add(generatePolyButton, gbc);
        gbc.gridx = 2;
        controlPanel.add(modulationButton, gbc);

        add(controlPanel, BorderLayout.SOUTH);
    }

    private void addListeners() {
        signalTypeBox.addActionListener(e -> generateSignal());
        frequencySlider.addChangeListener(e -> generateSignal());
        dutySlider.addChangeListener(e -> generateSignal());
        amplitudeSlider.addChangeListener(e -> generateSignal());

        playButton.addActionListener(e -> playSignal());
        generatePolyButton.addActionListener(e -> generatePolyphonicSignal());
        modulationButton.addActionListener(e -> generateModulatedSignal());
    }

    private void generateSignal() {
        int samples = (int) (SAMPLE_RATE * DURATION);
        currentSignal = new double[samples];

        String signalType = (String) signalTypeBox.getSelectedItem();
        double frequency = frequencySlider.getValue();
        double amplitude = amplitudeSlider.getValue() / 100.0;
        double dutyCycle = dutySlider.getValue() / 100.0;

        switch (signalType) {
            case "Синусоида":
                generateSine(currentSignal, frequency, amplitude);
                break;
            case "Импульс":
                generatePulse(currentSignal, frequency, amplitude, dutyCycle);
                break;
            case "Треугольная":
                generateTriangle(currentSignal, frequency, amplitude);
                break;
            case "Пилообразная":
                generateSawtooth(currentSignal, frequency, amplitude);
                break;
            case "Шум":
                generateNoise(currentSignal, amplitude);
                break;
        }

        waveformPanel.repaint();
    }

    // 1а. Генерация различных форм сигналов
    private void generateSine(double[] signal, double frequency, double amplitude) {
        for (int i = 0; i < signal.length; i++) {
            double t = (double) i / SAMPLE_RATE;
            signal[i] = amplitude * Math.sin(2 * Math.PI * frequency * t);
        }
    }

    private void generatePulse(double[] signal, double frequency, double amplitude, double dutyCycle) {
        for (int i = 0; i < signal.length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double phase = (frequency * t) % 1.0;
            signal[i] = (phase < dutyCycle) ? amplitude : -amplitude;
        }
    }

    private void generateTriangle(double[] signal, double frequency, double amplitude) {
        for (int i = 0; i < signal.length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double phase = (frequency * t) % 1.0;
            if (phase < 0.5) {
                signal[i] = amplitude * (4 * phase - 1);
            } else {
                signal[i] = amplitude * (3 - 4 * phase);
            }
        }
    }

    private void generateSawtooth(double[] signal, double frequency, double amplitude) {
        for (int i = 0; i < signal.length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double phase = (frequency * t) % 1.0;
            signal[i] = amplitude * (2 * phase - 1);
        }
    }

    private void generateNoise(double[] signal, double amplitude) {
        Random random = new Random();
        for (int i = 0; i < signal.length; i++) {
            signal[i] = amplitude * (2 * random.nextDouble() - 1);
        }
    }

    // 1б. Генерация полифонического сигнала
    private void generatePolyphonicSignal() {
        int samples = (int) (SAMPLE_RATE * DURATION);
        double[] polyphonicSignal = new double[samples];

        // Суммируем несколько сигналов разных частот
        double[] frequencies = {220, 330, 440, 550}; // Аккорд
        double[] amplitudes = {0.3, 0.25, 0.3, 0.15};

        for (int f = 0; f < frequencies.length; f++) {
            double[] tempSignal = new double[samples];
            generateSine(tempSignal, frequencies[f], amplitudes[f]);

            // Добавляем к общему сигналу
            for (int i = 0; i < samples; i++) {
                polyphonicSignal[i] += tempSignal[i];
            }
        }

        // Нормализуем сигнал
        double maxValue = 0;
        for (double value : polyphonicSignal) {
            maxValue = Math.max(maxValue, Math.abs(value));
        }
        if (maxValue > 0) {
            for (int i = 0; i < polyphonicSignal.length; i++) {
                polyphonicSignal[i] /= maxValue;
            }
        }

        currentSignal = polyphonicSignal;
        waveformPanel.repaint();

        JOptionPane.showMessageDialog(this,
                "Создан полифонический сигнал из 4 синусоид:\n" +
                        "220 Гц, 330 Гц, 440 Гц, 550 Гц",
                "Полифонический сигнал", JOptionPane.INFORMATION_MESSAGE);
    }

    // 1в. Генерация сигналов с модуляцией
    private void generateModulatedSignal() {
        String[] modulationTypes = {"Амплитудная модуляция", "Частотная модуляция"};
        String[] signalTypes = {"Синусоида", "Импульс", "Треугольная", "Пилообразная"};

        String modType = (String) JOptionPane.showInputDialog(this,
                "Выберите тип модуляции:", "Модуляция",
                JOptionPane.QUESTION_MESSAGE, null, modulationTypes, modulationTypes[0]);
        if (modType == null) return;

        String carrierType = (String) JOptionPane.showInputDialog(this,
                "Выберите форму НЕСУЩЕГО сигнала:", "Несущий сигнал",
                JOptionPane.QUESTION_MESSAGE, null, signalTypes, signalTypes[0]);
        if (carrierType == null) return;

        String modulatorType = (String) JOptionPane.showInputDialog(this,
                "Выберите форму МОДУЛИРУЮЩЕГО сигнала:", "Модулятор",
                JOptionPane.QUESTION_MESSAGE, null, signalTypes, signalTypes[0]);
        if (modulatorType == null) return;

        int samples = (int) (SAMPLE_RATE * DURATION);
        double[] modulatedSignal = new double[samples];

        double carrierFreq = frequencySlider.getValue();
        double modFreq = 1.0; // Частота модулятора для FM
        double amplitude = amplitudeSlider.getValue() / 100.0;
        double modDepth = 0.5; // Глубина модуляции
        double dutyCycle = dutySlider.getValue() / 100.0;

        if (modType.equals("Амплитудная модуляция")) {
            // Генерация AM
            for (int i = 0; i < samples; i++) {
                double t = (double) i / SAMPLE_RATE;

                // Модулятор (-1..1)
                double mod = 0;
                double modPhase = (modFreq * t) % 1.0;
                switch (modulatorType) {
                    case "Синусоида": mod = Math.sin(2 * Math.PI * modFreq * t); break;
                    case "Импульс": mod = (modPhase < 0.5 ? 1 : -1); break;
                    case "Треугольная": mod = (modPhase < 0.5 ? 4 * modPhase - 1 : 3 - 4 * modPhase); break;
                    case "Пилообразная": mod = 2 * modPhase - 1; break;
                }

                // Несущая
                double carrierValue = 0;
                double carrierPhase = (carrierFreq * t) % 1.0;
                switch (carrierType) {
                    case "Синусоида": carrierValue = Math.sin(2 * Math.PI * carrierFreq * t); break;
                    case "Импульс": carrierValue = (carrierPhase < dutyCycle ? 1 : -1); break;
                    case "Треугольная": carrierValue = (carrierPhase < 0.5 ? 4 * carrierPhase - 1 : 3 - 4 * carrierPhase); break;
                    case "Пилообразная": carrierValue = 2 * carrierPhase - 1; break;
                }

                modulatedSignal[i] = amplitude * (1 + modDepth * mod) * carrierValue;
            }
        } else {
            // Генерация FM с любой несущей
            double phase = 0;
            for (int i = 0; i < samples; i++) {
                double t = (double) i / SAMPLE_RATE;

                // Модулятор (-1..1)
                double mod = 0;
                double modPhase = (modFreq * t) % 1.0;
                switch (modulatorType) {
                    case "Синусоида": mod = Math.sin(2 * Math.PI * modFreq * t); break;
                    case "Импульс": mod = (modPhase < 0.5 ? 1 : -1); break;
                    case "Треугольная": mod = (modPhase < 0.5 ? 4 * modPhase - 1 : 3 - 4 * modPhase); break;
                    case "Пилообразная": mod = 2 * modPhase - 1; break;
                }

                // Текущая частота с учётом модуляции
                double currentFreq = carrierFreq + modDepth * mod * carrierFreq;

                // Накопление фазы
                phase += 2 * Math.PI * currentFreq / SAMPLE_RATE;

                // Несущая любой формы
                double carrierValue = 0;
                double carrierPhase = (phase / (2 * Math.PI)) % 1.0;
                switch (carrierType) {
                    case "Синусоида": carrierValue = Math.sin(phase); break;
                    case "Импульс": carrierValue = (carrierPhase < dutyCycle ? 1 : -1); break;
                    case "Треугольная": carrierValue = (carrierPhase < 0.5 ? 4 * carrierPhase - 1 : 3 - 4 * carrierPhase); break;
                    case "Пилообразная": carrierValue = 2 * carrierPhase - 1; break;
                }

                modulatedSignal[i] = amplitude * carrierValue;
            }
        }

        currentSignal = modulatedSignal;
        waveformPanel.repaint();

        String fmNote = modType.equals("Частотная модуляция") ? " (несущая любой формы для FM)" : "";
        JOptionPane.showMessageDialog(this,
                String.format("Создан сигнал с %s\nНесущий: %s (%.0f Гц)\nМодулятор: %s (%.1f Гц)%s",
                        modType, carrierType, carrierFreq, modulatorType, modFreq, fmNote),
                "Модулированный сигнал", JOptionPane.INFORMATION_MESSAGE);
    }

    private void drawWaveform(Graphics g) {
        if (currentSignal == null) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = waveformPanel.getWidth();
        int height = waveformPanel.getHeight();
        int centerY = height / 2;

        // Рисуем сетку
        g2.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= 10; i++) {
            int y = i * height / 10;
            g2.drawLine(0, y, width, y);
        }
        for (int i = 0; i <= 10; i++) {
            int x = i * width / 10;
            g2.drawLine(x, 0, x, height);
        }

        // Рисуем осциллограмму
        g2.setColor(Color.GREEN);
        g2.setStroke(new BasicStroke(2));

        int samplesPerPixel = Math.max(1, currentSignal.length / width);

        for (int x = 0; x < width - 1; x++) {
            int sampleIndex1 = (x * currentSignal.length) / width;
            int sampleIndex2 = ((x + 1) * currentSignal.length) / width;

            if (sampleIndex1 >= currentSignal.length) sampleIndex1 = currentSignal.length - 1;
            if (sampleIndex2 >= currentSignal.length) sampleIndex2 = currentSignal.length - 1;

            int y1 = centerY - (int) (currentSignal[sampleIndex1] * centerY * 0.8);
            int y2 = centerY - (int) (currentSignal[sampleIndex2] * centerY * 0.8);

            g2.drawLine(x, y1, x + 1, y2);
        }

        // Информация о сигнале
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        String info = String.format("Тип: %s | Частота: %d Гц | Амплитуда: %d%% | Скважность: %d%%",
                signalTypeBox.getSelectedItem(),
                frequencySlider.getValue(),
                amplitudeSlider.getValue(),
                dutySlider.getValue());
        g2.drawString(info, 10, 20);
    }

    private void playSignal() {
        if (currentSignal == null) return;

        try {
            // Останавливаем предыдущее воспроизведение
            if (audioClip != null) {
                audioClip.stop();
                audioClip.close();
            }

            // Конвертируем в байты
            byte[] audioData = new byte[currentSignal.length * 2];
            for (int i = 0; i < currentSignal.length; i++) {
                short sample = (short) (currentSignal[i] * Short.MAX_VALUE);
                audioData[i * 2] = (byte) (sample & 0xFF);
                audioData[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }

            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(Clip.class, format);

            audioClip = (Clip) AudioSystem.getLine(info);
            audioClip.open(format, audioData, 0, audioData.length);
            audioClip.start();

        } catch (LineUnavailableException e) {
            JOptionPane.showMessageDialog(this, "Ошибка воспроизведения: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Если не удалось установить системный L&F, используем по умолчанию
                System.out.println("Не удалось установить системный Look and Feel: " + e.getMessage());
            }
            new AudioSignalGenerator().setVisible(true);
        });
    }
}