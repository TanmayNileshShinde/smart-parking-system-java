package com.parking;

import java.awt.*;
import java.net.URL;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;

public class SmartParkingUI extends javax.swing.JFrame {

    interface Billable {
        double calculateFee(int hours);
        String generateReceipt(int hours, double fee);
    }

    static abstract class Vehicle implements Billable {
        public static final String LOT_NAME = "SAKEC Smart Parking";
        protected String plateNumber;
        protected String ownerName;
        private final String vehicleType;

        public Vehicle(String plateNumber, String ownerName, String vehicleType) {
            this.plateNumber = formatPlate(plateNumber);
            this.ownerName = ownerName.trim();
            this.vehicleType = vehicleType;
        }

        public String getVehicleType() { return vehicleType; }

        public static String formatPlate(String raw) {
            if (raw == null) return "";
            String clean = raw.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
            if (clean.length() > 10) clean = clean.substring(0, 10);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < clean.length(); i++) {
                char c = clean.charAt(i);
                if (i == 2 || i == 4) sb.append('-');
                else if (i >= 5 && Character.isDigit(c) && Character.isLetter(clean.charAt(i - 1))) sb.append('-');
                sb.append(c);
            }
            return sb.toString();
        }

        public double calculateFee(int hours, boolean hasPass) {
            double fee = calculateFee(hours);
            return hasPass ? fee * 0.5 : fee;
        }

