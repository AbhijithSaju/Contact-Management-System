import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * File: ContactManager.java
 * This is the "engine" or "backend" logic. As a public class,
 * It manages the data structures and file persistence.
 */
public class ContactManager {

    private CustomLinkedList allContacts; // Primary data store
    private CustomHashTable nameIndex;  // Fast search index by name
    private String filename;              // File to save/load from

    public ContactManager(String filename) {
        this.filename = filename;
        this.allContacts = new CustomLinkedList();
        // Use a prime number for hash table capacity, e.g., 101
        // This helps distribute keys more evenly.
        this.nameIndex = new CustomHashTable(101);

        // Load contacts from file on startup
        try {
            loadContactsFromFile();
        } catch (IOException e) {
            System.err.println("Warning: Could not load contacts file. A new file will be created on save. Error: " + e.getMessage());
        }
    }

    /**
     * Adds a new contact.
     * Validates input and ensures no contact with the same name exists.
     * throws IllegalArgumentException if input is invalid or name is a duplicate.
     */
    public boolean addContact(String name, String phone, String email, String address, String group) throws IllegalArgumentException {
        // Check for duplicates using the fast hash table
        if (nameIndex.get(name) != null) {
            throw new IllegalArgumentException("A contact with this name already exists.");
        }
        
        // Create the new contact object (this also validates name/phone)
        Contact newContact = new Contact(name, phone, email, address, group);
        
        // Add to *both* data structures
        allContacts.add(newContact);
        nameIndex.put(name, newContact);
        return true;
    }

    /**
     * Deletes a contact by name.
     * Must remove from both data structures.
     * @param name The name of the contact to delete.
     * @return true if successful, false if not found.
     */
    public boolean deleteContact(String name) {
        // Must remove from both
        boolean removedFromList = allContacts.delete(name);
        boolean removedFromIndex = nameIndex.remove(name);
        return removedFromList && removedFromIndex;
    }

    /**
     * Updates an existing contact.
     * This is complex: it must remove the old entry from the index
     * (if the name changed) and add a new one.
     * @param oldName The original name of the contact to find.
     * @param newName The new name.
     * @param newPhone The new phone.
     * @param newEmail The new email.
     * @param newAddress The new address.
     * @param newGroup The new group.
     * @return true if successful, false if not found.
     * @throws IllegalArgumentException if new name is a duplicate.
     */
    public boolean updateContact(String oldName, String newName, String newPhone, String newEmail, String newAddress, String newGroup) 
            throws IllegalArgumentException {
        
        // Find the original contact object using the fast index
        Contact contactToUpdate = nameIndex.get(oldName);
        if (contactToUpdate == null) {
            return false; // Not found
        }

        // If name is changing, check for new duplicate and update index
        if (!oldName.equalsIgnoreCase(newName)) {
            // Check if the *new* name is already taken
            if (nameIndex.get(newName) != null) {
                throw new IllegalArgumentException("Another contact already has the new name.");
            }
            // Update the index: remove old, add new
            nameIndex.remove(oldName);
            nameIndex.put(newName, contactToUpdate);
        }

        // Update the fields in the actual object.
        contactToUpdate.setName(newName);
        contactToUpdate.setPhone(newPhone);
        contactToUpdate.setEmail(newEmail);
        contactToUpdate.setAddress(newAddress);
        contactToUpdate.setGroup(newGroup);

        return true;
    }

    /**
     * Fast search by name using the Hash Table. (O(1) average)
     * @param name Name to search for.
     * @return The Contact, or null if not found.
     */
    public Contact searchByName(String name) {
        return nameIndex.get(name);
    }

    /**
     * Slower, linear search by phone number using the Linked List. (O(n))
     * Phone number to search for.
     *  The Contact, or null if not found.
     */
    public Contact searchByPhone(String phone) {
        return allContacts.findByPhone(phone);
    }

    /**
     * NEW: Slower, linear search by group name using the Linked List. (O(n))
     * @param group Group name to search for (case-insensitive).
     * @return An array of matching Contacts, or an empty array if none found.
     */
    public Contact[] searchByGroup(String group) {
        // Using a temporary CustomLinkedList is easiest with the current code.
        CustomLinkedList foundList = new CustomLinkedList();
        Contact[] all = allContacts.toArray(); // Get all contacts

        for (Contact contact : all) {
            // Case-insensitive comparison
            if (contact.getGroup().equalsIgnoreCase(group)) {
                foundList.add(contact); // Add matching contacts
            }
        }
        
        return foundList.toArray(); // Convert the list of found contacts to an array
    }

