package RestaurantOrderSystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DishDao {

    public void insertDemoDataIfEmpty() {
        String countSql = "SELECT COUNT(*) FROM dishes";

        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(countSql)) {

            if (rs.next() && rs.getInt(1) == 0) {
                String sql = "INSERT INTO dishes(name,price) VALUES(?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    insertDemo(ps, "Burger", 2500);
                    insertDemo(ps, "Pizza", 3500);
                    insertDemo(ps, "Coffee", 800);
                    insertDemo(ps, "Salad", 1500);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void insertDemo(PreparedStatement ps, String name, double price) throws SQLException {
        ps.setString(1, name);
        ps.setDouble(2, price);
        ps.executeUpdate();
    }

    public List<Dish> findAll() {
        List<Dish> list = new ArrayList<>();
        String sql = "SELECT * FROM dishes";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Dish(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Dish findById(int id) {
        String sql = "SELECT * FROM dishes WHERE id=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Dish(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
