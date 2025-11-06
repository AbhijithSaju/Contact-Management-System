/**
 * File: CustomLinkedList.java
 * A public, reusable (but not generic) implementation of a singly LinkedList.
 */
public class CustomLinkedList {

    /**
     * Inner class representing a node in the linked list.
     */
    private class Node {
        Contact data;
        Node next;

        Node(Contact data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head; // The starting point of the list
    private int size;  // Keeps track of the number of contacts

    public CustomLinkedList() {
        this.head = null;
        this.size = 0;
    }

    /**
     * Adds a new Contact to the end of the list.
     * @param contact The Contact to add.
     */
    public void add(Contact contact) {
        Node newNode = new Node(contact);
        if (head == null) {
            // List is empty, make this the head
            head = newNode;
        } else {
            // List is not empty, traverse to the end
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            // Add the new node at the end
            current.next = newNode;
        }
        size++; // Increment the size
    }

    /**
     * Deletes a Contact from the list based on their name.
     * @param name The name of the contact to delete.
     * @return true if deletion was successful, false otherwise.
     */
    public boolean delete(String name) {
        if (head == null) {
            return false; // List is empty
        }

        // Check if the head node is the one to delete
        if (head.data.getName().equalsIgnoreCase(name)) {
            head = head.next; // The new head is the next node
            size--;
            return true;
        }

        // Traverse the list to find the node *before* the one to delete
        Node current = head;
        Node previous = null;
        while (current != null && !current.data.getName().equalsIgnoreCase(name)) {
            previous = current;
            current = current.next;
        }

        if (current == null) {
            return false; // Contact not found
        }

        // Found it. Link the previous node to the node *after* the current one.
        previous.next = current.next;
        size--;
        return true;
    }

    /**
     * Finds a contact by name (case-insensitive).
     * @param name The name to search for.
     * @return The Contact object if found, null otherwise.
     */
    public Contact findByName(String name) {
        Node current = head;
        while (current != null) {
            if (current.data.getName().equalsIgnoreCase(name)) {
                return current.data; // Found it
            }
            current = current.next;
        }
        return null; // Not found
    }

    /**
     * Finds a contact by phone number.
     * @param phone The phone number to search for.
     * @return The Contact object if found, null otherwise.
     */
    public Contact findByPhone(String phone) {
        Node current = head;
        while (current != null) {
            // --- CHANGED to equalsIgnoreCase for case-insensitive search ---
            if (current.data.getPhone().equalsIgnoreCase(phone)) {
                return current.data; // Found it
            }
            current = current.next;
        }
        return null; // Not found
    }

    /**
     * Converts the linked list into a standard array.
     * This is useful for sorting and for populating the GUI list.
     * @return An array of Contact objects.
     */
    public Contact[] toArray() {
        Contact[] array = new Contact[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            array[index++] = current.data;
            current = current.next;
        }
        return array;
    }

    /**
     * Gets the current number of contacts in the list.
     * @return The size of the list.
     */
    public int getSize() {
        return size;
    }
}

