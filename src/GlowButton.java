import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * ATOMIC COMPONENT (custom): JButton dengan gradient dan efek glow animasi saat di-hover.
 * Event Adapter yang dipakai: MouseAdapter (mouseEntered & mouseExited).
 */
public class GlowButton extends JButton {
    private final Color c1;
    private final Color c2;
    private float hover = 0f;
    private float target = 0f;
    private Timer anim;

    public GlowButton(String text, Color c1, Color c2) {
        super(text);
        this.c1 = c1;
        this.c2 = c2;

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        anim = new Timer(15, e -> {
            hover += (target - hover) * 0.2f;
            if (Math.abs(target - hover) < 0.01f) {
                hover = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { target = 1f; anim.start(); }
            @Override public void mouseExited(MouseEvent e)  { target = 0f; anim.start(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int pad = 5;
        int press = getModel().isPressed() ? 1 : 0;

        // Glow di belakang tombol
        for (int i = 5; i >= 1; i--) {
            int a = (int) (hover * 22 / i * 1.6f);
            g2.setColor(new Color(c1.getRed(), c1.getGreen(), c1.getBlue(), Math.min(255, a)));
            g2.fillRoundRect(pad - i, pad - i + press, w - 2 * pad + 2 * i, h - 2 * pad + 2 * i, 18 + i, 18 + i);
        }

        // Badan tombol (gradient)
        Color a = blend(c1, Color.WHITE, hover * 0.18f);
        Color b = blend(c2, Color.WHITE, hover * 0.18f);
        g2.setPaint(new GradientPaint(0, 0, a, w, h, b));
        g2.fillRoundRect(pad, pad + press, w - 2 * pad, h - 2 * pad, 16, 16);

        // Teks
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + press;
        g2.setColor(getForeground());
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }

    private static Color blend(Color a, Color b, float t) {
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl);
    }
}
