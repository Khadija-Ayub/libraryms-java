package library.ui;

import library.util.UIConstants;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Factory class for creating consistently styled Swing components.
 */
public class StyledComponents {

    // ── Buttons ───────────────────────────────────────
    public static JButton primaryButton(String text) {
        return styledButton(text, UIConstants.ACCENT, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, UIConstants.DANGER, Color.WHITE);
    }

    public static JButton successButton(String text) {
        return styledButton(text, UIConstants.SUCCESS, Color.WHITE);
    }

    public static JButton ghostButton(String text) {
        JButton btn = styledButton(text, UIConstants.BG_INPUT, UIConstants.TEXT_PRIMARY);
        btn.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1, true));
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), UIConstants.BTN_RADIUS, UIConstants.BTN_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(UIConstants.FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 36));

        // Hover effect
        Color hoverColor = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hoverColor); btn.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(bg); btn.repaint(); }
        });
        return btn;
    }

    // ── Text Fields ───────────────────────────────────
    public static JTextField styledField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.BG_INPUT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        field.setBackground(UIConstants.BG_INPUT);
        field.setForeground(UIConstants.TEXT_PRIMARY);
        field.setCaretColor(UIConstants.TEXT_PRIMARY);
        field.setFont(UIConstants.FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setOpaque(false);

        // Placeholder
        if (placeholder != null && !placeholder.isEmpty()) {
            field.setText(placeholder);
            field.setForeground(UIConstants.TEXT_MUTED);
            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    if (field.getText().equals(placeholder)) {
                        field.setText(""); field.setForeground(UIConstants.TEXT_PRIMARY);
                    }
                }
                @Override public void focusLost(FocusEvent e) {
                    if (field.getText().isEmpty()) {
                        field.setText(placeholder); field.setForeground(UIConstants.TEXT_MUTED);
                    }
                }
            });
        }
        return field;
    }

    public static JComboBox<String> styledCombo(String... items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBackground(UIConstants.BG_INPUT);
        combo.setForeground(UIConstants.TEXT_PRIMARY);
        combo.setFont(UIConstants.FONT_BODY);
        combo.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1, true));
        return combo;
    }

    // ── Labels ────────────────────────────────────────
    public static JLabel heading(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_HEADING);
        lbl.setForeground(UIConstants.TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel muted(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_SMALL);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        return lbl;
    }

    // ── Table ─────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setBackground(UIConstants.BG_CARD);
        table.setForeground(UIConstants.TEXT_PRIMARY);
        table.setFont(UIConstants.FONT_BODY);
        table.setRowHeight(UIConstants.ROW_HEIGHT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(UIConstants.ACCENT_SOFT);
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setGridColor(UIConstants.BORDER);

        // Header
        JTableHeader header = table.getTableHeader();
        header.setBackground(UIConstants.BG_PANEL);
        header.setForeground(UIConstants.TEXT_SECONDARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));
        header.setReorderingAllowed(false);

        // Alternating row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focused, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focused, row, col);
                if (!selected) {
                    setBackground(row % 2 == 0 ? UIConstants.BG_CARD : UIConstants.BG_TABLE_ALT);
                    setForeground(UIConstants.TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
    }

    public static JScrollPane styledScrollPane(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(UIConstants.BG_CARD);
        sp.getViewport().setBackground(UIConstants.BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1));
        sp.getVerticalScrollBar().setBackground(UIConstants.BG_PANEL);
        return sp;
    }

    // ── Form label ────────────────────────────────────
    public static JLabel formLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        return lbl;
    }

    // ── Section divider ───────────────────────────────
    public static JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.BORDER);
        sep.setBackground(UIConstants.BORDER);
        return sep;
    }

    // ── Stat card ─────────────────────────────────────
    public static RoundedPanel statCard(String value, String label, Color accent) {
        RoundedPanel card = new RoundedPanel(UIConstants.CARD_RADIUS, UIConstants.BG_CARD, UIConstants.BORDER);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(160, 90));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLbl.setForeground(accent);
        valLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLbl = new JLabel(label);
        lblLbl.setFont(UIConstants.FONT_SMALL);
        lblLbl.setForeground(UIConstants.TEXT_SECONDARY);
        lblLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(valLbl);
        inner.add(Box.createVerticalStrut(3));
        inner.add(lblLbl);

        card.add(inner);
        return card;
    }
}
