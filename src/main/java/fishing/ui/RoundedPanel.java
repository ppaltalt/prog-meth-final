package fishing.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * A panel with a dark, see-through, rounded background, so text stays readable over any sky.
 */
public class RoundedPanel extends JPanel {

    private static final int CORNER = 20;

    /**
     * @param layout how the panel arranges its children
     */
    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.PANEL);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER, CORNER);
        g2.dispose();
        super.paintComponent(g);
    }
}
