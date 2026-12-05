
package glamandgo;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class DatabaseManager {

    // ===================== Connection =====================

    private static Connection connect() throws SQLException {

        Connection conn = DBConnection.getConnection();

        if (conn == null) {
            throw new SQLException("Database connection failed.");
        }

        return conn;
    }

    // ===================== Helper Methods =====================

    private static void setParameters(
            PreparedStatement ps,
            Object... params) throws SQLException {

        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    private static List<Map<String, Object>> query(
            String sql,
            Object... params) throws SQLException {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParameters(ps, params);

            try (ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData meta = rs.getMetaData();

                while (rs.next()) {

                    Map<String, Object> row =
                            new LinkedHashMap<>();

                    for (int i = 1;
                            i <= meta.getColumnCount(); i++) {

                        row.put(
                                meta.getColumnLabel(i),
                                rs.getObject(i)
                        );
                    }

                    rows.add(row);
                }
            }
        }

        return rows;
    }

    private static Map<String, Object> first(
            String sql,
            Object... params) throws SQLException {

        List<Map<String, Object>> rows = query(sql, params);

        return rows.isEmpty() ? null : rows.get(0);
    }

    private static int execute(
            String sql,
            Object... params) throws SQLException {

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParameters(ps, params);

            return ps.executeUpdate();
        }
    }

    private static int insert(
            Connection conn,
            String sql,
            Object... params) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            setParameters(ps, params);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("ID was not generated.");
            }
        }
    }

    // ===================== Users =====================

    public static Map<String, Object> login(
            String email,
            String password) throws SQLException {

        return first(
                "SELECT u.user_id, u.full_name, u.email, "
                + "u.role, c.customer_id "
                + "FROM Users u "
                + "LEFT JOIN Customers c "
                + "ON u.user_id = c.user_id "
                + "WHERE u.email = ? "
                + "AND u.password = ?",
                email.trim().toLowerCase(Locale.ROOT),
                password
        );
    }

    public static boolean emailExists(
            String email) throws SQLException {

        return first(
                "SELECT user_id FROM Users WHERE email = ?",
                email.trim().toLowerCase(Locale.ROOT)
        ) != null;
    }

    public static boolean register(
            String name,
            String email,
            String password) throws SQLException {

        if (name == null || email == null || password == null
                || name.trim().isEmpty()
                || email.trim().isEmpty()
                || password.isEmpty()) {

            return false;
        }

        try (Connection conn = connect()) {

            conn.setAutoCommit(false);

            try {

                int userId = insert(
                        conn,
                        "INSERT INTO Users "
                        + "(full_name, email, password, role) "
                        + "VALUES (?, ?, ?, 'CUSTOMER')",
                        name.trim(),
                        email.trim().toLowerCase(Locale.ROOT),
                        password
                );

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "INSERT INTO Customers "
                                + "(user_id) VALUES (?)")) {

                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                conn.commit();

                return true;

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    public static Map<String, Object> getUser(
            int userId) throws SQLException {

        return first(
                "SELECT u.user_id, u.full_name, u.email, "
                + "u.role, c.customer_id, c.phone, c.address "
                + "FROM Users u "
                + "LEFT JOIN Customers c "
                + "ON u.user_id = c.user_id "
                + "WHERE u.user_id = ?",
                userId
        );
    }

    public static boolean updateUser(
            int userId,
            String name,
            String email) throws SQLException {

        return execute(
                "UPDATE Users SET full_name = ?, email = ? "
                + "WHERE user_id = ?",
                name.trim(),
                email.trim().toLowerCase(Locale.ROOT),
                userId
        ) > 0;
    }

    public static boolean changePassword(
            int userId,
            String oldPassword,
            String newPassword) throws SQLException {

        return execute(
                "UPDATE Users "
                + "SET password = ? "
                + "WHERE user_id = ? "
                + "AND password = ?",
                newPassword, userId, oldPassword
        ) > 0;
    }

    // ===================== Customers =====================

    public static List<Map<String, Object>> getCustomers()
            throws SQLException {

        return query(
                "SELECT c.customer_id, u.full_name, "
                + "u.email, c.phone, c.address "
                + "FROM Customers c "
                + "JOIN Users u ON c.user_id = u.user_id "
                + "ORDER BY c.customer_id"
        );
    }

    public static boolean updateCustomer(
            int customerId,
            String phone,
            String address) throws SQLException {

        return execute(
                "UPDATE Customers "
                + "SET phone = ?, address = ? "
                + "WHERE customer_id = ?",
                phone, address, customerId
        ) > 0;
    }

    private static void validateCategory(String name, String description)
            throws SQLException {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new SQLException("Category name must contain 1 to 100 characters.");
        }
        if (description != null && description.length() > 255) {
            throw new SQLException("Description cannot exceed 255 characters.");
        }
    }

    // ===================== Service Categories =====================

    public static List<Map<String, Object>>
            getServiceCategories() throws SQLException {

        return query(
                "SELECT * FROM Service_Categories "
                + "ORDER BY category_id"
        );
    }

    public static boolean addServiceCategory(
            String name, String description) throws SQLException {
        validateCategory(name, description);
        try {
            return execute("INSERT INTO Service_Categories "
                    + "(category_name, description) VALUES (?, ?)",
                    name.trim(), description) > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new SQLException("Category name already exists.", e);
            }
            throw e;
        }
    }

    public static boolean updateServiceCategory(
            int categoryId, String name, String description) throws SQLException {
        if (categoryId <= 0) return false;
        validateCategory(name, description);
        try {
            return execute("UPDATE Service_Categories SET category_name = ?, "
                    + "description = ? WHERE category_id = ?",
                    name.trim(), description, categoryId) > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new SQLException("Category name already exists.", e);
            }
            throw e;
        }
    }

    public static boolean deleteServiceCategory(int categoryId) throws SQLException {
        if (categoryId <= 0) return false;
        try {
            return execute("DELETE FROM Service_Categories WHERE category_id = ?",
                    categoryId) > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new SQLException("Cannot delete a category linked to other records.", e);
            }
            throw e;
        }
    }

    // ===================== Services =====================

    public static List<Map<String, Object>> getServices()
            throws SQLException {

        return query(
                "SELECT s.*, c.category_name "
                + "FROM Services s "
                + "JOIN Service_Categories c "
                + "ON s.category_id = c.category_id "
                + "WHERE s.is_active = TRUE "
                + "ORDER BY s.service_id"
        );
    }

    public static List<Map<String, Object>>
            getServicesByCategory(int categoryId)
            throws SQLException {

        return query(
                "SELECT s.*, c.category_name "
                + "FROM Services s "
                + "JOIN Service_Categories c "
                + "ON s.category_id = c.category_id "
                + "WHERE s.category_id = ? "
                + "AND s.is_active = TRUE",
                categoryId
        );
    }

    public static Map<String, Object> getServiceById(
            int serviceId) throws SQLException {

        return first(
                "SELECT * FROM Services WHERE service_id = ?",
                serviceId
        );
    }

    public static boolean addService(
            int categoryId,
            String name,
            String description,
            double price,
            int duration) throws SQLException {

        if (price < 0 || duration <= 0) {
            return false;
        }

        return execute(
                "INSERT INTO Services "
                + "(category_id, service_name, description, "
                + "price, duration_minutes) "
                + "VALUES (?, ?, ?, ?, ?)",
                categoryId, name, description, price, duration
        ) > 0;
    }

    public static boolean updateService(
            int serviceId,
            String name,
            String description,
            double price,
            int duration) throws SQLException {

        if (price < 0 || duration <= 0) {
            return false;
        }

        return execute(
                "UPDATE Services SET service_name = ?, "
                + "description = ?, price = ?, "
                + "duration_minutes = ? "
                + "WHERE service_id = ?",
                name, description, price, duration, serviceId
        ) > 0;
    }

    public static boolean deleteService(
            int serviceId) throws SQLException {

        return execute(
                "UPDATE Services SET is_active = FALSE "
                + "WHERE service_id = ?",
                serviceId
        ) > 0;
    }

    // ===================== Employees =====================

    public static List<Map<String, Object>> getEmployees()
            throws SQLException {

        return query(
                "SELECT e.*, c.category_name "
                + "FROM Employees e "
                + "JOIN Service_Categories c "
                + "ON e.category_id = c.category_id "
                + "WHERE e.is_active = TRUE "
                + "ORDER BY e.employee_id"
        );
    }

    public static List<Map<String, Object>>
            getEmployeesByCategory(int categoryId)
            throws SQLException {

        return query(
                "SELECT e.*, c.category_name "
                + "FROM Employees e "
                + "JOIN Service_Categories c "
                + "ON e.category_id = c.category_id "
                + "WHERE e.category_id = ? "
                + "AND e.is_active = TRUE",
                categoryId
        );
    }

    public static Map<String, Object> getEmployeeById(
            int employeeId) throws SQLException {

        return first(
                "SELECT * FROM Employees WHERE employee_id = ?",
                employeeId
        );
    }

    public static boolean addEmployee(
            int categoryId,
            String name,
            String specialty,
            String phone,
            String description,
            String imagePath) throws SQLException {

        return execute(
                "INSERT INTO Employees "
                + "(category_id, full_name, specialty, phone, "
                + "description, image_path) "
                + "VALUES (?, ?, ?, ?, ?, ?)",
                categoryId, name, specialty,
                phone, description, imagePath
        ) > 0;
    }

    public static boolean updateEmployee(
            int employeeId,
            int categoryId,
            String name,
            String specialty,
            String phone,
            String description,
            String imagePath) throws SQLException {

        return execute(
                "UPDATE Employees SET category_id = ?, "
                + "full_name = ?, specialty = ?, phone = ?, "
                + "description = ?, image_path = ? "
                + "WHERE employee_id = ?",
                categoryId, name, specialty,
                phone, description, imagePath, employeeId
        ) > 0;
    }

    public static boolean deleteEmployee(
            int employeeId) throws SQLException {

        return execute(
                "UPDATE Employees SET is_active = FALSE "
                + "WHERE employee_id = ?",
                employeeId
        ) > 0;
    }

    // ===================== Product Categories =====================

    public static List<Map<String, Object>>
            getProductCategories() throws SQLException {

        return query(
                "SELECT * FROM Product_Categories "
                + "ORDER BY category_id"
        );
    }

    public static boolean addProductCategory(
            String name, String description) throws SQLException {
        validateCategory(name, description);
        try {
            return execute("INSERT INTO Product_Categories "
                    + "(category_name, description) VALUES (?, ?)",
                    name.trim(), description) > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new SQLException("Category name already exists.", e);
            }
            throw e;
        }
    }

    public static boolean updateProductCategory(
            int categoryId, String name, String description) throws SQLException {
        if (categoryId <= 0) return false;
        validateCategory(name, description);
        try {
            return execute("UPDATE Product_Categories SET category_name = ?, "
                    + "description = ? WHERE category_id = ?",
                    name.trim(), description, categoryId) > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new SQLException("Category name already exists.", e);
            }
            throw e;
        }
    }

    public static boolean deleteProductCategory(int categoryId) throws SQLException {
        if (categoryId <= 0) return false;
        try {
            return execute("DELETE FROM Product_Categories WHERE category_id = ?",
                    categoryId) > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new SQLException("Cannot delete a category linked to other records.", e);
            }
            throw e;
        }
    }

    // ===================== Products =====================

    public static List<Map<String, Object>> getProducts()
            throws SQLException {

        return query(
                "SELECT p.*, c.category_name "
                + "FROM Products p "
                + "JOIN Product_Categories c "
                + "ON p.category_id = c.category_id "
                + "WHERE p.is_active = TRUE "
                + "ORDER BY p.product_id"
        );
    }

    public static Map<String, Object> getProductById(
            int productId) throws SQLException {

        return first(
                "SELECT p.*, c.category_name "
                + "FROM Products p "
                + "JOIN Product_Categories c "
                + "ON p.category_id = c.category_id "
                + "WHERE p.product_id = ?",
                productId
        );
    }

    public static List<Map<String, Object>>
            getProductsByCategory(int categoryId)
            throws SQLException {

        return query(
                "SELECT p.*, c.category_name "
                + "FROM Products p "
                + "JOIN Product_Categories c "
                + "ON p.category_id = c.category_id "
                + "WHERE p.category_id = ? "
                + "AND p.is_active = TRUE",
                categoryId
        );
    }

    public static List<Map<String, Object>>
            getFeaturedProducts() throws SQLException {

        return query(
                "SELECT p.*, c.category_name "
                + "FROM Products p "
                + "JOIN Product_Categories c "
                + "ON p.category_id = c.category_id "
                + "WHERE p.is_active = TRUE "
                + "ORDER BY p.sales_count DESC LIMIT 4"
        );
    }

    public static List<Map<String, Object>> searchProducts(
            String keyword) throws SQLException {

        String value = "%" + keyword.trim() + "%";

        return query(
                "SELECT p.*, c.category_name "
                + "FROM Products p "
                + "JOIN Product_Categories c "
                + "ON p.category_id = c.category_id "
                + "WHERE p.is_active = TRUE "
                + "AND (p.product_name LIKE ? "
                + "OR p.description LIKE ? "
                + "OR c.category_name LIKE ?)",
                value, value, value
        );
    }

    public static int getStock(
            int productId) throws SQLException {

        Map<String, Object> row = first(
                "SELECT quantity FROM Products "
                + "WHERE product_id = ? AND is_active = TRUE",
                productId
        );

        return row == null
                ? 0
                : ((Number) row.get("quantity")).intValue();
    }

    public static boolean updateStock(
            int productId,
            int quantity) throws SQLException {

        if (quantity < 0) {
            return false;
        }

        return execute(
                "UPDATE Products SET quantity = ? "
                + "WHERE product_id = ?",
                quantity, productId
        ) > 0;
    }

    public static boolean addProduct(
            int categoryId,
            String name,
            String description,
            double price,
            int quantity,
            String badge,
            String imagePath) throws SQLException {

        if (price < 0 || quantity < 0) {
            return false;
        }

        return execute(
                "INSERT INTO Products "
                + "(category_id, product_name, description, "
                + "price, quantity, badge, image_path) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                categoryId, name, description,
                price, quantity, badge, imagePath
        ) > 0;
    }

    public static boolean updateProduct(
            int productId,
            int categoryId,
            String name,
            String description,
            double price,
            int quantity,
            String badge,
            String imagePath) throws SQLException {

        if (price < 0 || quantity < 0) {
            return false;
        }

        return execute(
                "UPDATE Products SET category_id = ?, "
                + "product_name = ?, description = ?, "
                + "price = ?, quantity = ?, badge = ?, "
                + "image_path = ? WHERE product_id = ?",
                categoryId, name, description,
                price, quantity, badge, imagePath, productId
        ) > 0;
    }

    public static boolean deleteProduct(
            int productId) throws SQLException {

        return execute(
                "UPDATE Products SET is_active = FALSE "
                + "WHERE product_id = ?",
                productId
        ) > 0;
    }

    // ===================== Service Products =====================

    public static List<Map<String, Object>>
            getServiceProducts(int serviceId)
            throws SQLException {

        return query(
                "SELECT p.*, c.category_name "
                + "FROM Service_Products sp "
                + "JOIN Products p "
                + "ON sp.product_id = p.product_id "
                + "JOIN Product_Categories c "
                + "ON p.category_id = c.category_id "
                + "WHERE sp.service_id = ? "
                + "AND p.is_active = TRUE",
                serviceId
        );
    }

    public static boolean linkServiceProduct(
            int serviceId,
            int productId) throws SQLException {

        return execute(
                "INSERT INTO Service_Products "
                + "(service_id, product_id) VALUES (?, ?)",
                serviceId, productId
        ) > 0;
    }

    public static boolean unlinkServiceProduct(
            int serviceId,
            int productId) throws SQLException {

        return execute(
                "DELETE FROM Service_Products "
                + "WHERE service_id = ? AND product_id = ?",
                serviceId, productId
        ) > 0;
    }

    public static List<Map<String, Object>> getAllServiceProducts() throws SQLException {
        return query("SELECT sp.service_id, sp.product_id, s.service_name, "
                + "p.product_name, s.is_active AS service_active, p.is_active AS product_active "
                + "FROM Service_Products sp JOIN Services s ON s.service_id = sp.service_id "
                + "JOIN Products p ON p.product_id = sp.product_id "
                + "ORDER BY s.service_name, p.product_name");
    }

    public static boolean updateServiceProduct(int oldService, int oldProduct,
            int newService, int newProduct) throws SQLException {
        return execute("UPDATE Service_Products SET service_id = ?, product_id = ? "
                + "WHERE service_id = ? AND product_id = ?", newService, newProduct,
                oldService, oldProduct) > 0;
    }

    // ===================== Appointments =====================

    public static boolean isAppointmentAvailable(
            int employeeId,
            int serviceId,
            String date,
            String time) throws SQLException {

        return first(
                "SELECT a.appointment_id "
                + "FROM Appointments a "
                + "JOIN Services s ON a.service_id = s.service_id "
                + "JOIN Services ns ON ns.service_id = ? "
                + "WHERE a.employee_id = ? "
                + "AND a.appointment_date = ? "
                + "AND a.status <> 'Cancelled' "
                + "AND a.appointment_time < "
                + "ADDTIME(CAST(? AS TIME), "
                + "SEC_TO_TIME(ns.duration_minutes * 60)) "
                + "AND ADDTIME(a.appointment_time, "
                + "SEC_TO_TIME(s.duration_minutes * 60)) "
                + "> CAST(? AS TIME) LIMIT 1",
                serviceId, employeeId, date, time, time
        ) == null;
    }

    public static boolean bookAppointment(
            int customerId,
            int employeeId,
            int serviceId,
            String date,
            String time) throws SQLException {

        java.time.LocalDateTime start =
                java.time.LocalDateTime.of(
                        java.time.LocalDate.parse(date),
                        java.time.LocalTime.parse(time)
                );

        if (customerId <= 0
                || !start.isAfter(java.time.LocalDateTime.now())) {
            return false;
        }

        try (Connection conn = connect()) {

            conn.setAutoCommit(false);

            try {

                int categoryId;

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "SELECT category_id FROM Employees "
                                + "WHERE employee_id = ? "
                                + "AND is_active = TRUE FOR UPDATE")) {

                    ps.setInt(1, employeeId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        categoryId = rs.getInt("category_id");
                    }
                }

                BigDecimal price;
                int duration;

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "SELECT price, duration_minutes "
                                + "FROM Services WHERE service_id = ? "
                                + "AND category_id = ? "
                                + "AND is_active = TRUE")) {

                    setParameters(ps, serviceId, categoryId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        price = rs.getBigDecimal("price");
                        duration = rs.getInt("duration_minutes");
                    }
                }

                if (duration <= 0 || !start.toLocalDate().equals(
                        start.plusMinutes(duration).toLocalDate())) {

                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "SELECT a.appointment_id "
                                + "FROM Appointments a "
                                + "JOIN Services s "
                                + "ON a.service_id = s.service_id "
                                + "WHERE a.employee_id = ? "
                                + "AND a.appointment_date = ? "
                                + "AND a.status <> 'Cancelled' "
                                + "AND a.appointment_time < "
                                + "ADDTIME(CAST(? AS TIME), "
                                + "SEC_TO_TIME(? * 60)) "
                                + "AND ADDTIME(a.appointment_time, "
                                + "SEC_TO_TIME(s.duration_minutes * 60)) "
                                + "> CAST(? AS TIME) FOR UPDATE")) {

                    setParameters(
                            ps, employeeId, date,
                            time, duration, time
                    );

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "INSERT INTO Appointments "
                                + "(customer_id, employee_id, service_id, "
                                + "appointment_date, appointment_time, "
                                + "service_price, status) "
                                + "VALUES (?, ?, ?, ?, ?, ?, 'Upcoming')")) {

                    setParameters(
                            ps, customerId, employeeId,
                            serviceId, date, time, price
                    );

                    ps.executeUpdate();
                }

                conn.commit();

                return true;

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    public static List<Map<String, Object>> getAppointments(
            int customerId) throws SQLException {

        return query(
                "SELECT a.*, s.service_name, "
                + "e.full_name AS employee_name "
                + "FROM Appointments a "
                + "JOIN Services s ON a.service_id = s.service_id "
                + "JOIN Employees e ON a.employee_id = e.employee_id "
                + "WHERE a.customer_id = ? "
                + "ORDER BY a.appointment_date DESC, "
                + "a.appointment_time DESC",
                customerId
        );
    }

    public static List<Map<String, Object>>
            getAllAppointments() throws SQLException {

        return query(
                "SELECT a.*, s.service_name, "
                + "e.full_name AS employee_name, "
                + "u.full_name AS customer_name "
                + "FROM Appointments a "
                + "JOIN Services s ON a.service_id = s.service_id "
                + "JOIN Employees e ON a.employee_id = e.employee_id "
                + "JOIN Customers c ON a.customer_id = c.customer_id "
                + "JOIN Users u ON c.user_id = u.user_id "
                + "ORDER BY a.appointment_date DESC, "
                + "a.appointment_time DESC"
        );
    }

    public static boolean cancelAppointment(
            int appointmentId,
            int customerId) throws SQLException {

        return execute(
                "UPDATE Appointments SET status = 'Cancelled' "
                + "WHERE appointment_id = ? "
                + "AND customer_id = ? "
                + "AND status = 'Upcoming'",
                appointmentId, customerId
        ) > 0;
    }

    public static boolean updateAppointmentStatus(
            int appointmentId,
            String status) throws SQLException {

        if (!Arrays.asList("Completed", "Cancelled")
                .contains(status)) {

            return false;
        }

        return execute(
                "UPDATE Appointments SET status = ? "
                + "WHERE appointment_id = ? "
                + "AND status = 'Upcoming'",
                status, appointmentId
        ) > 0;
    }

    // ===================== Orders =====================

    public static int createOrder(
            int customerId,
            String customerName,
            String phone,
            String receivingMethod,
            String address,
            String paymentMethod,
            String cardLastFour,
            Map<Integer, Integer> cart) throws SQLException {

        if (customerId <= 0 || cart == null || cart.isEmpty()) {
            throw new SQLException("Invalid customer or empty cart.");
        }

        if (!Arrays.asList("Home Delivery", "Salon Pickup")
                .contains(receivingMethod)) {

            throw new SQLException("Invalid receiving method.");
        }

        if (!Arrays.asList("Card", "Cash")
                .contains(paymentMethod)) {

            throw new SQLException("Invalid payment method.");
        }

        if ("Home Delivery".equals(receivingMethod)
                && (address == null || address.trim().isEmpty())) {

            throw new SQLException("Delivery address is required.");
        }

        if ("Card".equals(paymentMethod)
                && (cardLastFour == null
                || !cardLastFour.matches("[0-9]{4}"))) {

            throw new SQLException("Invalid card last four digits.");
        }

        try (Connection conn = connect()) {

            conn.setAutoCommit(false);

            try {

                BigDecimal subtotal = BigDecimal.ZERO;

                Map<Integer, BigDecimal> prices =
                        new LinkedHashMap<>();

                Map<Integer, Integer> sortedCart =
                        new TreeMap<>(cart);

                for (Map.Entry<Integer, Integer> item
                        : sortedCart.entrySet()) {

                    int productId = item.getKey();
                    int quantity = item.getValue();

                    if (quantity <= 0) {
                        throw new SQLException("Invalid quantity.");
                    }

                    try (PreparedStatement ps =
                            conn.prepareStatement(
                                    "SELECT price, quantity "
                                    + "FROM Products "
                                    + "WHERE product_id = ? "
                                    + "AND is_active = TRUE FOR UPDATE")) {

                        ps.setInt(1, productId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Product not found.");
                            }

                            if (rs.getInt("quantity") < quantity) {

                                throw new SQLException(
                                        "Insufficient stock.");
                            }

                            BigDecimal price =
                                    rs.getBigDecimal("price");

                            prices.put(productId, price);

                            subtotal = subtotal.add(
                                    price.multiply(
                                            BigDecimal.valueOf(quantity)));
                        }
                    }
                }

                BigDecimal deliveryFee =
                        "Home Delivery".equals(receivingMethod)
                        ? BigDecimal.valueOf(20)
                        : BigDecimal.ZERO;

                BigDecimal total = subtotal.add(deliveryFee);

                int orderId = insert(
                        conn,
                        "INSERT INTO Orders "
                        + "(customer_id, customer_name, phone, "
                        + "receiving_method, delivery_address, "
                        + "subtotal, delivery_fee, total_amount, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Pending')",
                        customerId, customerName, phone,
                        receivingMethod, address,
                        subtotal, deliveryFee, total
                );

                for (Map.Entry<Integer, Integer> item
                        : sortedCart.entrySet()) {

                    int productId = item.getKey();
                    int quantity = item.getValue();

                    try (PreparedStatement ps =
                            conn.prepareStatement(
                                    "INSERT INTO Order_Details "
                                    + "(order_id, product_id, "
                                    + "quantity, unit_price) "
                                    + "VALUES (?, ?, ?, ?)")) {

                        setParameters(
                                ps, orderId, productId,
                                quantity, prices.get(productId)
                        );

                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps =
                            conn.prepareStatement(
                                    "UPDATE Products SET "
                                    + "quantity = quantity - ?, "
                                    + "sales_count = sales_count + ? "
                                    + "WHERE product_id = ? "
                                    + "AND quantity >= ?")) {

                        setParameters(
                                ps, quantity, quantity,
                                productId, quantity
                        );

                        if (ps.executeUpdate() != 1) {

                            throw new SQLException(
                                    "Stock update failed.");
                        }
                    }
                }

                String paymentStatus =
                        "Card".equals(paymentMethod)
                        ? "Paid" : "Pending";

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "INSERT INTO Payments "
                                + "(order_id, amount, payment_method, "
                                + "payment_status, card_last_four) "
                                + "VALUES (?, ?, ?, ?, ?)")) {

                    setParameters(
                            ps, orderId, total,
                            paymentMethod, paymentStatus,
                            "Card".equals(paymentMethod)
                            ? cardLastFour : null
                    );

                    ps.executeUpdate();
                }

                conn.commit();

                return orderId;

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    public static List<Map<String, Object>> getOrders(
            int customerId) throws SQLException {

        return query(
                "SELECT o.*, p.payment_method, p.payment_status "
                + "FROM Orders o "
                + "LEFT JOIN Payments p ON o.order_id = p.order_id "
                + "WHERE o.customer_id = ? "
                + "ORDER BY o.order_date DESC",
                customerId
        );
    }

    public static List<Map<String, Object>>
            getAllOrders() throws SQLException {

        return query(
                "SELECT o.*, p.payment_method, p.payment_status "
                + "FROM Orders o "
                + "LEFT JOIN Payments p ON o.order_id = p.order_id "
                + "ORDER BY o.order_date DESC"
        );
    }

    public static boolean updateOrderStatus(
            int orderId,
            String status) throws SQLException {

        if (!Arrays.asList(
                "Processing", "Shipped", "Ready for Pickup",
                "Delivered", "Completed").contains(status)) {

            return false;
        }

        return execute(
                "UPDATE Orders SET status = ? "
                + "WHERE order_id = ? "
                + "AND status NOT IN ('Cancelled', 'Completed')",
                status, orderId
        ) > 0;
    }

    public static boolean cancelOrder(int orderId, int customerId) throws SQLException {
        if (orderId <= 0 || customerId <= 0) return false;
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Orders SET status = 'Cancelled' "
                        + "WHERE order_id = ? AND customer_id = ? AND status = 'Pending'")) {
                    setParameters(ps, orderId, customerId);
                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }
                Map<Integer, Integer> items = new TreeMap<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT product_id, quantity FROM Order_Details WHERE order_id = ? FOR UPDATE")) {
                    ps.setInt(1, orderId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            int qty = rs.getInt("quantity");
                            if (qty <= 0) throw new SQLException("Invalid order quantity.");
                            items.merge(rs.getInt("product_id"), qty, Integer::sum);
                        }
                    }
                }
                if (items.isEmpty()) throw new SQLException("Order has no items.");
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Products SET quantity = quantity + ?, "
                        + "sales_count = GREATEST(0, sales_count - ?) WHERE product_id = ?")) {
                    for (Map.Entry<Integer, Integer> item : items.entrySet()) {
                        setParameters(ps, item.getValue(), item.getValue(), item.getKey());
                        if (ps.executeUpdate() != 1) throw new SQLException("Stock restoration failed.");
                    }
                }
                // Card payments are simulated. Unpaid payments are voided as Failed.
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Payments SET payment_status = CASE "
                        + "WHEN payment_status = 'Paid' THEN 'Refunded' "
                        + "WHEN payment_status = 'Pending' THEN 'Failed' "
                        + "ELSE payment_status END WHERE order_id = ?")) {
                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ===================== Order Details =====================

    public static List<Map<String, Object>> getOrderDetails(
            int orderId,
            int customerId) throws SQLException {

        return query(
                "SELECT od.*, p.product_name, p.image_path "
                + "FROM Order_Details od "
                + "JOIN Products p ON od.product_id = p.product_id "
                + "JOIN Orders o ON od.order_id = o.order_id "
                + "WHERE od.order_id = ? AND o.customer_id = ?",
                orderId, customerId
        );
    }

    // ===================== Payments =====================

    public static List<Map<String, Object>> getPayments()
            throws SQLException {

        return query(
                "SELECT p.*, o.customer_name "
                + "FROM Payments p "
                + "JOIN Orders o ON p.order_id = o.order_id "
                + "ORDER BY p.payment_date DESC"
        );
    }

    public static boolean confirmCashPayment(
            int orderId) throws SQLException {

        return execute(
                "UPDATE Payments SET payment_status = 'Paid' "
                + "WHERE order_id = ? "
                + "AND payment_method = 'Cash' "
                + "AND payment_status = 'Pending' AND EXISTS (SELECT 1 FROM Orders o WHERE o.order_id=Payments.order_id AND o.status<>'Cancelled')",
                orderId
        ) > 0;
    }

    // ===================== Reviews =====================

    public static List<Map<String, Object>> getReviews()
            throws SQLException {

        return query(
                "SELECT r.*, u.full_name AS customer_name "
                + "FROM Reviews r "
                + "JOIN Customers c ON r.customer_id = c.customer_id "
                + "JOIN Users u ON c.user_id = u.user_id "
                + "WHERE r.is_visible = TRUE "
                + "ORDER BY r.review_date DESC"
        );
    }

    public static boolean addReview(
            int customerId,
            int rating,
            String comment) throws SQLException {

        if (customerId <= 0 || rating < 1 || rating > 5
                || comment == null || comment.trim().isEmpty()) {

            return false;
        }

        return execute(
                "INSERT INTO Reviews "
                + "(customer_id, rating, comment) "
                + "VALUES (?, ?, ?)",
                customerId, rating, comment.trim()
        ) > 0;
    }

    public static boolean hideReview(
            int reviewId) throws SQLException {

        return execute(
                "UPDATE Reviews SET is_visible = FALSE "
                + "WHERE review_id = ?",
                reviewId
        ) > 0;
    }

    // ===================== Admin Dashboard =====================

    public static Map<String, Object> getDashboardStats()
            throws SQLException {

        return first(
                "SELECT "
                + "(SELECT COUNT(*) FROM Customers) "
                + "AS total_customers, "
                + "(SELECT COUNT(*) FROM Employees "
                + "WHERE is_active = TRUE) AS total_employees, "
                + "(SELECT COUNT(*) FROM Services "
                + "WHERE is_active = TRUE) AS total_services, "
                + "(SELECT COUNT(*) FROM Products "
                + "WHERE is_active = TRUE) AS total_products, "
                + "(SELECT COUNT(*) FROM Appointments) "
                + "AS total_appointments, "
                + "(SELECT COUNT(*) FROM Appointments "
                + "WHERE status = 'Upcoming') "
                + "AS upcoming_appointments, "
                + "(SELECT COUNT(*) FROM Orders) AS total_orders, "
                + "(SELECT COUNT(*) FROM Products "
                + "WHERE quantity = 0 AND is_active = TRUE) "
                + "AS out_of_stock, "
                + "(SELECT COALESCE(SUM(amount), 0) FROM Payments "
                + "WHERE payment_status = 'Paid') AS total_revenue"
        );
    }


    // Administrator management
    public static List<Map<String,Object>> getAllUsers() throws SQLException {
        return query("SELECT u.user_id,u.full_name,u.email,u.role,c.customer_id,c.phone,c.address FROM Users u LEFT JOIN Customers c ON u.user_id=c.user_id ORDER BY u.user_id");
    }
    public static boolean saveCustomerAccount(int id,String name,String email,String password,String phone,String address) throws SQLException {
        if(name.trim().isEmpty() || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || (id==0 && password.isEmpty())) throw new SQLException("Valid name, email and password required.");
        try(Connection c=connect()) {
            c.setAutoCommit(false);
            try {
                int uid=id;
                if(id==0) {
                    uid=insert(c,"INSERT INTO Users(full_name,email,password,role) VALUES(?,?,?,'CUSTOMER')",name,email.toLowerCase(Locale.ROOT),password);
                    try(PreparedStatement ps=c.prepareStatement("INSERT INTO Customers(user_id,phone,address) VALUES(?,?,?)")) {setParameters(ps,uid,phone,address);ps.executeUpdate();}
                } else {
                    try(PreparedStatement ps=c.prepareStatement("UPDATE Users SET full_name=?,email=?,password=CASE WHEN ?='' THEN password ELSE ? END WHERE user_id=? AND role='CUSTOMER'")) {setParameters(ps,name,email.toLowerCase(Locale.ROOT),password,password,uid);ps.executeUpdate();}
                    try(PreparedStatement ps=c.prepareStatement("UPDATE Customers SET phone=?,address=? WHERE user_id=?")) {setParameters(ps,phone,address,uid);ps.executeUpdate();}
                }
                c.commit();return true;
            } catch(SQLException|RuntimeException ex){c.rollback();throw ex;}
        }
    }
    public static boolean deleteCustomerAccount(int id) throws SQLException {
        return execute("DELETE FROM Users WHERE user_id=? AND role='CUSTOMER'",id)>0;
    }
    public static List<Map<String,Object>> getAllReviews() throws SQLException {
        return query("SELECT r.*,u.full_name AS customer_name FROM Reviews r JOIN Customers c ON r.customer_id=c.customer_id JOIN Users u ON c.user_id=u.user_id ORDER BY r.review_id");
    }
    public static boolean updateReview(int id,int rating,String comment) throws SQLException {
        if(rating<1 || rating>5 || comment.trim().isEmpty()) return false;
        return execute("UPDATE Reviews SET rating=?,comment=? WHERE review_id=?",rating,comment,id)>0;
    }
    public static boolean setReviewVisible(int id,boolean visible) throws SQLException {
        return execute("UPDATE Reviews SET is_visible=? WHERE review_id=?",visible,id)>0;
    }
    public static List<Map<String,Object>> getAllOrderDetails() throws SQLException {
        return query("SELECT od.*,p.product_name FROM Order_Details od JOIN Products p ON od.product_id=p.product_id ORDER BY od.order_id,od.order_detail_id");
    }
    public static List<Map<String,Object>> getAllEmployees() throws SQLException {return query("SELECT e.*,c.category_name FROM Employees e JOIN Service_Categories c ON e.category_id=c.category_id ORDER BY employee_id");}
    public static List<Map<String,Object>> getAllServices() throws SQLException {return query("SELECT s.*,c.category_name FROM Services s JOIN Service_Categories c ON s.category_id=c.category_id ORDER BY service_id");}
    public static List<Map<String,Object>> getAllProducts() throws SQLException {return query("SELECT p.*,c.category_name FROM Products p JOIN Product_Categories c ON p.category_id=c.category_id ORDER BY product_id");}
    public static boolean restoreCatalogItem(String type,int id) throws SQLException {
        switch(type){case "Employees":return execute("UPDATE Employees SET is_active=TRUE WHERE employee_id=?",id)>0;case "Services":return execute("UPDATE Services SET is_active=TRUE WHERE service_id=?",id)>0;case "Products":return execute("UPDATE Products SET is_active=TRUE WHERE product_id=?",id)>0;default:return false;}
    }

    // ===================== Test Connection =====================

    public static void main(String[] args) {

        try {

            System.out.println(
                    "Testing Glam & Go Database Manager...");

            Map<String, Object> admin = login(
                    "admin@glamandgo.com",
                    "GlamAdmin@123"
            );

            if (admin != null) {

                System.out.println("Admin login successful!");
                System.out.println("Role: " + admin.get("role"));

            } else {

                System.out.println("Admin login failed!");
            }

            System.out.println(
                    "Customers: " + getCustomers().size());

            System.out.println(
                    "Employees: " + getEmployees().size());

            System.out.println(
                    "Services: " + getServices().size());

            System.out.println(
                    "Products: " + getProducts().size());

            System.out.println(
                    "Reviews: " + getReviews().size());

            System.out.println(
                    "Appointments: " + getAllAppointments().size());

            System.out.println(
                    "Orders: " + getAllOrders().size());

            System.out.println(
                    "Payments: " + getPayments().size());

            System.out.println(
                    "Database Manager test completed!");

        } catch (SQLException e) {

            System.err.println(
                    "Database error: " + e.getMessage());

            e.printStackTrace();
        }
    }
    // Analytics: paid sales, booking status and popular services.
    public static List<Map<String, Object>> analyticsMonthlySales() throws SQLException {
        return query("SELECT DATE_FORMAT(p.payment_date, '%Y-%m') AS label, SUM(p.amount) AS value "
                + "FROM Payments p JOIN Orders o ON o.order_id=p.order_id "
                + "WHERE p.payment_status='Paid' AND o.status<>'Cancelled' "
                + "AND p.payment_date >= DATE_FORMAT(CURRENT_DATE - INTERVAL 5 MONTH, '%Y-%m-01') "
                + "GROUP BY DATE_FORMAT(p.payment_date, '%Y-%m') ORDER BY label");
    }
    public static List<Map<String, Object>> analyticsTopProducts() throws SQLException {
        return query("SELECT CONCAT(p.product_name, ' (#', p.product_id, ')') AS label, SUM(d.quantity) AS value "
                + "FROM Order_Details d JOIN Products p ON p.product_id=d.product_id "
                + "JOIN Orders o ON o.order_id=d.order_id WHERE o.status<>'Cancelled' "
                + "AND EXISTS (SELECT 1 FROM Payments pay WHERE pay.order_id=o.order_id AND pay.payment_status='Paid') "
                + "GROUP BY p.product_id,p.product_name ORDER BY value DESC,p.product_id LIMIT 5");
    }
    public static List<Map<String, Object>> analyticsAppointmentStatus() throws SQLException {
        return query("SELECT status AS label, COUNT(*) AS value FROM Appointments GROUP BY status");
    }
    public static List<Map<String, Object>> analyticsPopularServices() throws SQLException {
        return query("SELECT CONCAT(s.service_name, ' (#', s.service_id, ')') AS label, COUNT(*) AS value "
                + "FROM Appointments a JOIN Services s ON s.service_id=a.service_id "
                + "WHERE a.status<>'Cancelled' GROUP BY s.service_id,s.service_name "
                + "ORDER BY value DESC,s.service_id LIMIT 5");
    }
}
