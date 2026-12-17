package contacts;

public class MainTest {
    public static void main(String[] args) {
        ContactService service = new ContactService();

        // Test adding contacts

        service.addContact(1, "Alaa", 15);
        service.addContact(2, "Hager", 8);
        service.addContact(3, "Manar", 23);
        service.addContact(4, "Aya", 4);
        
        // Duplicate ID test

        service.addContact(1, "Alaa", 10);
        service.displaySortedContacts();

        // Test searching for contacts

        service.searchContact(2);
        service.searchContact(10);

        // Test removing contacts
        service.removeContact(3);
        service.removeContact(10);
        service.displaySortedContacts();



    }
}
