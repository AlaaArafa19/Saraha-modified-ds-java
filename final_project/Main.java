package final_project;

import java.util.*;

// =====================================================================
//  MAIN : Interactive Menu using Scanner (Requirements 1 -> 12)
// =====================================================================
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        SarahaService app = new SarahaService();

        FileStorage storage = new FileStorage("users_data.txt", "saraha_state.txt");
        storage.load(app);

        User currentUser = null;

        while (true) {
            if (currentUser == null) {
                // ===== Menu before login =====
                System.out.println("\n===== Saraha (Main Menu) =====");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");
                String choice = sc.nextLine();

                if (choice.equals("1")) {
                    System.out.print("Enter ID: ");
                    String id = sc.nextLine();
                    System.out.print("Enter Username: ");
                    String username = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();
                    app.register(id, username, password);
                } else if (choice.equals("2")) {
                    System.out.print("Enter ID: ");
                    String id = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();
                    currentUser = app.login(id, password);
                } else if (choice.equals("0")) {
                    System.out.println("Goodbye!");
                    break;
                } else {
                    System.out.println("Invalid choice!");
                }
            } else {
                // ===== Menu after login =====
                System.out.println("\n===== Welcome, " + currentUser.getUsername() + " (ID: " + currentUser.getId() + ") =====");
                System.out.println("1. Send a message");
                System.out.println("2. Undo last sent message");
                System.out.println("3. View sent messages (latest -> oldest)");
                System.out.println("4. View received messages from a specific user");
                System.out.println("5. Add a contact (only if they sent you a message)");
                System.out.println("6. Remove a contact");
                System.out.println("7. Search for a contact");
                System.out.println("8. View all contacts (sorted by message count)");
                System.out.println("9. Add a received message to favorites");
                System.out.println("10. Remove oldest favorite message");
                System.out.println("11. View all favorite messages");
                System.out.println("12. Logout");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");
                String choice = sc.nextLine();

                switch (choice) {
                    case "1": // 4. Send message
                        System.out.print("Enter Receiver ID: ");
                        String receiverId = sc.nextLine();
                        System.out.print("Enter Message Content: ");
                        String content = sc.nextLine();
                        app.sendMessage(currentUser, receiverId, content);
                        break;

                    case "2": // 5. Undo last sent message
                        app.undoLastSentMessage(currentUser);
                        break;

                    case "3": // 8. View sent messages
                        app.viewSentLatestToOldest(currentUser);
                        break;

                    case "4": // 9. View received messages from specific contact
                        System.out.print("Enter Sender ID: ");
                        String senderId = sc.nextLine();
                        currentUser.getInbox().viewReceivedFromContent(senderId);
                        break;

                    case "5": // 2. Add contact
                        System.out.print("Enter Contact ID to add: ");
                        String addId = sc.nextLine();
                        app.addContact(currentUser, addId);
                        break;

                    case "6": // 3. Remove contact
                        System.out.print("Enter Contact ID to remove: ");
                        String removeId = sc.nextLine();
                        currentUser.getContacts().removeContact(removeId);
                        break;

                    case "7": // 6. Search contact
                        System.out.print("Enter Contact ID to search: ");
                        String searchId = sc.nextLine();
                        currentUser.getContacts().searchContact(searchId);
                        break;

                    case "8": // 7. Display sorted contacts
                        currentUser.getContacts().displaySortedContacts();
                        break;

                    case "9": // 10. Add message to favorites
                        System.out.print("Enter Sender ID of the message: ");
                        String favSenderId = sc.nextLine();
                        List<Message> msgs = currentUser.getInbox().viewReceivedFromContent(favSenderId);
                        if (!msgs.isEmpty()) {
                            System.out.println("Select message number to add to favorites (1 to " + msgs.size() + "):");
                            for (int i = 0; i < msgs.size(); i++) {
                                System.out.println((i + 1) + ". " + msgs.get(i));
                            }
                            try {
                                int idx = Integer.parseInt(sc.nextLine()) - 1;
                                if (idx >= 0 && idx < msgs.size()) {
                                    currentUser.getInbox().addTOFavorites(msgs.get(idx));
                                } else {
                                    System.out.println("Invalid message number.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Please enter a valid number.");
                            }
                        }
                        break;

                    case "10": // 11. Remove oldest favorite
                        currentUser.getInbox().removeOldestFavorite();
                        break;

                    case "11": // 12. View all favorites
                        currentUser.getInbox().viewAllFavorites();
                        break;

                    case "12": // Logout
                        System.out.println("Logged out successfully.");
                        currentUser = null;
                        break;

                    case "0": // Exit
                        System.out.println("Goodbye!");
                        storage.save(app);
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }
            }
        }
        sc.close();
    }
}


