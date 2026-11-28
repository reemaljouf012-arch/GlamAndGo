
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

    private DefaultTableModel employeesModel;
    private DefaultTableModel servicesModel;
    private DefaultTableModel productsModel;

    private final List<Map<String, Object>> employeeRows = new ArrayList<>();
    private final List<Map<String, Object>> serviceRows = new ArrayList<>();
    private final List<Map<String, Object>> productRows = new ArrayList<>();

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

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(DARK);
        sidebar.setPreferredSize(new Dimension(255, 850));
        sidebar.setBorder(new EmptyBorder(30, 20, 25, 20));

        JLabel logo = label("Glam & Go", heading(29), PINK_50);
        JLabel adminLabel = label("ADMIN PANEL", text(11), PINK_300);

        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        adminLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(adminLabel);
        sidebar.add(Box.createVerticalStrut(45));

        JLabel menuLabel = label("WORKSPACE", text(11), PINK_400);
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
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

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

        PillButton button = new PillButton(name, 15, 18, 13);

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
            button.style(PINK_300, DARK, null, PINK_200);
        } else {
            button.style(null, PINK_100, null, PINK_800);
        }
    }

    // ===================== Main Area =====================

    private JComponent buildMainArea() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(24, 38, 22, 38));

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));

        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleGroup.add(pageTitle);
        titleGroup.add(Box.createVerticalStrut(5));
        titleGroup.add(pageSubtitle);

        JLabel adminBadgeText = label("ADMIN", text(13), PINK_800);

        RoundedPanel badge = new RoundedPanel(30, PINK_50, false);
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

        if ("Overview".equals(page)) {
            refreshStatistics();
        }

        if ("Employees".equals(page)
                || "Services".equals(page)
                || "Products".equals(page)) {
            refreshCatalog(page);
        }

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
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));
        welcome.setBackground(PINK_50);
        welcome.setBorder(new EmptyBorder(35, 30, 35, 30));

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

        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 15));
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

        JLabel sectionTitle = label("Quick Access", heading(23), DARK);
        page.add(sectionTitle);
        page.add(Box.createVerticalStrut(15));

        JPanel quickAccess = new JPanel(new GridLayout(1, 3, 15, 15));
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

        RoundedPanel card = new RoundedPanel(20, Color.WHITE, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 18, 20, 18));

        JLabel index = label(number, text(12), PINK_500);
        JLabel headingLabel = label(title, text(14), MUTED);

        value.setFont(heading(31));
        value.setForeground(DARK);

        JLabel detail = label(description, text(12), PINK_600);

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

        RoundedPanel card = new RoundedPanel(20, Color.WHITE, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 20, 22, 20));

        JLabel headingLabel = label(title, heading(21), DARK);

        JLabel desc = htmlLabel(
                description,
                210,
                "left",
                text(14),
                MUTED
        );

        PillButton button = new PillButton(buttonText, 13, 17, 9);
        button.style(PINK_800, Color.WHITE, null, PINK_900);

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

            appointmentsCount.setText(
                    String.valueOf(stats.get("total_appointments")));

            employeesCount.setText(
                    String.valueOf(stats.get("total_employees")));

            servicesCount.setText(
                    String.valueOf(stats.get("total_services")));

            productsCount.setText(
                    String.valueOf(stats.get("total_products")));

        } catch (SQLException ex) {

            for (JLabel value : new JLabel[]{
                    appointmentsCount, employeesCount,
                    servicesCount, productsCount
            }) {
                value.setText("—");
            }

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

        complete.style(PINK_800, Color.WHITE, null, PINK_900);

        PillButton cancel = new PillButton(
                "Cancel Appointment", 13, 18, 10);

        cancel.style(Color.WHITE, PINK_800, PINK_300, PINK_100);

        PillButton refresh = new PillButton(
                "Refresh", 13, 18, 10);

        refresh.style(PINK_100, PINK_900, null, PINK_200);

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

                appointmentIds.add(
                        ((Number) row.get("appointment_id")).intValue());

                appointmentsModel.addRow(new Object[]{
                    row.get("service_name"),
                    row.get("employee_name"),
                    row.get("appointment_date"),
                    row.get("appointment_time"),
                    row.get("status")
                });
            }

        } catch (SQLException ex) {
            databaseError(ex);
        }

        refreshStatistics();
    }

    private void updateSelectedAppointment(String newStatus) {

        if (!UserAccount.isAdmin()) return;

        int selected = appointmentsTable.getSelectedRow();

        if (selected < 0) {
            showMessage(
                    "Please select an appointment first.",
                    "No Appointment Selected");
            return;
        }

        int row = appointmentsTable.convertRowIndexToModel(selected);

        if (row >= appointmentIds.size()) return;

        if (!"Upcoming".equals(appointmentsModel.getValueAt(row, 4))) {
            showMessage(
                    "Only upcoming appointments can be updated.",
                    "Status Unchanged");
            return;
        }

        int id = appointmentIds.get(row);

        if (!GlamDialog.confirm(
                this,
                "Confirm Status Update",
                "Change this appointment status to " + newStatus + "?",
                "Confirm",
                "Cancel")) {
            return;
        }

        try {
            boolean updated =
                    DatabaseManager.updateAppointmentStatus(id, newStatus);

            refreshAppointmentsTable();

            showMessage(
                    updated
                            ? "Appointment status updated successfully."
                            : "Appointment is no longer available for this update.",
                    updated ? "Update Successful" : "Status Unchanged"
            );

        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    // ===================== Employees =====================

    private JComponent buildEmployeesPage() {

        JPanel page = pageContainer();

        page.add(sectionHeader(
                "Employee Directory",
                "Add, edit and manage your salon specialists."
        ));

        page.add(Box.createVerticalStrut(20));

        employeesModel = new DefaultTableModel(
                new Object[]{
                    "Employee",
                    "Specialty",
                    "Category",
                    "Phone"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        employeesTable = createTable(employeesModel);

        page.add(buildTablePanel(employeesTable));
        page.add(Box.createVerticalStrut(15));

        page.add(crudActions(
                "Add Employee",
                () -> addEmployee(),
                () -> editEmployee(),
                () -> deleteEmployee(),
                () -> refreshCatalog("Employees")
        ));

        return page;
    }

    // ===================== Services =====================

    private JComponent buildServicesPage() {

        JPanel page = pageContainer();

        page.add(sectionHeader(
                "Service Catalog",
                "Add, edit and manage salon services."
        ));

        page.add(Box.createVerticalStrut(20));

        servicesModel = new DefaultTableModel(
                new Object[]{
                    "Service",
                    "Category",
                    "Price",
                    "Duration (min)"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        servicesTable = createTable(servicesModel);

        page.add(buildTablePanel(servicesTable));
        page.add(Box.createVerticalStrut(15));

        page.add(crudActions(
                "Add Service",
                () -> addService(),
                () -> editService(),
                () -> deleteService(),
                () -> refreshCatalog("Services")
        ));

        return page;
    }

    // ===================== Products =====================

    private JComponent buildProductsPage() {

        JPanel page = pageContainer();

        page.add(sectionHeader(
                "Product Inventory",
                "Add, edit and manage products and stock."
        ));

        page.add(Box.createVerticalStrut(20));

        productsModel = new DefaultTableModel(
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

        productsTable = createTable(productsModel);

        page.add(buildTablePanel(productsTable));
        page.add(Box.createVerticalStrut(15));

        page.add(buildInventorySummary());
        page.add(Box.createVerticalStrut(15));

        page.add(crudActions(
                "Add Product",
                () -> addProduct(),
                () -> editProduct(),
                () -> deleteProduct(),
                () -> refreshCatalog("Products")
        ));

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
        return label(value, text(14), PINK_800);
    }

    // ===================== CRUD UI Helpers =====================

    private JPanel crudActions(
            String addLabel,
            Runnable add,
            Runnable edit,
            Runnable delete,
            Runnable refresh) {

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);

        PillButton a = new PillButton(addLabel, 13, 18, 10);
        PillButton e = new PillButton("Edit Selected", 13, 18, 10);
        PillButton d = new PillButton("Delete Selected", 13, 18, 10);
        PillButton r = new PillButton("Refresh", 13, 18, 10);

        a.style(PINK_800, Color.WHITE, null, PINK_900);
        e.style(PINK_100, PINK_900, null, PINK_200);
        d.style(Color.WHITE, PINK_800, PINK_300, PINK_100);
        r.style(PINK_100, PINK_900, null, PINK_200);

        a.addActionListener(x -> add.run());
        e.addActionListener(x -> edit.run());
        d.addActionListener(x -> delete.run());
        r.addActionListener(x -> refresh.run());

        p.add(a);
        p.add(e);
        p.add(d);
        p.add(r);

        return p;
    }

    private int num(Object o) {
        return o instanceof Number ? ((Number) o).intValue() : 0;
    }

    private String money(Object o) {
        return String.format(
                java.util.Locale.US,
                "SAR %.2f",
                o instanceof Number ? ((Number) o).doubleValue() : 0
        );
    }

    private JTextField tf(Object value) {
        return new JTextField(value == null ? "" : String.valueOf(value), 20);
    }

    private JTextArea ta(Object value) {

        JTextArea t = new JTextArea(
                value == null ? "" : String.valueOf(value), 3, 20);

        t.setLineWrap(true);
        t.setWrapStyleWord(true);

        return t;
    }

    private boolean required(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private int selected(JTable table, int size, String what) {

        int v = table.getSelectedRow();

        if (v < 0) {
            showMessage(
                    "Please select a " + what + " first.",
                    "No Selection");
            return -1;
        }

        int m = table.convertRowIndexToModel(v);

        return m < size ? m : -1;
    }

    private JComboBox<String> categoryBox(
            List<Map<String, Object>> cats,
            Object currentId) {

        JComboBox<String> box = new JComboBox<>();
        int selected = 0;

        for (int i = 0; i < cats.size(); i++) {

            Map<String, Object> c = cats.get(i);

            box.addItem(String.valueOf(c.get("category_name")));

            if (currentId != null
                    && num(c.get("category_id")) == num(currentId)) {
                selected = i;
            }
        }

        if (box.getItemCount() > 0) {
            box.setSelectedIndex(selected);
        }

        return box;
    }

    private int categoryId(
            List<Map<String, Object>> cats,
            JComboBox<String> box) {

        int i = box.getSelectedIndex();

        if (i < 0 || i >= cats.size()) {
            throw new IllegalArgumentException("Choose a category.");
        }

        return num(cats.get(i).get("category_id"));
    }

    private JPanel formPanel(Object... pairs) {

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));

        for (int i = 0; i < pairs.length; i += 2) {
            p.add(new JLabel(String.valueOf(pairs[i])));
            p.add((Component) pairs[i + 1]);
        }

        return p;
    }

    private boolean confirmForm(JPanel p, String title) {

        return JOptionPane.showConfirmDialog(
                this,
                p,
                title,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        ) == JOptionPane.OK_OPTION;
    }

    // ===================== Employee CRUD =====================

    private void addEmployee() {

        try {

            List<Map<String, Object>> cats =
                    DatabaseManager.getServiceCategories();

            if (cats.isEmpty()) {
                showMessage("Add a service category first.", "No Categories");
                return;
            }

            JComboBox<String> cat = categoryBox(cats, null);

            JTextField name = tf("");
            JTextField specialty = tf("");
            JTextField phone = tf("");
            JTextField image = tf("");

            JTextArea desc = ta("");

            JPanel form = formPanel(
                    "Category", cat,
                    "Full name", name,
                    "Specialty", specialty,
                    "Phone", phone,
                    "Description", new JScrollPane(desc),
                    "Image path", image
            );

            if (!confirmForm(form, "Add Employee")) return;

            if (!required(name.getText()) || !required(specialty.getText())) {
                showMessage(
                        "Name and specialty are required.",
                        "Missing Information");
                return;
            }

            boolean ok = DatabaseManager.addEmployee(
                    categoryId(cats, cat),
                    name.getText().trim(),
                    specialty.getText().trim(),
                    phone.getText().trim(),
                    desc.getText().trim(),
                    image.getText().trim()
            );

            if (ok) {
                refreshCatalog("Employees");
                showMessage("Employee added successfully.", "Success");
            } else {
                showMessage("Employee could not be added.", "Not Saved");
            }

        } catch (Exception ex) {
            databaseError(
                    ex instanceof SQLException
                            ? (SQLException) ex
                            : new SQLException(ex.getMessage())
            );
        }
    }

    private void editEmployee() {

        int i = selected(employeesTable, employeeRows.size(), "employee");
        if (i < 0) return;

        Map<String, Object> row = employeeRows.get(i);

        try {

            List<Map<String, Object>> cats =
                    DatabaseManager.getServiceCategories();

            JComboBox<String> cat =
                    categoryBox(cats, row.get("category_id"));

            JTextField name = tf(row.get("full_name"));
            JTextField specialty = tf(row.get("specialty"));
            JTextField phone = tf(row.get("phone"));
            JTextField image = tf(row.get("image_path"));

            JTextArea desc = ta(row.get("description"));

            JPanel form = formPanel(
                    "Category", cat,
                    "Full name", name,
                    "Specialty", specialty,
                    "Phone", phone,
                    "Description", new JScrollPane(desc),
                    "Image path", image
            );

            if (!confirmForm(form, "Edit Employee")) return;

            if (!required(name.getText()) || !required(specialty.getText())) {
                showMessage(
                        "Name and specialty are required.",
                        "Missing Information");
                return;
            }

            boolean ok = DatabaseManager.updateEmployee(
                    num(row.get("employee_id")),
                    categoryId(cats, cat),
                    name.getText().trim(),
                    specialty.getText().trim(),
                    phone.getText().trim(),
                    desc.getText().trim(),
                    image.getText().trim()
            );

            if (ok) {
                refreshCatalog("Employees");
                showMessage("Employee updated successfully.", "Success");
            } else {
                showMessage("No employee was updated.", "Not Updated");
            }

        } catch (Exception ex) {
            databaseError(
                    ex instanceof SQLException
                            ? (SQLException) ex
                            : new SQLException(ex.getMessage())
            );
        }
    }

    private void deleteEmployee() {

        int i = selected(employeesTable, employeeRows.size(), "employee");
        if (i < 0) return;

        Map<String, Object> row = employeeRows.get(i);

        if (!GlamDialog.confirm(
                this,
                "Delete Employee",
                "Remove " + row.get("full_name") + " from the active list?",
                "Delete",
                "Cancel")) {
            return;
        }

        try {

            if (DatabaseManager.deleteEmployee(
                    num(row.get("employee_id")))) {

                refreshCatalog("Employees");
                showMessage("Employee deleted.", "Success");

            } else {
                showMessage("Employee could not be deleted.", "Not Deleted");
            }

        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    // ===================== Service CRUD =====================

    private void addService() {

        try {

            List<Map<String, Object>> cats =
                    DatabaseManager.getServiceCategories();

            if (cats.isEmpty()) {
                showMessage("Add a service category first.", "No Categories");
                return;
            }

            JComboBox<String> cat = categoryBox(cats, null);

            JTextField name = tf("");
            JTextField price = tf("");
            JTextField duration = tf("");

            JTextArea desc = ta("");

            JPanel form = formPanel(
                    "Category", cat,
                    "Service name", name,
                    "Description", new JScrollPane(desc),
                    "Price (SAR)", price,
                    "Duration (minutes)", duration
            );

            if (!confirmForm(form, "Add Service")) return;

            if (!required(name.getText())) {
                showMessage("Service name is required.", "Missing Information");
                return;
            }

            boolean ok = DatabaseManager.addService(
                    categoryId(cats, cat),
                    name.getText().trim(),
                    desc.getText().trim(),
                    Double.parseDouble(price.getText().trim()),
                    Integer.parseInt(duration.getText().trim())
            );

            if (ok) {
                refreshCatalog("Services");
                showMessage("Service added successfully.", "Success");
            } else {
                showMessage(
                        "Check price and duration. Price must be non-negative and duration positive.",
                        "Not Saved");
            }

        } catch (NumberFormatException ex) {
            showMessage(
                    "Enter a valid price and whole-number duration.",
                    "Invalid Values");

        } catch (Exception ex) {
            databaseError(
                    ex instanceof SQLException
                            ? (SQLException) ex
                            : new SQLException(ex.getMessage())
            );
        }
    }

    private void editService() {

        int i = selected(servicesTable, serviceRows.size(), "service");
        if (i < 0) return;

        Map<String, Object> row = serviceRows.get(i);

        JTextField name = tf(row.get("service_name"));
        JTextField price = tf(row.get("price"));
        JTextField duration = tf(row.get("duration_minutes"));

        JTextArea desc = ta(row.get("description"));

        JPanel form = formPanel(
                "Category (not editable)",
                new JLabel(String.valueOf(row.get("category_name"))),
                "Service name", name,
                "Description", new JScrollPane(desc),
                "Price (SAR)", price,
                "Duration (minutes)", duration
        );

        if (!confirmForm(form, "Edit Service")) return;

        try {

            if (!required(name.getText())) {
                showMessage("Service name is required.", "Missing Information");
                return;
            }

            boolean ok = DatabaseManager.updateService(
                    num(row.get("service_id")),
                    name.getText().trim(),
                    desc.getText().trim(),
                    Double.parseDouble(price.getText().trim()),
                    Integer.parseInt(duration.getText().trim())
            );

            if (ok) {
                refreshCatalog("Services");
                showMessage("Service updated successfully.", "Success");
            } else {
                showMessage("Check price and duration.", "Not Updated");
            }

        } catch (NumberFormatException ex) {
            showMessage(
                    "Enter a valid price and whole-number duration.",
                    "Invalid Values");

        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    private void deleteService() {

        int i = selected(servicesTable, serviceRows.size(), "service");
        if (i < 0) return;

        Map<String, Object> row = serviceRows.get(i);

        if (!GlamDialog.confirm(
                this,
                "Delete Service",
                "Remove " + row.get("service_name") + " from the active catalog?",
                "Delete",
                "Cancel")) {
            return;
        }

        try {

            if (DatabaseManager.deleteService(
                    num(row.get("service_id")))) {

                refreshCatalog("Services");
                showMessage("Service deleted.", "Success");

            } else {
                showMessage("Service could not be deleted.", "Not Deleted");
            }

        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    // ===================== Product CRUD =====================

    private void addProduct() {

        try {

            List<Map<String, Object>> cats =
                    DatabaseManager.getProductCategories();

            if (cats.isEmpty()) {
                showMessage("Add a product category first.", "No Categories");
                return;
            }

            JComboBox<String> cat = categoryBox(cats, null);

            JTextField name = tf("");
            JTextField price = tf("");
            JTextField quantity = tf("0");
            JTextField badge = tf("");
            JTextField image = tf("");

            JTextArea desc = ta("");

            JPanel form = formPanel(
                    "Category", cat,
                    "Product name", name,
                    "Description", new JScrollPane(desc),
                    "Price (SAR)", price,
                    "Quantity", quantity,
                    "Badge", badge,
                    "Image path", image
            );

            if (!confirmForm(form, "Add Product")) return;

            if (!required(name.getText())) {
                showMessage("Product name is required.", "Missing Information");
                return;
            }

            boolean ok = DatabaseManager.addProduct(
                    categoryId(cats, cat),
                    name.getText().trim(),
                    desc.getText().trim(),
                    Double.parseDouble(price.getText().trim()),
                    Integer.parseInt(quantity.getText().trim()),
                    badge.getText().trim(),
                    image.getText().trim()
            );

            if (ok) {
                refreshCatalog("Products");
                showMessage("Product added successfully.", "Success");
            } else {
                showMessage(
                        "Price and quantity must be non-negative.",
                        "Not Saved");
            }

        } catch (NumberFormatException ex) {
            showMessage(
                    "Enter a valid price and whole-number quantity.",
                    "Invalid Values");

        } catch (Exception ex) {
            databaseError(
                    ex instanceof SQLException
                            ? (SQLException) ex
                            : new SQLException(ex.getMessage())
            );
        }
    }

    private void editProduct() {

        int i = selected(productsTable, productRows.size(), "product");
        if (i < 0) return;

        Map<String, Object> row = productRows.get(i);

        try {

            List<Map<String, Object>> cats =
                    DatabaseManager.getProductCategories();

            JComboBox<String> cat =
                    categoryBox(cats, row.get("category_id"));

            JTextField name = tf(row.get("product_name"));
            JTextField price = tf(row.get("price"));
            JTextField quantity = tf(row.get("quantity"));
            JTextField badge = tf(row.get("badge"));
            JTextField image = tf(row.get("image_path"));

            JTextArea desc = ta(row.get("description"));

            JPanel form = formPanel(
                    "Category", cat,
                    "Product name", name,
                    "Description", new JScrollPane(desc),
                    "Price (SAR)", price,
                    "Quantity", quantity,
                    "Badge", badge,
                    "Image path", image
            );

            if (!confirmForm(form, "Edit Product")) return;

            if (!required(name.getText())) {
                showMessage("Product name is required.", "Missing Information");
                return;
            }

            boolean ok = DatabaseManager.updateProduct(
                    num(row.get("product_id")),
                    categoryId(cats, cat),
                    name.getText().trim(),
                    desc.getText().trim(),
                    Double.parseDouble(price.getText().trim()),
                    Integer.parseInt(quantity.getText().trim()),
                    badge.getText().trim(),
                    image.getText().trim()
            );

            if (ok) {
                refreshCatalog("Products");
                showMessage("Product updated successfully.", "Success");
            } else {
                showMessage(
                        "Price and quantity must be non-negative.",
                        "Not Updated");
            }

        } catch (NumberFormatException ex) {
            showMessage(
                    "Enter a valid price and whole-number quantity.",
                    "Invalid Values");

        } catch (Exception ex) {
            databaseError(
                    ex instanceof SQLException
                            ? (SQLException) ex
                            : new SQLException(ex.getMessage())
            );
        }
    }

    private void deleteProduct() {

        int i = selected(productsTable, productRows.size(), "product");
        if (i < 0) return;

        Map<String, Object> row = productRows.get(i);

        if (!GlamDialog.confirm(
                this,
                "Delete Product",
                "Remove " + row.get("product_name") + " from the active catalog?",
                "Delete",
                "Cancel")) {
            return;
        }

        try {

            if (DatabaseManager.deleteProduct(
                    num(row.get("product_id")))) {

                refreshCatalog("Products");
                showMessage("Product deleted.", "Success");

            } else {
                showMessage("Product could not be deleted.", "Not Deleted");
            }

        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    // ===================== Refresh Catalog =====================

    private void refreshCatalog(String page) {

        try {

            if ("Employees".equals(page)) {

                employeeRows.clear();
                employeesModel.setRowCount(0);

                employeeRows.addAll(DatabaseManager.getEmployees());

                for (Map<String, Object> r : employeeRows) {
                    employeesModel.addRow(new Object[]{
                        r.get("full_name"),
                        r.get("specialty"),
                        r.get("category_name"),
                        r.get("phone")
                    });
                }

            } else if ("Services".equals(page)) {

                serviceRows.clear();
                servicesModel.setRowCount(0);

                serviceRows.addAll(DatabaseManager.getServices());

                for (Map<String, Object> r : serviceRows) {
                    servicesModel.addRow(new Object[]{
                        r.get("service_name"),
                        r.get("category_name"),
                        money(r.get("price")),
                        r.get("duration_minutes")
                    });
                }

            } else if ("Products".equals(page)) {

                productRows.clear();
                productsModel.setRowCount(0);

                productRows.addAll(DatabaseManager.getProducts());

                int low = 0;
                int out = 0;

                for (Map<String, Object> r : productRows) {

                    int q = num(r.get("quantity"));

                    if (q == 0) {
                        out++;
                    } else if (q <= 5) {
                        low++;
                    }

                    productsModel.addRow(new Object[]{
                        r.get("product_name"),
                        r.get("category_name"),
                        money(r.get("price")),
                        q,
                        r.get("sales_count")
                    });
                }

                totalInventory.setText(
                        "Total products: " + productRows.size());

                lowInventory.setText("Low stock: " + low);
                outInventory.setText("Out of stock: " + out);
            }

            refreshStatistics();

        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    private void databaseError(SQLException ex) {

        ex.printStackTrace();

        GlamDialog.showMessage(
                this,
                "Database Error",
                "Unable to access the database. Please try again.",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ===================== Shared UI Helpers =====================

    private JPanel pageContainer() {

        JPanel page = new JPanel();

        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(PAGE_BG);
        page.setBorder(new EmptyBorder(30, 35, 35, 35));

        return page;
    }

    private JPanel sectionHeader(
            String title,
            String subtitle) {

        JPanel panel = new JPanel();

        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel headingLabel = label(title, heading(23), DARK);
        JLabel description = label(subtitle, text(14), MUTED);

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
        table.getTableHeader().setPreferredSize(new Dimension(100, 42));
        table.getTableHeader().setReorderingAllowed(false);

        return table;
    }

    private JComponent buildTablePanel(JTable table) {

        RoundedPanel panel = new RoundedPanel(18, Color.WHITE, true);

        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(scroll, BorderLayout.CENTER);

        panel.setPreferredSize(new Dimension(900, 390));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));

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

    // ===================== Main =====================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new LogIn().setVisible(true)
        );
    }
}
