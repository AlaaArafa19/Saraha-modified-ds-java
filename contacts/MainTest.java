package contacts;

// ===== Main test of PERSON 2: Contacts & Search/Sort =====
public class MainTest {
    public static void main(String[] args) {
        ContactService contacts = new ContactService();

        System.out.println("===== 7. Sorted contacts (no contacts yet) =====");
        contacts.displaySortedContacts();

        System.out.println("\n===== 2. Add contact =====");
        contacts.addContact("1", "Alaa", 15);
        contacts.addContact("2", "Hager", 8);
        contacts.addContact("3", "Manar", 23);
        contacts.addContact("4", "Aya", 4);
        contacts.addContact("5", "Sara", 0);      // no messages -> invalid
        contacts.addContact("1", "Alaa", 10);     // duplicate ID -> invalid

        System.out.println("\n===== 7. Contacts sorted by number of messages =====");
        contacts.displaySortedContacts();

        System.out.println("\n===== 6. Search contact =====");
        contacts.searchContact("2");
        contacts.searchContact("10");             // NOT FOUND

        System.out.println("\n===== 3. Remove contact =====");
        contacts.removeContact("3");
        contacts.removeContact("10");             // NOT FOUND
        contacts.displaySortedContacts();

        System.out.println("\n===== Message counts change the order =====");
        contacts.increaseMessageCount("4");
        contacts.increaseMessageCount("4");
        contacts.increaseMessageCount("4");
        contacts.increaseMessageCount("4");
        contacts.increaseMessageCount("4");
        contacts.increaseMessageCount("4");
        contacts.increaseMessageCount("4");
        contacts.increaseMessageCount("4");       // Aya: 4 -> 12
        contacts.decreaseMessageCount("1");       // Alaa: 15 -> 14
        contacts.displaySortedContacts();
    }
}