        @Override
        public String generateReceipt(int hours, double fee) {
            StringBuffer sb = new StringBuffer();
            sb.append("======= ").append(LOT_NAME).append(" =======\n");
            sb.append("Vehicle Type : ").append(vehicleType).append("\n");
            sb.append("Plate Number : ").append(plateNumber).append("\n");
            sb.append("Owner Name   : ").append(ownerName).append("\n");
            sb.append("Hours Parked : ").append(hours).append("\n");
            sb.append("Total Fee    : Rs. ").append(String.format("%.2f", fee)).append("\n");
            sb.append("==========================================");
            return sb.toString();
        }
    }

    static class Car extends Vehicle {
        private final double rate = 40.0;
        public Car(String plate, String owner) { super(plate, owner, "Car"); }
        @Override public double calculateFee(int hours) { return Math.max(1, hours) * rate; }
    }

    static class Bike extends Vehicle {
        private final double rate = 20.0;
        public Bike(String plate, String owner) { super(plate, owner, "Bike"); }
        @Override public double calculateFee(int hours) { return Math.max(1, hours) * rate; }
    }

    static class ParkingException extends Exception {
        public ParkingException(String msg) { super(msg); }
    }

    private static final int FLOORS = 3;
    private static final int SLOTS = 5;

    private final int[] floorFree = { SLOTS, SLOTS, SLOTS };
    private final double[] baseRates = { 20.0, 40.0 };
    private final String[][] slotGrid = new String[FLOORS][SLOTS];
    private final String[][] slotTypes = new String[FLOORS][SLOTS];

    private final ArrayList<String> activeList = new ArrayList<>();
    private final LinkedList<String> activityLog = new LinkedList<>();
    private final Vector<String> passHolders = new Vector<>();
    private final Set<String> parkedPlates = new HashSet<>();
    private final Map<String, Integer> plateToId = new HashMap<>();
    private final Stack<Integer> undoStack = new Stack<>();
    private final Queue<String> waitingQueue = new LinkedList<>();

    private static final Color FREE_BG = new Color(220, 252, 231);
    private static final Color FREE_FG = new Color(22, 101, 52);
    private static final Color USED_BG = new Color(254, 226, 226);
    private static final Color USED_FG = new Color(153, 27, 27);

    private static final String DB_URL = "jdbc:mysql://localhost:3306/smart_parking?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    private final JButton[][] gridButtons = new JButton[FLOORS][SLOTS];
    private ImageIcon carIcon;
    private ImageIcon bikeIcon;

    public SmartParkingUI() {
        initComponents();
        setLocationRelativeTo(null);
        passHolders.add("MH-01-VIP-0001");
        passHolders.add("MH-02-PASS-2026");

        carIcon = loadIcon("/images/car.png", 58, 36);
        bikeIcon = loadIcon("/images/bike.png", 44, 38);
        logoLabel.setText("");
        logoLabel.setIcon(loadIcon("/images/parking logo.png", 34, 34));
        mapGridButtons();
        setupPlateAutoFormat();
        initDatabase();
        loadFromDatabase(null);
        startThreads();
    }

    private ImageIcon loadIcon(String path, int w, int h) {
        URL url = getClass().getResource(path);
        if (url == null) return null;
        return new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    private void mapGridButtons() {
        JButton[][] mapped = {
            {slotBtn11, slotBtn12, slotBtn13, slotBtn14, slotBtn15},
            {slotBtn21, slotBtn22, slotBtn23, slotBtn24, slotBtn25},
            {slotBtn31, slotBtn32, slotBtn33, slotBtn34, slotBtn35}
        };
        for (int f = 0; f < FLOORS; f++) {
            for (int s = 0; s < SLOTS; s++) {
                gridButtons[f][s] = mapped[f][s];
                gridButtons[f][s].setFocusPainted(false);
                gridButtons[f][s].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                gridButtons[f][s].setHorizontalTextPosition(SwingConstants.CENTER);
                gridButtons[f][s].setVerticalTextPosition(SwingConstants.BOTTOM);
            }
        }
    }

    private void setupPlateAutoFormat() {
        ((AbstractDocument) plateField.getDocument()).setDocumentFilter(new DocumentFilter() {
            private void apply(FilterBypass fb, int off, int len, String txt, AttributeSet attr)
                    throws BadLocationException {
                String cur = fb.getDocument().getText(0, fb.getDocument().getLength());
                String next = cur.substring(0, off) + (txt == null ? "" : txt) + cur.substring(off + len);
                fb.replace(0, fb.getDocument().getLength(), Vehicle.formatPlate(next), attr);
            }
            @Override public void insertString(FilterBypass fb, int o, String s, AttributeSet a) throws BadLocationException { apply(fb, o, 0, s, a); }
            @Override public void replace(FilterBypass fb, int o, int l, String s, AttributeSet a) throws BadLocationException { apply(fb, o, l, s, a); }
            @Override public void remove(FilterBypass fb, int o, int l) throws BadLocationException { apply(fb, o, l, "", null); }
        });
    }

    private void selectSlot(int floorNo, int slotNo) {
        floorBox.setSelectedItem(String.valueOf(floorNo));
        slotBox.setSelectedItem(String.valueOf(slotNo));
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS parking_ticket ("
                + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                + "plate_number VARCHAR(255), owner_name VARCHAR(255), vehicle_type VARCHAR(255), "
                + "floor_no INT NOT NULL, slot_no INT NOT NULL, "
                + "hours INT NOT NULL, fee DOUBLE NOT NULL, status VARCHAR(255))";
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.execute(sql);
            addLog("Connected to MySQL smart_parking.");
        } catch (SQLException e) {
            addLog("MySQL Error: " + e.getMessage());
        }
    }

    private void loadFromDatabase(String search) {
        for (int f = 0; f < FLOORS; f++) {
            floorFree[f] = SLOTS;
            for (int s = 0; s < SLOTS; s++) {
                slotGrid[f][s] = null;
                slotTypes[f][s] = null;
            }
        }
        activeList.clear();
        parkedPlates.clear();
        plateToId.clear();

        DefaultTableModel model = (DefaultTableModel) ticketTable.getModel();
        model.setRowCount(0);

        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = hasSearch
                ? "SELECT * FROM parking_ticket WHERE LOWER(plate_number) LIKE ? ORDER BY id DESC"
                : "SELECT * FROM parking_ticket ORDER BY id DESC";

        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) ps.setString(1, "%" + search.trim().toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String plate = rs.getString("plate_number");
                    String owner = rs.getString("owner_name");
                    String type = rs.getString("vehicle_type");
                    int fl = rs.getInt("floor_no");
                    int sl = rs.getInt("slot_no");
                    int hrs = rs.getInt("hours");
                    double fee = rs.getDouble("fee");
                    String status = rs.getString("status");

                    model.addRow(new Object[]{id, plate, owner, type, fl, sl, hrs, String.format("%.2f", fee), status});

                    if ("PARKED".equalsIgnoreCase(status) && fl >= 1 && fl <= FLOORS && sl >= 1 && sl <= SLOTS) {
                        slotGrid[fl - 1][sl - 1] = plate;
                        slotTypes[fl - 1][sl - 1] = type;
                        floorFree[fl - 1]--;
                        activeList.add(plate);
                        parkedPlates.add(plate);
                        plateToId.put(plate, id);
                    }
                }
            }
        } catch (SQLException e) {
            addLog("DB Error: " + e.getMessage());
        }
        refreshGridButtons();
    }

    private void refreshGridButtons() {
        for (int f = 0; f < FLOORS; f++) {
            for (int s = 0; s < SLOTS; s++) {
                JButton btn = gridButtons[f][s];
                String plate = slotGrid[f][s];
                if (plate == null) {
                    btn.setIcon(null);
                    btn.setText("F" + (f + 1) + "-S" + (s + 1) + " (FREE)");
                    btn.setBackground(FREE_BG);
                    btn.setForeground(FREE_FG);
                } else {
                    btn.setIcon("Bike".equalsIgnoreCase(slotTypes[f][s]) ? bikeIcon : carIcon);
                    btn.setText("<html><center>F" + (f + 1) + "-S" + (s + 1) + "<br>" + plate + "</center></html>");
                    btn.setBackground(USED_BG);
                    btn.setForeground(USED_FG);
                }
            }
        }
    }

    private Vehicle createVehicle(String plate, String owner, String type) {
        return "Bike".equalsIgnoreCase(type) ? new Bike(plate, owner) : new Car(plate, owner);
    }

    private void insertTicket(String plate, String owner, String type, int fl, int sl) throws SQLException {
        String sql = "INSERT INTO parking_ticket (plate_number, owner_name, vehicle_type, floor_no, slot_no, hours, fee, status) VALUES (?, ?, ?, ?, ?, 1, 0, 'PARKED')";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, plate);
            ps.setString(2, owner);
            ps.setString(3, type);
            ps.setInt(4, fl);
            ps.setInt(5, sl);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) undoStack.push(keys.getInt(1));
            }
        }
    }

    private void parkVehicle() {
        try {
            String plate = Vehicle.formatPlate(plateField.getText());
            String owner = ownerField.getText().trim();
            String type = String.valueOf(typeBox.getSelectedItem());

            if (plate.length() < 4) throw new ParkingException("Enter valid Plate Number (min 4 chars).");
            if (owner.isEmpty()) throw new ParkingException("Owner Name cannot be empty.");
            if (parkedPlates.contains(plate)) throw new ParkingException("Vehicle " + plate + " is already parked!");

            int chosenF = -1, chosenS = -1;
            String fSel = String.valueOf(floorBox.getSelectedItem());
            String sSel = String.valueOf(slotBox.getSelectedItem());

            if (!"Auto".equals(fSel) && !"Auto".equals(sSel)) {
                int f = Integer.parseInt(fSel) - 1;
                int s = Integer.parseInt(sSel) - 1;
                if (slotGrid[f][s] != null) throw new ParkingException("Slot F" + (f + 1) + "-S" + (s + 1) + " is occupied!");
                chosenF = f; chosenS = s;
            } else {
                outer:
                for (int f = 0; f < FLOORS; f++) {
                    for (int s = 0; s < SLOTS; s++) {
                        if (slotGrid[f][s] == null) { chosenF = f; chosenS = s; break outer; }
                    }
                }
            }

            if (chosenF == -1) {
                waitingQueue.offer(plate + "|" + owner + "|" + type);
                addLog("Lot FULL! Queued " + plate);
                throw new ParkingException("All 15 slots are FULL! Added " + plate + " to Waiting Queue.");
            }

            Vehicle v = createVehicle(plate, owner, type);
            insertTicket(v.plateNumber, v.ownerName, v.getVehicleType(), chosenF + 1, chosenS + 1);
            addLog("PARKED " + v.plateNumber + " (" + type + ") at F" + (chosenF + 1) + "-S" + (chosenS + 1));

            plateField.setText("");
            ownerField.setText("");
            floorBox.setSelectedIndex(0);
            slotBox.setSelectedIndex(0);
            loadFromDatabase(searchField.getText());
            JOptionPane.showMessageDialog(this, "Parked " + type + " at F" + (chosenF + 1) + "-S" + (chosenS + 1));
        } catch (ParkingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Alert", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "MySQL Error: " + ex.getMessage());
        }
    }

    private void undoLast() {
        try {
            while (!undoStack.isEmpty()) {
                int id = undoStack.pop();
                try (Connection c = getConnection();
                     PreparedStatement ps = c.prepareStatement("DELETE FROM parking_ticket WHERE id=? AND status='PARKED'")) {
                    ps.setInt(1, id);
                    if (ps.executeUpdate() > 0) {
                        addLog("UNDO ticket #" + id);
                        loadFromDatabase(searchField.getText());
                        JOptionPane.showMessageDialog(this, "Undid last parked entry.");
                        return;
                    }
                }
            }
            throw new ParkingException("Nothing to undo!");
        } catch (ParkingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "MySQL Error: " + ex.getMessage());
        }
    }

    private void checkoutSelected() {
        int row = ticketTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a ticket row first.");
            return;
        }
        try {
            DefaultTableModel m = (DefaultTableModel) ticketTable.getModel();
            int id = Integer.parseInt(m.getValueAt(row, 0).toString());
            String plate = m.getValueAt(row, 1).toString();
            String owner = m.getValueAt(row, 2).toString();
            String type = m.getValueAt(row, 3).toString();
            int fl = Integer.parseInt(m.getValueAt(row, 4).toString());
            int sl = Integer.parseInt(m.getValueAt(row, 5).toString());
            if ("EXITED".equalsIgnoreCase(m.getValueAt(row, 8).toString())) throw new ParkingException("Already checked out!");

            int hours = Math.max(1, Integer.parseInt(hoursField.getText().trim()));
            boolean isPass = passCheck.isSelected() || passHolders.contains(plate);
            Vehicle v = createVehicle(plate, owner, type);
            double fee = v.calculateFee(hours, isPass);
            String receipt = v.generateReceipt(hours, fee);

            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("UPDATE parking_ticket SET hours=?, fee=?, status='EXITED' WHERE id=?")) {
                ps.setInt(1, hours);
                ps.setDouble(2, fee);
                ps.setInt(3, id);
                ps.executeUpdate();
            }

            addLog("EXITED " + plate + " | Rs." + String.format("%.2f", fee));

            if (!waitingQueue.isEmpty()) {
                String[] next = waitingQueue.poll().split("\\|");
                insertTicket(next[0], next[1], next[2], fl, sl);
                receipt += "\nWaitlist vehicle " + next[0] + " parked at F" + fl + "-S" + sl + "!";
            }

            loadFromDatabase(searchField.getText());
            JTextArea area = new JTextArea(receipt);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Parking Receipt", JOptionPane.PLAIN_MESSAGE);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric hours.");
        } catch (ParkingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "MySQL Error: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = ticketTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a ticket row to delete.");
            return;
        }
        int id = Integer.parseInt(ticketTable.getModel().getValueAt(row, 0).toString());
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM parking_ticket WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            addLog("DELETED Ticket #" + id);
            loadFromDatabase(searchField.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "MySQL Error: " + ex.getMessage());
        }
    }

    private void addLog(String msg) {
        String line = "[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "] " + msg;
        activityLog.addFirst(line);
        if (activityLog.size() > 20) activityLog.removeLast();
        SwingUtilities.invokeLater(() -> {
            StringBuilder sb = new StringBuilder();
            if (!waitingQueue.isEmpty()) {
                sb.append("Waiting Queue: ").append(String.join(", ", waitingQueue)).append("\n---\n");
            }
            for (String item : activityLog) sb.append(item).append("\n");
            logArea.setText(sb.toString());
        });
    }

    private void startThreads() {
        Thread monitor = new SlotMonitorThread();
        monitor.setDaemon(true);
        monitor.start();

        Thread clock = new Thread(new ClockTask());
        clock.setDaemon(true);
        clock.start();
    }

    class SlotMonitorThread extends Thread {
        @Override
        public void run() {
            while (true) {
                int free = floorFree[0] + floorFree[1] + floorFree[2];
                String txt = (free == 0) ? "FULL (0/15)" : free + "/15 Slots Free";
                SwingUtilities.invokeLater(() -> monitorLabel.setText(txt));
                try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
            }
        }
    }

    class ClockTask implements Runnable {
        @Override
        public void run() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
            while (true) {
                String t = LocalTime.now().format(fmt);
                SwingUtilities.invokeLater(() -> clockLabel.setText(t));
                try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        topBar = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        monitorLabel = new javax.swing.JLabel();
        clockLabel = new javax.swing.JLabel();
        logoLabel = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        parkTab = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        plateField = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        ownerField = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        typeBox = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        floorBox = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        slotBox = new javax.swing.JComboBox<>();
        undoBtn = new javax.swing.JButton();
        parkBtn = new javax.swing.JButton();
        gridContainer = new javax.swing.JPanel();
        slotBtn11 = new javax.swing.JButton();
        slotBtn12 = new javax.swing.JButton();
        slotBtn13 = new javax.swing.JButton();
        slotBtn14 = new javax.swing.JButton();
        slotBtn15 = new javax.swing.JButton();
        slotBtn21 = new javax.swing.JButton();
        slotBtn22 = new javax.swing.JButton();
        slotBtn23 = new javax.swing.JButton();
        slotBtn24 = new javax.swing.JButton();
        slotBtn25 = new javax.swing.JButton();
        slotBtn31 = new javax.swing.JButton();
        slotBtn32 = new javax.swing.JButton();
        slotBtn33 = new javax.swing.JButton();
        slotBtn34 = new javax.swing.JButton();
        slotBtn35 = new javax.swing.JButton();
        ticketsTab = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        searchBtn = new javax.swing.JButton();
        clearBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        ticketTable = new javax.swing.JTable();
        jLabel7 = new javax.swing.JLabel();
        hoursField = new javax.swing.JTextField();
        passCheck = new javax.swing.JCheckBox();
        exitBtn = new javax.swing.JButton();
        delBtn = new javax.swing.JButton();
        logTab = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        logArea = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Smart Parking System");

        topBar.setBackground(new java.awt.Color(30, 41, 59));

        titleLabel.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(255, 255, 255));
        titleLabel.setText("Smart Parking System");

        monitorLabel.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        monitorLabel.setForeground(new java.awt.Color(134, 239, 172));
        monitorLabel.setText("15/15 Slots Free");

        clockLabel.setFont(new java.awt.Font("Monospaced", 1, 13)); // NOI18N
        clockLabel.setForeground(new java.awt.Color(226, 232, 240));
        clockLabel.setText("--:--:--");

        logoLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/parking logo.png"))); // NOI18N

        javax.swing.GroupLayout topBarLayout = new javax.swing.GroupLayout(topBar);
        topBar.setLayout(topBarLayout);
        topBarLayout.setHorizontalGroup(
            topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(topBarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(logoLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(titleLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(monitorLabel)
                .addGap(20, 20, 20)
                .addComponent(clockLabel)
                .addGap(16, 16, 16))
        );
        topBarLayout.setVerticalGroup(
            topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(topBarLayout.createSequentialGroup()
                .addGroup(topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(topBarLayout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(logoLabel))
                    .addGroup(topBarLayout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(titleLabel)
                            .addGroup(topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(monitorLabel)
                                .addComponent(clockLabel)))))
                .addGap(14, 14, 14))
        );

        jLabel1.setText("Plate:");

        jLabel2.setText("Owner:");

        jLabel3.setText("Type:");

        typeBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Car", "Bike" }));

        jLabel4.setText("Floor:");

        floorBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Auto", "1", "2", "3" }));

        jLabel5.setText("Slot:");

        slotBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Auto", "1", "2", "3", "4", "5" }));

        undoBtn.setText("Undo Last");
        undoBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                undoBtnActionPerformed(evt);
            }
        });

        parkBtn.setBackground(new java.awt.Color(22, 163, 74));
        parkBtn.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        parkBtn.setForeground(new java.awt.Color(255, 255, 255));
        parkBtn.setText("Park Vehicle");
        parkBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                parkBtnActionPerformed(evt);
            }
        });

        gridContainer.setBackground(new java.awt.Color(255, 255, 255));
        gridContainer.setLayout(new java.awt.GridLayout(3, 5, 10, 10));

        slotBtn11.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn11.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn11.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn11.setText("F1-S1 (FREE)");
        slotBtn11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn11ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn11);

        slotBtn12.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn12.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn12.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn12.setText("F1-S2 (FREE)");
        slotBtn12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn12ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn12);

        slotBtn13.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn13.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn13.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn13.setText("F1-S3 (FREE)");
        slotBtn13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn13ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn13);

        slotBtn14.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn14.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn14.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn14.setText("F1-S4 (FREE)");
        slotBtn14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn14ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn14);

        slotBtn15.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn15.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn15.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn15.setText("F1-S5 (FREE)");
        slotBtn15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn15ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn15);

        slotBtn21.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn21.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn21.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn21.setText("F2-S1 (FREE)");
        slotBtn21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn21ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn21);

        slotBtn22.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn22.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn22.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn22.setText("F2-S2 (FREE)");
        slotBtn22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn22ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn22);

        slotBtn23.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn23.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn23.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn23.setText("F2-S3 (FREE)");
        slotBtn23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn23ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn23);

        slotBtn24.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn24.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn24.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn24.setText("F2-S4 (FREE)");
        slotBtn24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn24ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn24);

        slotBtn25.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn25.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn25.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn25.setText("F2-S5 (FREE)");
        slotBtn25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn25ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn25);

        slotBtn31.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn31.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn31.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn31.setText("F3-S1 (FREE)");
        slotBtn31.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn31ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn31);

        slotBtn32.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn32.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn32.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn32.setText("F3-S2 (FREE)");
        slotBtn32.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn32ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn32);

        slotBtn33.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn33.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn33.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn33.setText("F3-S3 (FREE)");
        slotBtn33.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn33ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn33);

        slotBtn34.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn34.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn34.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn34.setText("F3-S4 (FREE)");
        slotBtn34.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn34ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn34);

        slotBtn35.setBackground(new java.awt.Color(220, 252, 231));
        slotBtn35.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        slotBtn35.setForeground(new java.awt.Color(22, 101, 52));
        slotBtn35.setText("F3-S5 (FREE)");
        slotBtn35.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                slotBtn35ActionPerformed(evt);
            }
        });
        gridContainer.add(slotBtn35);

        javax.swing.GroupLayout parkTabLayout = new javax.swing.GroupLayout(parkTab);
        parkTab.setLayout(parkTabLayout);
        parkTabLayout.setHorizontalGroup(
            parkTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(parkTabLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(parkTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(gridContainer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(parkTabLayout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(plateField, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ownerField, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(typeBox, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(floorBox, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(slotBox, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(undoBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(parkBtn)
                        .addGap(0, 16, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );
        parkTabLayout.setVerticalGroup(
            parkTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(parkTabLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(parkTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(plateField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(ownerField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(typeBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(floorBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(slotBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(undoBtn)
                    .addComponent(parkBtn))
                .addGap(10, 10, 10)
                .addComponent(gridContainer, javax.swing.GroupLayout.DEFAULT_SIZE, 443, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabs.addTab("Park & Slots", parkTab);

        jLabel6.setText("Search Plate:");

        searchBtn.setText("Search");
        searchBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchBtnActionPerformed(evt);
            }
        });

        clearBtn.setText("Show All");
        clearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearBtnActionPerformed(evt);
            }
        });

        ticketTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Plate", "Owner", "Type", "Floor", "Slot", "Hours", "Fee (Rs)", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        ticketTable.setRowHeight(28);
        jScrollPane1.setViewportView(ticketTable);

        jLabel7.setText("Hours Parked:");

        hoursField.setText("1");

        passCheck.setText("50% OFF");
        passCheck.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                passCheckActionPerformed(evt);
            }
        });

        exitBtn.setBackground(new java.awt.Color(37, 99, 235));
        exitBtn.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        exitBtn.setForeground(new java.awt.Color(255, 255, 255));
        exitBtn.setText("Checkout & Receipt");
        exitBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exitBtnActionPerformed(evt);
            }
        });

        delBtn.setBackground(new java.awt.Color(220, 38, 38));
        delBtn.setForeground(new java.awt.Color(255, 255, 255));
        delBtn.setText("Delete");
        delBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                delBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout ticketsTabLayout = new javax.swing.GroupLayout(ticketsTab);
        ticketsTab.setLayout(ticketsTabLayout);
        ticketsTabLayout.setHorizontalGroup(
            ticketsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ticketsTabLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(ticketsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(ticketsTabLayout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(searchBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(clearBtn)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(ticketsTabLayout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(hoursField, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(passCheck)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(exitBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(delBtn)))
                .addGap(10, 10, 10))
        );
        ticketsTabLayout.setVerticalGroup(
            ticketsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ticketsTabLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(ticketsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchBtn)
                    .addComponent(clearBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 410, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(ticketsTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(hoursField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(passCheck)
                    .addComponent(exitBtn)
                    .addComponent(delBtn))
                .addGap(10, 10, 10))
        );

        tabs.addTab("Tickets & Checkout", ticketsTab);

        logArea.setEditable(false);
        logArea.setColumns(20);
        logArea.setFont(new java.awt.Font("Monospaced", 0, 13)); // NOI18N
        logArea.setRows(5);
        jScrollPane2.setViewportView(logArea);

        javax.swing.GroupLayout logTabLayout = new javax.swing.GroupLayout(logTab);
        logTab.setLayout(logTabLayout);
        logTabLayout.setHorizontalGroup(
            logTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(logTabLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 915, Short.MAX_VALUE)
                .addGap(10, 10, 10))
        );
        logTabLayout.setVerticalGroup(
            logTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(logTabLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 472, Short.MAX_VALUE)
                .addGap(10, 10, 10))
        );

        tabs.addTab("Activity Log", logTab);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(topBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabs, javax.swing.GroupLayout.DEFAULT_SIZE, 935, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(topBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabs)
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void parkBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_parkBtnActionPerformed
        parkVehicle();
    }//GEN-LAST:event_parkBtnActionPerformed

    private void undoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_undoBtnActionPerformed
        undoLast();
    }//GEN-LAST:event_undoBtnActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        loadFromDatabase(searchField.getText());
    }//GEN-LAST:event_searchBtnActionPerformed

    private void clearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearBtnActionPerformed
        searchField.setText("");
        loadFromDatabase(null);
    }//GEN-LAST:event_clearBtnActionPerformed

    private void exitBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitBtnActionPerformed
        checkoutSelected();
    }//GEN-LAST:event_exitBtnActionPerformed

    private void delBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_delBtnActionPerformed
        deleteSelected();
    }//GEN-LAST:event_delBtnActionPerformed

    private void passCheckActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passCheckActionPerformed
    }//GEN-LAST:event_passCheckActionPerformed

    private void slotBtn11ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(1, 1);
    }
    private void slotBtn12ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(1, 2);
    }
    private void slotBtn13ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(1, 3);
    }
    private void slotBtn14ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(1, 4);
    }
    private void slotBtn15ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(1, 5);
    }
    private void slotBtn21ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(2, 1);
    }
    private void slotBtn22ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(2, 2);
    }
    private void slotBtn23ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(2, 3);
    }
    private void slotBtn24ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(2, 4);
    }
    private void slotBtn25ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(2, 5);
    }
    private void slotBtn31ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(3, 1);
    }
    private void slotBtn32ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(3, 2);
    }
    private void slotBtn33ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(3, 3);
    }
    private void slotBtn34ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(3, 4);
    }
    private void slotBtn35ActionPerformed(java.awt.event.ActionEvent evt) {
        selectSlot(3, 5);
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        java.awt.EventQueue.invokeLater(() -> new SmartParkingUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton clearBtn;
    private javax.swing.JLabel clockLabel;
    private javax.swing.JButton delBtn;
    private javax.swing.JButton exitBtn;
    private javax.swing.JComboBox<String> floorBox;
    private javax.swing.JPanel gridContainer;
    private javax.swing.JTextField hoursField;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextArea logArea;
    private javax.swing.JPanel logTab;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JLabel monitorLabel;
    private javax.swing.JTextField ownerField;
    private javax.swing.JButton parkBtn;
    private javax.swing.JPanel parkTab;
    private javax.swing.JCheckBox passCheck;
    private javax.swing.JTextField plateField;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JComboBox<String> slotBox;
    private javax.swing.JButton slotBtn11;
    private javax.swing.JButton slotBtn12;
    private javax.swing.JButton slotBtn13;
    private javax.swing.JButton slotBtn14;
    private javax.swing.JButton slotBtn15;
    private javax.swing.JButton slotBtn21;
    private javax.swing.JButton slotBtn22;
    private javax.swing.JButton slotBtn23;
    private javax.swing.JButton slotBtn24;
    private javax.swing.JButton slotBtn25;
    private javax.swing.JButton slotBtn31;
    private javax.swing.JButton slotBtn32;
    private javax.swing.JButton slotBtn33;
    private javax.swing.JButton slotBtn34;
    private javax.swing.JButton slotBtn35;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable ticketTable;
    private javax.swing.JPanel ticketsTab;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JPanel topBar;
    private javax.swing.JComboBox<String> typeBox;
    private javax.swing.JButton undoBtn;
    // End of variables declaration//GEN-END:variables
}