    /**
     * Returns an array of all contacts, in their current order.
     * @return Array of Contact objects.
     */
    public Contact[] getAllContactsAsArray() {
        return allContacts.toArray();
    }

    /**
     * Returns an array of all contacts, sorted alphabetically by name.
     * This uses the Merge Sort algorithm implemented from scratch.
     * @return A new array of sorted Contact objects.
     */
    public Contact[] getSortedContactsAsArray() {
        // 1. Get the contacts as an array
        Contact[] contacts = allContacts.toArray();
        // 2. Sort the array
        if (contacts.length > 1) {
            mergeSort(contacts, 0, contacts.length - 1);
        }
        // 3. Return the sorted array
        return contacts;
    }

    // --- Merge Sort Algorithm (Recursive) ---

    /**
     * The main recursive Merge Sort function.
     * @param arr The array to sort.
     * @param l Left index (start).
     * @param r Right index (end).
     */
    private void mergeSort(Contact[] arr, int l, int r) {
        if (l < r) {
            int m = (l + r) / 2;
            mergeSort(arr, l, m);
            mergeSort(arr, m + 1, r);
            merge(arr, l, m, r);
        }
    }

    private void merge(Contact[] arr, int l, int m, int r) {
        int n1 = m - l + 1;
        int n2 = r - m;

        Contact L[] = new Contact[n1];
        Contact R[] = new Contact[n2];

        for (int i = 0; i < n1; ++i)
            L[i] = arr[l + i];
        for (int j = 0; j < n2; ++j)
            R[j] = arr[m + 1 + j];

        int i = 0, j = 0;
        int k = l;
        while (i < n1 && j < n2) {
            if (L[i].getName().compareToIgnoreCase(R[j].getName()) <= 0) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < n1) {
            arr[k] = L[i];
            i++;
            k++;
        }

        while (j < n2) {
            arr[k] = R[j];
            j++;
            k++;
        }
    }

    // --- File Persistence Methods ---

    /**
     * Loads contacts from the text file on startup.
     * Uses a comma-separated format.
     */
    public void loadContactsFromFile() throws IOException {
        File file = new File(filename);
        if (!file.exists()) {
            return; // No file to load, start fresh.
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                
                if (parts.length == 4 || parts.length == 5) {
                    try {
                        String name = parts[0].equals("NULL_FIELD") ? "" : parts[0];
                        String phone = parts[1].equals("NULL_FIELD") ? "" : parts[1];
                        String email = parts[2].equals("NULL_FIELD") ? "" : parts[2];
                        String address = parts[3].equals("NULL_FIELD") ? "" : parts[3];
                        
                        String group = "Other";
                        if (parts.length == 5 && parts[4] != null && !parts[4].equals("NULL_FIELD") && !parts[4].isEmpty()) {
                            group = parts[4];
                        }
                        
                        if (!name.isEmpty() && !phone.isEmpty() && nameIndex.get(name) == null) {
                             Contact newContact = new Contact(name, phone, email, address, group);
                             allContacts.add(newContact);
                             nameIndex.put(name, newContact);
                        } else if (nameIndex.get(name) != null) {
                            System.err.println("Skipping duplicate contact from file: " + name);
                        }
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid contact from file: " + e.getMessage());
                    }
                } else {
                    System.err.println("Skipping malformed line in contacts file: " + line);
                }
            }
        }
    }

    /**
     * Saves all contacts to the file.
     * Uses a comma-separated format.
     */
    public void saveContactsToFile() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            Contact[] contacts = allContacts.toArray();
            for (Contact contact : contacts) {
                String name = contact.getName();
                String phone = contact.getPhone();
                String email = (contact.getEmail() == null || contact.getEmail().isEmpty()) ? "NULL_FIELD" : contact.getEmail();
                String address = (contact.getAddress() == null || contact.getAddress().isEmpty()) ? "NULL_FIELD" : contact.getAddress();
                String group = (contact.getGroup() == null || contact.getGroup().isEmpty()) ? "Other" : contact.getGroup();

                writer.println(name + "," + phone + "," + email + "," + address + "," + group);
            }
        }
    }
}
