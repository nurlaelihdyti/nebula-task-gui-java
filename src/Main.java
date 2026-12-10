import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * NEBULA TASK - Eksplorasi GUI Java Swing (PBO).
 *
 * 1. Top-level Container   : JFrame (Main extends JFrame)
 * 2. Intermediate Container: JPanel, JScrollPane (+ custom StarfieldPanel)
 * 3. Atomic Component      : JLabel, JTextField, JComboBox, JCheckBox, JButton, JList, JProgressBar
 * 4. Layout Classes        : BorderLayout, GridBagLayout, GridLayout, FlowLayout, BoxLayout, CardLayout
 * 5. Event Listener        : ActionListener, ItemListener, ListSelectionListener, DocumentListener,
 *                            MouseAdapter, KeyAdapter, WindowAdapter
 */
public class Main extends JFrame {

    // ===== Palet warna =====
    static final Color BG     = new Color(0x0B0F1F);
    static final Color CARD   = new Color(0x151B34);
    static final Color CARD2  = new Color(0x1E2547);
    static final Color CYAN   = new Color(0x00E5FF);
    static final Color PURPLE = new Color(0x8E5CFF);
    static final Color PINK   = new Color(0xFF4D8D);
    static final Color GREEN  = new Color(0x4ADE80);
    static final Color AMBER  = new Color(0xFFC857);
    static final Color TEXT   = new Color(0xE6EAFF);
    static final Color MUTED  = new Color(0x8F98C9);

    private static final int MAX_TITLE = 40;

    // ===== Atomic components =====
    private final DefaultListModel<Task> model = new DefaultListModel<>();
    private final JList<Task> list = new JList<>(model);
    private final JTextField input = new JTextField();
    private final JLabel counter = new JLabel("0/" + MAX_TITLE);
    private final JComboBox<String> priority = new JComboBox<>(new String[]{"Tinggi", "Sedang", "Rendah"});
    private final JCheckBox important = new JCheckBox("Tandai penting \u2605");
    private final JLabel hint = new JLabel(" ");
    private final JLabel status = new JLabel("Siap. Tambahkan tugas pertamamu!");
    private final JLabel clock = new JLabel();
    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblDone = new JLabel("0");
    private final JLabel lblPending = new JLabel("0");
    private final JLabel lblImportant = new JLabel("0");
    private final JProgressBar progress = new JProgressBar(0, 100);

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private Timer progressTimer;
    private int progressTarget = 0;

    public Main() {
        super("Nebula Task \u2014 Eksplorasi GUI Java Swing");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());          // BorderLayout
        root.setBackground(BG);
        setContentPane(root);

