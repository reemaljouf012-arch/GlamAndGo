package glamandgo;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Glam & Go - shared design toolbox.
 * Colors, fonts, images, buttons, cards, navbar and footer used by every page.
 * Pages use it with: import static glamandgo.Theme.*;
 */
public final class Theme {

    private Theme() { }

    // ===================== Colors =====================

    static final Color PINK_50  = new Color(0xFFF3F7);
    static final Color PINK_100 = new Color(0xFFE4EC);
    static final Color PINK_200 = new Color(0xF9CEDB);
    static final Color PINK_300 = new Color(0xEAB3C4);
    static final Color PINK_400 = new Color(0xD794AA);
    static final Color PINK_500 = new Color(0xC17690);
    static final Color PINK_600 = new Color(0xA05C74);
    static final Color PINK_700 = new Color(0x83455C);
    static final Color PINK_800 = new Color(0x693146);
    static final Color PINK_900 = new Color(0x4F1D31);
    static final Color PINK_950 = new Color(0x390C1F);

    // ===================== Fonts =====================

    static final Font HEADING_FONT = loadFont("/fonts/Recia-Medium.otf");
    static final Font TEXT_FONT = loadFont("/fonts/Sentient-Regular.otf");

    static Font loadFont(String path) {
        try (InputStream in = Home.class.getResourceAsStream(path)) {
            if (in != null) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, in);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                return f;
            }
        } catch (Exception e) {
            System.err.println("Could not load font: " + path);
        }
        return new Font(Font.SERIF, Font.PLAIN, 12);
    }

    static Font heading(float size) {
        return HEADING_FONT.deriveFont(Font.PLAIN, size);
    }

    static Font text(float size) {
        return TEXT_FONT.deriveFont(Font.PLAIN, size);
    }

    // Font fallback for customer names
    static Font nameFont(String value, float size) {
        Font customFont = heading(size);

        if (value == null || customFont.canDisplayUpTo(value) == -1) {
            return customFont;
        }

        return new Font(Font.SANS_SERIF, Font.PLAIN, Math.round(size));
    }

    // ===================== Images =====================

    static final Map<String, BufferedImage> IMAGES = new HashMap<>();

    static BufferedImage loadImage(String path) {
        if (IMAGES.containsKey(path)) return IMAGES.get(path);

        BufferedImage img = null;

        try {
            URL url = Home.class.getResource(path);
            if (url != null) img = ImageIO.read(url);
        } catch (Exception ignored) { }

        IMAGES.put(path, img);
        return img;
    }

    /** Draws the image so it fills the area (center-cropped). */
    static void drawCover(Graphics2D g, BufferedImage img,
                          int x, int y, int w, int h) {
        double s = Math.max(
                (double) w / img.getWidth(),
                (double) h / img.getHeight()
        );

        int dw = (int) Math.ceil(img.getWidth() * s);
        int dh = (int) Math.ceil(img.getHeight() * s);

        g.drawImage(img, x + (w - dw) / 2,
                y + (h - dh) / 2, dw, dh, null);
    }

    /** Draws the image fully visible inside the area (not cropped). */
    static void drawContain(Graphics2D g, BufferedImage img,
                            int x, int y, int w, int h) {
        double s = Math.min(
                (double) w / img.getWidth(),
                (double) h / img.getHeight()
        );

        int dw = (int) Math.round(img.getWidth() * s);
        int dh = (int) Math.round(img.getHeight() * s);

        g.drawImage(img, x + (w - dw) / 2,
                y + (h - dh) / 2, dw, dh, null);
    }

    static void placeholder(Graphics2D g, int w, int h, String hint) {
        g.setPaint(new GradientPaint(0, 0, PINK_100, w, h, PINK_300));
        g.fillRect(0, 0, w, h);
        g.setColor(PINK_800);
        g.setFont(text(14f));

        FontMetrics fm = g.getFontMetrics();
        String msg = "Add " + hint;

        g.drawString(msg, (w - fm.stringWidth(msg)) / 2,
                h / 2 + fm.getAscent() / 2);
    }

    static Graphics2D g2(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE);

        return g2;
    }

    static Path2D starShape(double cx, double cy,
                            double outer, double inner, int points) {
        Path2D s = new Path2D.Float();

        for (int i = 0; i < points * 2; i++) {
            double a = -Math.PI / 2 + i * Math.PI / points;
            double r = (i % 2 == 0) ? outer : inner;
            double x = cx + r * Math.cos(a);
            double y = cy + r * Math.sin(a);

            if (i == 0) s.moveTo(x, y);
            else s.lineTo(x, y);
        }

        s.closePath();
        return s;
    }

    // ===================== Small UI helpers =====================

    static JPanel vbox() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Wrapped text label. align = "left" | "center". */
    static JLabel htmlLabel(String text, int width,
                            String align, Font font, Color color) {
        String safe = text.replace("&", "&amp;");
        JLabel l = new JLabel("<html><div style='width:" + width
                + "px;text-align:" + align + ";'>" + safe
                + "</div></html>");
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    static <T extends JComponent> T fixedSize(T c) {
        c.setMaximumSize(c.getPreferredSize());
        return c;
    }

    static <T extends JComponent> T fixedHeight(T c) {
        c.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    static JPanel sectionTitle(String title, String subtitle,
                               Color titleColor, Color subColor) {
        JPanel p = vbox();

        JLabel t = label(title, heading(42f), titleColor);
        JLabel s = label(subtitle, text(18f), subColor);

        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(t);
        p.add(Box.createVerticalStrut(10));
        p.add(s);

        return p;
    }

    // ===================== Layout building blocks =====================

    static class FullWidth extends JPanel {
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE,
                    getPreferredSize().height);
        }
    }

    static class CenterLayout implements LayoutManager {
        private final int maxW;

        CenterLayout(int maxW) {
            this.maxW = maxW;
        }

        @Override
        public void addLayoutComponent(String name, Component comp) { }

        @Override
        public void removeLayoutComponent(Component comp) { }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            int h = p.getComponentCount() > 0
                    ? p.getComponent(0).getPreferredSize().height : 0;
            return new Dimension(maxW, h);
        }

        @Override
        public Dimension minimumLayoutSize(Container p) {
            return new Dimension(0, preferredLayoutSize(p).height);
        }

        @Override
        public void layoutContainer(Container p) {
            if (p.getComponentCount() == 0) return;

            int w = Math.min(p.getWidth(), maxW);
            p.getComponent(0).setBounds(
                    (p.getWidth() - w) / 2, 0, w, p.getHeight());
        }
    }

    static class Section extends FullWidth {
        Section(Color bg, int vPad, int maxW, JComponent content) {
            setLayout(new BorderLayout());
            setBackground(bg);
            setBorder(new EmptyBorder(vPad, 40, vPad, 40));

            JPanel centered = new JPanel(new CenterLayout(maxW));
            centered.setOpaque(false);
            centered.add(content);

            add(centered, BorderLayout.CENTER);
        }
    }

    static class PageBody extends JPanel implements Scrollable {
        PageBody() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Color.WHITE);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return Math.max(100, r.height - 60);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // ===================== Custom components =====================

    static class RoundedPanel extends JPanel {
        static final int SH = 6;

        private final int arc;
        private final Color fill;
        private final boolean shadow;

        RoundedPanel(int arc, Color fill, boolean shadow) {
            this.arc = arc;
            this.fill = fill;
            this.shadow = shadow;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);

            int w = getWidth(), h = getHeight();
            int m = shadow ? SH : 0;

            if (shadow) {
                for (int i = 0; i < SH; i++) {
                    g.setColor(new Color(79, 29, 49, 9));
                    int inset = SH - i;

                    g.fill(new RoundRectangle2D.Float(
                            inset, inset + 2,
                            w - 2 * inset, h - 2 * inset,
                            arc + i * 2, arc + i * 2));
                }
            }

            g.setColor(fill);
            g.fill(new RoundRectangle2D.Float(
                    m, m, w - 2 * m, h - 2 * m, arc, arc));

            g.dispose();
        }
    }

    static class PillButton extends JButton {
        private Color fill, fg, border, hoverFill;
        private final int padX, padY;
        private boolean hover;

        PillButton(String label, float fontSize, int padX, int padY) {
            super(label);

            this.padX = padX;
            this.padY = padY;

            setFont(text(fontSize));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        PillButton style(Color fill, Color fg,
                         Color border, Color hoverFill) {
            this.fill = fill;
            this.fg = fg;
            this.border = border;
            this.hoverFill = hoverFill;

            setForeground(fg);
            repaint();

            return this;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(
                    fm.stringWidth(getText()) + 2 * padX,
                    fm.getHeight() + 2 * padY);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);

            int w = getWidth(), h = getHeight();
            Color f = hover ? hoverFill : fill;

            if (f != null) {
                g.setColor(f);
                g.fillRoundRect(0, 0, w, h, h, h);
            }

            if (border != null) {
                g.setColor(border);
                g.setStroke(new BasicStroke(1.6f));
                g.drawRoundRect(1, 1, w - 3, h - 3, h - 2, h - 2);
            }

            g.setColor(fg);
            g.setFont(getFont());

            FontMetrics fm = g.getFontMetrics();

            g.drawString(getText(),
                    (w - fm.stringWidth(getText())) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());

            g.dispose();
        }
    }

    static class RoundedField extends JTextField {
        private final String placeholder;
        private final Color fill, border;

        RoundedField(String placeholder, int width,
                     Color fill, Color border) {
            this.placeholder = placeholder;
            this.fill = fill;
            this.border = border;

            setOpaque(false);
            setBorder(new EmptyBorder(8, 18, 8, 18));
            setFont(text(15f));
            setForeground(PINK_900);
            setCaretColor(PINK_900);
            setPreferredSize(new Dimension(width, 40));
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);

            int w = getWidth(), h = getHeight();

            g.setColor(fill);
            g.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, h, h));

            g.setColor(border);
            g.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, h, h));

            if (getText().isEmpty()) {
                g.setColor(PINK_500);
                g.setFont(getFont());

                FontMetrics fm = g.getFontMetrics();

                g.drawString(placeholder, getInsets().left,
                        (h - fm.getHeight()) / 2 + fm.getAscent());
            }

            g.dispose();
            super.paintComponent(gr);
        }
    }

    static class IconButton extends JComponent {
        private final boolean cart;
        private boolean hover;

        IconButton(boolean cart, Runnable action) {
            this.cart = cart;
            setPreferredSize(new Dimension(32, 32));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);

            g.setColor(hover ? PINK_300 : PINK_50);
            g.setStroke(new BasicStroke(2.2f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g.translate(2, 2);

            if (cart) {
                Path2D p = new Path2D.Float();

                p.moveTo(0, 3);
                p.lineTo(4, 3);
                p.lineTo(8, 16);
                p.lineTo(21, 16);
                p.lineTo(24, 6);
                p.lineTo(5.5, 6);

                g.draw(p);
                g.fill(new Ellipse2D.Float(9, 20, 4, 4));
                g.fill(new Ellipse2D.Float(18, 20, 4, 4));
            } else {
                g.draw(new Ellipse2D.Float(8, 2, 12, 12));
                g.draw(new Arc2D.Float(3, 17, 22, 20, 0, 180, Arc2D.OPEN));
            }

            g.dispose();
        }
    }

    static class Stars extends JComponent {
        private final double rating;
        private final int size;

        Stars(double rating, int size) {
            this.rating = rating;
            this.size = size;
            setPreferredSize(new Dimension(5 * (size + 4) - 4, size));
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);
            g.setStroke(new BasicStroke(1.2f));

            for (int i = 0; i < 5; i++) {
                Path2D s = starShape(
                        i * (size + 4) + size / 2.0,
                        size / 2.0,
                        size / 2.0 - 0.5,
                        size / 4.5,
                        5
                );

                g.setColor(PINK_500);

                if (i < Math.round(rating)) g.fill(s);
                else g.draw(s);
            }

            g.dispose();
        }
    }

    /** Product card image area with badge. */
    static class ProductTile extends JComponent {
        private final Product product;

        ProductTile(Product product, Runnable onOpen) {
            this.product = product;

            setPreferredSize(new Dimension(250, 280));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onOpen.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);

            int sh = RoundedPanel.SH;
            int w = getWidth(), h = getHeight();
            int arc = 28;

            for (int i = 0; i < sh; i++) {
                g.setColor(new Color(79, 29, 49, 9));
                int inset = sh - i;

                g.fill(new RoundRectangle2D.Float(
                        inset, inset + 2,
                        w - 2 * inset, h - 2 * inset,
                        arc + i * 2, arc + i * 2));
            }

            RoundRectangle2D card = new RoundRectangle2D.Float(
                    sh, sh, w - 2 * sh, h - 2 * sh, arc, arc);

            g.setColor(Color.WHITE);
            g.fill(card);

            Graphics2D gi = (Graphics2D) g.create();
            gi.clip(card);

            BufferedImage img = loadImage(product.image);

            if (img != null) {
                drawContain(gi, img, sh + 28, sh + 44,
                        w - 2 * sh - 56, h - 2 * sh - 70);
            } else {
                gi.setColor(PINK_50);
                gi.fill(card);
                gi.setColor(PINK_500);
                gi.setFont(text(13f));

                FontMetrics fm = gi.getFontMetrics();
                String msg = "Add " + product.image;

                gi.drawString(msg, (w - fm.stringWidth(msg)) / 2,
                        h / 2 + fm.getAscent() / 2);
            }

            gi.dispose();

            if (product.badge != null) {
                g.setFont(text(13f));

                FontMetrics fm = g.getFontMetrics();
                int bw = fm.stringWidth(product.badge) + 26;
                int bh = 26;

                g.setColor(PINK_800);
                g.fillRoundRect(sh + 14, sh + 14, bw, bh, bh, bh);

                g.setColor(Color.WHITE);
                g.drawString(product.badge, sh + 14 + 13,
                        sh + 14 + (bh - fm.getHeight()) / 2 + fm.getAscent());
            }

            g.dispose();
        }
    }

    // ===================== Product data =====================

    static class Product {
        final String name, desc, category, badge, image;
        final double price, rating;
        final int quantity, salesCount;

        Product(String name, String desc, String category,
                String badge, double price, double rating,
                String image, int quantity, int salesCount) {
            this.name = name;
            this.desc = desc;
            this.category = category;
            this.badge = badge;
            this.price = price;
            this.rating = rating;
            this.image = image;
            this.quantity = quantity;
            this.salesCount = salesCount;
        }
    }

    static final Product[] PRODUCTS = {
        new Product("Silk Repair Serum", "A finishing serum for a smooth, glossy look.", "Hair Care", "Best seller", 48, 4, "/images/product1.jpg", 12, 320),
        new Product("Rose Glow Cream", "A face cream for a dewy finish.", "Skincare", null, 62, 5, "/images/product2.jpg", 8, 210),
        new Product("Gentle Foam Cleanser", "A foaming face wash for daily cleansing.", "Skincare", "New", 56, 4, "/images/product3.jpg", 15, 95),
        new Product("Velvet Matte Lipstick", "A lipstick with a velvety matte finish.", "Makeup", null, 45, 4, "/images/product4.jpg", 0, 180),
        new Product("Keratin Hair Mask", "A conditioning mask for wash days.", "Hair Care", null, 52, 5, "/images/product5.jpg", 6, 150),
        new Product("Cuticle Care Oil", "A nail oil for dry cuticles.", "Nails", "New", 28, 4, "/images/product6.jpg", 20, 70),
        new Product("Radiance Foundation", "A foundation with a luminous finish.", "Makeup", null, 70, 4, "/images/product7.jpg", 9, 130),
        new Product("Daily Sun Shield", "A sunscreen for your daytime routine.", "Skincare", "Best seller", 45, 5, "/images/product8.jpg", 11, 290),
        new Product("Argan Hair Oil", "A hair oil for smoothing dry ends.", "Hair Care", null, 64, 4, "/images/product9.jpg", 7, 115),
        new Product("Soft Pink Nail Polish", "A soft pink polish for a classic manicure.", "Nails", null, 22, 4, "/images/product10.jpg", 25, 160),
        new Product("Hydrating Lip Balm", "A moisturizing balm for dry lips.", "Skincare", null, 24, 3, "/images/product11.jpg", 0, 60),
        new Product("Silky Blush", "A blush for a soft wash of cheek color.", "Makeup", "New", 58, 5, "/images/product12.jpg", 14, 85),
        new Product("Moisture Shampoo", "A moisturizing shampoo for wash days.", "Hair Care", null, 39, 4, "/images/product13.jpg", 18, 200),
        new Product("Nail Strengthener", "A nail treatment for brittle nails.", "Nails", null, 34, 3, "/images/product14.jpg", 0, 40),
        new Product("Volume Mascara", "A mascara for fuller-looking lashes.", "Makeup", "Best seller", 55, 5, "/images/product15.jpg", 10, 305),
        new Product("Night Repair Cream", "A face moisturizer for evening use.", "Skincare", null, 120, 5, "/images/product16.jpg", 4, 75),
        new Product("Heat Protect Spray", "A styling spray for use before heat tools.", "Hair Care", "New", 42, 4, "/images/product17.jpg", 13, 100),
        new Product("Gel Polish Set", "A set of gel shades for mixing and matching.", "Nails", null, 95, 4, "/images/product18.jpg", 5, 55),
        new Product("Pro Makeup Palette", "A palette of shades for creating makeup looks.", "Makeup", null, 185, 5, "/images/product19.jpg", 3, 90),
        new Product("Scalp Care Tonic", "A tonic for targeted scalp care.", "Hair Care", null, 76, 3, "/images/product20.jpg", 0, 35),
    };

    // ===================== Shared Navbar / Footer / Product card =====================

    /**
     * Native Swing menu bar for every customer JFrame.
     * Install with: setJMenuBar(navbar(this::navigate));
     * Navigation callbacks and labels stay exactly the same.
     */
    static JMenuBar navbar(Consumer<String> nav) {
        JMenuBar bar = new JMenuBar();
        bar.setLayout(new BorderLayout(24, 0));
        bar.setOpaque(true);
        bar.setBackground(PINK_900);
        bar.setBorder(new EmptyBorder(0, 40, 0, 40));
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 80));

        JMenuItem logo = navigationItem("Glam & Go", heading(32f),
                () -> nav.accept("Home"));
        bar.add(logo, BorderLayout.WEST);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 26));
        links.setOpaque(false);
        for (String page : new String[]{
                "Home", "Services", "Products", "Appointments"}) {
            links.add(navigationItem(page, text(17f), () -> nav.accept(page)));
        }
        bar.add(links, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 20));
        right.setOpaque(false);

        JMenuItem cart = navigationItem("", text(17f), () -> nav.accept("Cart"));
        cart.setIcon(new CartMenuIcon());
        cart.setToolTipText("Cart");
        cart.setPreferredSize(new Dimension(32, 32));
        right.add(cart);

        // A JMenu is required for the dropdown; its entries are JMenuItems.
        JMenu accountMenu = new JMenu();
        accountMenu.setIcon(new AccountMenuIcon());
        accountMenu.setToolTipText("My Account");
        accountMenu.setOpaque(false);
        accountMenu.setBorderPainted(false);
        accountMenu.setBorder(null);
        accountMenu.setMargin(new Insets(0, 0, 0, 0));
        accountMenu.setPreferredSize(new Dimension(32, 32));
        accountMenu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JMenuItem myAccountItem = new JMenuItem("My Account");
        myAccountItem.addActionListener(e -> nav.accept("My Account"));
        JMenuItem logoutItem = new JMenuItem("Log Out");
        logoutItem.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    SwingUtilities.getWindowAncestor(accountMenu),
                    "Are you sure you want to log out?", "Log Out",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                UserAccount.logout();
                Window window = SwingUtilities.getWindowAncestor(accountMenu);
                if (window != null) window.dispose();
                new LogIn().setVisible(true);
            }
        });
        accountMenu.add(myAccountItem);
        accountMenu.add(logoutItem);

        // Keep the account icon at the same position as in the original navbar.
        JMenuBar accountBar = new JMenuBar();
        accountBar.setOpaque(false);
        accountBar.setBorderPainted(false);
        accountBar.setBorder(null);
        accountBar.setPreferredSize(new Dimension(32, 32));
        accountBar.add(accountMenu);
        right.add(accountBar);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** A true JMenuItem, styled to look like the existing text links. */
    private static JMenuItem navigationItem(String title, Font font, Runnable action) {
        JMenuItem item = new JMenuItem(title);
        item.setFont(font);
        item.setForeground(PINK_50);
        item.setOpaque(false);
        item.setContentAreaFilled(false);
        item.setBorderPainted(false);
        item.setBorder(null);
        item.setMargin(new Insets(0, 0, 0, 0));
        item.setFocusPainted(false);
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        item.addActionListener(e -> action.run());
        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                item.setForeground(PINK_300);
            }
            @Override public void mouseExited(MouseEvent e) {
                item.setForeground(PINK_50);
            }
        });
        return item;
    }

    /** Same shopping-cart drawing as the original IconButton. */
    private static class CartMenuIcon implements Icon {
        @Override public int getIconWidth() { return 32; }
        @Override public int getIconHeight() { return 32; }
        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(component instanceof JMenuItem &&
                    ((JMenuItem) component).getModel().isRollover() ? PINK_300 : PINK_50);
            g.setStroke(new BasicStroke(2.2f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.translate(x + 2, y + 2);
            Path2D path = new Path2D.Float();
            path.moveTo(0, 3); path.lineTo(4, 3); path.lineTo(8, 16);
            path.lineTo(21, 16); path.lineTo(24, 6); path.lineTo(5.5, 6);
            g.draw(path);
            g.fill(new Ellipse2D.Float(9, 20, 4, 4));
            g.fill(new Ellipse2D.Float(18, 20, 4, 4));
            g.dispose();
        }
    }

    /** Draws the same outline account icon used by the old IconButton. */
    private static class AccountMenuIcon implements Icon {
        @Override
        public int getIconWidth() {
            return 32;
        }

        @Override
        public int getIconHeight() {
            return 32;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            boolean hover = component instanceof JMenu &&
                    (((JMenu) component).getModel().isRollover() ||
                     ((JMenu) component).getModel().isSelected());

            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(hover ? PINK_300 : PINK_50);
            g.setStroke(new BasicStroke(2.2f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.translate(x + 2, y + 2);
            g.draw(new Ellipse2D.Float(8, 2, 12, 12));
            g.draw(new Arc2D.Float(3, 17, 22, 20, 0, 180, Arc2D.OPEN));
            g.dispose();
        }
    }

    /** Page footer (dark band). */
    static JComponent footer(Consumer<String> nav) {
        JPanel cols = new JPanel(new GridLayout(1, 3, 40, 0));
        cols.setOpaque(false);

        // Left: brand name and tagline

        JPanel brand = vbox();

        JLabel logo = label("Glam & Go", heading(34f), PINK_50);
        JLabel tag = htmlLabel(
                "Beauty in every detail. Find your glow with us.",
                220, "left", text(15f), PINK_200);

        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(logo);
        brand.add(Box.createVerticalStrut(10));
        brand.add(tag);
        brand.add(Box.createVerticalGlue());

        // Middle: Support (contact details)

        JPanel middle = vbox();

        JLabel supportTitle = label(
                "Support", heading(22f), PINK_50);

        supportTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        middle.add(supportTitle);
        middle.add(Box.createVerticalStrut(14));

        for (String line : new String[]{
                "Email: hello@glamandgo.com",
                "WhatsApp: +966 50 000 0000",
                "Instagram: @glamandgo",
                "TikTok: @glamandgo",
                "X: @glamandgo"}) {

            JLabel l = label(line, text(15f), PINK_200);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);

            middle.add(l);
            middle.add(Box.createVerticalStrut(8));
        }

        middle.add(Box.createVerticalGlue());

        cols.add(brand);
        cols.add(middle);

        // Right: Join Glam & Go

        JPanel join = vbox();

        JLabel jt = label(
                "Join Glam & Go", heading(22f), PINK_50);

        JLabel jd = htmlLabel(
                "Subscribe for exclusive offers and beauty tips.",
                230, "left", text(15f), PINK_200);

        RoundedField email = new RoundedField(
                "Email Address", 230, PINK_100, PINK_100);

        PillButton send = new PillButton(
                "Send", 16f, 30, 10)
                .style(PINK_300, PINK_950, null, PINK_200);

        // Subscription message using GlamDialog

        send.addActionListener(e -> {
            GlamDialog.showMessage(
                    send,
                    "Glam & Go",
                    "Thank you for subscribing!",
                    JOptionPane.INFORMATION_MESSAGE
            );

            email.setText("");
        });

        for (JComponent c : new JComponent[]{jt, jd, email, send}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        join.add(jt);
        join.add(Box.createVerticalStrut(10));
        join.add(jd);
        join.add(Box.createVerticalStrut(14));
        join.add(fixedSize(email));
        join.add(Box.createVerticalStrut(12));
        join.add(send);
        join.add(Box.createVerticalGlue());

        cols.add(join);

        JPanel content = vbox();

        content.add(cols);
        content.add(Box.createVerticalStrut(40));

        JLabel copy = label(
                "\u00A9 2026 Glam & Go. All rights reserved.",
                text(14f),
                PINK_300
        );

        copy.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(copy);

        return new Section(PINK_900, 56, 1200, content);
    }

    /** Product card: image tile + stars + name + description + price. */
    static JPanel productCard(Product p, Runnable onOpen) {
        JPanel box = vbox();

        ProductTile tile = new ProductTile(p, onOpen);
        tile.setAlignmentX(Component.CENTER_ALIGNMENT);

        Stars stars = fixedSize(new Stars(p.rating, 15));
        stars.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = label(p.name, heading(18f), PINK_900);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = label(p.desc, text(14f), PINK_800);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel price = label(
                String.format(Locale.US, "SAR %.2f", p.price),
                heading(18f),
                PINK_900
        );

        price.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(tile);
        box.add(Box.createVerticalStrut(12));
        box.add(stars);
        box.add(Box.createVerticalStrut(8));
        box.add(name);
        box.add(Box.createVerticalStrut(2));
        box.add(desc);
        box.add(Box.createVerticalStrut(6));
        box.add(price);

        return box;
    }
}