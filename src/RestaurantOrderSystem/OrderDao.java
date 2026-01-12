package RestaurantOrderSystem;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDao {

    public void saveOrder(String customerName, List<OrderItem> items) {
        String insertOrder = "INSERT INTO orders(customer_name,created_at,total) VALUES(?,?,?)";
        String insertItem = "INSERT INTO order_items(order_id,dish_id,quantity) VALUES(?,?,?)";

        double total = items.stream().mapToDouble(OrderItem::getLineTotal).sum();

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);

            int orderId;
            try (PreparedStatement ps = c.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, customerName);
                ps.setString(2, LocalDateTime.now().toString());
                ps.setDouble(3, total);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    orderId = rs.getInt(1);
                }
            }

            try (PreparedStatement psItem = c.prepareStatement(insertItem)) {
                for (OrderItem item : items) {
                    psItem.setInt(1, orderId);
                    psItem.setInt(2, item.getDish().getId());
                    psItem.setInt(3, item.getQuantity());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            c.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void printOrderHistory() {
        String sql = "SELECT id, customer_name, created_at, total FROM orders ORDER BY id";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                                rs.getString("customer_name") + " | " +
                                rs.getString("created_at") + " | " +
                                rs.getDouble("total")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
