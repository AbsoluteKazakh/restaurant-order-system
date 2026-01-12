package RestaurantOrderSystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:sqlite:restaurant.db?busy_timeout=5000";


    static {
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS dishes(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    price REAL NOT NULL
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS orders(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    customer_name TEXT NOT NULL,
                    created_at TEXT NOT NULL,
                    total REAL NOT NULL
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS order_items(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL,
                    dish_id INTEGER NOT NULL,
                    quantity INTEGER NOT NULL,
                    FOREIGN KEY(order_id) REFERENCES orders(id),
                    FOREIGN KEY(dish_id) REFERENCES dishes(id)
                )
            """);

        } catch (SQLException e) {
            throw new RuntimeException("DB init error: " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}