        root.add(new StarfieldPanel("NEBULA TASK", "Planner tugas kuliah \u2022 Eksplorasi GUI Java Swing"),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));
        body.add(buildForm(), BorderLayout.WEST);
        body.add(buildContent(), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        registerListeners();

        // Data contoh
        model.addElement(new Task("Kerjakan tugas eksplorasi GUI PBO", "Tinggi", true));
        model.addElement(new Task("Buat README + screenshot", "Sedang", false));
        model.addElement(new Task("Belajar materi Event Listener", "Rendah", false));
        model.get(2).toggleDone();
        refreshStats();
    }

    // ============================================================
    //  PEMBENTUK UI
    // ============================================================

    /** Panel form (kiri) memakai GridBagLayout. */
    private JPanel buildForm() {
        JPanel p = roundedPanel(new GridBagLayout());                    // GridBagLayout
        p.setPreferredSize(new Dimension(290, 0));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 6, 0);

        JLabel head = label("\u2728 Tugas Baru", 18, true, CYAN);
        c.gridy = 0; c.insets = new Insets(0, 0, 16, 0);
        p.add(head, c);

        c.gridy = 1; c.insets = new Insets(0, 0, 6, 0);
        p.add(label("Judul tugas", 12, false, MUTED), c);

        styleField(input);
        c.gridy = 2;
        p.add(input, c);

        counter.setForeground(MUTED);
        counter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        counter.setHorizontalAlignment(SwingConstants.RIGHT);
        c.gridy = 3; c.insets = new Insets(0, 0, 14, 0);
        p.add(counter, c);

        c.gridy = 4; c.insets = new Insets(0, 0, 6, 0);
        p.add(label("Prioritas", 12, false, MUTED), c);

        styleCombo(priority);
        c.gridy = 5; c.insets = new Insets(0, 0, 14, 0);
        p.add(priority, c);

        important.setOpaque(false);
        important.setForeground(TEXT);
        important.setFocusPainted(false);
        important.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
        c.gridy = 6; c.insets = new Insets(0, 0, 4, 0);
        p.add(important, c);

        hint.setForeground(AMBER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        c.gridy = 7; c.insets = new Insets(0, 0, 18, 0);
        p.add(hint, c);

        // Tombol-tombol disusun GridLayout 3x1
        JPanel btns = new JPanel(new GridLayout(3, 1, 0, 4));            // GridLayout
        btns.setOpaque(false);
        GlowButton add = new GlowButton("\uFF0B  Tambah Tugas", CYAN.darker(), PURPLE);
        GlowButton toggle = new GlowButton("\u2714  Tandai Selesai", new Color(0x16A34A), new Color(0x0E7490));
        GlowButton del = new GlowButton("\u2716  Hapus Terpilih", PINK, new Color(0xB91C5B));
        add.setName("add"); toggle.setName("toggle"); del.setName("del");
        add.addActionListener(e -> addTask());
        toggle.addActionListener(e -> toggleSelected());
        del.addActionListener(e -> deleteSelected());
        btns.add(add); btns.add(toggle); btns.add(del);
        c.gridy = 8; c.insets = new Insets(0, 0, 0, 0);
        p.add(btns, c);

        // Pengisi ruang kosong di bawah
        c.gridy = 9; c.weighty = 1; c.fill = GridBagConstraints.BOTH;
        p.add(Box.createGlue(), c);
        return p;
    }

    /** Area konten (kanan): tombol navigasi (FlowLayout) + CardLayout berisi daftar & statistik. */
    private JPanel buildContent() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));  // FlowLayout
        nav.setOpaque(false);
        GlowButton tabList = new GlowButton("\uD83D\uDCCB  Daftar Tugas", PURPLE, new Color(0x5B3FD1));
        GlowButton tabStat = new GlowButton("\uD83D\uDCCA  Statistik", new Color(0x0891B2), CYAN.darker());
        tabList.addActionListener(e -> { cards.show(cardPanel, "list"); status.setText("Menampilkan daftar tugas"); });
        tabStat.addActionListener(e -> { cards.show(cardPanel, "stats"); status.setText("Menampilkan statistik"); refreshStats(); });
        nav.add(tabList);
        nav.add(tabStat);
        wrap.add(nav, BorderLayout.NORTH);

        // --- Kartu 1: daftar tugas dalam JScrollPane ---
        list.setBackground(BG);
        list.setCellRenderer(new TaskCellRenderer());
        list.setFixedCellHeight(66);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        // --- Kartu 2: statistik dengan BoxLayout ---
        JPanel stats = new JPanel();
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));          // BoxLayout
        stats.setOpaque(false);

        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);
        grid.add(statCard("Total", lblTotal, CYAN));
        grid.add(statCard("Selesai", lblDone, GREEN));
        grid.add(statCard("Belum", lblPending, AMBER));
        grid.add(statCard("Penting", lblImportant, PINK));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pl = label("Progres penyelesaian", 14, true, TEXT);
        pl.setAlignmentX(Component.LEFT_ALIGNMENT);

        progress.setStringPainted(true);
        progress.setForeground(CYAN);
        progress.setBackground(CARD);
        progress.setBorderPainted(false);
        progress.setFont(new Font("Segoe UI", Font.BOLD, 12));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        progress.setPreferredSize(new Dimension(300, 28));
        progress.setAlignmentX(Component.LEFT_ALIGNMENT);

        stats.add(Box.createVerticalStrut(8));
        stats.add(grid);
        stats.add(Box.createVerticalStrut(28));
        stats.add(pl);
        stats.add(Box.createVerticalStrut(10));
        stats.add(progress);
        stats.add(Box.createVerticalGlue());

        cardPanel.setOpaque(false);
        cardPanel.add(sp, "list");
        cardPanel.add(stats, "stats");
        wrap.add(cardPanel, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0x070A18));
        bar.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        status.setForeground(MUTED);
        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clock.setForeground(CYAN);
        clock.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bar.add(status, BorderLayout.WEST);
        bar.add(clock, BorderLayout.EAST);

        SimpleDateFormat fmt = new SimpleDateFormat("EEEE, dd MMM yyyy  \u2022  HH:mm:ss", new Locale("id", "ID"));
        clock.setText(fmt.format(new Date()));
        new Timer(1000, e -> clock.setText(fmt.format(new Date()))).start();
        return bar;
    }

    private JPanel statCard(String caption, JLabel number, Color color) {
        JPanel p = roundedPanel(new BorderLayout(0, 4));
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        number.setFont(new Font("Segoe UI", Font.BOLD, 38));
        number.setForeground(color);
        JLabel cap = label(caption, 13, false, MUTED);
        p.add(number, BorderLayout.CENTER);
        p.add(cap, BorderLayout.SOUTH);
        return p;
    }

    // ============================================================
    //  EVENT LISTENER
    // ============================================================
    private void registerListeners() {

        // ActionListener: tekan Enter pada JTextField
        input.addActionListener(e -> addTask());

        // DocumentListener: hitung karakter secara real-time
        input.getDocument().addDocumentListener(new DocumentListener() {
            private void update() { counter.setText(input.getText().length() + "/" + MAX_TITLE); }
            @Override public void insertUpdate(DocumentEvent e)  { update(); }
            @Override public void removeUpdate(DocumentEvent e)  { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });

        // ItemListener: JCheckBox
        important.addItemListener(e ->
                hint.setText(e.getStateChange() == ItemEvent.SELECTED
                        ? "\u2605 Tugas ini akan ditandai penting!" : " "));

        // ItemListener: JComboBox
        priority.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED)
                status.setText("Prioritas dipilih: " + e.getItem());
        });

        // ListSelectionListener: JList
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && list.getSelectedValue() != null)
                status.setText("Dipilih: " + list.getSelectedValue().getTitle());
        });

        // MouseAdapter: klik dua kali = ubah status selesai
        list.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) toggleSelected();
            }
        });

        // KeyAdapter: Delete = hapus, Enter/Spasi = toggle selesai
        list.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_DELETE: deleteSelected(); break;
                    case KeyEvent.VK_ENTER:
                    case KeyEvent.VK_SPACE:  toggleSelected(); break;
                    default: break;
                }
            }
        });

        // Batasi input maksimal MAX_TITLE karakter
        ((AbstractDocument) input.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override public void replace(FilterBypass fb, int off, int len, String text, AttributeSet a)
                    throws BadLocationException {
                int allowed = MAX_TITLE - (fb.getDocument().getLength() - len);
                if (allowed <= 0) return;
                if (text != null && text.length() > allowed) text = text.substring(0, allowed);
                super.replace(fb, off, len, text, a);
            }
        });

        // WindowAdapter: konfirmasi sebelum keluar
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                int ans = JOptionPane.showConfirmDialog(Main.this,
                        "Yakin ingin menutup Nebula Task?", "Konfirmasi",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (ans == JOptionPane.YES_OPTION) dispose();
            }
        });
    }

    // ============================================================
    //  LOGIKA
    // ============================================================
    private void addTask() {
        String t = input.getText().trim();
        if (t.isEmpty()) {
            status.setText("\u26A0 Judul tugas tidak boleh kosong!");
            flashError();
            return;
        }
        model.add(0, new Task(t, (String) priority.getSelectedItem(), important.isSelected()));
        input.setText("");
        important.setSelected(false);
        list.setSelectedIndex(0);
        status.setText("\u2705 Tugas ditambahkan: " + t);
        refreshStats();
        cards.show(cardPanel, "list");
    }

    private void toggleSelected() {
        Task t = list.getSelectedValue();
        if (t == null) { status.setText("Pilih tugas dulu."); return; }
        t.toggleDone();
        list.repaint();
        status.setText(t.isDone() ? "Selesai: " + t.getTitle() : "Dibuka kembali: " + t.getTitle());
        refreshStats();
    }

    private void deleteSelected() {
        int i = list.getSelectedIndex();
        if (i < 0) { status.setText("Pilih tugas dulu."); return; }
        String name = model.get(i).getTitle();
        model.remove(i);
        if (!model.isEmpty()) list.setSelectedIndex(Math.min(i, model.size() - 1));
        status.setText("\uD83D\uDDD1 Dihapus: " + name);
        refreshStats();
    }

    private void refreshStats() {
        int total = model.size(), done = 0, imp = 0;
        for (int i = 0; i < total; i++) {
            if (model.get(i).isDone()) done++;
            if (model.get(i).isImportant()) imp++;
        }
        lblTotal.setText(String.valueOf(total));
        lblDone.setText(String.valueOf(done));
        lblPending.setText(String.valueOf(total - done));
        lblImportant.setText(String.valueOf(imp));
        progressTarget = total == 0 ? 0 : done * 100 / total;

        // Progress bar bergerak halus menuju target
        if (progressTimer == null) {
            progressTimer = new Timer(12, e -> {
                int v = progress.getValue();
                if (v < progressTarget) progress.setValue(v + 1);
                else if (v > progressTarget) progress.setValue(v - 1);
                else ((Timer) e.getSource()).stop();
            });
        }
        if (!progressTimer.isRunning()) progressTimer.start();
    }

    /** Efek kilat merah pada input saat kosong. */
    private void flashError() {
        input.setBackground(new Color(0x5A1030));
        Timer t = new Timer(450, e -> input.setBackground(CARD2));
        t.setRepeats(false);
        t.start();
    }

    // ============================================================
    //  HELPER STYLING
    // ============================================================
    private static JPanel roundedPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI Symbol", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    private static void styleField(JTextField f) {
        f.setBackground(CARD2);
        f.setForeground(TEXT);
        f.setCaretColor(CYAN);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x343E75), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    private static void styleCombo(JComboBox<String> c) {
        c.setBackground(CARD2);
        c.setForeground(TEXT);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                setBackground(s ? PURPLE : CARD2);
                setForeground(TEXT);
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new Main().setVisible(true);
        });
    }
}
