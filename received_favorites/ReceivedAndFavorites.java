package received_favorites;

import java.util.*;

// =====================================================================
//  PERSON 3 : Received & Favorites             (requirements 9, 10, 11, 12)
//  Data structures: Map + List (received messages), Queue FIFO (favorites)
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
}