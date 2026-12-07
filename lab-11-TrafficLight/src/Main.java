import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JFrame frame = new JFrame("Traffic Light Controller");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(300, 500); // Boyutu biraz artırdık
                frame.setLocationRelativeTo(null);
                frame.setLayout(new BorderLayout());

                TrafficLightPanel lightPanel = new TrafficLightPanel();
                frame.add(lightPanel, BorderLayout.CENTER);

                JButton restartButton = new JButton("Restart");
                restartButton.setFont(new Font("Arial", Font.BOLD, 16));

                restartButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        lightPanel.restartCycle();
                    }
                });

                JPanel buttonPanel = new JPanel();
                buttonPanel.add(restartButton);
                frame.add(buttonPanel, BorderLayout.SOUTH);

                frame.setVisible(true);
            }
        });
    }

    static class TrafficLightPanel extends JPanel {

        private enum LightState { RED, YELLOW, GREEN }

        private LightState currentState;
        private int secondsElapsed;
        private Timer timer;

        private final Color RED_ON = Color.RED;
        private final Color RED_OFF = new Color(100, 0, 0);
        private final Color YELLOW_ON = Color.YELLOW;
        private final Color YELLOW_OFF = new Color(100, 100, 0);
        private final Color GREEN_ON = Color.GREEN;
        private final Color GREEN_OFF = new Color(0, 100, 0);

        public TrafficLightPanel() {
            currentState = LightState.RED;
            secondsElapsed = 0;

            // Konsola başlangıç bilgisi
            System.out.println("Sistem Başladı: Kırmızı Işık 10 saniye yanacak.");

            timer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    secondsElapsed++;
                    updateState();
                    repaint();
                }
            });

            timer.start();
        }

        private void updateState() {
            if (currentState == LightState.RED && secondsElapsed >= 10) {
                currentState = LightState.YELLOW;
                secondsElapsed = 0;
                System.out.println("--> SARI IŞIK YANDI (3 saniye)");
            } else if (currentState == LightState.YELLOW && secondsElapsed >= 3) {
                currentState = LightState.GREEN;
                secondsElapsed = 0;
                System.out.println("--> YEŞİL IŞIK YANDI (7 saniye)");
            } else if (currentState == LightState.GREEN && secondsElapsed >= 7) {
                currentState = LightState.RED;
                secondsElapsed = 0;
                System.out.println("--> KIRMIZI IŞIK YANDI (10 saniye)");
            } else {
                // Her saniye konsola kalan süreyi yazdır (Test amaçlı)
                int kalanSure = 0;
                if(currentState == LightState.RED) kalanSure = 10 - secondsElapsed;
                if(currentState == LightState.YELLOW) kalanSure = 3 - secondsElapsed;
                if(currentState == LightState.GREEN) kalanSure = 7 - secondsElapsed;
                System.out.println(currentState + " - Kalan Saniye: " + kalanSure);
            }
        }

        public void restartCycle() {
            currentState = LightState.RED;
            secondsElapsed = 0;
            timer.restart();
            System.out.println("\n*** RESTART BUTONUNA BASILDI ***");
            System.out.println("Sistem Sıfırlandı: Kırmızı Işık 10 saniye yanacak.");
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(240, 240, 240));
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Lamba Gövdesi
            int housingWidth = 100;
            int housingHeight = 260;
            int xStart = (getWidth() - housingWidth) / 2;
            int yStart = 30; // Yukarıdan biraz boşluk bıraktık

            g2.setColor(Color.DARK_GRAY);
            g2.fillRoundRect(xStart, yStart, housingWidth, housingHeight, 30, 30);

            // Daireler
            int circleSize = 60;
            int circleX = xStart + (housingWidth - circleSize) / 2;
            int redY = yStart + 20;
            int yellowY = redY + circleSize + 20;
            int greenY = yellowY + circleSize + 20;

            // Işıkları Çiz
            g2.setColor(currentState == LightState.RED ? RED_ON : RED_OFF);
            g2.fillOval(circleX, redY, circleSize, circleSize);

            g2.setColor(currentState == LightState.YELLOW ? YELLOW_ON : YELLOW_OFF);
            g2.fillOval(circleX, yellowY, circleSize, circleSize);

            g2.setColor(currentState == LightState.GREEN ? GREEN_ON : GREEN_OFF);
            g2.fillOval(circleX, greenY, circleSize, circleSize);

            // --- EKLENEN ÖZELLİK: Ekranda Geri Sayım Gösterme ---
            int kalanSaniye = 0;
            if (currentState == LightState.RED) kalanSaniye = 10 - secondsElapsed;
            if (currentState == LightState.YELLOW) kalanSaniye = 3 - secondsElapsed;
            if (currentState == LightState.GREEN) kalanSaniye = 7 - secondsElapsed;

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 24));
            String text = "Kalan Süre: " + kalanSaniye + " sn";

            // Yazının boyutunu ölçüp ortalamak için
            FontMetrics fm = g2.getFontMetrics();
            int textX = (getWidth() - fm.stringWidth(text)) / 2;
            int textY = yStart + housingHeight + 40;

            g2.drawString(text, textX, textY);
        }
    }
}