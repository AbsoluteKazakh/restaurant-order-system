package RestaurantOrderSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class RestaurantApp {
    public static void main(String[] args) {
        DishDao dishDao = new DishDao();
        dishDao.insertDemoDataIfEmpty();
        OrderDao orderDao = new OrderDao();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\nRestaurant Order System");
            System.out.println("1. View menu");
            System.out.println("2. Make order");
            System.out.println("3. View order history");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 0) break;

            switch (choice) {
                case 1 -> {
                    for (Dish d : dishDao.findAll()) System.out.println(d);
                }
                case 2 -> {
                    List<Dish> menu = dishDao.findAll();
                    for (Dish d : menu) System.out.println(d);

                    List<OrderItem> items = new ArrayList<>();
                    while (true) {
                        System.out.print("Dish id (0 - finish): ");
                        int id = sc.nextInt();
                        if (id == 0) break;
                        System.out.print("Quantity: ");
                        int qty = sc.nextInt();
                        sc.nextLine();

                        Dish d = dishDao.findById(id);
                        if (d != null && qty > 0) {
                            items.add(new OrderItem(d, qty));
                        }
                    }

                    if (items.isEmpty()) {
                        System.out.println("Empty order.");
                        break;
                    }

                    System.out.print("Customer name: ");
                    String name = sc.nextLine();
                    orderDao.saveOrder(name, items);
                    double total = items.stream().mapToDouble(OrderItem::getLineTotal).sum();
                    System.out.println("Total cost: " + total);
                }
                case 3 -> orderDao.printOrderHistory();
            }
        }
    }
}

