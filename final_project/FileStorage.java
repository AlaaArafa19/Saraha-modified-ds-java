package final_project;

import java.io.*;
import java.util.*;

// =====================================================================
//  STORAGE : Read once at startup, save once at exit
// =====================================================================
class FileStorage {
    private final String usersFile;
    private final String stateFile;

    public FileStorage(String usersFile, String stateFile) {
        this.usersFile = usersFile;
        this.stateFile = stateFile;
    }

    // Escape special characters so pipes '|' or newlines don't break a line
    private static String escape(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("|", "\\|")
                   .replace("\n", "\\n")
                   .replace("\r", "");
    }

    // Split a line by unescaped '|'
    private static List<String> split(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (escaped) {
                current.append(ch == 'n' ? '\n' : ch);
                escaped = false;
            } else if (ch == '\\') {
                escaped = true;
            } else if (ch == '|') {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        parts.add(current.toString());
        return parts;
    }

    // Read all data once when the program starts
    public void load(SarahaService service) {
        File uFile = new File(usersFile);
        File sFile = new File(stateFile);
        if (!uFile.exists() && !sFile.exists()) {
            return;
        }

        Map<String, User> users = service.getUsersMap();
        users.clear();
        Map<String, List<Message>> userMessages = new HashMap<>();

        try {
            if (uFile.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(uFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.isBlank()) continue;
                        List<String> p = split(line);
                        // Format: USER|id|username|password
                        if (p.size() >= 4 && p.get(0).equals("USER")) {
                            String id = p.get(1);
                            users.put(id, new User(id, p.get(2), p.get(3)));
                            userMessages.put(id, new ArrayList<>());
                        }
                    }
                }
            }

            if (sFile.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(sFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.isBlank()) continue;
                        List<String> p = split(line);
                        String type = p.get(0);
                        User owner = p.size() >= 2 ? users.get(p.get(1)) : null;
                        if (owner == null) continue;

                        switch (type) {
                            case "SENT":
                                if (p.size() >= 5) {
                                    Message m = new Message(p.get(2), p.get(3), p.get(4));
                                    owner.addSentMessage(m);
                                    userMessages.get(owner.getId()).add(m);
                                }
                                break;
                            case "CONTACT":
                                if (p.size() >= 5) {
                                    int count = Integer.parseInt(p.get(4));
                                    owner.getContacts().loadContactDirect(p.get(2), p.get(3), count);
                                }
                                break;
                            case "RECV":
                                if (p.size() >= 5) {
                                    Message m = new Message(p.get(2), p.get(3), p.get(4));
                                    owner.getInbox().addReceivedMessage(m);
                                    userMessages.get(owner.getId()).add(m);
                                }
                                break;
                            case "FAV":
                                if (p.size() >= 5) {
                                    Message favMsg = findMessage(userMessages.get(owner.getId()), p.get(2), p.get(3), p.get(4));
                                    if (favMsg == null) {
                                        favMsg = new Message(p.get(2), p.get(3), p.get(4));
                                    }
                                    owner.getInbox().addTOFavorites(favMsg);
                                }
                                break;
                        }
                    }
                }
            }

            System.out.println("Loaded saved data from files.");
        } catch (IOException e) {
            System.out.println("Failed to load data: " + e.getMessage());
        }
    }

    // Save all data once when the program exits
    public void save(SarahaService service) {
        try (PrintWriter uWriter = new PrintWriter(new FileWriter(usersFile));
             PrintWriter sWriter = new PrintWriter(new FileWriter(stateFile))) {

            for (User u : service.getUsersMap().values()) {
                uWriter.println("USER|" + escape(u.getId()) + "|" + escape(u.getUsername()) + "|" + escape(u.getPasswordForSave()));

                String uid = u.getId();

                // Save sent messages from oldest to newest so push() restores exact order
                List<Message> sent = u.getSentLatestToOldest();
                for (int i = sent.size() - 1; i >= 0; i--) {
                    Message m = sent.get(i);
                    sWriter.println("SENT|" + escape(uid) + "|" + escape(m.getSenderId()) + "|" + escape(m.getReceiverId()) + "|" + escape(m.getContent()));
                }

                // Save contacts
                for (Contact c : u.getContacts().getAllContacts()) {
                    sWriter.println("CONTACT|" + escape(uid) + "|" + escape(c.getID()) + "|" + escape(c.getUsername()) + "|" + c.getMessageCount());
                }

                // Save received messages
                for (Message m : u.getInbox().getAllReceivedMessages()) {
                    sWriter.println("RECV|" + escape(uid) + "|" + escape(m.getSenderId()) + "|" + escape(m.getReceiverId()) + "|" + escape(m.getContent()));
                }

                // Save favorites in FIFO order
                for (Message m : u.getInbox().viewAllFavorites()) {
                    sWriter.println("FAV|" + escape(uid) + "|" + escape(m.getSenderId()) + "|" + escape(m.getReceiverId()) + "|" + escape(m.getContent()));
                }
            }

            System.out.println("Saved data to files.");
        } catch (IOException e) {
            System.out.println("Failed to save data: " + e.getMessage());
        }
    }

    private static Message findMessage(List<Message> list, String senderId, String receiverId, String content) {
        if (list == null) return null;
        for (Message m : list) {
            if (m.getSenderId().equals(senderId)
                    && m.getReceiverId().equals(receiverId)
                    && m.getContent().equals(content)) {
                return m;
            }
        }
        return null;
    }
}