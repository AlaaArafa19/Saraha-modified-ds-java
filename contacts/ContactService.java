package contacts;
import java.util.*;

// =====================================================================
//  PERSON 2 : Contacts & Search/Sort           (requirements 2, 3, 6, 7)
//  Data structures: HashMap (contacts) + List sorted with a Comparator
//
//  Rule of requirement 2 ("add a contact ONLY if he sent me a message"):
//  addContact needs messageCount >= 1  (= at least one message exists).
//  Requirement 3: removing a contact only touches this list; the messages
//  are stored elsewhere (sent messages / inbox), so they are never deleted.
// =====================================================================

class Contact {
    private final String id;
    private final String username;
    private int messageCount;

    public Contact(String id, String username, int messageCount) {
        this.id = id;
        this.username = username;
        this.messageCount = messageCount;
    }

    public String getID() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public void incrementMessageCount() {
        messageCount++;
    }

    public void decrementMessageCount() {
        if (messageCount > 0) {
            messageCount--;
        }
    }

    @Override
    public String toString() {
        return "Contact ID: " + id + ", Username: " + username + ", Message Count: " + messageCount;
    }
}

// Contacts of ONE user
class ContactService {
    // HashMap: search / add / remove by id in O(1)
    private final HashMap<String, Contact> contacts = new HashMap<>();

    // ---- 2. add contact (only if messages exist) ----
    public boolean addContact(String id, String username, int messageCount) {
        if (messageCount < 1 || contacts.containsKey(id)) {
            System.out.println("Invalid operation: no messages sent or contact ID already exists.");
            return false;
        }
        contacts.put(id, new Contact(id, username, messageCount));
        System.out.println("Contact added successfully.");
        return true;
    }

    // ---- 3. remove contact ----
    public boolean removeContact(String id) {
        if (contacts.containsKey(id)) {
            contacts.remove(id);
            System.out.println("Contact removed successfully.");
            return true;
        }
        System.out.println("NOT FOUND");
        return false;
    }

    // ---- 6. search contact ----
    public Contact searchContact(String id) {
        if (contacts.containsKey(id)) {
            System.out.println(contacts.get(id));
            return contacts.get(id);
        }
        System.out.println("NOT FOUND");
        return null;
    }

    // ---- 7. view contacts sorted by number of messages (most first) ----
    public List<Contact> displaySortedContacts() {
        List<Contact> list = new ArrayList<>(contacts.values());
        if (list.isEmpty()) {
            System.out.println("No contacts to display.");
            return list;
        }
        list.sort((a, b) -> Integer.compare(b.getMessageCount(), a.getMessageCount()));
        for (Contact c : list) {
            System.out.println(c);
        }
        return list;
    }

    // Keep the count up to date when a message is sent / undone
    public void increaseMessageCount(String id) {
        Contact c = contacts.get(id);
        if (c != null) {
            c.incrementMessageCount();
        }
    }

    public void decreaseMessageCount(String id) {
        Contact c = contacts.get(id);
        if (c != null) {
            c.decrementMessageCount();
        }
    }
}