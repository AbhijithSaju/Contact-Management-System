import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException; // Import IOException

/**
 * File: ContactManagementGUI.java
 * This is the main application class.
 * It builds the Java Swing GUI and contains the main() method.
 */
public class ContactManagementGUI extends JFrame {

    private final ContactManager manager;

    // GUI Components
    private final JList<Contact> contactJList;
    private final DefaultListModel<Contact> listModel;
    private final JButton addButton, updateButton, deleteButton;
    private final JButton searchNameButton, searchPhoneButton, searchGroupButton, viewAllButton, sortButton;
    private final JButton clearFormButton;
    private final JTextField nameField, phoneField, emailField, addressField, searchField;
    private final JComboBox<String> groupComboBox;

    public ContactManagementGUI() {
        // Providing a filename to the ContactManager
        this.manager = new ContactManager("contacts.csv");
        
        // --- Basic Frame Setup ---
        setTitle("Contact Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10)); // Gaps between components

        // --- Center Panel: Contact List ---
        listModel = new DefaultListModel<>();
        contactJList = new JList<>(listModel);
        contactJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactJList.setFont(new Font("Monospaced", Font.PLAIN, 14));
        // Add a selection listener to auto-fill form
        contactJList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    Contact selected = contactJList.getSelectedValue();
                    if (selected != null) {
                        populateForm(selected);
                    }
                }
            }
        });

        JScrollPane listScrollPane = new JScrollPane(contactJList);
        listScrollPane.setBorder(BorderFactory.createTitledBorder("Contacts"));
        add(listScrollPane, BorderLayout.CENTER);


        // --- North Panel: Search ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search & View"));
        
        searchField = new JTextField(20);
        searchNameButton = new JButton("Search by Name");
        searchPhoneButton = new JButton("Search by Phone");
        searchGroupButton = new JButton("Search by Group"); // NEW: Added button
        viewAllButton = new JButton("View All");
        sortButton = new JButton("Sort A-Z");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchNameButton);
        searchPanel.add(searchPhoneButton);
        searchPanel.add(searchGroupButton); // NEW: Added button to panel
        searchPanel.add(viewAllButton);
        searchPanel.add(sortButton);
        add(searchPanel, BorderLayout.NORTH);


        // --- South Panel: Form and Action Buttons ---
        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        southPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5)); // 5 rows, 2 cols
        formPanel.setBorder(BorderFactory.createTitledBorder("Contact Details"));
        
        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        addressField = new JTextField();
        String[] groups = {"Family", "Friends", "Work", "Other"};
        groupComboBox = new JComboBox<>(groups);
        
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Group:")); 
        formPanel.add(groupComboBox);         
        
        southPanel.add(formPanel, BorderLayout.CENTER);

        // Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearFormButton = new JButton("Clear Form"); // NEW: Added button
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearFormButton); // NEW: Added button to panel
        
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // --- Add Action Listeners ---
        addListeners();
        
        // --- Load initial data and Finalize ---
        refreshContactList(manager.getAllContactsAsArray()); // Load data on start
        setLocationRelativeTo(null); // Center on screen
    }

    /**
     * Helper method to attach all event listeners to buttons.
     */
    private void addListeners() {
        
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddContact();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUpdateContact();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDeleteContact();
            }
        });

        searchNameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearchName();
            }
        });

        searchPhoneButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearchPhone();
            }
        });

        // NEW: Listener for Search by Group
        searchGroupButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearchGroup();
            }
        });

        viewAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshContactList(manager.getAllContactsAsArray());
            }
        });

        sortButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshContactList(manager.getSortedContactsAsArray());
            }
        });

        // NEW: Listener for Clear Form
        clearFormButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
    }

    // --- Action Handler Methods ---

    private void handleAddContact() {
        try {
            String name = nameField.getText();
            String phone = phoneField.getText();
            String email = emailField.getText();
            String address = addressField.getText();
            String group = (String) groupComboBox.getSelectedItem();

            manager.addContact(name, phone, email, address, group); 
            
            refreshContactList(manager.getAllContactsAsArray());
            clearForm();
            
			try {
				manager.saveContactsToFile();
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(this, "Failed to save contacts to file: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
			}
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateContact() {
        Contact selectedContact = contactJList.getSelectedValue();
        if (selectedContact == null) {
            JOptionPane.showMessageDialog(this, "Please select a contact to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String oldName = selectedContact.getName();
            String newName = nameField.getText();
            String newPhone = phoneField.getText();
            String newEmail = emailField.getText();
            String newAddress = addressField.getText();
            String newGroup = (String) groupComboBox.getSelectedItem();

            manager.updateContact(oldName, newName, newPhone, newEmail, newAddress, newGroup); 
            
            refreshContactList(manager.getAllContactsAsArray());
            clearForm();
            
			try {
				manager.saveContactsToFile();
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(this, "Failed to save contacts to file: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
			}
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteContact() {
        Contact selectedContact = contactJList.getSelectedValue();
        if (selectedContact == null) {
            JOptionPane.showMessageDialog(this, "Please select a contact to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete " + selectedContact.getName() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            manager.deleteContact(selectedContact.getName());
            refreshContactList(manager.getAllContactsAsArray());
            clearForm();
            
			try {
				manager.saveContactsToFile();
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(this, "Failed to save contacts to file: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
			}
        }
    }

    private void handleSearchName() {
        String name = searchField.getText();
        if (name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a name to search.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Contact found = manager.searchByName(name);
        listModel.clear();
        if (found != null) {
            listModel.addElement(found);
        } else {
            JOptionPane.showMessageDialog(this, "No contact found with that name.", "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleSearchPhone() {
        String phone = searchField.getText();
        if (phone.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a phone number to search.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Contact found = manager.searchByPhone(phone);
        listModel.clear();
        if (found != null) {
            listModel.addElement(found);
        } else {
            JOptionPane.showMessageDialog(this, "No contact found with that phone number.", "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // NEW: Handler for Search by Group
    private void handleSearchGroup() {
        String group = searchField.getText();
        if (group.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a group to search.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Contact[] found = manager.searchByGroup(group); // New manager method
        
        if (found != null && found.length > 0) {
            refreshContactList(found); // Use existing method to show results
        } else {
            listModel.clear(); // Clear list if no results
            JOptionPane.showMessageDialog(this, "No contacts found in that group.", "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // --- GUI Helper Methods ---

    // Repopulates the JList with a fresh array of contacts.

    private void refreshContactList(Contact[] contacts) {
        listModel.clear();
        if (contacts != null) {
            for (Contact contact : contacts) {
                listModel.addElement(contact);
            }
        }
    }

    // Clears all text fields in the form and the search bar.
    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        groupComboBox.setSelectedItem("Other");
        contactJList.clearSelection();
        searchField.setText(""); 
    }

    // Fills the form fields with the data from a selected contact.
    private void populateForm(Contact contact) {
        nameField.setText(contact.getName());
        phoneField.setText(contact.getPhone());
        emailField.setText(contact.getEmail());
        addressField.setText(contact.getAddress());
        groupComboBox.setSelectedItem(contact.getGroup()); // Set combo box
    }

    // Main method to run the application.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ContactManagementGUI().setVisible(true);
            }
        });
    }
}

