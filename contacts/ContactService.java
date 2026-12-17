//package DS.Saraha-modified-ds-java.contacts;
import java.util.*;

public class ContactService {
    private HashMap<Integer, Contact> contacts;

    public ContactService()
    {
        this.contacts = new HashMap<>();
    }

    public void addContact (int id, String username, int messageCount)
    {
        if ( messageCount < 1 || contacts.containsKey(id))
        {
            System.out.println("Invalid operation: no messages sent or contact ID already exists.");
        }  else {
            Contact newContact = new Contact(id, username, messageCount);
            contacts.put(id, newContact);
            System.out.println("Contact added successfully.");
        }
    }
    
    public void removeContact(int id)
    {
        if (contacts.containsKey(id))
        {
            contacts.remove(id);
            System.out.println("Contact removed successfully.");
        } else {
            System.out.println("NOT FOUND");
        }
    }

    public void searchContact(int id)
    {
        if (contacts.containsKey(id))
        {
            System.out.println(contacts.get(id));
        } else {
            System.out.println("NOT FOUND");
        }
    }

    public void displaySortedContacts()
    {
        if (contacts.isEmpty())
        {
            System.out.println("No contacts to display.");
            return;
        }

        ArrayList<Contact> list = new ArrayList<>(contacts.values());
        list.sort((a, b) -> b.getMessageCount() - a.getMessageCount());
        
        for (Contact c : list)
        {
            System.out.println(c);
        }
    }













}
