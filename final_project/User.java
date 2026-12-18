package final_project;
import java.util.*;

// =====================================================================
//  SARAHA (Modified Version) : the three parts merged in ONE file
//
//  PERSON 1 : Users & Sent Messages        (requirements 1, 4, 5, 8)
//  PERSON 2 : Contacts & Search/Sort       (requirements 2, 3, 6, 7)
//  PERSON 3 : Received & Favorites         (requirements 9, 10, 11, 12)
//
//  Each part below is the same code as in its own file. The only additions
//  made when merging are the lines marked   // [integration]
// =====================================================================


// =====================================================================
//  SHARED : Message  (Person 1 and Person 3 both had it, merged into one)
// =====================================================================
class Message {
    private final String senderId;
    private final String receiverId;
    private final String content;

    public Message(String senderId, String receiverId, String content) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "[" + senderId + " -> " + receiverId + "]: " + content;
    }
}


// =====================================================================
//  PERSON 2 : Contacts & Search/Sort           (requirements 2, 3, 6, 7)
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
    
    public Collection<Contact> getAllContacts()
    {
        return contacts.values();
   }

    public void loadContactDirect(String id, String username, int messageCount)
    {
        contacts.put(id, new Contact(id, username, messageCount));
    }
}


// =====================================================================
//  PERSON 3 : Received & Favorites             (requirements 9, 10, 11, 12)
// =====================================================================

// Inbox + favorites of ONE user
class ReceivedAndFavorites {
    // senderId -> messages received from that sender
    private final Map<String, List<Message>> receivedMessages = new HashMap<>();
    // Queue (FIFO): the first favorite added is the oldest, so poll() removes it
    private final Queue<Message> favorites = new LinkedList<>();

    public void addReceivedMessage(Message msg) {
        receivedMessages.computeIfAbsent(msg.getSenderId(), k -> new ArrayList<>()).add(msg);
    }

    // ---- 9. view the received messages from a specific contact ----
    public List<Message> viewReceivedFromContent(String senderId) {
        List<Message> list = new ArrayList<>(receivedMessages.getOrDefault(senderId, new ArrayList<>()));
        if (list.isEmpty()) {
            System.out.println("No messages from " + senderId + ".");
            return list;
        }
        for (Message m : list) {
            System.out.println(m);
        }
        return list;
    }

    // ---- 10. put a message in favorites ----
    public boolean addTOFavorites(Message msg) {
        if (msg == null) {
            System.out.println("Nothing to add.");
            return false;
        }
        if (favorites.contains(msg)) {
            System.out.println("Already in favorites.");
            return false;
        }
        favorites.add(msg);
        System.out.println("Added to favorites: " + msg);
        return true;
    }

    // ---- 11. remove the oldest message from favorites ----
    public Message removeOldestFavorite() {
        Message oldest = favorites.poll();
        if (oldest == null) {
            System.out.println("No favorites to remove.");
            return null;
        }
        System.out.println("Removed oldest favorite: " + oldest);
        return oldest;
    }

    // ---- 12. view all favorite messages ----
    public List<Message> viewAllFavorites() {
        List<Message> list = new ArrayList<>(favorites);
        if (list.isEmpty()) {
            System.out.println("No favorites.");
            return list;
        }
        for (Message m : list) {
            System.out.println(m);
        }
        return list;
    }

    // [integration] used by SarahaService: how many messages did this sender send me?
    public int countReceivedFrom(String senderId) {
        return receivedMessages.getOrDefault(senderId, new ArrayList<>()).size();
    }

    // [integration] used by "undo": the message disappears from the inbox and the favorites
    public void removeReceivedMessage(Message msg) {
        List<Message> fromSender = receivedMessages.get(msg.getSenderId());
        if (fromSender != null) {
            fromSender.remove(msg);
        }
        favorites.remove(msg);
    }

    public List<Message> getAllReceivedMessages() {
    List<Message> all = new ArrayList<>();
    for (List<Message> list : receivedMessages.values()) {
        all.addAll(list);
    }
    return all;
}
}


// =====================================================================
//  PERSON 1 : Users & Sent Messages            (requirements 1, 4, 5, 8)
// =====================================================================
class User {
    private final String id;
    private final String username;
    private final String password;
    // Deque used as a stack: push = newest at the front, poll = undo last, iteration = latest -> oldest
    private final Deque<Message> sentMessages = new ArrayDeque<>();

