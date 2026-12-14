import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/** Brainstorm: a Java quiz with a plum-and-mint look. Run: java QuizApp.java */
public class QuizApp extends JFrame {
    record Q(String text, String[] opts, int ans) {}
    static final Color BG = new Color(0x2B1B3D), CARD = new Color(0x3A2754), MINT = new Color(0x7CF2C2),
            ROSE = new Color(0xFF6F91), TXT = new Color(0xF4EFFA);
    final List<Q> qs = new ArrayList<>(List.of(
        new Q("Which keyword stops a class from being extended?", new String[]{"static", "final", "abstract", "private"}, 1),
        new Q("What is the default value of an int field?", new String[]{"null", "undefined", "0", "-1"}, 2),
        new Q("Which collection rejects duplicate elements?", new String[]{"ArrayList", "LinkedList", "HashSet", "Vector"}, 2),
        new Q("Which method starts a new thread?", new String[]{"run()", "start()", "begin()", "execute()"}, 1),
        new Q("A lambda expression targets which kind of type?", new String[]{"Any class", "Functional interface", "Enum", "Record"}, 1),
        new Q("Which statement frees you from closing a resource manually?", new String[]{"try-with-resources", "synchronized", "assert", "finally-only"}, 0)));
    int idx, score;
    boolean locked;

    static class Pill extends JButton {
        Color fill;
        Pill(String t, Color f, Color fg) {
            super(t); fill = f; setForeground(fg);
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
            setFont(new Font("SansSerif", Font.BOLD, 16)); setHorizontalAlignment(LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            g2.setColor(getModel().isRollover() ? fill.brighter() : fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
            g2.dispose(); super.paintComponent(g);
        }
    }
    static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }
    static JLabel label(String t, int size, Color c, int style) {
        JLabel l = new JLabel(t); l.setFont(new Font("Georgia", style, size)); l.setForeground(c); return l;
    }

    QuizApp() {
        super("Brainstorm - Java Quiz");
        Collections.shuffle(qs);
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(720, 640); setLocationRelativeTo(null);
        render();
    }

    void render() {
        if (idx >= qs.size()) { result(); return; }
        Q q = qs.get(idx); locked = false;
        JPanel root = new JPanel(new BorderLayout(0, 26)); root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel top = new JPanel(new BorderLayout(0, 10)); top.setOpaque(false);
        JPanel bar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(CARD); g2.fillRoundRect(0, 0, getWidth(), 10, 10, 10);
                g2.setColor(MINT); g2.fillRoundRect(0, 0, getWidth() * (idx + 1) / qs.size(), 10, 10, 10);
                g2.dispose();
            }
        };
        bar.setOpaque(false); bar.setPreferredSize(new Dimension(10, 10));
        top.add(label("Question " + (idx + 1) + " of " + qs.size() + "   |   Score " + score, 15, MINT, Font.BOLD), BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);

        JLabel ql = label("<html><body style='width:540px'>" + q.text() + "</body></html>", 28, TXT, Font.BOLD);
        JPanel opts = new JPanel(new GridLayout(4, 1, 0, 12)); opts.setOpaque(false);
        JLabel feedback = label(" ", 17, TXT, Font.ITALIC);
        Pill next = new Pill(idx + 1 == qs.size() ? "See my result" : "Next question", MINT, BG);
        next.setHorizontalAlignment(SwingConstants.CENTER); next.setVisible(false);
        next.addActionListener(e -> { idx++; render(); });

        Pill[] pills = new Pill[4];
        for (int i = 0; i < 4; i++) {
            final int n = i;
            pills[i] = new Pill((char) ('A' + i) + "    " + q.opts()[i], CARD, TXT);
            pills[i].addActionListener(e -> {
                if (locked) return;
                locked = true;
                pills[q.ans()].fill = MINT; pills[q.ans()].setForeground(BG);
                if (n == q.ans()) { score++; feedback.setText("Correct. Nicely done."); }
                else { pills[n].fill = ROSE; pills[n].setForeground(BG); feedback.setText("Not quite. The answer is " + q.opts()[q.ans()] + "."); }
                next.setVisible(true); root.repaint();
            });
            opts.add(pills[i]);
        }
        JPanel mid = new JPanel(new BorderLayout(0, 24)); mid.setOpaque(false);
        mid.add(ql, BorderLayout.NORTH); mid.add(opts, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 12)); bottom.setOpaque(false);
        bottom.add(feedback, BorderLayout.NORTH); bottom.add(next, BorderLayout.CENTER);
        root.add(top, BorderLayout.NORTH); root.add(mid, BorderLayout.CENTER); root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root); revalidate(); repaint();
    }

    void result() {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(BG);
        JPanel box = new JPanel(); box.setOpaque(false); box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        String msg = score == qs.size() ? "Flawless. You know your Java." : score >= qs.size() / 2 ? "Solid run. A few gaps to close." : "Good start. Try again and beat it.";
        JLabel big = label(score + " / " + qs.size(), 96, MINT, Font.BOLD), m = label(msg, 20, TXT, Font.PLAIN);
        Pill again = new Pill("Play again", MINT, BG); again.setHorizontalAlignment(SwingConstants.CENTER);
        again.addActionListener(e -> { idx = 0; score = 0; Collections.shuffle(qs); render(); });
        for (Component c : new Component[]{big, m, Box.createVerticalStrut(30), again}) { ((JComponent) c).setAlignmentX(0.5f); box.add(c); }
        p.add(box); setContentPane(p); revalidate(); repaint();
    }

    public static void main(String[] a) throws Exception {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        SwingUtilities.invokeLater(() -> new QuizApp().setVisible(true));
    }
}
