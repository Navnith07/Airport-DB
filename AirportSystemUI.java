import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

class DB {
    static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/airportdb",
                "root",
                "nava"
            );
        } catch(Exception e) {
            JOptionPane.showMessageDialog(null, e);
            return null;
        }
    }
}

public class AirportSystemUI {

    public static void main(String[] args) {
        loginUI();
    }

    // 🔐 LOGIN
    static void loginUI() {
        JFrame login = new JFrame("Login");
        login.setSize(300,200);
        login.setLayout(new GridLayout(3,2));

        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        JButton btn = new JButton("Login");

        login.add(new JLabel("Username")); login.add(user);
        login.add(new JLabel("Password")); login.add(pass);
        login.add(new JLabel()); login.add(btn);

        btn.addActionListener(e -> {
            if(user.getText().equals("nava") &&
               new String(pass.getPassword()).equals("123")) {
                login.dispose();
                adminUI();
            } else {
                login.dispose();
                passengerUI(user.getText());
            }
        });

        login.setVisible(true);
    }

    // 👨‍✈️ ADMIN UI (FULL CRUD)
    static void adminUI() {
        JFrame frame = new JFrame("Admin Panel");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());

        JPanel top = new JPanel();

        JButton add = new JButton("Add");
        JButton view = new JButton("View");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton bookings = new JButton("Bookings");

        top.add(add); top.add(view); top.add(update);
        top.add(delete); top.add(bookings);

        JTable table = new JTable();
        JScrollPane sp = new JScrollPane(table);

        frame.add(top, BorderLayout.NORTH);
        frame.add(sp, BorderLayout.CENTER);

        // ➕ ADD
        add.addActionListener(e -> {
            try {
                Connection con = DB.getConnection();
                int id = Integer.parseInt(JOptionPane.showInputDialog("ID"));
                String s = JOptionPane.showInputDialog("Source");
                String d = JOptionPane.showInputDialog("Destination");
                int seats = Integer.parseInt(JOptionPane.showInputDialog("Seats"));

                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO flights VALUES(?,?,?,?)"
                );

                ps.setInt(1,id);
                ps.setString(2,s);
                ps.setString(3,d);
                ps.setInt(4,seats);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame,"Added ✅");

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(frame,ex);
            }
        });

        // 📋 VIEW
        view.addActionListener(e -> loadFlights(table));

        // ✏️ UPDATE
        update.addActionListener(e -> {
            try {
                Connection con = DB.getConnection();

                int id = Integer.parseInt(JOptionPane.showInputDialog("Flight ID"));
                String s = JOptionPane.showInputDialog("New Source");
                String d = JOptionPane.showInputDialog("New Destination");
                int seats = Integer.parseInt(JOptionPane.showInputDialog("New Seats"));

                PreparedStatement ps = con.prepareStatement(
                    "UPDATE flights SET source=?,destination=?,seats=? WHERE id=?"
                );

                ps.setString(1,s);
                ps.setString(2,d);
                ps.setInt(3,seats);
                ps.setInt(4,id);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame,"Updated ✅");

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(frame,ex);
            }
        });

        // ❌ DELETE
        delete.addActionListener(e -> {
            try {
                Connection con = DB.getConnection();

                int id = Integer.parseInt(JOptionPane.showInputDialog("Flight ID"));

                PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM flights WHERE id=?"
                );
                ps.setInt(1,id);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame,"Deleted ❌");

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(frame,ex);
            }
        });

        // 💰 BOOKINGS
        bookings.addActionListener(e -> {
            try {
                Connection con = DB.getConnection();
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM bookings");

                DefaultTableModel m = new DefaultTableModel();
                m.addColumn("ID"); m.addColumn("Flight");
                m.addColumn("Name"); m.addColumn("Paid");

                while(rs.next()) {
                    m.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getString(3),
                        rs.getBoolean(4)
                    });
                }

                table.setModel(m);

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(frame,ex);
            }
        });

        frame.setVisible(true);
    }

    // 🧑 PASSENGER UI
    static void passengerUI(String name) {
        JFrame frame = new JFrame("Passenger - " + name);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());

        JPanel top = new JPanel();

        JButton view = new JButton("View");
        JButton search = new JButton("Search");
        JButton book = new JButton("Book");

        top.add(view); top.add(search); top.add(book);

        JTable table = new JTable();
        JScrollPane sp = new JScrollPane(table);

        frame.add(top, BorderLayout.NORTH);
        frame.add(sp, BorderLayout.CENTER);

        view.addActionListener(e -> loadFlights(table));

        search.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Flight ID");
            try {
                Connection con = DB.getConnection();
                PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM flights WHERE id=?"
                );
                ps.setInt(1,Integer.parseInt(id));

                ResultSet rs = ps.executeQuery();

                DefaultTableModel m = new DefaultTableModel();
                m.addColumn("ID"); m.addColumn("Source");
                m.addColumn("Destination"); m.addColumn("Seats");

                if(rs.next()) {
                    m.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getInt(4)
                    });
                }

                table.setModel(m);

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(frame,ex);
            }
        });

        // 🎫 BOOK + PAYMENT
        book.addActionListener(e -> {
            try {
                int id = Integer.parseInt(JOptionPane.showInputDialog("Flight ID"));
                int amount = Integer.parseInt(JOptionPane.showInputDialog("Amount ₹"));

                int pay = JOptionPane.showConfirmDialog(frame,"Pay ₹"+amount+"?");

                Connection con = DB.getConnection();
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO bookings(flight_id,name,paid) VALUES(?,?,?)"
                );

                ps.setInt(1,id);
                ps.setString(2,name);
                ps.setBoolean(3,pay==JOptionPane.YES_OPTION);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame,"Booked ✅");

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(frame,ex);
            }
        });

        frame.setVisible(true);
    }

    // 🔁 COMMON LOAD METHOD
    static void loadFlights(JTable table) {
        try {
            Connection con = DB.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM flights");

            DefaultTableModel m = new DefaultTableModel();
            m.addColumn("ID");
            m.addColumn("Source");
            m.addColumn("Destination");
            m.addColumn("Seats");

            while(rs.next()) {
                m.addRow(new Object[]{
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getInt(4)
                });
            }

            table.setModel(m);

        } catch(Exception e) {
            JOptionPane.showMessageDialog(null,e);
        }
    }
}