package glamandgo;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static glamandgo.Theme.*;

public class Home extends JFrame {

    private static class FeatureIcon extends JComponent {

        FeatureIcon() {
            setPreferredSize(new Dimension(60, 60));
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);
            g.setColor(PINK_200);
            g.fill(new Ellipse2D.Float(0, 0, 59, 59));
            g.setColor(PINK_800);
            g.fill(starShape(29.5, 29.5, 16, 5, 4));
            g.dispose();
        }
    }

    private static class CheckBadge extends JComponent {

        CheckBadge() {
            setPreferredSize(new Dimension(30, 30));
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);
            g.setColor(PINK_200);
            g.fill(new Ellipse2D.Float(0, 0, 29, 29));
            g.setColor(PINK_800);
            g.setStroke(new BasicStroke(2.4f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            Path2D p = new Path2D.Float();
            p.moveTo(8, 15);
            p.lineTo(13, 20);
            p.lineTo(21, 10);
            g.draw(p);
            g.dispose();
        }
    }

    private static class Avatar extends JComponent {

        private final String letter;

        Avatar(String name) {
            letter = name.substring(0, 1).toUpperCase();
            setPreferredSize(new Dimension(52, 52));
        }

        @Override
        protected void paintComponent(Graphics gr) {
            Graphics2D g = g2(gr);
            g.setColor(PINK_300);
            g.fill(new Ellipse2D.Float(0, 0, 51, 51));
            g.setColor(PINK_900);
            g.setFont(nameFont(letter, 24f));

            FontMetrics fm = g.getFontMetrics();

            g.drawString(letter,
                    (52 - fm.stringWidth(letter)) / 2,
                    (52 - fm.getHeight()) / 2
                    + fm.getAscent());

            g.dispose();
        }
    }

    private static class HeroPanel extends FullWidth {

        private final String path;

        HeroPanel(String path, int height) {
            this.path = path;
            setPreferredSize(new Dimension(100, height));
        }

        @Override
        protected void paintComponent(Graphics gr) {

            Graphics2D g = g2(gr);

            int w = getWidth();
            int h = getHeight();

            BufferedImage img = loadImage(path);

            if (img != null) {

                drawCover(g, img, 0, 0, w, h);

                g.setColor(new Color(255, 243, 247, 175));
                g.fillRect(0, 0, w, h);

            } else {

                g.setPaint(new GradientPaint(
                        0, 0, PINK_50,
                        w, h, PINK_200));

                g.fillRect(0, 0, w, h);
            }

            g.dispose();
        }
    }

    private static class PhotoPanel extends JComponent {

        private final String path;
        private final int arc;

        PhotoPanel(String path, int arc) {
            this.path = path;
            this.arc = arc;
        }

        @Override
        protected void paintComponent(Graphics gr) {

            Graphics2D g = g2(gr);

            int w = getWidth();
            int h = getHeight();

            g.clip(new RoundRectangle2D.Float(
                    -arc, 0, w + arc, h, arc, arc));

            BufferedImage img = loadImage(path);

            if (img != null) {
                drawCover(g, img, 0, 0, w, h);
            } else {
                placeholder(g, w, h, path);
            }

            g.dispose();
        }
    }

    private static class ArchImage extends JComponent {

        private final String path;
        private boolean hover;

        ArchImage(String path, Runnable onClick) {

            this.path = path;

            setPreferredSize(new Dimension(260, 340));

            setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 340));

            setCursor(Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR));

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
                    onClick.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics gr) {

            Graphics2D g = g2(gr);

            int w = getWidth() - 2;
            int h = getHeight() - 2;

            g.translate(1, 1);

            float r = w / 2f;

            Path2D arch = new Path2D.Float();

            arch.moveTo(0, h);
            arch.lineTo(0, r);

            arch.append(new Arc2D.Float(
                    0, 0, w, w,
                    180, -180, Arc2D.OPEN), true);

            arch.lineTo(w, h);
            arch.closePath();

            Graphics2D gi = (Graphics2D) g.create();

            gi.clip(arch);

            BufferedImage img = loadImage(path);

            if (img != null) {
                drawCover(gi, img, 0, 0, w, h);
            } else {
                placeholder(gi, w, h, path);
            }

            gi.dispose();

            g.setColor(hover ? PINK_500 : PINK_200);
            g.setStroke(new BasicStroke(hover ? 3f : 1.5f));
            g.draw(arch);

            g.dispose();
        }
    }

    private final List<PillButton> chips = new ArrayList<>();

    private JPanel productsGrid;
    private JPanel reviewsGrid;

    // ===================== Constructor =====================

    public Home() {

        setTitle("Glam & Go");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1100, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(navbar(this::navigate), BorderLayout.NORTH);

        PageBody body = new PageBody();

        body.add(buildHero());
        body.add(buildFeatures());
        body.add(buildCategories());
        body.add(buildBooking());
        body.add(buildProducts());
        body.add(buildReviews());
        body.add(footer(this::navigate));

        JScrollPane scroll = new JScrollPane(
                body,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);

        add(scroll, BorderLayout.CENTER);
    }

    // ===================== Navigation =====================

    private void navigate(String page) {

        switch (page) {

            case "Home":
                break;

            case "Services":
                new Services().setVisible(true);
                dispose();
                break;

            case "Products":
                new Products().setVisible(true);
                dispose();
                break;

            case "Cart":
            case "Shopping Cart":
                new ShoppingCart().setVisible(true);
                dispose();
                break;

            case "Appointments":
            case "My Appointments":
                new MyAppointments().setVisible(true);
                dispose();
                break;

            // My Account Navigation
            case "My Account":
                new MyAccount().setVisible(true);
                dispose();
                break;

            default:
                GlamDialog.showMessage(
                        this,
                        "Page Unavailable",
                        "The " + page + " page is not connected yet.",
                        JOptionPane.INFORMATION_MESSAGE
                );
        }
    }

    // ===================== Hero =====================

    private JComponent buildHero() {

        HeroPanel hero = new HeroPanel("/images/hero.jpg", 560);
        hero.setLayout(new GridBagLayout());

        JPanel box = vbox();

        JLabel eyebrow = label(
                "Welcome to Glam & Go",
                text(18f),
                PINK_800
        );

        JLabel title = label(
                "Your Beauty, Your Way",
                heading(62f),
                PINK_900
        );

        JLabel sub = htmlLabel(
                "Discover your beauty with our professional "
                + "salon services and carefully selected products.",
                620,
                "center",
                text(20f),
                PINK_800
        );

        PillButton book = new PillButton(
                "Book Appointment", 17f, 32, 13)
                .style(PINK_800, Color.WHITE, null, PINK_950);

        book.addActionListener(e -> navigate("Services"));

        PillButton shop = new PillButton(
                "Shop Products", 17f, 32, 13)
                .style(PINK_50, PINK_800, PINK_800, PINK_100);

        shop.addActionListener(e -> navigate("Products"));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 16, 0));

        buttons.setOpaque(false);
        buttons.add(book);
        buttons.add(shop);

        for (JComponent c : new JComponent[]{
                eyebrow, title, sub, buttons}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        box.add(eyebrow);
        box.add(Box.createVerticalStrut(12));
        box.add(title);
        box.add(Box.createVerticalStrut(18));
        box.add(sub);
        box.add(Box.createVerticalStrut(34));
        box.add(fixedHeight(buttons));

        hero.add(box);

        return hero;
    }

    // ===================== Features =====================

    private JComponent buildFeatures() {

        String[] items = {
            "Expert Stylists",
            "Premium Products",
            "Easy Booking",
            "Top Rated Team",
            "Hygiene First",
            "Secure Payment"
        };

        JPanel row = new JPanel(
                new GridLayout(1, items.length, 10, 0));

        row.setOpaque(false);

        for (String item : items) {

            JPanel cell = vbox();

            FeatureIcon icon = new FeatureIcon();
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel l = label(item, text(15f), PINK_800);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);

            cell.add(fixedSize(icon));
            cell.add(Box.createVerticalStrut(10));
            cell.add(l);

            row.add(cell);
        }

        return new Section(PINK_100, 32, 1200, row);
    }

    // ===================== Categories =====================

    private JComponent buildCategories() {

        JPanel content = vbox();

        content.add(sectionTitle(
                "Explore Our Categories",
                "Find the perfect service for your unique style.",
                PINK_900,
                PINK_800
        ));

        content.add(Box.createVerticalStrut(44));

        JPanel grid = new JPanel(
                new GridLayout(1, 4, 32, 0));

        grid.setOpaque(false);

        grid.add(categoryCard("Hair", "/images/cat_hair.jpg"));
        grid.add(categoryCard("Nails", "/images/cat_nails.jpg"));
        grid.add(categoryCard("Skincare", "/images/cat_skincare.jpg"));
        grid.add(categoryCard("Makeup", "/images/cat_makeup.jpg"));

        content.add(grid);

        return new Section(Color.WHITE, 80, 1200, content);
    }

    private JPanel categoryCard(String name, String imagePath) {

        JPanel card = vbox();

        ArchImage arch = new ArchImage(
                imagePath,
                () -> navigate("Services")
        );

        JLabel l = label(name, heading(26f), PINK_900);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(arch);
        card.add(Box.createVerticalStrut(16));
        card.add(l);

        return card;
    }

    // ===================== Booking =====================

    private JComponent buildBooking() {

        RoundedPanel card = new RoundedPanel(32, Color.WHITE, true);
        card.setLayout(new GridLayout(1, 2));

        card.setBorder(new EmptyBorder(
                RoundedPanel.SH,
                RoundedPanel.SH,
                RoundedPanel.SH,
                RoundedPanel.SH
        ));

        card.setPreferredSize(new Dimension(1100, 456));

        JPanel left = vbox();
        left.setBorder(new EmptyBorder(36, 46, 36, 30));

        JLabel title = label(
                "Book Your Appointment",
                heading(36f),
                PINK_800
        );

        JLabel para = htmlLabel(
                "Ready for a fresh new look? Choose your service, "
                + "pick your favorite specialist, "
                + "and reserve the perfect time for your beauty session.",
                370,
                "left",
                text(17f),
                PINK_900
        );

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        para.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(title);
        left.add(Box.createVerticalStrut(16));
        left.add(para);
        left.add(Box.createVerticalStrut(22));

        for (String s : new String[]{
                "One-on-one consultation with our experts",
                "Choose your favorite specialist",
                "Easy online booking and confirmation"}) {

            JPanel row = new JPanel(
                    new FlowLayout(FlowLayout.LEFT, 0, 0));

            row.setOpaque(false);
            row.add(new CheckBadge());

            JLabel rowText = label(s, text(16f), PINK_800);
            rowText.setBorder(new EmptyBorder(0, 12, 0, 0));

            row.add(rowText);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            left.add(fixedHeight(row));
            left.add(Box.createVerticalStrut(8));
        }

        left.add(Box.createVerticalStrut(14));

        PillButton cta = new PillButton(
                "Book Your Spot Now", 17f, 30, 13)
                .style(PINK_800, Color.WHITE, null, PINK_950);

        cta.addActionListener(e -> navigate("Services"));
        cta.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(cta);
        left.add(Box.createVerticalGlue());

        card.add(left);
        card.add(new PhotoPanel("/images/booking.jpg", 32));

        return new Section(PINK_50, 80, 1100, card);
    }

    // ===================== Featured Products =====================

    private JComponent buildProducts() {

        JPanel content = vbox();

        content.add(sectionTitle(
                "Featured Products",
                "Salon favorites you can take home.",
                PINK_900,
                PINK_800
        ));

        content.add(Box.createVerticalStrut(28));

        JPanel chipRow = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 0));

        chipRow.setOpaque(false);

        for (String cat : new String[]{
                "All", "Hair Care", "Skincare", "Makeup", "Nails"}) {

            PillButton chip = new PillButton(cat, 16f, 24, 9);

            chips.add(chip);

            chip.addActionListener(e -> {
                selectChip(chip);
                showProducts(cat);
            });

            chipRow.add(chip);
        }

        selectChip(chips.get(0));

        content.add(fixedHeight(chipRow));
        content.add(Box.createVerticalStrut(34));

        productsGrid = new JPanel(
                new GridLayout(1, 4, 28, 0));

        productsGrid.setOpaque(false);

        showProducts("All");

        content.add(productsGrid);
        content.add(Box.createVerticalStrut(30));

        JLabel viewAll = label(
                "View all products",
                heading(18f),
                PINK_800
        );

        viewAll.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewAll.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));

        viewAll.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                viewAll.setForeground(PINK_500);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                viewAll.setForeground(PINK_800);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                navigate("Products");
            }
        });

        content.add(viewAll);

        return new Section(Color.WHITE, 80, 1200, content);
    }

    // ===================== Product Filter =====================

    private void selectChip(PillButton active) {

        for (PillButton c : chips) {

            if (c == active) {
                c.style(PINK_800, Color.WHITE, null, PINK_800);
            } else {
                c.style(null, PINK_800, PINK_300, PINK_100);
            }
        }
    }

    private void showProducts(String category) {

        productsGrid.removeAll();

        int count = 0;

        try {
            List<Map<String, Object>> rows = category.equals("All")
                    ? DatabaseManager.getFeaturedProducts()
                    : DatabaseManager.getProducts();
            rows = new ArrayList<>(rows);
            rows.sort((a, b) -> Integer.compare(
                    ((Number) b.get("sales_count")).intValue(),
                    ((Number) a.get("sales_count")).intValue()));
            for (Map<String, Object> row : rows) {
                if (!category.equals("All")
                        && !category.equals(str(row.get("category_name")))) continue;
                if (count == 4) break;
                Product p = new Product(str(row.get("product_name")),
                        str(row.get("description")), str(row.get("category_name")),
                        row.get("badge") == null ? null : str(row.get("badge")),
                        ((Number) row.get("price")).doubleValue(),
                        ((Number) row.get("rating")).doubleValue(),
                        str(row.get("image_path")),
                        ((Number) row.get("quantity")).intValue(),
                        ((Number) row.get("sales_count")).intValue());
                productsGrid.add(productCard(p,
                        () -> new ProductDetails(this, p).setVisible(true)));
                count++;
            }
            if (count == 0) {
                productsGrid.add(label("No products available", text(16f), PINK_800));
                count++;
            }
        } catch (SQLException e) {
            System.err.println("Home products: " + e.getMessage());
            productsGrid.add(label("Unable to load products", text(16f), PINK_800));
            count++;
        }

        for (int i = count; i < 4; i++) {
            JPanel filler = new JPanel();
            filler.setOpaque(false);
            productsGrid.add(filler);
        }

        productsGrid.revalidate();
        productsGrid.repaint();
    }

    // ===================== Client Reviews =====================

    private JComponent buildReviews() {

        JPanel content = vbox();

        content.add(sectionTitle(
                "Loved by Our Clients",
                "Real words from the women who trust Glam & Go.",
                PINK_900,
                PINK_800
        ));

        content.add(Box.createVerticalStrut(28));

        JPanel actionRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        actionRow.setOpaque(false);

        PillButton addReviewButton = new PillButton(
                "Add Review", 16f, 24, 10)
                .style(PINK_800, Color.WHITE, null, PINK_950);

        addReviewButton.addActionListener(
                e -> openAddReviewDialog());

        actionRow.add(addReviewButton);

        content.add(fixedHeight(actionRow));
        content.add(Box.createVerticalStrut(24));

        // Horizontal reviews container

        reviewsGrid = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 28, 5));

        reviewsGrid.setOpaque(false);

        loadReviews();

        JScrollPane reviewsScroll = new JScrollPane(
                reviewsGrid,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        reviewsScroll.setBorder(null);
        reviewsScroll.setOpaque(false);
        reviewsScroll.getViewport().setOpaque(false);

        reviewsScroll.getHorizontalScrollBar().setUnitIncrement(25);

        reviewsScroll.setPreferredSize(new Dimension(1200, 230));
        reviewsScroll.setMaximumSize(new Dimension(1200, 230));

        content.add(reviewsScroll);

        return new Section(PINK_50, 80, 1200, content);
    }

    private static String str(Object value) {
        return value == null ? "" : value.toString();
    }

    private void loadReviews() {
        reviewsGrid.removeAll();
        try {
            for (Map<String, Object> row : DatabaseManager.getReviews()) {
                reviewsGrid.add(reviewCard(str(row.get("customer_name")),
                        ((Number) row.get("rating")).intValue(),
                        str(row.get("comment"))));
            }
            if (reviewsGrid.getComponentCount() == 0) {
                reviewsGrid.add(label("No reviews yet", text(16f), PINK_800));
            }
        } catch (SQLException e) {
            System.err.println("Home reviews: " + e.getMessage());
            reviewsGrid.add(label("Unable to load reviews", text(16f), PINK_800));
        }
        reviewsGrid.revalidate();
        reviewsGrid.repaint();
    }

    // ===================== Add Review Dialog =====================

    private void openAddReviewDialog() {

        String userName = UserAccount.getCurrentUserName();

        if (UserAccount.getCurrentCustomerId() <= 0
                || userName == null || userName.trim().isEmpty()) {

            GlamDialog.showMessage(
                    this,
                    "Login Required",
                    "Please log in to your account before adding a review.",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(12, 10, 12, 10));

        JLabel nameTitle = label("Your Name", text(14f), PINK_700);
        JLabel nameValue = label(userName, nameFont(userName, 20f), PINK_900);

        nameTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(nameTitle);
        form.add(Box.createVerticalStrut(5));
        form.add(nameValue);
        form.add(Box.createVerticalStrut(20));

        JLabel ratingTitle = label(
                "Your Rating", text(14f), PINK_700);

        ratingTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<Integer> ratingBox =
                new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});

        ratingBox.setFont(text(16f));
        ratingBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        ratingBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(ratingTitle);
        form.add(Box.createVerticalStrut(7));
        form.add(ratingBox);
        form.add(Box.createVerticalStrut(20));

        JLabel commentTitle = label(
                "Your Review", text(14f), PINK_700);

        commentTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea commentArea = new JTextArea(5, 30);

        commentArea.setFont(text(15f));
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBackground(PINK_50);
        commentArea.setForeground(PINK_900);
        commentArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane commentScroll = new JScrollPane(commentArea);

        commentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        commentScroll.setPreferredSize(new Dimension(350, 120));
        commentScroll.setMaximumSize(new Dimension(450, 140));

        form.add(commentTitle);
        form.add(Box.createVerticalStrut(7));
        form.add(commentScroll);

        if (!showReviewForm(form)) {
            return;
        }

        String comment = commentArea.getText().trim();

        if (comment.isEmpty()) {

            GlamDialog.showMessage(
                    this,
                    "Empty Review",
                    "Please write your review before submitting.",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int rating = (Integer) ratingBox.getSelectedItem();

        try {
            if (!DatabaseManager.addReview(UserAccount.getCurrentCustomerId(), rating, comment)) {
                throw new SQLException("Review was not saved");
            }
        } catch (SQLException e) {
            System.err.println("Add review: " + e.getMessage());
            GlamDialog.showMessage(this, "Review Error",
                    "Unable to save your review. Please try again.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        loadReviews();

        GlamDialog.showMessage(
                this,
                "Review Submitted",
                "Your review has been added successfully.\n\nWe appreciate your feedback.",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ===================== Review Card =====================

    private JPanel reviewCard(
            String name,
            int rating,
            String comment) {

        RoundedPanel card = new RoundedPanel(
                28, Color.WHITE, true);

        card.setLayout(new BorderLayout(0, 16));

        int s = RoundedPanel.SH;

        card.setBorder(new EmptyBorder(
                s + 24,
                s + 24,
                s + 24,
                s + 24
        ));

        // Fixed card dimensions keep all reviews in one row

        card.setPreferredSize(new Dimension(380, 195));
        card.setMinimumSize(new Dimension(380, 195));
        card.setMaximumSize(new Dimension(380, 195));

        JPanel header = new JPanel(
                new BorderLayout(14, 0));

        header.setOpaque(false);

        header.add(new Avatar(name), BorderLayout.WEST);

        header.add(
                label(name, nameFont(name, 20f), PINK_900),
                BorderLayout.CENTER
        );

        JPanel starWrap = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 18));

        starWrap.setOpaque(false);
        starWrap.add(new Stars(rating, 14));

        header.add(starWrap, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        card.add(
                htmlLabel(
                        comment.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"),
                        300,
                        "left",
                        text(16f),
                        PINK_900
                ),
                BorderLayout.CENTER
        );

        return card;
    }

    private boolean showReviewForm(JPanel form) {

        JDialog dialog = new JDialog(this, "Share Your Experience", true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(30, 30, 28, 30));

        JLabel title = label(
                "Share Your Experience",
                heading(30f),
                PINK_950
        );
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = label(
                "We would love to hear your feedback.",
                text(15f),
                PINK_800
        );
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 5, 12, 5));
        form.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.setMaximumSize(new Dimension(460, 360));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);

        boolean[] submitted = {false};

        PillButton cancelButton = new PillButton("Cancel", 15f, 28, 11)
                .style(PINK_100, PINK_800, PINK_300, PINK_200);
        cancelButton.addActionListener(e -> dialog.dispose());

        PillButton submitButton = new PillButton("Submit Review", 15f, 28, 11)
                .style(PINK_800, Color.WHITE, null, PINK_950);
        submitButton.addActionListener(e -> {
            submitted[0] = true;
            dialog.dispose();
        });

        buttons.add(cancelButton);
        buttons.add(submitButton);

        root.add(title);
        root.add(Box.createVerticalStrut(7));
        root.add(subtitle);
        root.add(Box.createVerticalStrut(14));
        root.add(form);
        root.add(Box.createVerticalStrut(12));
        root.add(buttons);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(submitButton);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(540, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return submitted[0];
    }

    // ===================== Main =====================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new Home().setVisible(true)
        );
    }
}