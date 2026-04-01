import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

class FoodItem {
    private String name;
    private int price;

    public FoodItem(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public int getPrice() { return price; }

    public String toString() {
        return name + " - ₹" + price;
    }
}


class OrderService {
    private List<FoodItem> cart = new ArrayList<>();

    public void addItem(FoodItem item) {
        cart.add(item);
    }

    public List<FoodItem> getCart() {
        return cart;
    }

    public int getTotal() {
        return cart.stream().mapToInt(FoodItem::getPrice).sum();
    }

    public void clearCart() {
        cart.clear();
    }
}

class DeliveryThread extends Thread {
    private JTextArea statusArea;

    public DeliveryThread(JTextArea statusArea) {
        this.statusArea = statusArea;
    }

    public void run() {
        try {
            update("Order Placed ");
            Thread.sleep(2000);

            update("Preparing Food ");
            Thread.sleep(3000);

            update("Out for Delivery ");
            Thread.sleep(3000);

            update("Delivered ");

        } catch (InterruptedException e) {
            update("Order Cancelled ");
        }
    }

    private void update(String msg) {
        SwingUtilities.invokeLater(() -> {
            statusArea.append(msg + "\n");
        });
    }
}

class FoodUI extends JFrame {

    private JList<FoodItem> menuList;
    private DefaultListModel<FoodItem> menuModel = new DefaultListModel<>();
    private JTextArea cartArea = new JTextArea();
    private JTextArea statusArea = new JTextArea();

    private OrderService service = new OrderService();

    public FoodUI() {
        setTitle("Food Delivery App");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 3));

        menuModel.addElement(new FoodItem("Pizza", 200));
        menuModel.addElement(new FoodItem("Burger", 120));
        menuModel.addElement(new FoodItem("Pasta", 180));
        menuModel.addElement(new FoodItem("Sandwich", 100));

        menuList = new JList<>(menuModel);
        add(new JScrollPane(menuList));


        cartArea.setEditable(false);
        add(new JScrollPane(cartArea));


        statusArea.setEditable(false);
        add(new JScrollPane(statusArea));


        JPanel bottom = new JPanel();

        JButton addBtn = new JButton("Add to Cart");
        JButton orderBtn = new JButton("Place Order");

        bottom.add(addBtn);
        bottom.add(orderBtn);

        add(bottom, BorderLayout.SOUTH);


        addBtn.addActionListener(e -> addToCart());
        orderBtn.addActionListener(e -> placeOrder());

        setVisible(true);
    }

    private void addToCart() {
        FoodItem item = menuList.getSelectedValue();
        if (item != null) {
            service.addItem(item);
            cartArea.append(item.toString() + "\n");
        }
    }

    private void placeOrder() {
        if (service.getCart().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        cartArea.append("\nTotal: ₹" + service.getTotal() + "\n\n");

        DeliveryThread thread = new DeliveryThread(statusArea);
        thread.start();

        service.clearCart();
    }
}


class FoodDeliveryApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(FoodUI::new);
    }
}