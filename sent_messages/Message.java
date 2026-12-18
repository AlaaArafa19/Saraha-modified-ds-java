package sent_messages;

import java.util.*;

// =====================================================================
//  PERSON 1 : Users & Sent Messages            (requirements 1, 4, 5, 8)
//  Data structures: HashMap (users) + Stack/Deque (sent messages)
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

class User {
    private final String id;
    private final String username;
    private final String password;
    // Deque used as a stack: push = newest at the front, poll = undo last, iteration = latest -> oldest
    private final Deque<Message> sentMessages = new ArrayDeque<>();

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

    public void addSentMessage(Message msg) {
        sentMessages.push(msg);
    }

    public Message removeLastSentMessage() {
        return sentMessages.poll(); // null if empty
    }

    public List<Message> getSentLatestToOldest() {
        return new ArrayList<>(sentMessages);
    }

    @Override
    public String toString() {
        return "User{id='" + id + "', username='" + username + "'}";
    }
}

class SentService {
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
}