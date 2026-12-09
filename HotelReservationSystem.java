import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Locale;

public class HotelReservationSystem extends JFrame {

    // THEME
    static final Color NAVY = new Color(20, 36, 58);
    static final Color SLATE = new Color(38, 59, 83);
    static final Color GOLD = new Color(214, 183, 121);
    static final Color IVORY = new Color(245, 243, 238);
    static final Color WHITE = Color.WHITE;
    static final Color GREY = new Color(135, 144, 155);

    // DATA
    ArrayList<Room> rooms = new ArrayList<>();
    ArrayList<Reservation> reservations = new ArrayList<>();

    final String DATA_FILE = "hotel_reservation.dat";

    CardLayout cardLayout = new CardLayout();
    JPanel contentPanel = new JPanel(cardLayout);

    JLabel totalLabel = new JLabel("0");
    JLabel availableLabel = new JLabel("0");
    JLabel occupiedLabel = new JLabel("0");
    JLabel reservationLabel = new JLabel("0");

    DefaultTableModel roomModel;
    DefaultTableModel reservationModel;
    DefaultTableModel customerModel;
    DefaultTableModel paymentModel;
    DefaultTableModel historyModel;

    JTable roomTable;
    JTable reservationTable;
    JTable historyTable;

    public HotelReservationSystem() {

        setTitle("StayEase | Hotel Reservation System");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        loadData();

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(IVORY);

        contentPanel.add(createDashboard(), "Dashboard");
        contentPanel.add(createRoomsPage(), "Rooms");
        contentPanel.add(createReservationsPage(), "Reservations");
        contentPanel.add(createCustomersPage(), "Customers");
        contentPanel.add(createPaymentsPage(), "Payments");
        contentPanel.add(createHistoryPage(), "History");

        add(contentPanel, BorderLayout.CENTER);

        refreshAll();

        setVisible(true);
    }

    // ================= DATA CLASSES =================

    static class Room implements Serializable {

        private static final long serialVersionUID = 1L;

        int number;
        String category;
        double price;

        Room(int number, String category, double price) {
            this.number = number;
            this.category = category;
            this.price = price;
        }
    }

    static class Reservation implements Serializable {

        private static final long serialVersionUID = 1L;

        String bookingId;
        String guestName;
        String phone;
        int roomNumber;
        String checkIn;
        String checkOut;
        int nights;
        double amount;
        String paymentMethod;
        String paymentStatus;
        String status;

        Reservation(String bookingId, String guestName, String phone,
                    int roomNumber, String checkIn, String checkOut,
                    int nights, double amount, String paymentMethod) {

            this.bookingId = bookingId;
            this.guestName = guestName;
            this.phone = phone;
            this.roomNumber = roomNumber;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.nights = nights;
            this.amount = amount;
            this.paymentMethod = paymentMethod;
            this.paymentStatus = "Paid";
            this.status = "Confirmed";
        }
    }

    // ================= FILE STORAGE =================

    void loadData() {

        File file = new File(DATA_FILE);

        if (file.exists()) {
            try (ObjectInputStream in =
                         new ObjectInputStream(new FileInputStream(file))) {

                rooms = (ArrayList<Room>) in.readObject();
                reservations = (ArrayList<Reservation>) in.readObject();

                return;

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Saved data could not be loaded. Starting fresh.");
            }
        }

        createDefaultRooms();
        saveData();
    }

    void saveData() {

        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {

            out.writeObject(rooms);
            out.writeObject(reservations);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to save data: " + e.getMessage());
        }
    }

    void createDefaultRooms() {

        rooms.clear();

        for (int i = 101; i <= 140; i++)
            rooms.add(new Room(i, "Standard", 2000));

        for (int i = 141; i <= 180; i++)
            rooms.add(new Room(i, "Deluxe", 3500));

        for (int i = 181; i <= 220; i++)
            rooms.add(new Room(i, "Suite", 5000));
    }

    // ================= SIDEBAR =================

    JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("StayEase");
        logo.setFont(new Font("Georgia", Font.BOLD, 29));
        logo.setForeground(GOLD);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("HOTEL MANAGEMENT");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subtitle.setForeground(WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(45));

