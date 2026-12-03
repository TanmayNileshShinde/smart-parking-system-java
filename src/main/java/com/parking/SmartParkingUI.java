package com.parking;

import java.awt.*;
import javax.swing.*;

public class SmartParkingUI extends javax.swing.JFrame {

    private final JButton[][] gridButtons = new JButton[3][5];

    public SmartParkingUI() {
        initComponents();
        setLocationRelativeTo(null);
        mapGridButtons();
    }

    private void mapGridButtons() {
        JButton[][] mapped = {
            {slotBtn11, slotBtn12, slotBtn13, slotBtn14, slotBtn15},
            {slotBtn21, slotBtn22, slotBtn23, slotBtn24, slotBtn25},
            {slotBtn31, slotBtn32, slotBtn33, slotBtn34, slotBtn35}
        };
        for (int f = 0; f < 3; f++) {
            for (int s = 0; s < 5; s++) {
                gridButtons[f][s] = mapped[f][s];
                gridButtons[f][s].setFocusPainted(false);
                gridButtons[f][s].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
    }

    private void selectSlot(int floorNo, int slotNo) {
        floorBox.setSelectedItem(String.valueOf(floorNo));
        slotBox.setSelectedItem(String.valueOf(slotNo));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        topBar = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        monitorLabel = new javax.swing.JLabel();
        clockLabel = new javax.swing.JLabel();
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
        setPreferredSize(new java.awt.Dimension(960, 600));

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

        javax.swing.GroupLayout topBarLayout = new javax.swing.GroupLayout(topBar);
        topBar.setLayout(topBarLayout);
        topBarLayout.setHorizontalGroup(
            topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(topBarLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(titleLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(monitorLabel)
                .addGap(20, 20, 20)
                .addComponent(clockLabel)
                .addGap(18, 18, 18))
        );
        topBarLayout.setVerticalGroup(
            topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(topBarLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(topBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(titleLabel)
                    .addComponent(monitorLabel)
                    .addComponent(clockLabel))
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
                        .addGap(0, 29, Short.MAX_VALUE)))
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
                .addComponent(gridContainer, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE)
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 419, Short.MAX_VALUE)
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
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 928, Short.MAX_VALUE)
                .addGap(10, 10, 10))
        );
        logTabLayout.setVerticalGroup(
            logTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(logTabLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 481, Short.MAX_VALUE)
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
                .addComponent(tabs, javax.swing.GroupLayout.DEFAULT_SIZE, 948, Short.MAX_VALUE)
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
        // TODO: add park logic
    }//GEN-LAST:event_parkBtnActionPerformed

    private void undoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_undoBtnActionPerformed
        // TODO: add undo logic
    }//GEN-LAST:event_undoBtnActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        // TODO: add search logic
    }//GEN-LAST:event_searchBtnActionPerformed

    private void clearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearBtnActionPerformed
        searchField.setText("");
    }//GEN-LAST:event_clearBtnActionPerformed

    private void exitBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitBtnActionPerformed
        // TODO: add checkout logic
    }//GEN-LAST:event_exitBtnActionPerformed

    private void delBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_delBtnActionPerformed
        // TODO: add delete logic
    }//GEN-LAST:event_delBtnActionPerformed

    private void passCheckActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passCheckActionPerformed
        // TODO add your handling code here:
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
