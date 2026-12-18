package received_favorites;

//import java.util.*;

// ===== Main test of PERSON 3: Received & Favorites =====
public class MainTest {
    public static void main(String[] args) {
        ReceivedAndFavorites rf = new ReceivedAndFavorites();

        Message m1 = new Message("u1", "me", "hello doctor");
        Message m2 = new Message("u1", "me", "another message from u1");
        Message m3 = new Message("u2", "me", "message from u2");

        rf.addReceivedMessage(m1);
        rf.addReceivedMessage(m2);
        rf.addReceivedMessage(m3);

        System.out.println("===== 9. Received messages from a specific contact =====");
        System.out.println("--- from u1 ---");
        rf.viewReceivedFromContent("u1");
        System.out.println("--- from u2 ---");
        rf.viewReceivedFromContent("u2");
        System.out.println("--- from u9 (nobody) ---");
        rf.viewReceivedFromContent("u9");

        System.out.println("\n===== 10. Put in favorites =====");
        rf.addTOFavorites(m1);
        rf.addTOFavorites(m3);
        rf.addTOFavorites(m1);      // duplicate
        rf.addTOFavorites(null);

        System.out.println("\n===== 12. View all favorites =====");
        rf.viewAllFavorites();

        System.out.println("\n===== 11. Remove the oldest favorite =====");
        rf.removeOldestFavorite();
        rf.viewAllFavorites();
        rf.removeOldestFavorite();
        rf.removeOldestFavorite();  // nothing left
        rf.viewAllFavorites();
    }
}