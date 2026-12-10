import javax.swing.*;
import java.awt.*;

/**
 * Custom renderer untuk JList: setiap tugas tampil sebagai kartu bergaya neon.
 * Implementasi interface: ListCellRenderer&lt;Task&gt;.
 */
public class TaskCellRenderer extends JPanel implements ListCellRenderer<Task> {
    private final JLabel icon = new JLabel();
    private final JLabel title = new JLabel();
    private final JLabel meta = new JLabel();
    private boolean selected;
    private Color accent = Color.CYAN;

    public TaskCellRenderer() {
        setLayout(new BorderLayout(14, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 14));

        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 22));
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        meta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        meta.setForeground(new Color(0x8F98C9));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(title);
        text.add(meta);

        add(icon, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Task> list, Task t, int index,
                                                  boolean isSelected, boolean hasFocus) {
        selected = isSelected;
        switch (t.getPriority()) {
            case "Tinggi": accent = new Color(0xFF4D8D); break;
            case "Sedang": accent = new Color(0xFFC857); break;
            default:       accent = new Color(0x00E5FF);
        }
        icon.setText(t.isDone() ? "\u2714" : (t.isImportant() ? "\u2605" : "\u25CF"));
        icon.setForeground(t.isDone() ? new Color(0x4ADE80) : accent);

        String safe = t.getTitle().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        title.setText(t.isDone() ? "<html><strike>" + safe + "</strike></html>" : safe);
        title.setForeground(t.isDone() ? new Color(0x6B7299) : new Color(0xE6EAFF));
        meta.setText("Prioritas " + t.getPriority()
                + (t.isImportant() ? "  \u2022  Penting" : "")
                + (t.isDone() ? "  \u2022  Selesai" : "  \u2022  Belum selesai"));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(selected ? new Color(0x262F5E) : new Color(0x151B34));
        g2.fillRoundRect(2, 3, w - 4, h - 6, 18, 18);
        if (selected) {
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 160));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(2, 3, w - 5, h - 7, 18, 18);
        }
        g2.setColor(accent);
        g2.fillRoundRect(2, 12, 5, h - 24, 5, 5);
        g2.dispose();
        super.paintComponent(g);
    }
}