    // [integration] every user owns his contacts (Person 2) and his inbox + favorites (Person 3)
    private final ContactService contacts = new ContactService();
    private final ReceivedAndFavorites inbox = new ReceivedAndFavorites();

    public User(String id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public String getPasswordForSave()
    {
        return password;
    }

    public void addSentMessage(Message msg) {
        sentMessages.push(msg);
    }

    public Message removeLastSentMessage() {
        return sentMessages.poll(); // null if empty
    }

    public List<Message> getSentLatestToOldest() {
        return new ArrayList<>(sentMessages);
    }

    // [integration]
    public ContactService getContacts() {
        return contacts;
    }

    // [integration]
    public ReceivedAndFavorites getInbox() {
        return inbox;
    }

    // [integration] how many messages did I send to this user?
    public int countSentTo(String receiverId) {
        int count = 0;
        for (Message m : sentMessages) {
            if (m.getReceiverId().equals(receiverId)) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String toString() {
        return "User{id='" + id + "', username='" + username + "'}";
    }
}

// Person 1's SentService (called SarahaService after the merge)
class SarahaService {
    // HashMap: find a user by id in O(1)
    private final Map<String, User> users = new HashMap<>();

    // ---- 1. register / login ----
    public boolean register(String id, String username, String password) {
        if (users.containsKey(id)) {
            System.out.println("ID already exists!");
            return false;
        }
        users.put(id, new User(id, username, password));
        System.out.println("Registered successfully! Your ID is: " + id);
        return true;
    }

    public User login(String id, String password) {
        User user = users.get(id);
        if (user == null || !user.checkPassword(password)) {
            System.out.println("Invalid ID or password!");
            return null;
        }
        System.out.println("Logged in successfully as: " + user.getUsername());
        return user;
    }

    // ---- 4. send message ----
    public boolean sendMessage(User sender, String receiverId, String content) {
        User receiver = users.get(receiverId);
        if (receiver == null) {
            System.out.println("Receiver not found!");
            return false;
        }
        if (receiver == sender) {
            System.out.println("You can't send a message to yourself!");
            return false;
        }
        if (content == null || content.isBlank()) {
            System.out.println("The message can't be empty!");
            return false;
        }
        Message msg = new Message(sender.getId(), receiverId, content);
        sender.addSentMessage(msg);
        receiver.getInbox().addReceivedMessage(msg);                 // [integration] Person 3: deliver to the receiver's inbox
        sender.getContacts().increaseMessageCount(receiverId);       // [integration] Person 2: keep the contacts' counts up to date
        receiver.getContacts().increaseMessageCount(sender.getId()); // [integration] Person 2
        System.out.println("Message sent to " + receiverId + ".");
        return true;
    }

    // ---- 5. undo last sent message ----
    public Message undoLastSentMessage(User sender) {
        Message msg = sender.removeLastSentMessage();
        if (msg == null) {
            System.out.println("No sent messages to undo.");
            return null;
        }
        User receiver = users.get(msg.getReceiverId());
        receiver.getInbox().removeReceivedMessage(msg);                    // [integration] Person 3: remove it from the receiver too
        sender.getContacts().decreaseMessageCount(msg.getReceiverId());    // [integration] Person 2
        receiver.getContacts().decreaseMessageCount(sender.getId());       // [integration] Person 2
        System.out.println("Undone: " + msg);
        return msg;
    }

    // ---- 8. view all sent messages: latest -> oldest ----
    public List<Message> viewSentLatestToOldest(User sender) {
        List<Message> list = sender.getSentLatestToOldest();
        if (list.isEmpty()) {
            System.out.println("No sent messages.");
            return list;
        }
        for (Message m : list) {
            System.out.println(m);
        }
        return list;
    }

    // [integration] Requirement 2: add a contact ONLY if he sent me a message
    public boolean addContact(User owner, String contactId) {
        User other = users.get(contactId);
        int receivedFromHim = owner.getInbox().countReceivedFrom(contactId);
        if (other == null || receivedFromHim == 0) {
            System.out.println("Invalid operation: this user did not send you a message (or does not exist).");
            return false;
        }
        int messagesBetweenUs = owner.countSentTo(contactId) + receivedFromHim;
        return owner.getContacts().addContact(other.getId(), other.getUsername(), messagesBetweenUs);
    }

    public Map<String, User> getUsersMap()
    {
        return users;
    }
}
