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

    private final AnalyticsDashboard analytics = new AnalyticsDashboard();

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

    private JTable linksTable;
    private DefaultTableModel linksModel;
    private final List<Map<String, Object>> linkRows = new ArrayList<>();
    private JTable categoriesTable;
    private DefaultTableModel categoriesModel;
    private JComboBox<String> categoryType;
    private final List<Map<String, Object>> categoryRows = new ArrayList<>();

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
        sidebar.setMinimumSize(new Dimension(235, 850));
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
        addNavigationButton("Analytics");
        addNavigationButton("Reports");
        addNavigationButton("Appointments");
        addNavigationButton("Employees");
        addNavigationButton("Services");
        addNavigationButton("Products");
        addNavigationButton("Categories");
        addNavigationButton("Service Products");

        addNavigationButton("Users & Customers");
        addNavigationButton("Reviews");
        addNavigationButton("Orders");
        addNavigationButton("Order Details");
        addNavigationButton("Payments");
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

        JScrollPane sideScroll = new JScrollPane(sidebar);
        sideScroll.setBorder(null);
        sideScroll.setPreferredSize(new Dimension(255, 850));
        sideScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return sideScroll;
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
        contentPanel.add(analytics, "Analytics");
        contentPanel.add(new ReportsDashboard(), "Reports");
        contentPanel.add(buildAppointmentsPage(), "Appointments");
        contentPanel.add(buildEmployeesPage(), "Employees");
        contentPanel.add(buildServicesPage(), "Services");
        contentPanel.add(buildProductsPage(), "Products");
        contentPanel.add(buildCategoriesPage(), "Categories");
        contentPanel.add(buildLinksPage(), "Service Products");
        contentPanel.add(buildManagementPage("Users & Customers"), "Users & Customers");
        contentPanel.add(buildManagementPage("Reviews"), "Reviews");
        contentPanel.add(buildManagementPage("Orders"), "Orders");
        contentPanel.add(buildManagementPage("Order Details"), "Order Details");
        contentPanel.add(buildManagementPage("Payments"), "Payments");

    }

    private void showPage(String page) {

        cardLayout.show(contentPanel, page);
        pageTitle.setText(page);

        if (managementTables.containsKey(page)) { pageSubtitle.setText("Manage database records."); refreshManagement(page); }
        switch (page) {

            case "Reports":
                pageSubtitle.setText("Export salon reports to Excel or PDF.");
                break;

            case "Analytics":
                pageSubtitle.setText("Explore sales and booking trends.");
                analytics.refresh();
                break;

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

            case "Service Products":
                pageSubtitle.setText("Manage products recommended for each service.");
                refreshLinks();
                break;

            case "Categories":
                pageSubtitle.setText("Manage service and product categories.");
                refreshCategories();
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

    private final JTextArea upcomingReminders = new JTextArea(5, 40);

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

        page.add(label("Upcoming Appointments — Next 24 Hours", heading(23), DARK));
        upcomingReminders.setEditable(false);
        upcomingReminders.setFont(text(15));
        upcomingReminders.setForeground(DARK);
        upcomingReminders.setBackground(PINK_50);
        upcomingReminders.setText("Loading appointments...");
        JScrollPane reminderScroll = new JScrollPane(upcomingReminders);
        reminderScroll.setPreferredSize(new Dimension(600, 140));
        reminderScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        page.add(reminderScroll);
        page.add(Box.createVerticalStrut(25));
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
        loadAsync("Upcoming Reminders", () -> AppointmentReminder.upcoming(DatabaseManager.getAllAppointments()), rows -> {
            StringBuilder details = new StringBuilder();
            for (Map<String,Object> row : rows) {
                details.append(row.get("appointment_date")).append("  ").append(row.get("appointment_time"))
                    .append("  |  ").append(row.get("service_name")).append("  |  ")
                    .append(row.get("employee_name")).append("  |  ").append(row.get("customer_name")).append('\n');
            }
            upcomingReminders.setText(details.length() == 0 ? "No appointments in the next 24 hours." : details.toString());
            upcomingReminders.setCaretPosition(0);
        });
        loadAsync("Overview", DatabaseManager::getDashboardStats, stats -> {
            appointmentsCount.setText(String.valueOf(stats.get("total_appointments")));
            employeesCount.setText(String.valueOf(stats.get("total_employees")));
            servicesCount.setText(String.valueOf(stats.get("total_services")));
            productsCount.setText(String.valueOf(stats.get("total_products")));
        });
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

        managementButton(actions,"Add Appointment",this::addAdminAppointment);
        actions.add(complete);
        actions.add(cancel);
        actions.add(refresh);

        page.add(actions);

        return page;
    }


    private void addAdminAppointment(){
        try {
            List<Map<String,Object>> c=DatabaseManager.getCustomers(), e=DatabaseManager.getEmployees(), s=DatabaseManager.getServices();
            JComboBox<String> cb=linkBox(c,"customer_id","full_name",null), eb=linkBox(e,"employee_id","full_name",null), sb=linkBox(s,"service_id","service_name",null);
            JTextField date=tf(java.time.LocalDate.now().plusDays(1)),time=tf("10:00");
            if(!confirmForm(formPanel("Customer",cb,"Specialist",eb,"Service",sb,"Date (YYYY-MM-DD)",date,"Time (HH:MM)",time),"Add Appointment"))return;
            if(cb.getSelectedIndex()<0||eb.getSelectedIndex()<0||sb.getSelectedIndex()<0){showMessage("Select all items.","Missing Information");return;}
            boolean ok=DatabaseManager.bookAppointment(num(c.get(cb.getSelectedIndex()).get("customer_id")),num(e.get(eb.getSelectedIndex()).get("employee_id")),num(s.get(sb.getSelectedIndex()).get("service_id")),date.getText().trim(),time.getText().trim());
            refreshAppointmentsTable();showMessage(ok?"Appointment booked.":"Unavailable time or incompatible service and specialist.",ok?"Success":"Not Saved");
        }catch(SQLException|java.time.DateTimeException ex){showMessage(ex.getMessage(),"Booking Error");}
    }

    private void refreshAppointmentsTable() {
        if (appointmentsModel == null) return;
        loadAsync("Appointments", DatabaseManager::getAllAppointments, rows -> {
            appointmentsModel.setRowCount(0); appointmentIds.clear();
            for (Map<String,Object> row : rows) {
                appointmentIds.add(num(row.get("appointment_id")));
                appointmentsModel.addRow(new Object[]{row.get("service_name"),row.get("employee_name"),row.get("appointment_date"),row.get("appointment_time"),row.get("status")});
            }
        });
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
                    "Phone", "Active"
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
        JPanel restoreEmployee=new JPanel(new FlowLayout(FlowLayout.LEFT));restoreEmployee.setOpaque(false);managementButton(restoreEmployee,"Restore Selected",()->restoreItem("Employees",employeesTable,employeeRows,"employee_id"));page.add(restoreEmployee);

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
                    "Duration (min)", "Active"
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
        JPanel restoreService=new JPanel(new FlowLayout(FlowLayout.LEFT));restoreService.setOpaque(false);managementButton(restoreService,"Restore Selected",()->restoreItem("Services",servicesTable,serviceRows,"service_id"));page.add(restoreService);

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
                    "Sold", "Active"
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
        JPanel restoreProduct=new JPanel(new FlowLayout(FlowLayout.LEFT));restoreProduct.setOpaque(false);managementButton(restoreProduct,"Restore Selected",()->restoreItem("Products",productsTable,productRows,"product_id"));page.add(restoreProduct);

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

    // ===================== Category CRUD =====================

    private JComponent buildCategoriesPage() {
        JPanel page = pageContainer();
        page.add(sectionHeader("Category Management",
                "Add, edit and manage service and product categories."));
        page.add(Box.createVerticalStrut(20));

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        selector.setOpaque(false);
        categoryType = new JComboBox<>(new String[]{
            "Service Categories", "Product Categories"});
        categoryType.setFont(text(14));
        selector.add(label("Category type", text(14), DARK));
        selector.add(categoryType);
        page.add(selector);
        page.add(Box.createVerticalStrut(15));

        categoriesModel = new DefaultTableModel(
                new Object[]{"ID", "Category", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        categoriesTable = createTable(categoriesModel);
        categoriesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoriesTable.getColumnModel().getColumn(0).setMaxWidth(80);
        page.add(buildTablePanel(categoriesTable));
        page.add(Box.createVerticalStrut(15));
        page.add(crudActions("Add Category", () -> saveCategory(false),
                () -> saveCategory(true), this::deleteCategory,
                this::refreshCategories));
        categoryType.addActionListener(e -> refreshCategories());
        return page;
    }

    private boolean serviceCategorySelected() {
        return categoryType.getSelectedIndex() == 0;
    }

    private void refreshCategories() {
        if (!UserAccount.isAdmin() || categoriesModel == null) return;
        boolean service = serviceCategorySelected();
        categoryRows.clear(); categoriesModel.setRowCount(0);
        loadAsync("Categories", () -> service ? DatabaseManager.getServiceCategories() : DatabaseManager.getProductCategories(), rows -> {
            categoryRows.addAll(rows);
            for (Map<String,Object> row : rows) categoriesModel.addRow(new Object[]{row.get("category_id"),row.get("category_name"),row.get("description")});
        });
    }

    private void saveCategory(boolean edit) {
        if (!UserAccount.isAdmin()) return;
        boolean service = serviceCategorySelected();
        Map<String, Object> row = null;
        if (edit) {
            int i = selected(categoriesTable, categoryRows.size(), "category");
            if (i < 0) return;
            row = categoryRows.get(i);
        }
        JTextField name = tf(edit ? row.get("category_name") : "");
        JTextArea desc = ta(edit ? row.get("description") : "");
        JPanel form = formPanel("Category name", name,
                "Description", new JScrollPane(desc));
        if (!confirmForm(form, edit ? "Edit Category" : "Add Category")) return;
        String n = name.getText().trim();
        String d = desc.getText().trim();
        if (!required(n) || n.length() > 100 || d.length() > 255) {
            showMessage("Enter a name (1-100 characters) and a description of up to 255 characters.",
                    "Invalid Information");
            return;
        }
        try {
            boolean ok;
            if (edit) {
                int id = num(row.get("category_id"));
                ok = service ? DatabaseManager.updateServiceCategory(id, n, d)
                        : DatabaseManager.updateProductCategory(id, n, d);
            } else {
                ok = service ? DatabaseManager.addServiceCategory(n, d)
                        : DatabaseManager.addProductCategory(n, d);
            }
            refreshCategories();
            showMessage(ok ? "Category saved successfully." : "No category was saved.",
                    ok ? "Success" : "Not Saved");
        } catch (SQLException ex) {
            categoryError(ex);
        }
    }

    private void deleteCategory() {
        if (!UserAccount.isAdmin()) return;
        int i = selected(categoriesTable, categoryRows.size(), "category");
        if (i < 0) return;
        Map<String, Object> row = categoryRows.get(i);
        boolean service = serviceCategorySelected();
        if (!GlamDialog.confirm(this, "Delete Category",
                "Permanently delete " + row.get("category_name") + "?",
                "Delete", "Cancel")) return;
        try {
            int id = num(row.get("category_id"));
            boolean ok = service ? DatabaseManager.deleteServiceCategory(id)
                    : DatabaseManager.deleteProductCategory(id);
            refreshCategories();
            showMessage(ok ? "Category deleted successfully." : "Category was not deleted.",
                    ok ? "Success" : "Not Deleted");
        } catch (SQLException ex) {
            categoryError(ex);
        }
    }

    private void categoryError(SQLException ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException) {
                int code = ((SQLException) cause).getErrorCode();
                if (code == 1062) {
                    showMessage("Category name already exists.", "Duplicate Category");
                    return;
                }
                if (code == 1451) {
                    showMessage("Cannot delete a category linked to services, employees or products.",
                            "Category In Use");
                    return;
                }
            }
        }
        databaseError(ex);
    }

    // ===================== Service Products CRUD =====================
    private JComponent buildLinksPage() {
        JPanel page = pageContainer();
        page.add(sectionHeader("Service Products", "Manage recommended products for salon services."));
        page.add(Box.createVerticalStrut(20));
        linksModel = new DefaultTableModel(new Object[]{"Service ID", "Service", "Product ID", "Product", "Service Active", "Product Active"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        linksTable = createTable(linksModel);
        linksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        page.add(buildTablePanel(linksTable));
        page.add(Box.createVerticalStrut(15));
        page.add(crudActions("Add Link", () -> saveLink(false), () -> saveLink(true), this::deleteLink, this::refreshLinks));
        return page;
    }

    private void refreshLinks() {
        if (!UserAccount.isAdmin() || linksModel == null) return;
        loadAsync("Service Products", DatabaseManager::getAllServiceProducts, rows -> {
            linkRows.clear(); linkRows.addAll(rows); linksModel.setRowCount(0);
            for (Map<String,Object> r : rows) linksModel.addRow(new Object[]{r.get("service_id"),r.get("service_name"),r.get("product_id"),r.get("product_name"),r.get("service_active"),r.get("product_active")});
        });
    }

    private JComboBox<String> linkBox(List<Map<String, Object>> rows, String idKey, String nameKey, Object current) {
        JComboBox<String> box = new JComboBox<>();
        int selected = -1;
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> r = rows.get(i);
            box.addItem(r.get(nameKey) + " (#" + r.get(idKey) + ")");
            if (current != null && num(current) == num(r.get(idKey))) selected = i;
        }
        box.setSelectedIndex(selected);
        return box;
    }

    private void saveLink(boolean edit) {
        if (!UserAccount.isAdmin()) return;
        Map<String, Object> old = null;
        if (edit) {
            int i = selected(linksTable, linkRows.size(), "link");
            if (i < 0) return;
            old = linkRows.get(i);
        }
        try {
            List<Map<String, Object>> services = DatabaseManager.getServices();
            List<Map<String, Object>> products = DatabaseManager.getProducts();
            if (services.isEmpty() || products.isEmpty()) {
                showMessage("Add an active service and product first.", "No Available Items"); return;
            }
            JComboBox<String> service = linkBox(services, "service_id", "service_name", edit ? old.get("service_id") : null);
            JComboBox<String> product = linkBox(products, "product_id", "product_name", edit ? old.get("product_id") : null);
            if (!confirmForm(formPanel("Service", service, "Product", product), edit ? "Edit Link" : "Add Link")) return;
            if (service.getSelectedIndex() < 0 || product.getSelectedIndex() < 0) {
                showMessage("Select a service and product.", "Missing Information"); return;
            }
            int sid = num(services.get(service.getSelectedIndex()).get("service_id"));
            int pid = num(products.get(product.getSelectedIndex()).get("product_id"));
            if (edit && sid == num(old.get("service_id")) && pid == num(old.get("product_id"))) {
                showMessage("No changes were made.", "Unchanged"); return;
            }
            boolean ok = edit ? DatabaseManager.updateServiceProduct(num(old.get("service_id")), num(old.get("product_id")), sid, pid)
                    : DatabaseManager.linkServiceProduct(sid, pid);
            refreshLinks();
            showMessage(ok ? "Link saved successfully." : "Link was not saved.", ok ? "Success" : "Not Saved");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) showMessage("This service and product are already linked.", "Duplicate Link");
            else databaseError(ex);
        }
    }

    private void deleteLink() {
        if (!UserAccount.isAdmin()) return;
        int i = selected(linksTable, linkRows.size(), "link");
        if (i < 0) return;
        Map<String, Object> r = linkRows.get(i);
        if (!GlamDialog.confirm(this, "Delete Link", "Remove the link between " + r.get("service_name") + " and " + r.get("product_name") + "?", "Delete", "Cancel")) return;
        try {
            boolean ok = DatabaseManager.unlinkServiceProduct(num(r.get("service_id")), num(r.get("product_id")));
            refreshLinks();
            showMessage(ok ? "Link deleted successfully." : "Link was not deleted.", ok ? "Success" : "Not Deleted");
        } catch (SQLException ex) { databaseError(ex); }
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
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        for (int i = 0; i < pairs.length; i += 2) {
            JLabel caption = label(String.valueOf(pairs[i]), text(14), PINK_900);
            caption.setAlignmentX(Component.LEFT_ALIGNMENT);
            JComponent field = (JComponent) pairs[i + 1];
            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setFont(text(15));
            field.setForeground(DARK);
            field.setBackground(Color.WHITE);
            javax.swing.border.Border outline = new javax.swing.border.LineBorder(PINK_300, 1, true);
            if (field instanceof JTextField) {
                field.setBorder(BorderFactory.createCompoundBorder(outline, new EmptyBorder(8, 12, 8, 12)));
                field.setPreferredSize(new Dimension(400, 44));
                field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            } else if (field instanceof JScrollPane) {
                JScrollPane scroll = (JScrollPane) field;
                scroll.setBorder(outline);
                Component view = scroll.getViewport().getView();
                if (view instanceof JTextArea) {
                    JTextArea area = (JTextArea) view;
                    area.setFont(text(15));
                    area.setForeground(DARK);
                    area.setBackground(Color.WHITE);
                    area.setBorder(new EmptyBorder(10, 13, 10, 13));
                    area.setCaretColor(PINK_800);
                }
                scroll.setPreferredSize(new Dimension(400, 95));
                scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
            } else if (field instanceof JComboBox) {
                field.setBorder(outline);
                field.setPreferredSize(new Dimension(400, 44));
                field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            }
            p.add(caption);
            p.add(Box.createVerticalStrut(7));
            p.add(field);
            p.add(Box.createVerticalStrut(17));
        }
        return p;
    }

    private boolean confirmForm(JPanel p, String title) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        final boolean[] confirmed = {false};
        RoundedPanel container = new RoundedPanel(25, PAGE_BG, false);
        container.setLayout(new BorderLayout(0, 20));
        container.setBorder(new EmptyBorder(26, 30, 26, 30));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JPanel brandRow = new JPanel(new BorderLayout());
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(label("GLAM & GO", text(12), PINK_600), BorderLayout.WEST);
        PillButton close = new PillButton("X", 14, 10, 5);
        close.style(PINK_50, PINK_800, null, PINK_200);
        close.addActionListener(e -> dialog.dispose());
        brandRow.add(close, BorderLayout.EAST);
        header.add(brandRow);
        header.add(Box.createVerticalStrut(16));
        JLabel titleLabel = label(title, heading(29), DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(6));
        JLabel subtitle = label(title.startsWith("Edit") ? "Update the information below." : "Enter the information below.", text(14), MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(subtitle);
        header.add(Box.createVerticalStrut(16));
        JSeparator separator = new JSeparator();
        separator.setForeground(PINK_200);
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(separator);
        JScrollPane formScroll = new JScrollPane(p);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        formScroll.setPreferredSize(new Dimension(420, Math.min(p.getPreferredSize().height + 8, 420)));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        PillButton cancel = new PillButton("Cancel", 14, 22, 12);
        cancel.style(Color.WHITE, PINK_800, PINK_400, PINK_100);
        PillButton save = new PillButton(title.startsWith("Edit") ? "Save Changes" : title, 14, 22, 12);
        save.style(PINK_800, Color.WHITE, null, PINK_900);
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> { confirmed[0] = true; dialog.dispose(); });
        actions.add(cancel);
        actions.add(save);
        container.add(header, BorderLayout.NORTH);
        container.add(formScroll, BorderLayout.CENTER);
        container.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(container);
        dialog.getRootPane().setDefaultButton(save);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return confirmed[0];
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

    private void restoreItem(String page,JTable table,List<Map<String,Object>> rows,String key){int i=selected(table,rows.size(),"record");if(i<0)return;try{DatabaseManager.restoreCatalogItem(page,num(rows.get(i).get(key)));refreshCatalog(page);}catch(SQLException ex){databaseError(ex);}}
    private void refreshCatalog(String page) {
        loadAsync(page, () -> {
            switch(page){case "Employees":return DatabaseManager.getAllEmployees();case "Services":return DatabaseManager.getAllServices();default:return DatabaseManager.getAllProducts();}
        }, rows -> {
            if ("Employees".equals(page)) {
                employeeRows.clear();employeeRows.addAll(rows);employeesModel.setRowCount(0);
                for(Map<String,Object> r:rows) employeesModel.addRow(new Object[]{r.get("full_name"),r.get("specialty"),r.get("category_name"),r.get("phone"),r.get("is_active")});
            } else if ("Services".equals(page)) {
                serviceRows.clear();serviceRows.addAll(rows);servicesModel.setRowCount(0);
                for(Map<String,Object> r:rows) servicesModel.addRow(new Object[]{r.get("service_name"),r.get("category_name"),money(r.get("price")),r.get("duration_minutes"),r.get("is_active")});
            } else if ("Products".equals(page)) {
                productRows.clear();productRows.addAll(rows);productsModel.setRowCount(0);
                int low=0,out=0;
                for(Map<String,Object> r:rows){int q=num(r.get("quantity"));if(q==0)out++;else if(q<=5)low++;productsModel.addRow(new Object[]{r.get("product_name"),r.get("category_name"),money(r.get("price")),q,r.get("sales_count"),r.get("is_active")});}
                totalInventory.setText("Total products: "+rows.size());lowInventory.setText("Low stock: "+low);outInventory.setText("Out of stock: "+out);
            }
        });
        refreshStatistics();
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


    private final Map<String,JTable> managementTables = new java.util.HashMap<>();
    private final Map<String,List<Map<String,Object>>> managementRows = new java.util.HashMap<>();
    private String[] managementKeys(String page) {
        switch(page) {
            case "Users & Customers": return new String[]{"user_id","full_name","email","role","customer_id","phone","address"};
            case "Reviews": return new String[]{"review_id","customer_name","rating","comment","is_visible","review_date"};
            case "Orders": return new String[]{"order_id","customer_name","receiving_method","total_amount","status","payment_status","order_date"};
            case "Order Details": return new String[]{"order_detail_id","order_id","product_name","quantity","unit_price","line_total"};
            default: return new String[]{"payment_id","order_id","customer_name","amount","payment_method","payment_status","payment_date"};
        }
    }
    private JComponent buildManagementPage(String name) {
        JPanel page=pageContainer(); page.add(sectionHeader(name,"View and manage database records."));page.add(Box.createVerticalStrut(20));
        DefaultTableModel model=new DefaultTableModel(managementKeys(name),0){@Override public boolean isCellEditable(int r,int c){return false;}};
        JTable table=createTable(model);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);managementTables.put(name,table);
        page.add(buildTablePanel(table));page.add(Box.createVerticalStrut(15));
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);
        if(name.equals("Users & Customers") || name.equals("Reviews")) {
            managementButton(actions,"Add",()->manage(name,"Add"));managementButton(actions,"Edit",()->manage(name,"Edit"));
            managementButton(actions,name.equals("Reviews")?"Hide / Restore":"Delete",()->manage(name,"Delete"));
        } else if(name.equals("Orders")) {
            managementButton(actions,"Update Status",()->manage(name,"Edit"));managementButton(actions,"Cancel Order",()->manage(name,"Delete"));
        } else if(name.equals("Payments")) managementButton(actions,"Confirm Cash Payment",()->manage(name,"Edit"));
        managementButton(actions,"Refresh",()->refreshManagement(name));page.add(actions);return page;
    }
    private void managementButton(JPanel panel,String title,Runnable action){PillButton b=new PillButton(title,13,18,10);b.style(PINK_800,Color.WHITE,null,PINK_900);b.addActionListener(e->action.run());panel.add(b);}
    private void refreshManagement(String page){
        if (!UserAccount.isAdmin()) return;
        loadAsync(page, () -> {
            switch(page){case "Users & Customers":return DatabaseManager.getAllUsers();case "Reviews":return DatabaseManager.getAllReviews();case "Orders":return DatabaseManager.getAllOrders();case "Order Details":return DatabaseManager.getAllOrderDetails();default:return DatabaseManager.getPayments();}
        }, rows -> {
            managementRows.put(page,rows);
            DefaultTableModel model=(DefaultTableModel)managementTables.get(page).getModel();model.setRowCount(0);
            for(Map<String,Object> r:rows) model.addRow(java.util.Arrays.stream(managementKeys(page)).map(r::get).toArray());
        });
    }
    private void manage(String page,String action){
        if(!UserAccount.isAdmin())return;
        boolean add=action.equals("Add");Map<String,Object> r=new java.util.HashMap<>();
        if(!add){List<Map<String,Object>> rows=managementRows.getOrDefault(page,java.util.Collections.emptyList());int i=selected(managementTables.get(page),rows.size(),"record");if(i<0)return;r=rows.get(i);}
        try {
            boolean ok=false;
            if(page.equals("Users & Customers")){
                if(!add && !"CUSTOMER".equals(r.get("role"))){showMessage("Administrator accounts are protected.","Protected Account");return;}
                if(action.equals("Delete")){
                    if(!GlamDialog.confirm(this,"Delete Account","Delete this customer account permanently? Linked records prevent deletion.","Delete","Cancel"))return;
                    ok=DatabaseManager.deleteCustomerAccount(num(r.get("user_id")));
                }else{
                    JTextField name=tf(r.get("full_name")),email=tf(r.get("email")),phone=tf(r.get("phone")),address=tf(r.get("address"));JPasswordField password=new JPasswordField(20);
                    if(!confirmForm(formPanel("Full name",name,"Email",email,add?"Password":"New password (optional)",password,"Phone",phone,"Address",address),add?"Add Customer":"Edit Customer"))return;
                    ok=DatabaseManager.saveCustomerAccount(num(r.get("user_id")),name.getText().trim(),email.getText().trim(),new String(password.getPassword()),phone.getText().trim(),address.getText().trim());
                }
            }else if(page.equals("Reviews")){
                if(action.equals("Delete")){
                    Object v=r.get("is_visible");boolean visible=Boolean.TRUE.equals(v)||num(v)==1;
                    if(!GlamDialog.confirm(this,"Review Visibility",visible?"Hide this review?":"Restore this review?","Confirm","Cancel"))return;
                    ok=DatabaseManager.setReviewVisible(num(r.get("review_id")),!visible);
                }else{
                    JComboBox<String> rating=new JComboBox<>(new String[]{"1","2","3","4","5"});rating.setSelectedItem(add?"5":String.valueOf(r.get("rating")));JTextArea comment=ta(r.get("comment"));
                    if(add){List<Map<String,Object>> customers=DatabaseManager.getCustomers();JComboBox<String> customer=linkBox(customers,"customer_id","full_name",null);
                        if(!confirmForm(formPanel("Customer",customer,"Rating",rating,"Comment",new JScrollPane(comment)),"Add Review"))return;
                        if(customer.getSelectedIndex()<0)return;
                        ok=DatabaseManager.addReview(num(customers.get(customer.getSelectedIndex()).get("customer_id")),rating.getSelectedIndex()+1,comment.getText());
                    }else{if(!confirmForm(formPanel("Rating",rating,"Comment",new JScrollPane(comment)),"Edit Review"))return;ok=DatabaseManager.updateReview(num(r.get("review_id")),rating.getSelectedIndex()+1,comment.getText());}
                }
            }else if(page.equals("Orders")){
                if(action.equals("Delete")){if(!GlamDialog.confirm(this,"Cancel Order","Cancel this pending order and restore stock?","Confirm","Cancel"))return;ok=DatabaseManager.cancelOrder(num(r.get("order_id")),num(r.get("customer_id")));}
                else{JComboBox<String> status=new JComboBox<>(new String[]{"Processing","Shipped","Ready for Pickup","Delivered","Completed"});if(!confirmForm(formPanel("Status",status),"Edit Order"))return;ok=DatabaseManager.updateOrderStatus(num(r.get("order_id")),String.valueOf(status.getSelectedItem()));}
            }else if(page.equals("Payments")){if(!GlamDialog.confirm(this,"Confirm Payment","Confirm receipt of cash payment?","Confirm","Cancel"))return;ok=DatabaseManager.confirmCashPayment(num(r.get("order_id")));}
            refreshManagement(page);refreshStatistics();showMessage(ok?"Record updated successfully.":"No change was made. Check record status.",ok?"Success":"Not Saved");
        }catch(SQLException ex){showMessage(ex.getErrorCode()==1451?"Cannot delete an account with linked records.":ex.getErrorCode()==1062?"Email already exists.":ex.getMessage(),"Database Error");}
    }


    private final Map<String, SwingWorker<?, ?>> loading = new java.util.HashMap<>();

    private <T> void loadAsync(String key, java.util.concurrent.Callable<T> query,
                               java.util.function.Consumer<T> apply) {
        SwingWorker<?, ?> previous = loading.get(key);
        if (previous != null) previous.cancel(true);
        SwingWorker<T, Void> worker = new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception {
                return query.call();
            }
            @Override protected void done() {
                if (loading.get(key) != this) return;
                loading.remove(key);
                if (isCancelled() || !UserAccount.isAdmin()) return;
                try { apply.accept(get()); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                catch (java.util.concurrent.ExecutionException ex) {
                    databaseError(new SQLException(ex.getCause()));
                }
            }
        };
        loading.put(key, worker);
        worker.execute();
    }

    // ===================== Main =====================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new LogIn().setVisible(true)
        );
    }
}