        addNavButton(sidebar, "Dashboard", "Dashboard");
        addNavButton(sidebar, "Room Management", "Rooms");
        addNavButton(sidebar, "Reservations", "Reservations");
        addNavButton(sidebar, "Customers", "Customers");
        addNavButton(sidebar, "Payments", "Payments");
        addNavButton(sidebar, "Booking History", "History");

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("StayEase Management System");
        footer.setForeground(GREY);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        sidebar.add(footer);

        return sidebar;
    }

    void addNavButton(JPanel panel, String text, String page) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(205, 45));
        button.setPreferredSize(new Dimension(205, 45));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setBackground(NAVY);
        button.setForeground(WHITE);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(0, 18, 0, 0));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            cardLayout.show(contentPanel, page);
            refreshAll();
        });

        panel.add(button);
        panel.add(Box.createVerticalStrut(10));
    }

    // ================= COMMON COMPONENTS =================

    JPanel createPage(String title, String description) {

        JPanel page = new JPanel(new BorderLayout(15, 20));
        page.setBackground(IVORY);
        page.setBorder(new EmptyBorder(30, 30, 25, 30));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(IVORY);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 27));
        titleLabel.setForeground(NAVY);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(GREY);

        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(7));
        heading.add(descLabel);

        page.add(heading, BorderLayout.NORTH);

        return page;
    }

    JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setBackground(NAVY);
        button.setForeground(WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 18, 11, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    DefaultTableModel createModel(String... columns) {

        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    JTable createTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(NAVY);
        table.setSelectionBackground(new Color(235, 225, 205));
        table.setSelectionForeground(NAVY);
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        return table;
    }

    JPanel createCard(String title, JLabel value) {

        JPanel card = new JPanel(new BorderLayout(5, 12));
        card.setBackground(WHITE);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel(title);
        heading.setForeground(GREY);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));

        value.setForeground(NAVY);
        value.setFont(new Font("Georgia", Font.BOLD, 31));

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // ================= DASHBOARD =================

    JPanel createDashboard() {

        JPanel page = createPage("Dashboard",
                "Welcome to StayEase Hotel Management System");

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setBackground(IVORY);

        cards.add(createCard("TOTAL ROOMS", totalLabel));
        cards.add(createCard("AVAILABLE ROOMS", availableLabel));
        cards.add(createCard("OCCUPIED ROOMS", occupiedLabel));
        cards.add(createCard("RESERVATIONS", reservationLabel));

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setBackground(IVORY);

        JLabel recentTitle = new JLabel("Recent Reservations");
        recentTitle.setFont(new Font("Georgia", Font.BOLD, 20));
        recentTitle.setForeground(NAVY);

        DefaultTableModel recentModel = createModel(
                "Booking ID", "Guest", "Room", "Check-in", "Check-out", "Status");

        JTable recentTable = createTable(recentModel);

        JPanel recentPanel = new JPanel(new BorderLayout(10, 12));
        recentPanel.setBackground(WHITE);
        recentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        recentPanel.add(recentTitle, BorderLayout.NORTH);
        recentPanel.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        JButton newBooking = createButton("+ New Reservation");

        newBooking.addActionListener(e -> createReservation());

        JButton manageRooms = createButton("Manage Rooms");

        manageRooms.addActionListener(e -> {
            cardLayout.show(contentPanel, "Rooms");
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        actions.setBackground(IVORY);
        actions.add(newBooking);
        actions.add(manageRooms);

        center.add(cards, BorderLayout.NORTH);
        center.add(recentPanel, BorderLayout.CENTER);
        center.add(actions, BorderLayout.SOUTH);

        page.add(center, BorderLayout.CENTER);

        page.putClientProperty("recentModel", recentModel);

        return page;
    }

    // ================= ROOM MANAGEMENT =================

    JPanel createRoomsPage() {

        JPanel page = createPage("Room Management",
                "Manage rooms, categories, pricing and availability.");

        roomModel = createModel(
                "Room Number", "Category", "Price / Night", "Status");

        roomTable = createTable(roomModel);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(IVORY);

        JButton add = createButton("+ Add Room");
        JButton edit = createButton("Edit Room");
        JButton delete = createButton("Delete Room");

        add.addActionListener(e -> addRoom());
        edit.addActionListener(e -> editRoom());
        delete.addActionListener(e -> deleteRoom());

        top.add(add);
        top.add(edit);
        top.add(delete);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(IVORY);
        center.add(top, BorderLayout.NORTH);
        center.add(new JScrollPane(roomTable), BorderLayout.CENTER);

        page.add(center, BorderLayout.CENTER);

        return page;
    }

    void addRoom() {

        JTextField number = new JTextField();
        JComboBox<String> category = new JComboBox<>(
                new String[]{"Standard", "Deluxe", "Suite"});

        JTextField price = new JTextField();

        Object[] fields = {
                "Room Number:", number,
                "Category:", category,
                "Price per Night:", price
        };

        if (JOptionPane.showConfirmDialog(this, fields,
                "Add Room", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;

        try {

            int n = Integer.parseInt(number.getText().trim());
            double p = Double.parseDouble(price.getText().trim());

            if (p <= 0 || findRoom(n) != null) {
                JOptionPane.showMessageDialog(this,
                        "Invalid price or room number already exists.");
                return;
            }

            rooms.add(new Room(n, category.getSelectedItem().toString(), p));

            saveData();
            refreshAll();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid room number and price.");
        }
    }

    void editRoom() {

        int row = roomTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a room first.");
            return;
        }

        int number = Integer.parseInt(
                roomModel.getValueAt(row, 0).toString());

        Room room = findRoom(number);

        if (room == null) return;

        JComboBox<String> category = new JComboBox<>(
                new String[]{"Standard", "Deluxe", "Suite"});

        category.setSelectedItem(room.category);

        JTextField price = new JTextField(String.valueOf(room.price));

        Object[] fields = {
                "Category:", category,
                "Price per Night:", price
        };

        if (JOptionPane.showConfirmDialog(this, fields,
                "Edit Room", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;

        try {

            double p = Double.parseDouble(price.getText().trim());

            if (p <= 0) throw new NumberFormatException();

            room.category = category.getSelectedItem().toString();
            room.price = p;

            saveData();
            refreshAll();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid price.");
        }
    }

    void deleteRoom() {

        int row = roomTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a room first.");
            return;
        }

        int number = Integer.parseInt(
                roomModel.getValueAt(row, 0).toString());

        for (Reservation r : reservations) {
            if (r.roomNumber == number && r.status.equals("Confirmed")) {
                JOptionPane.showMessageDialog(this,
                        "This room has an active reservation.");
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete room " + number + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            rooms.removeIf(r -> r.number == number);

            saveData();
            refreshAll();
        }
    }

    // ================= RESERVATIONS =================

    JPanel createReservationsPage() {

        JPanel page = createPage("Reservations",
                "Create, view and cancel hotel bookings.");

        reservationModel = createModel(
                "Booking ID", "Guest Name", "Phone", "Room",
                "Check-in", "Check-out", "Amount", "Status");

        reservationTable = createTable(reservationModel);

        JButton add = createButton("+ New Reservation");
        JButton cancel = createButton("Cancel Booking");
        JButton details = createButton("View Details");

        add.addActionListener(e -> createReservation());
        cancel.addActionListener(e -> cancelReservation());
        details.addActionListener(e -> viewDetails(reservationTable));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(IVORY);

        buttons.add(add);
        buttons.add(cancel);
        buttons.add(details);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(IVORY);

        center.add(buttons, BorderLayout.NORTH);
        center.add(new JScrollPane(reservationTable), BorderLayout.CENTER);

        page.add(center, BorderLayout.CENTER);

        return page;
    }

    void createReservation() {

        JTextField guest = new JTextField();
        JTextField phone = new JTextField();

        JComboBox<Integer> roomChoice = new JComboBox<>();
        for (Room r : rooms) roomChoice.addItem(r.number);

        JTextField checkIn = new JTextField(LocalDate.now().toString());
        JTextField checkOut = new JTextField(LocalDate.now().plusDays(1).toString());

        JComboBox<String> payment = new JComboBox<>(
                new String[]{"UPI", "Card", "Cash"});

        Object[] fields = {
                "Guest Name:", guest,
                "Phone (10 digits):", phone,
                "Room Number:", roomChoice,
                "Check-in (YYYY-MM-DD):", checkIn,
                "Check-out (YYYY-MM-DD):", checkOut,
                "Payment Method:", payment
        };

        if (JOptionPane.showConfirmDialog(this, fields,
                "New Reservation", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;

        try {
            String name = guest.getText().trim();
            String mobile = phone.getText().trim();

            if (name.isEmpty() || !mobile.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this,
                        "Enter guest name and a valid 10-digit phone number.");
                return;
            }

            if (roomChoice.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "No rooms available.");
                return;
            }

            LocalDate in = LocalDate.parse(checkIn.getText().trim());
            LocalDate out = LocalDate.parse(checkOut.getText().trim());

            if (in.isBefore(LocalDate.now()) || !out.isAfter(in)) {
                JOptionPane.showMessageDialog(this,
                        "Check-in cannot be in the past. Check-out must be after check-in.");
                return;
            }

            int roomNo = (Integer) roomChoice.getSelectedItem();
            Room room = findRoom(roomNo);
            if (room == null) return;

            for (Reservation r : reservations) {
                if (r.roomNumber == roomNo && r.status.equals("Confirmed")) {
                    LocalDate existingIn = LocalDate.parse(r.checkIn);
                    LocalDate existingOut = LocalDate.parse(r.checkOut);

                    if (in.isBefore(existingOut) && out.isAfter(existingIn)) {
                        JOptionPane.showMessageDialog(this,
                                "This room is already booked for those dates.");
                        return;
                    }
                }
            }

            int nights = (int) ChronoUnit.DAYS.between(in, out);
            double amount = nights * room.price;
            String method = payment.getSelectedItem().toString();
            String bookingId = generateBookingId();

            if (method.equals("UPI")) {
                if (!showDemoUpiPayment(amount, bookingId)) {
                    JOptionPane.showMessageDialog(this,
                            "Payment cancelled. Reservation was not created.");
                    return;
                }
            } else {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Booking Summary\n\n" +
                                "Guest: " + name +
                                "\nRoom: " + roomNo +
                                "\nNights: " + nights +
                                "\nTotal Amount: " + money(amount) +
                                "\nPayment: " + method +
                                "\n\nConfirm simulated payment?",
                        "Confirm Booking", JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) return;
            }

            Reservation reservation = new Reservation(
                    bookingId, name, mobile, roomNo,
                    in.toString(), out.toString(),
                    nights, amount, method);

            reservations.add(reservation);
            saveData();
            refreshAll();

            JOptionPane.showMessageDialog(this,
                    "Reservation Successful!\n\n" +
                            "Booking ID: " + bookingId +
                            "\nPayment Status: Paid");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date or booking information.\nUse YYYY-MM-DD format.");
        }
    }


        boolean showDemoUpiPayment(double amount, String bookingId) {

    try {

        // DEMO UPI DETAILS
        String upiId = "stayease.demo@upi";
        String merchantName = "StayEase Hotel";

        String upiString =
                "upi://pay?pa=" + upiId +
                "&pn=" + URLEncoder.encode(
                        merchantName, StandardCharsets.UTF_8) +
                "&am=" + String.format(Locale.US, "%.2f", amount) +
                "&cu=INR" +
                "&tn=" + URLEncoder.encode(
                        "Booking " + bookingId,
                        StandardCharsets.UTF_8);

        // GENERATE QR CODE
        QRCodeWriter qrWriter = new QRCodeWriter();

        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION,
                ErrorCorrectionLevel.M);

        BitMatrix matrix = qrWriter.encode(
                upiString,
                BarcodeFormat.QR_CODE,
                250,
                250,
                hints
        );

        // DISPLAY QR IMAGE
        JPanel qrPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                for (int x = 0; x < matrix.getWidth(); x++) {
                    for (int y = 0; y < matrix.getHeight(); y++) {

                        g.setColor(matrix.get(x, y)
                                ? Color.BLACK : Color.WHITE);

                        g.fillRect(x, y, 1, 1);
                    }
                }
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(250, 250);
            }
        };

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("StayEase UPI Payment");

        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel amountLabel = new JLabel(
                "Amount: " + money(amount));

        amountLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel bookingLabel = new JLabel(
                "Booking ID: " + bookingId);

        bookingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel upiLabel = new JLabel("UPI ID: " + upiId);
        upiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel warning = new JLabel(
                "DEMO QR - NO REAL PAYMENT");

        warning.setForeground(Color.RED);
        warning.setFont(new Font("Segoe UI", Font.BOLD, 12));
        warning.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instruction = new JLabel(
                "Scan using a UPI application");

        instruction.setAlignmentX(Component.CENTER_ALIGNMENT);

        qrPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(12));
        panel.add(amountLabel);
        panel.add(bookingLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(qrPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(upiLabel);
        panel.add(warning);
        panel.add(instruction);

        Object[] options = {
                "Simulate Payment Success",
                "Cancel Payment"
        };

        int choice = JOptionPane.showOptionDialog(
                this,
                panel,
                "UPI Payment",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        return choice == 0;

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "QR generation failed: " + e.getMessage()
        );

        return false;
    }

    }

    String generateBookingId() {

        int max = 1000;

        for (Reservation r : reservations) {

            try {
                int value = Integer.parseInt(r.bookingId.substring(2));
                max = Math.max(max, value);
            } catch (Exception ignored) {}
        }

        return "SE" + (max + 1);
    }

    void cancelReservation() {

        int row = reservationTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a reservation first.");
            return;
        }

        String id = reservationModel.getValueAt(row, 0).toString();

        for (Reservation r : reservations) {

            if (r.bookingId.equals(id)) {

                if (r.status.equals("Cancelled")) {
                    JOptionPane.showMessageDialog(this,
                            "This booking is already cancelled.");
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(this,
                        "Cancel booking " + id + "?",
                        "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {

                    r.status = "Cancelled";
                    r.paymentStatus = "Refund Simulated";

                    saveData();
                    refreshAll();

                    JOptionPane.showMessageDialog(this,
                            "Booking cancelled successfully.");
                }

                return;
            }
        }
    }

    // ================= CUSTOMERS =================

    JPanel createCustomersPage() {

        JPanel page = createPage("Customers",
                "View customers who have made reservations.");

        customerModel = createModel(
                "Customer Name", "Phone Number", "Total Bookings");

        JTable table = createTable(customerModel);

        page.add(new JScrollPane(table), BorderLayout.CENTER);

        return page;
    }

    // ================= PAYMENTS =================

    JPanel createPaymentsPage() {

        JPanel page = createPage("Payments",
                "View simulated payment records.");

        paymentModel = createModel(
                "Booking ID", "Customer", "Amount",
                "Payment Method", "Payment Status");

        JTable table = createTable(paymentModel);

        page.add(new JScrollPane(table), BorderLayout.CENTER);

        return page;
    }

    // ================= BOOKING HISTORY =================

    JPanel createHistoryPage() {

        JPanel page = createPage("Booking History",
                "View all confirmed and cancelled reservations.");

        historyModel = createModel(
                "Booking ID", "Guest", "Room",
                "Check-in", "Check-out", "Amount", "Status");

        historyTable = createTable(historyModel);

        JButton details = createButton("View Booking Details");

        details.addActionListener(e -> viewDetails(historyTable));

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(IVORY);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(IVORY);
        buttons.add(details);

        center.add(buttons, BorderLayout.NORTH);
        center.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        page.add(center, BorderLayout.CENTER);

        return page;
    }

    // ================= BOOKING DETAILS =================

    void viewDetails(JTable table) {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a booking.");
            return;
        }

        String id = table.getModel().getValueAt(row, 0).toString();

        for (Reservation r : reservations) {

            if (r.bookingId.equals(id)) {

                String details =
                        "BOOKING DETAILS\n\n" +
                        "Booking ID: " + r.bookingId +
                        "\nGuest: " + r.guestName +
                        "\nPhone: " + r.phone +
                        "\nRoom: " + r.roomNumber +
                        "\nCheck-in: " + r.checkIn +
                        "\nCheck-out: " + r.checkOut +
                        "\nNights: " + r.nights +
                        "\nAmount: " + money(r.amount) +
                        "\nPayment Method: " + r.paymentMethod +
                        "\nPayment Status: " + r.paymentStatus +
                        "\nBooking Status: " + r.status;

                JOptionPane.showMessageDialog(this,
                        details, "Booking Details",
                        JOptionPane.INFORMATION_MESSAGE);

                return;
            }
        }
    }

    // ================= REFRESH DATA =================

    void refreshAll() {

        refreshDashboard();
        refreshRooms();
        refreshReservations();
        refreshCustomers();
        refreshPayments();
        refreshHistory();
    }

    void refreshDashboard() {

        int total = rooms.size();
        int occupied = 0;

        LocalDate today = LocalDate.now();

        for (Room room : rooms) {

            for (Reservation r : reservations) {

                if (r.roomNumber == room.number &&
                        r.status.equals("Confirmed")) {

                    LocalDate in = LocalDate.parse(r.checkIn);
                    LocalDate out = LocalDate.parse(r.checkOut);

                    if (!today.isBefore(in) && today.isBefore(out)) {
                        occupied++;
                        break;
                    }
                }
            }
        }

        totalLabel.setText(String.valueOf(total));
        occupiedLabel.setText(String.valueOf(occupied));
        availableLabel.setText(String.valueOf(total - occupied));

        long active = reservations.stream()
                .filter(r -> r.status.equals("Confirmed"))
                .count();

        reservationLabel.setText(String.valueOf(active));

        JPanel dashboard = (JPanel) contentPanel.getComponent(0);

        DefaultTableModel recentModel =
                (DefaultTableModel) dashboard.getClientProperty("recentModel");

        if (recentModel != null) {

            recentModel.setRowCount(0);

            for (int i = reservations.size() - 1;
                 i >= 0 && recentModel.getRowCount() < 5; i--) {

                Reservation r = reservations.get(i);

                recentModel.addRow(new Object[]{
                        r.bookingId, r.guestName, r.roomNumber,
                        r.checkIn, r.checkOut, r.status
                });
            }
        }
    }

    String getRoomStatus(Room room) {

        LocalDate today = LocalDate.now();

        for (Reservation r : reservations) {

            if (r.roomNumber == room.number &&
                    r.status.equals("Confirmed")) {

                LocalDate in = LocalDate.parse(r.checkIn);
                LocalDate out = LocalDate.parse(r.checkOut);

                if (!today.isBefore(in) && today.isBefore(out)) {
                    return "Occupied";
                }
            }
        }

        return "Available";
    }

    void refreshRooms() {

        roomModel.setRowCount(0);

        for (Room r : rooms) {

            roomModel.addRow(new Object[]{
                    r.number,
                    r.category,
                    money(r.price),
                    getRoomStatus(r)
            });
        }
    }

    void refreshReservations() {

        reservationModel.setRowCount(0);

        for (Reservation r : reservations) {

            reservationModel.addRow(new Object[]{
                    r.bookingId,
                    r.guestName,
                    r.phone,
                    r.roomNumber,
                    r.checkIn,
                    r.checkOut,
                    money(r.amount),
                    r.status
            });
        }
    }

    void refreshCustomers() {

        customerModel.setRowCount(0);

        ArrayList<String> phones = new ArrayList<>();

        for (Reservation r : reservations) {

            if (!phones.contains(r.phone)) {

                phones.add(r.phone);

                int count = 0;

                for (Reservation x : reservations) {
                    if (x.phone.equals(r.phone)) count++;
                }

                customerModel.addRow(new Object[]{
                        r.guestName, r.phone, count
                });
            }
        }
    }

    void refreshPayments() {

        paymentModel.setRowCount(0);

        for (Reservation r : reservations) {

            paymentModel.addRow(new Object[]{
                    r.bookingId,
                    r.guestName,
                    money(r.amount),
                    r.paymentMethod,
                    r.paymentStatus
            });
        }
    }

    void refreshHistory() {

        historyModel.setRowCount(0);

        for (Reservation r : reservations) {

            historyModel.addRow(new Object[]{
                    r.bookingId,
                    r.guestName,
                    r.roomNumber,
                    r.checkIn,
                    r.checkOut,
                    money(r.amount),
                    r.status
            });
        }
    }

    // ================= HELPERS =================

    Room findRoom(int number) {

        for (Room r : rooms) {
            if (r.number == number) return r;
        }

        return null;
    }

    String money(double amount) {

        return String.format(Locale.US, "Rs. %,.2f", amount);
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new HotelReservationSystem());
    }
}