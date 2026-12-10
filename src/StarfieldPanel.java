import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.util.Random;

/**
 * INTERMEDIATE CONTAINER (custom JPanel): header animasi.
 * Isi: bintang berkelap-kelip, bintang jatuh, planet dengan cincin & bulan yang mengorbit,
 * serta judul yang melayang naik-turun. Digerakkan oleh javax.swing.Timer.
 */
public class StarfieldPanel extends JPanel {
    private static final int STAR_COUNT = 110;

    private final float[] x = new float[STAR_COUNT];
    private final float[] y = new float[STAR_COUNT];
    private final float[] speed = new float[STAR_COUNT];
    private final float[] size = new float[STAR_COUNT];
    private final float[] phase = new float[STAR_COUNT];
    private final Random rnd = new Random();
    private final Timer timer;
    private final String title;
    private final String subtitle;

    private float tick = 0f;
    private float shootX, shootY, shootLife = 0f;

    public StarfieldPanel(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
        setPreferredSize(new Dimension(900, 120));
        setOpaque(true);

        for (int i = 0; i < STAR_COUNT; i++) {
            x[i] = rnd.nextFloat() * 1400;
            y[i] = rnd.nextFloat() * 160;
            speed[i] = 0.15f + rnd.nextFloat() * 0.9f;
            size[i] = 1f + rnd.nextFloat() * 2.2f;
            phase[i] = rnd.nextFloat() * 6.28f;
        }

        timer = new Timer(30, e -> {
            tick += 0.03f;
            for (int i = 0; i < STAR_COUNT; i++) {
                x[i] -= speed[i];
                if (x[i] < -4) {
                    x[i] = getWidth() + rnd.nextInt(40);
                    y[i] = rnd.nextFloat() * Math.max(1, getHeight());
                }
            }
            if (shootLife <= 0 && rnd.nextInt(110) == 0) {
                shootLife = 1f;
                shootX = getWidth() * (0.45f + rnd.nextFloat() * 0.55f);
                shootY = rnd.nextFloat() * getHeight() * 0.4f;
            }
            if (shootLife > 0) {
                shootX -= 16;
                shootY += 6;
                shootLife -= 0.03f;
            }
            repaint();
        });
    }

    @Override public void addNotify()    { super.addNotify(); timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        // Latar gradient
        g2.setPaint(new GradientPaint(0, 0, new Color(0x070A18), w, h, new Color(0x2A1458)));
        g2.fillRect(0, 0, w, h);

        // Cahaya nebula
        float r = Math.max(160, w * 0.28f);
        g2.setPaint(new RadialGradientPaint(w * 0.82f, h * 0.45f, r,
                new float[]{0f, 1f},
                new Color[]{new Color(142, 92, 255, 110), new Color(142, 92, 255, 0)}));
        g2.fillRect(0, 0, w, h);
        g2.setPaint(new RadialGradientPaint(w * 0.45f, h * 0.9f, r * 0.8f,
                new float[]{0f, 1f},
                new Color[]{new Color(0, 229, 255, 55), new Color(0, 229, 255, 0)}));
        g2.fillRect(0, 0, w, h);

        // Bintang berkelap-kelip
        for (int i = 0; i < STAR_COUNT; i++) {
            float a = 0.25f + 0.75f * (float) Math.abs(Math.sin(tick * 1.6 + phase[i]));
            g2.setColor(new Color(1f, 1f, 1f, Math.min(1f, a)));
            g2.fill(new Ellipse2D.Float(x[i], y[i], size[i], size[i]));
        }

        // Bintang jatuh
        if (shootLife > 0) {
            float al = Math.max(0f, Math.min(1f, shootLife));
            g2.setPaint(new GradientPaint(shootX, shootY, new Color(1f, 1f, 1f, al),
                    shootX + 90, shootY - 34, new Color(1f, 1f, 1f, 0f)));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) shootX, (int) shootY, (int) shootX + 90, (int) shootY - 34);
        }

        drawPlanet(g2, 62, h / 2);

        // Judul melayang
        int bob = (int) (Math.sin(tick * 1.2) * 3);
        Font tf = new Font("Segoe UI", Font.BOLD, 36);
        g2.setFont(tf);
        FontMetrics fm = g2.getFontMetrics();
        int tx = 118;
        int ty = h / 2 + 2 + bob;
        g2.setPaint(new GradientPaint(tx, 0, new Color(0x00E5FF), tx + fm.stringWidth(title), 0, new Color(0xFF4D8D)));
        g2.drawString(title, tx, ty);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2.setColor(new Color(0xB9C0F0));
        g2.drawString(subtitle, tx + 2, ty + 26);
        g2.dispose();
    }

    private void drawPlanet(Graphics2D g2, int cx, int cy) {
        int pr = 24;
        AffineTransform old = g2.getTransform();

        // Cincin bagian belakang
        g2.rotate(Math.toRadians(-22), cx, cy);
        g2.setStroke(new BasicStroke(3f));
        g2.setColor(new Color(255, 77, 141, 150));
        g2.drawOval(cx - 40, cy - 11, 80, 22);

        // Badan planet
        g2.setPaint(new RadialGradientPaint(cx - 8, cy - 8, pr * 1.5f,
                new float[]{0f, 1f},
                new Color[]{new Color(0x9B7BFF), new Color(0x2A1458)}));
        g2.fillOval(cx - pr, cy - pr, pr * 2, pr * 2);

        // Cincin bagian depan (setengah bawah)
        g2.setColor(new Color(0, 229, 255, 190));
        g2.drawArc(cx - 40, cy - 11, 80, 22, 180, 180);

        // Bulan mengorbit
        double ang = tick * 2.0;
        int mx = cx + (int) (Math.cos(ang) * 46);
        int my = cy + (int) (Math.sin(ang) * 14);
        g2.setColor(new Color(0xE6EAFF));
        g2.fillOval(mx - 4, my - 4, 8, 8);
        g2.setTransform(old);
    }
}
