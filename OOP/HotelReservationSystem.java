import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class HotelReservationSystem extends JFrame {
    private JTabbedPane tabbedPane;
    
    private List<Room> rooms;
    private List<Customer> customers;
    private List<Reservation> reservations;
    
    private DefaultTableModel roomTableModel;
    private DefaultTableModel customerTableModel;
    private DefaultTableModel reservationTableModel;
    
    private JTable roomTable;
    private JTable customerTable;
    private JTable reservationTable;
    
    private JTextArea roomDetailsArea;
    private JTextArea customerDetailsArea;
    private JTextArea reservationDetailsArea;
    
    public HotelReservationSystem() {
        rooms = DataManager.loadRooms();
        customers = DataManager.loadCustomers();
        reservations = DataManager.loadReservations();
        
        initializeGUI();
        setupCustomerForm();
        setupRoomForm();
        setupReservationForm();
        
        refreshAllTables();
    }
    
    private void initializeGUI() {
        setTitle("Hotel Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        add(tabbedPane);
    }
    
    private void setupRoomForm() {
        JPanel roomPanel = new JPanel(new BorderLayout(10, 10));
        roomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel roomNumberLabel = new JLabel("Room Number:");
        JTextField roomNumberField = new JTextField(15);
        
        JLabel roomTypeLabel = new JLabel("Room Type:");
        JTextField roomTypeField = new JTextField(15);
        
        JLabel priceLabel = new JLabel("Price Per Night:");
        JTextField priceField = new JTextField(15);
        
        JButton addRoomBtn = new JButton("Add Room");
        JButton updateRoomBtn = new JButton("Update Room");
        JButton deleteRoomBtn = new JButton("Delete Room");
        JButton clearRoomBtn = new JButton("Clear");
        
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(roomNumberLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(roomNumberField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(roomTypeLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(roomTypeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(priceLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(priceField, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addRoomBtn);
        buttonPanel.add(updateRoomBtn);
        buttonPanel.add(deleteRoomBtn);
        buttonPanel.add(clearRoomBtn);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        inputPanel.add(buttonPanel, gbc);
        
        String[] roomColumns = {"Room Number", "Room Type", "Price Per Night", "Available"};
        roomTableModel = new DefaultTableModel(roomColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomTable = new JTable(roomTableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane roomTableScroll = new JScrollPane(roomTable);
        roomTableScroll.setPreferredSize(new Dimension(0, 200));
        
        roomDetailsArea = new JTextArea(8, 30);
        roomDetailsArea.setEditable(false);
        roomDetailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane roomDetailsScroll = new JScrollPane(roomDetailsArea);
        
        addRoomBtn.addActionListener(e -> {
            try {
                int roomNum = Integer.parseInt(roomNumberField.getText());
                String type = roomTypeField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                
                if (type.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter room type");
                    return;
                }
                
                if (findRoom(roomNum) != null) {
                    JOptionPane.showMessageDialog(this, "Room number already exists");
                    return;
                }
                
                Room room = new Room(roomNum, type, price);
                rooms.add(room);
                DataManager.saveRooms(rooms);
                refreshRoomTable();
                clearRoomFields(roomNumberField, roomTypeField, priceField);
                JOptionPane.showMessageDialog(this, "Room added successfully");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format");
            }
        });
        
        updateRoomBtn.addActionListener(e -> {
            try {
                int roomNum = Integer.parseInt(roomNumberField.getText());
                String type = roomTypeField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                
                Room room = findRoom(roomNum);
                if (room == null) {
                    JOptionPane.showMessageDialog(this, "Room not found");
                    return;
                }
                
                room.setRoomType(type);
                room.setPricePerNight(price);
                DataManager.saveRooms(rooms);
                refreshRoomTable();
                clearRoomFields(roomNumberField, roomTypeField, priceField);
                JOptionPane.showMessageDialog(this, "Room updated successfully");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format");
            }
        });
        
        deleteRoomBtn.addActionListener(e -> {
            try {
                int roomNum = Integer.parseInt(roomNumberField.getText());
                Room room = findRoom(roomNum);
                if (room == null) {
                    JOptionPane.showMessageDialog(this, "Room not found");
                    return;
                }
                
                if (hasActiveReservation(roomNum)) {
                    JOptionPane.showMessageDialog(this, "Cannot delete room with active reservations");
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(this, "Delete this room?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    rooms.remove(room);
                    DataManager.saveRooms(rooms);
                    refreshRoomTable();
                    clearRoomFields(roomNumberField, roomTypeField, priceField);
                    JOptionPane.showMessageDialog(this, "Room deleted successfully");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format");
            }
        });
        
        clearRoomBtn.addActionListener(e -> clearRoomFields(roomNumberField, roomTypeField, priceField));
        
        roomTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = roomTable.getSelectedRow();
            if (selectedRow >= 0) {
                int roomNum = (Integer) roomTableModel.getValueAt(selectedRow, 0);
                Room room = findRoom(roomNum);
                if (room != null) {
                    roomNumberField.setText(String.valueOf(room.getRoomNumber()));
                    roomTypeField.setText(room.getRoomType());
                    priceField.setText(String.valueOf(room.getPricePerNight()));
                    roomDetailsArea.setText(room.toString());
                }
            }
        });
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(roomTableScroll, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(new JLabel("Room Details:"), BorderLayout.NORTH);
        bottomPanel.add(roomDetailsScroll, BorderLayout.CENTER);
        
        roomPanel.add(topPanel, BorderLayout.CENTER);
        roomPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Room Management", roomPanel);
    }
    
    private void setupCustomerForm() {
        JPanel customerPanel = new JPanel(new BorderLayout(10, 10));
        customerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel customerIdLabel = new JLabel("Customer ID:");
        JTextField customerIdField = new JTextField(15);
        customerIdField.setEditable(false);
        customerIdField.setText(String.valueOf(getNextCustomerId()));
        
        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField(15);
        
        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField(15);
        
        JLabel phoneLabel = new JLabel("Phone:");
        JTextField phoneField = new JTextField(15);
        
        JLabel addressLabel = new JLabel("Address:");
        JTextField addressField = new JTextField(15);
        
        JButton addCustomerBtn = new JButton("Add Customer");
        JButton updateCustomerBtn = new JButton("Update Customer");
        JButton deleteCustomerBtn = new JButton("Delete Customer");
        JButton clearCustomerBtn = new JButton("Clear");
        
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(customerIdLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(customerIdField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(emailLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(phoneField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        inputPanel.add(addressLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(addressField, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addCustomerBtn);
        buttonPanel.add(updateCustomerBtn);
        buttonPanel.add(deleteCustomerBtn);
        buttonPanel.add(clearCustomerBtn);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        inputPanel.add(buttonPanel, gbc);
        
        String[] customerColumns = {"Customer ID", "Name", "Email", "Phone"};
        customerTableModel = new DefaultTableModel(customerColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(customerTableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane customerTableScroll = new JScrollPane(customerTable);
        customerTableScroll.setPreferredSize(new Dimension(0, 200));
        
        customerDetailsArea = new JTextArea(8, 30);
        customerDetailsArea.setEditable(false);
        customerDetailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane customerDetailsScroll = new JScrollPane(customerDetailsArea);
        
        addCustomerBtn.addActionListener(e -> {
            try {
                int customerId = Integer.parseInt(customerIdField.getText());
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressField.getText().trim();
                
                if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields");
                    return;
                }
                
                Customer customer = new Customer(customerId, name, email, phone, address);
                customers.add(customer);
                DataManager.saveCustomers(customers);
                refreshCustomerTable();
                clearCustomerFields(customerIdField, nameField, emailField, phoneField, addressField);
                JOptionPane.showMessageDialog(this, "Customer added successfully");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format");
            }
        });
        
        updateCustomerBtn.addActionListener(e -> {
            try {
                int customerId = Integer.parseInt(customerIdField.getText());
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String address = addressField.getText().trim();
                
                Customer customer = findCustomer(customerId);
                if (customer == null) {
                    JOptionPane.showMessageDialog(this, "Customer not found");
                    return;
                }
                
                customer.setName(name);
                customer.setEmail(email);
                customer.setPhone(phone);
                customer.setAddress(address);
                DataManager.saveCustomers(customers);
                refreshCustomerTable();
                clearCustomerFields(customerIdField, nameField, emailField, phoneField, addressField);
                JOptionPane.showMessageDialog(this, "Customer updated successfully");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format");
            }
        });
        
        deleteCustomerBtn.addActionListener(e -> {
            try {
                int customerId = Integer.parseInt(customerIdField.getText());
                Customer customer = findCustomer(customerId);
                if (customer == null) {
                    JOptionPane.showMessageDialog(this, "Customer not found");
                    return;
                }
                
                if (hasActiveReservationForCustomer(customerId)) {
                    JOptionPane.showMessageDialog(this, "Cannot delete customer with active reservations");
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(this, "Delete this customer?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    customers.remove(customer);
                    DataManager.saveCustomers(customers);
                    refreshCustomerTable();
                    clearCustomerFields(customerIdField, nameField, emailField, phoneField, addressField);
                    JOptionPane.showMessageDialog(this, "Customer deleted successfully");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format");
            }
        });
        
        clearCustomerBtn.addActionListener(e -> clearCustomerFields(customerIdField, nameField, emailField, phoneField, addressField));
        
        customerTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = customerTable.getSelectedRow();
            if (selectedRow >= 0) {
                int customerId = (Integer) customerTableModel.getValueAt(selectedRow, 0);
                Customer customer = findCustomer(customerId);
                if (customer != null) {
                    customerIdField.setText(String.valueOf(customer.getCustomerId()));
                    nameField.setText(customer.getName());
                    emailField.setText(customer.getEmail());
                    phoneField.setText(customer.getPhone());
                    addressField.setText(customer.getAddress());
                    customerDetailsArea.setText("ID: " + customer.getCustomerId() + "\n" +
                            "Name: " + customer.getName() + "\n" +
                            "Email: " + customer.getEmail() + "\n" +
                            "Phone: " + customer.getPhone() + "\n" +
                            "Address: " + customer.getAddress());
                }
            }
        });
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(customerTableScroll, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(new JLabel("Customer Details:"), BorderLayout.NORTH);
        bottomPanel.add(customerDetailsScroll, BorderLayout.CENTER);
        
        customerPanel.add(topPanel, BorderLayout.CENTER);
        customerPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Customer Management", customerPanel);
    }
    
    private void setupReservationForm() {
        JPanel reservationPanel = new JPanel(new BorderLayout(10, 10));
        reservationPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel reservationIdLabel = new JLabel("Reservation ID:");
        JTextField reservationIdField = new JTextField(15);
        reservationIdField.setEditable(false);
        reservationIdField.setText(String.valueOf(getNextReservationId()));
        
        JLabel roomNumberLabel = new JLabel("Room Number:");
        JTextField roomNumberField = new JTextField(15);
        
        JLabel customerIdLabel = new JLabel("Customer ID:");
        JTextField customerIdField = new JTextField(15);
        
        JLabel checkInLabel = new JLabel("Check-In Date:");
        SpinnerDateModel checkInModel = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner checkInSpinner = new JSpinner(checkInModel);
        JSpinner.DateEditor checkInEditor = new JSpinner.DateEditor(checkInSpinner, "yyyy-MM-dd");
        checkInSpinner.setEditor(checkInEditor);
        
        JLabel checkOutLabel = new JLabel("Check-Out Date:");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        SpinnerDateModel checkOutModel = new SpinnerDateModel(cal.getTime(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner checkOutSpinner = new JSpinner(checkOutModel);
        JSpinner.DateEditor checkOutEditor = new JSpinner.DateEditor(checkOutSpinner, "yyyy-MM-dd");
        checkOutSpinner.setEditor(checkOutEditor);
        
        JButton addReservationBtn = new JButton("Add Reservation");
        JButton cancelReservationBtn = new JButton("Cancel Reservation");
        JButton clearReservationBtn = new JButton("Clear");
        
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(reservationIdLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(reservationIdField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(roomNumberLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(roomNumberField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(customerIdLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(customerIdField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(checkInLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(checkInSpinner, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        inputPanel.add(checkOutLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(checkOutSpinner, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addReservationBtn);
        buttonPanel.add(cancelReservationBtn);
        buttonPanel.add(clearReservationBtn);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        inputPanel.add(buttonPanel, gbc);
        
        String[] reservationColumns = {"Reservation ID", "Room Number", "Customer ID", "Check-In", "Check-Out", "Total Amount", "Status"};
        reservationTableModel = new DefaultTableModel(reservationColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reservationTable = new JTable(reservationTableModel);
        reservationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane reservationTableScroll = new JScrollPane(reservationTable);
        reservationTableScroll.setPreferredSize(new Dimension(0, 200));
        
        reservationDetailsArea = new JTextArea(8, 30);
        reservationDetailsArea.setEditable(false);
        reservationDetailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane reservationDetailsScroll = new JScrollPane(reservationDetailsArea);
        
        addReservationBtn.addActionListener(e -> {
            try {
                int reservationId = Integer.parseInt(reservationIdField.getText());
                int roomNum = Integer.parseInt(roomNumberField.getText());
                int customerId = Integer.parseInt(customerIdField.getText());
                Date checkIn = (Date) checkInSpinner.getValue();
                Date checkOut = (Date) checkOutSpinner.getValue();
                
                Room room = findRoom(roomNum);
                if (room == null) {
                    JOptionPane.showMessageDialog(this, "Room not found");
                    return;
                }
                
                if (!room.isAvailable()) {
                    JOptionPane.showMessageDialog(this, "Room is not available");
                    return;
                }
                
                Customer customer = findCustomer(customerId);
                if (customer == null) {
                    JOptionPane.showMessageDialog(this, "Customer not found");
                    return;
                }
                
                if (checkOut.before(checkIn) || checkOut.equals(checkIn)) {
                    JOptionPane.showMessageDialog(this, "Check-out date must be after check-in date");
                    return;
                }
                
                long days = (checkOut.getTime() - checkIn.getTime()) / (1000 * 60 * 60 * 24);
                double totalAmount = days * room.getPricePerNight();
                
                Reservation reservation = new Reservation(reservationId, roomNum, customerId, checkIn, checkOut, totalAmount);
                reservations.add(reservation);
                room.setAvailable(false);
                DataManager.saveReservations(reservations);
                DataManager.saveRooms(rooms);
                refreshReservationTable();
                refreshRoomTable();
                clearReservationFields(reservationIdField, roomNumberField, customerIdField, checkInSpinner, checkOutSpinner);
                JOptionPane.showMessageDialog(this, "Reservation added successfully");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        
        cancelReservationBtn.addActionListener(e -> {
            try {
                int reservationId = Integer.parseInt(reservationIdField.getText());
                Reservation reservation = findReservation(reservationId);
                if (reservation == null) {
                    JOptionPane.showMessageDialog(this, "Reservation not found");
                    return;
                }
                
                if (!reservation.getStatus().equals("Active")) {
                    JOptionPane.showMessageDialog(this, "Reservation is already cancelled");
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(this, "Cancel this reservation?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    reservation.setStatus("Cancelled");
                    Room room = findRoom(reservation.getRoomNumber());
                    if (room != null) {
                        room.setAvailable(true);
                    }
                    DataManager.saveReservations(reservations);
                    DataManager.saveRooms(rooms);
                    refreshReservationTable();
                    refreshRoomTable();
                    clearReservationFields(reservationIdField, roomNumberField, customerIdField, checkInSpinner, checkOutSpinner);
                    JOptionPane.showMessageDialog(this, "Reservation cancelled successfully");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format");
            }
        });
        
        clearReservationBtn.addActionListener(e -> clearReservationFields(reservationIdField, roomNumberField, customerIdField, checkInSpinner, checkOutSpinner));
        
        reservationTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = reservationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int reservationId = (Integer) reservationTableModel.getValueAt(selectedRow, 0);
                Reservation reservation = findReservation(reservationId);
                if (reservation != null) {
                    reservationIdField.setText(String.valueOf(reservation.getReservationId()));
                    roomNumberField.setText(String.valueOf(reservation.getRoomNumber()));
                    customerIdField.setText(String.valueOf(reservation.getCustomerId()));
                    checkInSpinner.setValue(reservation.getCheckInDate());
                    checkOutSpinner.setValue(reservation.getCheckOutDate());
                    
                    Room room = findRoom(reservation.getRoomNumber());
                    Customer customer = findCustomer(reservation.getCustomerId());
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    String details = "Reservation ID: " + reservation.getReservationId() + "\n" +
                            "Room Number: " + reservation.getRoomNumber() + 
                            (room != null ? " (" + room.getRoomType() + ")" : "") + "\n" +
                            "Customer ID: " + reservation.getCustomerId() + 
                            (customer != null ? " (" + customer.getName() + ")" : "") + "\n" +
                            "Check-In: " + sdf.format(reservation.getCheckInDate()) + "\n" +
                            "Check-Out: " + sdf.format(reservation.getCheckOutDate()) + "\n" +
                            "Total Amount: $" + String.format("%.2f", reservation.getTotalAmount()) + "\n" +
                            "Status: " + reservation.getStatus();
                    reservationDetailsArea.setText(details);
                }
            }
        });
        
        JPanel searchPanel = new JPanel(new GridBagLayout());
        GridBagConstraints searchGbc = new GridBagConstraints();
        searchGbc.insets = new Insets(5, 5, 5, 5);
        searchGbc.anchor = GridBagConstraints.WEST;
        
        JLabel searchLabel = new JLabel("Search Customer (ID or Name):");
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JTextArea searchResultArea = new JTextArea(6, 40);
        searchResultArea.setEditable(false);
        searchResultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane searchResultScroll = new JScrollPane(searchResultArea);
        
        searchGbc.gridx = 0; searchGbc.gridy = 0;
        searchPanel.add(searchLabel, searchGbc);
        searchGbc.gridx = 1;
        searchPanel.add(searchField, searchGbc);
        searchGbc.gridx = 2;
        searchPanel.add(searchBtn, searchGbc);
        
        searchBtn.addActionListener(e -> {
            String searchText = searchField.getText().trim();
            if (searchText.isEmpty()) {
                searchResultArea.setText("");
                return;
            }
            
            Customer customer = null;
            try {
                int customerId = Integer.parseInt(searchText);
                customer = findCustomer(customerId);
            } catch (NumberFormatException ex) {
                customer = findCustomerByName(searchText);
            }
            
            if (customer == null) {
                searchResultArea.setText("Customer not found");
                return;
            }
            
            List<Reservation> activeReservations = findReservationsByCustomer(customer.getCustomerId());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            
            StringBuilder result = new StringBuilder();
            result.append("Customer: ").append(customer.getName()).append(" (ID: ").append(customer.getCustomerId()).append(")\n");
            result.append("Email: ").append(customer.getEmail()).append("\n");
            result.append("Phone: ").append(customer.getPhone()).append("\n\n");
            
            if (activeReservations.isEmpty()) {
                result.append("No active reservations found.");
            } else {
                result.append("Active Reservations:\n");
                result.append("-------------------\n");
                for (Reservation res : activeReservations) {
                    Room room = findRoom(res.getRoomNumber());
                    result.append("Room: ").append(res.getRoomNumber());
                    if (room != null) {
                        result.append(" (").append(room.getRoomType()).append(")");
                    }
                    result.append("\n");
                    result.append("Check-In: ").append(sdf.format(res.getCheckInDate())).append("\n");
                    result.append("Check-Out: ").append(sdf.format(res.getCheckOutDate())).append("\n");
                    result.append("Amount: $").append(String.format("%.2f", res.getTotalAmount())).append("\n");
                    result.append("---\n");
                }
            }
            
            searchResultArea.setText(result.toString());
        });
        
        JPanel searchContainer = new JPanel(new BorderLayout());
        searchContainer.setBorder(BorderFactory.createTitledBorder("Customer Tracking"));
        searchContainer.add(searchPanel, BorderLayout.NORTH);
        searchContainer.add(searchResultScroll, BorderLayout.CENTER);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(reservationTableScroll, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(new JLabel("Reservation Details:"), BorderLayout.NORTH);
        bottomPanel.add(reservationDetailsScroll, BorderLayout.CENTER);
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(bottomPanel, BorderLayout.NORTH);
        rightPanel.add(searchContainer, BorderLayout.CENTER);
        
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.add(topPanel, BorderLayout.CENTER);
        mainContent.add(rightPanel, BorderLayout.EAST);
        
        reservationPanel.add(mainContent, BorderLayout.CENTER);
        
        tabbedPane.addTab("Reservation Management", reservationPanel);
    }
    
    private void refreshAllTables() {
        refreshRoomTable();
        refreshCustomerTable();
        refreshReservationTable();
    }
    
    private void refreshRoomTable() {
        roomTableModel.setRowCount(0);
        for (Room room : rooms) {
            roomTableModel.addRow(new Object[]{
                room.getRoomNumber(),
                room.getRoomType(),
                room.getPricePerNight(),
                room.isAvailable() ? "Yes" : "No"
            });
        }
    }
    
    private void refreshCustomerTable() {
        customerTableModel.setRowCount(0);
        for (Customer customer : customers) {
            customerTableModel.addRow(new Object[]{
                customer.getCustomerId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone()
            });
        }
    }
    
    private void refreshReservationTable() {
        reservationTableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Reservation reservation : reservations) {
            reservationTableModel.addRow(new Object[]{
                reservation.getReservationId(),
                reservation.getRoomNumber(),
                reservation.getCustomerId(),
                sdf.format(reservation.getCheckInDate()),
                sdf.format(reservation.getCheckOutDate()),
                String.format("%.2f", reservation.getTotalAmount()),
                reservation.getStatus()
            });
        }
    }
    
    private Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }
    
    private Customer findCustomer(int customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }
        return null;
    }
    
    private Reservation findReservation(int reservationId) {
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId() == reservationId) {
                return reservation;
            }
        }
        return null;
    }
    
    private boolean hasActiveReservation(int roomNumber) {
        for (Reservation reservation : reservations) {
            if (reservation.getRoomNumber() == roomNumber && reservation.getStatus().equals("Active")) {
                return true;
            }
        }
        return false;
    }
    
    private boolean hasActiveReservationForCustomer(int customerId) {
        for (Reservation reservation : reservations) {
            if (reservation.getCustomerId() == customerId && reservation.getStatus().equals("Active")) {
                return true;
            }
        }
        return false;
    }
    
    private void clearRoomFields(JTextField roomNumberField, JTextField roomTypeField, JTextField priceField) {
        roomNumberField.setText("");
        roomTypeField.setText("");
        priceField.setText("");
        roomDetailsArea.setText("");
        roomTable.clearSelection();
    }
    
    private void clearCustomerFields(JTextField customerIdField, JTextField nameField, JTextField emailField, JTextField phoneField, JTextField addressField) {
        customerIdField.setText(String.valueOf(getNextCustomerId()));
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");
        customerDetailsArea.setText("");
        customerTable.clearSelection();
    }
    
    private void clearReservationFields(JTextField reservationIdField, JTextField roomNumberField, JTextField customerIdField, JSpinner checkInSpinner, JSpinner checkOutSpinner) {
        reservationIdField.setText(String.valueOf(getNextReservationId()));
        roomNumberField.setText("");
        customerIdField.setText("");
        checkInSpinner.setValue(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        checkOutSpinner.setValue(cal.getTime());
        reservationDetailsArea.setText("");
        reservationTable.clearSelection();
    }
    
    private int getNextCustomerId() {
        int maxId = 0;
        for (Customer customer : customers) {
            if (customer.getCustomerId() > maxId) {
                maxId = customer.getCustomerId();
            }
        }
        return maxId + 1;
    }
    
    private int getNextReservationId() {
        int maxId = 0;
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId() > maxId) {
                maxId = reservation.getReservationId();
            }
        }
        return maxId + 1;
    }
    
    private Customer findCustomerByName(String name) {
        for (Customer customer : customers) {
            if (customer.getName().equalsIgnoreCase(name)) {
                return customer;
            }
        }
        return null;
    }
    
    private List<Reservation> findReservationsByCustomer(int customerId) {
        List<Reservation> result = new java.util.ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getCustomerId() == customerId && reservation.getStatus().equals("Active")) {
                result.add(reservation);
            }
        }
        return result;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new HotelReservationSystem().setVisible(true);
        });
    }
}

