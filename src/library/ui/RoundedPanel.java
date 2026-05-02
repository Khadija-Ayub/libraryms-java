package library.ui;

import library.util.UIConstants;
import javax.swing.*;
import java.awt.*;

/**
 * A JPanel with rounded corners and optional border.
 * Used as card containers throughout the UI.
 */
public class RoundedPanel extends JPanel {

    private final int radius;
    private final Color borderColor;
    private final boolean hasBorder;

    public RoundedPanel(int radius) {
        this(radius, UIConstants.BG_CARD, null);
    }

    public RoundedPanel(int radius, Color bg, Color border) {
        this.radius      = radius;
        this.borderColor = border;
        this.hasBorder   = border != null;
        setBackground(bg);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        if (hasBorder) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
    }
}
