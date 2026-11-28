package glamandgo;

import java.awt.*;
import java.sql.SQLException;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import static glamandgo.Theme.*;

public class AdminDashboard extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final Color DARK = PINK_950;
    private final Color MUTED = PINK_700;
    private final Color PAGE_BG = new Color(0xFFFAFC);

    private final JLabel pageTitle =
            label("Overview", heading(32), DARK);

    private final JLabel pageSubtitle =
            label("Welcome to your salon operations dashboard.",
                    text(15), MUTED);

    private final JPanel sidebar = new JPanel();

    private final List<PillButton> navigationButtons =
            new ArrayList<>();

    private final List<Integer> appointmentIds = new ArrayList<>();
    private JLabel totalInventory, lowInventory, outInventory;
    private JTable appointmentsTable;
    private DefaultTableModel appointmentsModel;

    private JTable employeesTable;
    private JTable servicesTable;
    private JTable productsTable;

    private JLabel appointmentsCount;
    private JLabel employeesCount;
    private JLabel servicesCount;
    private JLabel productsCount;

    public AdminDashboard() {

        setTitle("Glam & Go | Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1350, 850);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);

        if (!UserAccount.isAdmin()) {
            throw new IllegalStateException("Administrator login required.");
        }
        buildPages();
        showPage("Overview");
    }

    // ===================== Sidebar =====================

    private JComponent buildSidebar() {

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.setBackground(DARK);
        sidebar.setPreferredSize(new Dimension(255, 850));
        sidebar.setBorder(
                new EmptyBorder(30, 20, 25, 20));

        JLabel logo = label(
                "Glam & Go", heading(29), PINK_50);

        JLabel adminLabel = label(
                "ADMIN PANEL", text(11), PINK_300);

        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        adminLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(adminLabel);
        sidebar.add(Box.createVerticalStrut(45));

        JLabel menuLabel = label(
                "WORKSPACE", text(11), PINK_400);

        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(14));

        addNavigationButton("Overview");
        addNavigationButton("Appointments");
        addNavigationButton("Employees");
        addNavigationButton("Services");
        addNavigationButton("Products");

        sidebar.add(Box.createVerticalGlue());

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(
                new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JLabel brand = label(
                "BEAUTY IN EVERY DETAIL",
                text(10),
                PINK_300
        );

        JLabel version = label(
                "Glam & Go  |  Admin",
                text(12),
                PINK_100
        );

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);

        bottom.add(brand);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(version);

        sidebar.add(bottom);

        return sidebar;
    }

    private void addNavigationButton(String name) {

        PillButton button = new PillButton(
                name, 15, 18, 13);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(215, 48));
        button.setPreferredSize(new Dimension(215, 48));

        styleNavigationButton(button, false);

        button.addActionListener(e -> showPage(name));

        navigationButtons.add(button);

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(9));
    }

    private void styleNavigationButton(
            PillButton button, boolean selected) {

        if (selected) {
            button.style(
                    PINK_300,
                    DARK,
                    null,
                    PINK_200
            );
        } else {
            button.style(
                    null,
                    PINK_100,
                    null,
                    PINK_800
            );
        }
    }

    // ===================== Main Area =====================

    private JComponent buildMainArea() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(Color.WHITE);
        header.setBorder(
                new EmptyBorder(24, 38, 22, 38));

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(
                new BoxLayout(titleGroup, BoxLayout.Y_AXIS));

        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleGroup.add(pageTitle);
        titleGroup.add(Box.createVerticalStrut(5));
        titleGroup.add(pageSubtitle);

        JLabel adminBadgeText = label(
                "ADMIN", text(13), PINK_800);

        RoundedPanel badge = new RoundedPanel(
                30, PINK_50, false);

        badge.setLayout(new GridBagLayout());
        badge.setBorder(new EmptyBorder(7, 18, 7, 18));
        badge.add(adminBadgeText);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        contentPanel.setBackground(PAGE_BG);

        JScrollPane scroll = new JScrollPane(
                contentPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setBorder(null);
        scroll.getViewport().setBackground(PAGE_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(22);

        main.add(header, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    // ===================== Pages =====================

    private void buildPages() {

        contentPanel.add(buildOverviewPage(), "Overview");
        contentPanel.add(buildAppointmentsPage(), "Appointments");
        contentPanel.add(buildEmployeesPage(), "Employees");
        contentPanel.add(buildServicesPage(), "Services");
        contentPanel.add(buildProductsPage(), "Products");
    }

    private void showPage(String page) {

        cardLayout.show(contentPanel, page);

        pageTitle.setText(page);

        switch (page) {

            case "Overview":
                pageSubtitle.setText(
                        "Welcome to your salon operations dashboard.");
                break;

            case "Appointments":
                pageSubtitle.setText(
                        "View and manage customer appointments.");
                refreshAppointmentsTable();
                break;

            case "Employees":
                pageSubtitle.setText(
                        "View the beauty experts in your salon.");
                break;

            case "Services":
                pageSubtitle.setText(
                        "Explore the services offered by your salon.");
                break;

            case "Products":
                pageSubtitle.setText(
                        "Monitor your product catalog and stock.");
                break;
        }

        if ("Overview".equals(page)) refreshStatistics();
        if ("Employees".equals(page) || "Services".equals(page) || "Products".equals(page)) refreshCatalog(page);

        for (PillButton button : navigationButtons) {
            styleNavigationButton(
                    button,
                    button.getText().equals(page)
            );
        }
    }

    // ===================== Overview =====================

    private JComponent buildOverviewPage() {

        JPanel page = pageContainer();

        JPanel welcome = new JPanel();
        welcome.setLayout(
                new BoxLayout(welcome, BoxLayout.Y_AXIS));

        welcome.setBackground(PINK_50);
        welcome.setBorder(
                new EmptyBorder(35, 30, 35, 30));

        JLabel welcomeTitle = label(
                "Your Salon at a Glance",
                heading(25),
                DARK
        );

        JLabel welcomeText = label(
                "Manage daily operations from one place.",
                text(15),
                MUTED
        );

        welcomeTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeText.setAlignmentX(Component.CENTER_ALIGNMENT);

        welcome.add(welcomeTitle);
        welcome.add(Box.createVerticalStrut(8));
        welcome.add(welcomeText);

        page.add(welcome);
        page.add(Box.createVerticalStrut(25));

        JPanel stats = new JPanel(
                new GridLayout(1, 4, 15, 15));

        stats.setOpaque(false);

        appointmentsCount = new JLabel();
        employeesCount = new JLabel();
        servicesCount = new JLabel();
        productsCount = new JLabel();

        stats.add(buildStatCard(
                "Appointments",
                appointmentsCount,
                "Bookings recorded",
                "01"
        ));

        stats.add(buildStatCard(
                "Employees",
                employeesCount,
                "Beauty specialists",
                "02"
        ));

        stats.add(buildStatCard(
                "Services",
                servicesCount,
                "Available services",
                "03"
        ));

        stats.add(buildStatCard(
                "Products",
                productsCount,
                "Catalog items",
                "04"
        ));

        page.add(stats);
        page.add(Box.createVerticalStrut(30));

        JLabel sectionTitle = label(
                "Quick Access",
                heading(23),
                DARK
        );

        page.add(sectionTitle);
        page.add(Box.createVerticalStrut(15));

        JPanel quickAccess = new JPanel(
                new GridLayout(1, 3, 15, 15));

        quickAccess.setOpaque(false);

        quickAccess.add(buildQuickCard(
                "Appointments",
                "Review bookings and update their status.",
                "Manage Appointments",
                () -> showPage("Appointments")
        ));

        quickAccess.add(buildQuickCard(
                "Employees",
                "View the specialists working at your salon.",
                "View Employees",
                () -> showPage("Employees")
        ));

        quickAccess.add(buildQuickCard(
                "Products",
                "Check the products and their stock levels.",
                "View Products",
                () -> showPage("Products")
        ));

        page.add(quickAccess);
        page.add(Box.createVerticalStrut(30));

        page.add(label(
                "Dashboard figures are based on the current database data.",
                text(13),
                PINK_700
        ));

        return page;
    }

    private JPanel buildStatCard(
            String title,
            JLabel value,
            String description,
            String number) {

        RoundedPanel card = new RoundedPanel(
                20, Color.WHITE, true);

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(
                new EmptyBorder(20, 18, 20, 18));

        JLabel index = label(
                number, text(12), PINK_500);

        JLabel headingLabel = label(
                title, text(14), MUTED);

        value.setFont(heading(31));
        value.setForeground(DARK);

        JLabel detail = label(
                description, text(12), PINK_600);

        for (JComponent component : new JComponent[]{
                index, headingLabel, value, detail
        }) {
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        card.add(index);
        card.add(Box.createVerticalStrut(13));
        card.add(headingLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(value);
        card.add(Box.createVerticalStrut(5));
        card.add(detail);

        return card;
    }

    private JPanel buildQuickCard(
            String title,
            String description,
            String buttonText,
            Runnable action) {

        RoundedPanel card = new RoundedPanel(
                20, Color.WHITE, true);

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(
                new EmptyBorder(22, 20, 22, 20));

        JLabel headingLabel = label(
                title, heading(21), DARK);

        JLabel desc = htmlLabel(
                description,
                210,
                "left",
                text(14),
                MUTED
        );

        PillButton button = new PillButton(
                buttonText, 13, 17, 9);

        button.style(
                PINK_800,
                Color.WHITE,
                null,
                PINK_900
        );

        headingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(e -> action.run());

        card.add(headingLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(desc);
        card.add(Box.createVerticalStrut(22));
        card.add(button);

        return card;
    }

    private void refreshStatistics() {
        if (appointmentsCount == null) return;
        try {
            Map<String, Object> stats = DatabaseManager.getDashboardStats();
            appointmentsCount.setText(String.valueOf(stats.get("total_appointments")));
            employeesCount.setText(String.valueOf(stats.get("total_employees")));
            servicesCount.setText(String.valueOf(stats.get("total_services")));
            productsCount.setText(String.valueOf(stats.get("total_products")));
        } catch (SQLException ex) {
            for (JLabel value : new JLabel[]{appointmentsCount, employeesCount, servicesCount, productsCount}) value.setText("—");
            databaseError(ex);
        }
    }

    // ===================== Appointments =====================

    private JComponent buildAppointmentsPage() {

        JPanel page = pageContainer();

        page.add(sectionHeader(
                "Appointment Management",
                "Review bookings and update their current status."
        ));

        page.add(Box.createVerticalStrut(22));

        appointmentsModel = new DefaultTableModel(
                new Object[]{
                    "Service",
                    "Specialist",
                    "Date",
                    "Time",
                    "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        appointmentsTable = createTable(appointmentsModel);

        page.add(buildTablePanel(appointmentsTable));
        page.add(Box.createVerticalStrut(18));

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        actions.setOpaque(false);

        PillButton complete = new PillButton(
                "Mark as Completed", 13, 18, 10);

        complete.style(
                PINK_800, Color.WHITE, null, PINK_900);

        PillButton cancel = new PillButton(
                "Cancel Appointment", 13, 18, 10);

        cancel.style(
                Color.WHITE, PINK_800, PINK_300, PINK_100);

        PillButton refresh = new PillButton(
                "Refresh", 13, 18, 10);

        refresh.style(
                PINK_100, PINK_900, null, PINK_200);

        complete.addActionListener(
                e -> updateSelectedAppointment("Completed"));

        cancel.addActionListener(
                e -> updateSelectedAppointment("Cancelled"));

        refresh.addActionListener(
                e -> refreshAppointmentsTable());

        actions.add(complete);
        actions.add(cancel);
        actions.add(refresh);

        page.add(actions);

        return page;
    }

    private void refreshAppointmentsTable() {
        if (appointmentsModel == null) return;
        appointmentsModel.setRowCount(0);
        appointmentIds.clear();
        try {
            for (Map<String, Object> row : DatabaseManager.getAllAppointments()) {
                appointmentIds.add(((Number) row.get("appointment_id")).intValue());
                appointmentsModel.addRow(new Object[]{row.get("service_name"), row.get("employee_name"), row.get("appointment_date"), row.get("appointment_time"), row.get("status")});
            }
        } catch (SQLException ex) { databaseError(ex); }
        refreshStatistics();
    }

    private void updateSelectedAppointment(String newStatus) {
        if (!UserAccount.isAdmin()) return;
        int selected = appointmentsTable.getSelectedRow();
        if (selected < 0) { showMessage("Please select an appointment first.", "No Appointment Selected"); return; }
        int row = appointmentsTable.convertRowIndexToModel(selected);
        if (row >= appointmentIds.size()) return;
        if (!"Upcoming".equals(appointmentsModel.getValueAt(row, 4))) {
            showMessage("Only upcoming appointments can be updated.", "Status Unchanged"); return;
        }
        int id = appointmentIds.get(row);
        if (!GlamDialog.confirm(this, "Confirm Status Update", "Change this appointment status to " + newStatus + "?", "Confirm", "Cancel")) return;
        try {
            boolean updated = DatabaseManager.updateAppointmentStatus(id, newStatus);
            refreshAppointmentsTable();
            showMessage(updated ? "Appointment status updated successfully." : "Appointment is no longer available for this update.", updated ? "Update Successful" : "Status Unchanged");
        } catch (SQLException ex) { databaseError(ex); }
    }

    // ===================== Employees =====================

    private JComponent buildEmployeesPage() {

        JPanel page = pageContainer();

        page.add(sectionHeader(
                "Employee Directory",
                "The beauty specialists currently listed in the application."
        ));

        page.add(Box.createVerticalStrut(22));

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "Employee",
                    "Specialty"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        employeesTable = createTable(model);

        page.add(buildTablePanel(employeesTable));

        page.add(Box.createVerticalStrut(15));

        page.add(label(
                "Employee information is retrieved from the database.",
                text(13),
                MUTED
        ));

        return page;
    }

    // ===================== Services =====================

    private JComponent buildServicesPage() {

        JPanel page = pageContainer();

        page.add(sectionHeader(
                "Service Catalog",
                "Services and prices currently listed in the application."
        ));

        page.add(Box.createVerticalStrut(22));

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "Service",
                    "Category",
                    "Price"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        servicesTable = createTable(model);

        page.add(buildTablePanel(servicesTable));

        page.add(Box.createVerticalStrut(15));

        page.add(label(
                "Service information is retrieved from the database.",
                text(13),
                MUTED
        ));

        return page;
    }

    // ===================== Products =====================

    private JComponent buildProductsPage() {

        JPanel page = pageContainer();

        page.add(sectionHeader(
                "Product Inventory",
                "Review the products and stock quantities in the catalog."
        ));

        page.add(Box.createVerticalStrut(22));

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "Product",
                    "Category",
                    "Price",
                    "Stock",
                    "Sold"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        productsTable = createTable(model);

        page.add(buildTablePanel(productsTable));

        page.add(Box.createVerticalStrut(15));

        page.add(buildInventorySummary());

        return page;
    }

    private JComponent buildInventorySummary() {
        RoundedPanel summary = new RoundedPanel(18, PINK_50, false);
        summary.setLayout(new FlowLayout(FlowLayout.LEFT, 25, 16));
        totalInventory = inventoryLabel("Total products: —");
        lowInventory = inventoryLabel("Low stock: —");
        outInventory = inventoryLabel("Out of stock: —");
        summary.add(totalInventory);
        summary.add(lowInventory);
        summary.add(outInventory);
        return summary;
    }

    private JLabel inventoryLabel(String value) {

        return label(
                value,
                text(14),
                PINK_800
        );
    }

    private void databaseError(SQLException ex) {
        ex.printStackTrace();
        GlamDialog.showMessage(this, "Database Error", "Unable to access the database. Please try again.", JOptionPane.ERROR_MESSAGE);
    }

    private void refreshCatalog(String page) {
        JTable table = "Employees".equals(page) ? employeesTable : "Services".equals(page) ? servicesTable : productsTable;
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        if ("Products".equals(page)) {
            totalInventory.setText("Total products: —");
            lowInventory.setText("Low stock: —");
            outInventory.setText("Out of stock: —");
        }
        try {
            if ("Employees".equals(page)) {
                for (Map<String, Object> row : DatabaseManager.getEmployees())
                    model.addRow(new Object[]{row.get("full_name"), row.get("specialty")});
            } else if ("Services".equals(page)) {
                for (Map<String, Object> row : DatabaseManager.getServices())
                    model.addRow(new Object[]{row.get("service_name"), row.get("category_name"), String.format(java.util.Locale.US, "SAR %.2f", ((Number) row.get("price")).doubleValue())});
            } else {
                int low = 0, out = 0;
                List<Map<String, Object>> rows = DatabaseManager.getProducts();
                for (Map<String, Object> row : rows) {
                    int stock = ((Number) row.get("quantity")).intValue();
                    if (stock == 0) out++; else if (stock <= 5) low++;
                    model.addRow(new Object[]{row.get("product_name"), row.get("category_name"), String.format(java.util.Locale.US, "SAR %.2f", ((Number) row.get("price")).doubleValue()), stock, row.get("sales_count")});
                }
                totalInventory.setText("Total products: " + rows.size());
                lowInventory.setText("Low stock: " + low);
                outInventory.setText("Out of stock: " + out);
            }
        } catch (SQLException ex) { databaseError(ex); }
    }

    // ===================== Shared UI Helpers =====================

    private JPanel pageContainer() {

        JPanel page = new JPanel();

        page.setLayout(
                new BoxLayout(page, BoxLayout.Y_AXIS));

        page.setBackground(PAGE_BG);
        page.setBorder(
                new EmptyBorder(30, 35, 35, 35));

        return page;
    }

    private JPanel sectionHeader(
            String title,
            String subtitle) {

        JPanel panel = new JPanel();

        panel.setOpaque(false);
        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel headingLabel = label(
                title, heading(23), DARK);

        JLabel description = label(
                subtitle, text(14), MUTED);

        headingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(headingLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(description);

        return panel;
    }

    private JTable createTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setFont(text(14));
        table.setForeground(DARK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(43);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(PINK_100);
        table.setSelectionForeground(DARK);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        table.getTableHeader().setFont(text(13));
        table.getTableHeader().setForeground(PINK_800);
        table.getTableHeader().setBackground(PINK_50);

        table.getTableHeader().setPreferredSize(
                new Dimension(100, 42));

        table.getTableHeader().setReorderingAllowed(false);

        return table;
    }

    private JComponent buildTablePanel(JTable table) {

        RoundedPanel panel = new RoundedPanel(
                18, Color.WHITE, true);

        panel.setLayout(new BorderLayout());
        panel.setBorder(
                new EmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(scroll, BorderLayout.CENTER);

        panel.setPreferredSize(
                new Dimension(900, 390));

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 430));

        return panel;
    }

    private void showMessage(String message, String title) {

        GlamDialog.showMessage(
                this,
                title,
                message,
                JOptionPane.INFORMATION_MESSAGE
        );
    }
    // ===================== Main fix =====================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new LogIn().setVisible(true));
    }
}
