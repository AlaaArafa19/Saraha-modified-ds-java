package sent_messages;

// ===== Main test of PERSON 1: Users & Sent Messages =====
public class MainTest {
    public static void main(String[] args) {
        SentService app = new SentService();

        System.out.println("===== 1. Register / Login =====");
        app.register("1", "Alaa", "123");
        app.register("2", "Manar", "789");
        app.register("3", "Aya", "456");
        app.register("1", "Other", "000");   // duplicate ID
        app.login("1", "000");               // wrong password
        app.login("99", "123");              // unknown ID
        User alaa = app.login("1", "123");

        System.out.println("\n===== 4. Send message =====");
        app.sendMessage(alaa, "2", "Hello Manar!");
        app.sendMessage(alaa, "2", "How are you?");
        app.sendMessage(alaa, "3", "Hi Aya");
        app.sendMessage(alaa, "99", "Anyone?");   // unknown receiver
        app.sendMessage(alaa, "2", "   ");        // empty message
        app.sendMessage(alaa, "1", "Hi me");      // to herself

        System.out.println("\n===== 8. Sent messages (latest -> oldest) =====");
        app.viewSentLatestToOldest(alaa);

        System.out.println("\n===== 5. Undo last sent message =====");
        app.undoLastSentMessage(alaa);
        app.viewSentLatestToOldest(alaa);
        app.undoLastSentMessage(alaa);
        app.undoLastSentMessage(alaa);
        app.undoLastSentMessage(alaa);       // nothing left
        app.viewSentLatestToOldest(alaa);
    }
}