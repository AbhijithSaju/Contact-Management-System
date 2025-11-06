/**
 * File: CustomHashTable.java
 * It depends on CustomLinkedList and Contact.
 */
public class CustomHashTable {

    // The underlying array. Each element is a "bucket" which
    // is a linked list of contacts.
    private CustomLinkedList[] table;
    private int capacity;

    public CustomHashTable(int capacity) {
        this.capacity = capacity;
        this.table = new CustomLinkedList[capacity];
        // IMPORTANT: Initialize each bucket with an empty linked list.
        // Otherwise, you get NullPointerException when you try to add.
        for (int i = 0; i < capacity; i++) {
            table[i] = new CustomLinkedList();
        }
    }

    /**
     * A simple hash function to map a name (String) to an array index.
     */
    private int hash(String key) {
        int hashCode = key.toLowerCase().hashCode();
        return Math.abs(hashCode % capacity);
    }

    /**
     * Adds a Contact to the hash table.
     *  The contact's name (used as the key).
     *  Contact object (the value).
     */
    public void put(String name, Contact contact) {
        // 1. Get the hash (array index)
        int index = hash(name);
        // 2. Add the contact to the linked list at that index.
        table[index].add(contact);
    }

    /**
     * Retrieves a Contact from the hash table by name.
     * The name (key) to search for.
     * The Contact object if found, null otherwise.
     */
    public Contact get(String name) {
        // 1. Get the hash (array index)
        int index = hash(name);
        // 2. Search the linked list (bucket) at that index.
        return table[index].findByName(name);
    }

    /**
     * Removes a Contact from the hash table by name.
     *  name The name (key) of the contact to remove.
     *  true if successful, false if not found.
     */
    public boolean remove(String name) {
        // 1. Get the hash (array index)
        int index = hash(name);
        // 2. Delete from the linked list (bucket) at that index.
        return table[index].delete(name);
    }
}
