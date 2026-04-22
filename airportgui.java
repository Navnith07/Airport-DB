import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

class Flight {
    int id;
    String source, destination;
    int seats;

    Flight(int id, String source, String destination, int seats) {
        this.id = id;
        this.source = source;
        this.destination = destination;
        this.seats = seats;
    }
}

class AirportGUI {
    static ArrayList<Flight> flights = new ArrayList<>();
    static DefaultTableModel model;

    public static void main(String[] args) {

        JFrame frame = new JFrame("✈️ Airport Database System");
        frame.setSize(700, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // 🔹 Top Panel (Title)
        JLabel title = new JLabel("Airport Management System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.BLUE);
        frame.add(title, BorderLayout.NORTH);

        // 🔹 Form Panel
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        JTextField idField = new JTextField();
        JTextField sourceField = new JTextField();
        JTextField destField = new JTextField();
        JTextField seatsField = new JTextField();

        panel.add(new JLabel("Flight ID:"));
        panel.add(idField);
        panel.add(new JLabel("Source:"));
        panel.add(sourceField);
        panel.add(new JLabel("Destination:"));
        panel.add(destField);
        panel.add(new JLabel("Seats:"));
        panel.add(seatsField);

        JButton addBtn = new JButton("Add Flight");
        JButton searchBtn = new JButton("Search Flight");

        panel.add(addBtn);
        panel.add(searchBtn);

        frame.add(panel, BorderLayout.WEST);

        // 🔹 Table
        String[] columns = {"ID", "Source", "Destination", "Seats"};
        model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        // 🔹 Add Button Action
        addBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                String src = sourceField.getText();
                String dest = destField.getText();
                int seats = Integer.parseInt(seatsField.getText());

                flights.add(new Flight(id, src, dest, seats));
                model.addRow(new Object[]{id, src, dest, seats});

                JOptionPane.showMessageDialog(frame, "Flight Added ✅");

                idField.setText("");
                sourceField.setText("");
                destField.setText("");
                seatsField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid Input ❌");
            }
        });

        // 🔹 Search Button Action
        searchBtn.addActionListener(e -> {
            String input = JOptionPane.showInputDialog("Enter Flight ID:");
            int id = Integer.parseInt(input);

            for (Flight f : flights) {
                if (f.id == id) {
                    JOptionPane.showMessageDialog(frame,
                            "Flight Found ✈️\nSource: " + f.source +
                            "\nDestination: " + f.destination +
                            "\nSeats: " + f.seats);
                    return;
                }
            }

            JOptionPane.showMessageDialog(frame, "Flight Not Found ❌");
        });

        frame.setVisible(true);
    }
}
