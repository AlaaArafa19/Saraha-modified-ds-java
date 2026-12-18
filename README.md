<div align="center">

# Saraha — Modified Data Structures Edition

**An anonymous-style messaging system in pure Java, built around classic data structures and shipped with both a console interface and a modern Swing GUI.**

![Java](https://img.shields.io/badge/Java-11%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-7C3AED?style=for-the-badge)
![Dependencies](https://img.shields.io/badge/Dependencies-None-success?style=for-the-badge)
![Storage](https://img.shields.io/badge/Storage-Plain%20Text%20Files-blue?style=for-the-badge)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Screenshots](#screenshots)
- [Data Structures Used](#data-structures-used)
- [Project Structure](#project-structure)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [Data Persistence](#data-persistence)
- [Design Decisions & Business Rules](#design-decisions--business-rules)
- [Known Limitations](#known-limitations)
- [Future Improvements](#future-improvements)
- [Team](#team)
- [License](#license)

---

## Overview

**Saraha** is a messaging application where registered users can send messages to each other, manage a ranked contact list, and save their favorite received messages. The project was designed as a **Data Structures course project**: every feature is deliberately mapped to the data structure that fits it best (stack, queue, hash map, sorted list), so the code doubles as a practical demonstration of how those structures behave in a real application.

The project was developed as **three independent modules** that were later merged into one integrated application:

| Module | Responsibility | Requirements |
| --- | --- | --- |
| **Users & Sent Messages** | Registration, login, sending, undo, sent history | 1, 4, 5, 8 |
| **Contacts & Search/Sort** | Add / remove / search / rank contacts | 2, 3, 6, 7 |
| **Received & Favorites** | Inbox, per-sender view, favorites queue | 9, 10, 11, 12 |

The merged application exposes the same core logic through two front-ends:

- **Console UI** (`Main.java`) — a menu-driven interface using `Scanner`.
- **Graphical UI** (`GUI.java`) — a polished lavender-and-plum Swing dashboard with zero external libraries.

---

## Features

### Account Management
- Register with a unique **ID**, username, and password.
- Log in / log out securely within a session.
- Duplicate IDs are rejected.

### Messaging
- **Send a message** to any registered user (self-messaging and empty messages are blocked).
- **Undo the last sent message** — it is removed from the sender's history *and* from the receiver's inbox and favorites, and contact counters are adjusted automatically.
- **View sent messages** from latest to oldest.

### Contacts
- **Add a contact** only if that user has already sent you a message.
- **Remove** a contact (messages are preserved).
- **Search** a contact by ID in O(1).
- **View all contacts ranked** by total number of messages exchanged (highest first).

### Inbox & Favorites
- View received messages **per sender**.
- **Add** a received message to favorites (duplicates are prevented).
- **Remove the oldest favorite** (FIFO behavior).
- **View all favorites** in insertion order.

### Persistence
- All users, messages, contacts, and favorites are loaded once at startup and saved once on exit.

### Graphical Interface Highlights
- Split-card **Sign In / Create Account** screen with an animated segmented toggle.
- **Dashboard sidebar** with six pages: Overview, Send Message, Sent Messages, Inbox, Contacts, Favorites.
- **Overview KPI cards** (Sent, Received, Contacts, Favorites) that act as shortcuts.
- **Chat-style message bubbles**, sender filter chips, quick-select recipient chips, and one-click *Reply*, *Favorite*, and *Message* actions.
- Contact **ranking with progress bars** and live search by ID or username.
- Visual **FIFO queue** for favorites, highlighting the next message to leave.
- Animated **toast notifications**, hover effects, and page fade transitions.
- Keyboard shortcut: `Ctrl + Enter` sends the message.
- Custom vector icons and rounded components drawn entirely with `Graphics2D`.

---

## Screenshots

A quick look at the Swing interface.

<table>
  <tr>
    <td align="center" width="50%">
      <img src="screenshots/signin.png" alt="Sign In screen" width="100%"><br>
      <sub><b>Sign In</b> — split-card login with an animated Sign In / Create Account toggle</sub>
    </td>
    <td align="center" width="50%">
      <img src="screenshots/overview.png" alt="Overview dashboard" width="100%"><br>
      <sub><b>Overview</b> — greeting banner, KPI cards, and recent sent messages</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="screenshots/send-message.png" alt="Send Message page" width="100%"><br>
      <sub><b>Send Message</b> — composer with receiver ID, live character count, and <code>Ctrl + Enter</code> shortcut</sub>
    </td>
    <td align="center" width="50%">
      <img src="screenshots/contacts.png" alt="Contacts page" width="100%"><br>
      <sub><b>Contacts</b> — add, search, and rank contacts by messages exchanged</sub>
    </td>
  </tr>
</table>

---

## Data Structures Used

| Feature | Data Structure | Why it fits |
| --- | --- | --- |
| Users registry (`SarahaService`) | `HashMap<String, User>` | O(1) lookup by user ID for login and delivery |
| Contacts (`ContactService`) | `HashMap<String, Contact>` | O(1) add, remove, and search by ID |
| Sent messages (`User`) | `Deque<Message>` via `ArrayDeque` (stack) | Newest message on top → **undo = pop**, iteration gives latest → oldest |
| Inbox (`ReceivedAndFavorites`) | `Map<String, List<Message>>` | Messages grouped by sender for instant per-sender retrieval |
| Favorites (`ReceivedAndFavorites`) | `Queue<Message>` via `LinkedList` (FIFO) | First favorite added is the first removed |
| Ranked contacts | `ArrayList` + `Comparator` sort | Sorted on demand by message count (descending) |

---

## Project Structure

```text
Saraha-modified-ds-java/
├── .vscode/                     # Editor settings
├── contacts/                    # Module 2 — standalone version
│   ├── ContactService.java
│   └── MainTest.java
├── final_project/               # Integrated application (entry points live here)
│   ├── FileStorage.java         # Load / save logic (text-file persistence)
│   ├── GUI.java                 # Swing graphical interface
│   ├── Main.java                # Console menu interface
│   └── User.java                # Message, Contact, ContactService,
│                                #   ReceivedAndFavorites, User, SarahaService
├── received_favorites/          # Module 3 — standalone version
│   ├── MainTest.java
│   └── ReceivedAndFavorites.java
├── sent_messages/               # Module 1 — standalone version
│   ├── MainTest.java
│   └── Message.java
├── .gitignore
└── README.md
```

> The `contacts/`, `received_favorites/`, and `sent_messages/` folders contain the original independent modules with their own test drivers. The **`final_project/`** package is the merged, production version of the application.

### Key Files in `final_project/`

| File | Description |
| --- | --- |
| `Main.java` | Console entry point. Interactive menu for all 12 requirements. |
| `GUI.java` | Graphical entry point. Self-contained Swing UI with custom-painted components. |
| `User.java` | Core domain and business logic: `Message`, `Contact`, `ContactService`, `ReceivedAndFavorites`, `User`, and `SarahaService`. Lines marked `// [integration]` show where the three modules were connected. |
| `FileStorage.java` | Reads and writes `users_data.txt` and `saraha_state.txt`, including escaping of special characters. |

---

## Architecture

```mermaid
classDiagram
    class SarahaService {
        -Map~String, User~ users
        +register(id, username, password) boolean
        +login(id, password) User
        +sendMessage(sender, receiverId, content) boolean
        +undoLastSentMessage(sender) Message
        +viewSentLatestToOldest(sender) List
        +addContact(owner, contactId) boolean
    }
    class User {
        -String id
        -String username
        -Deque~Message~ sentMessages
        -ContactService contacts
        -ReceivedAndFavorites inbox
    }
    class ContactService {
        -HashMap~String, Contact~ contacts
        +addContact()
        +removeContact()
        +searchContact()
        +displaySortedContacts()
    }
    class ReceivedAndFavorites {
        -Map~String, List~Message~~ receivedMessages
        -Queue~Message~ favorites
        +viewReceivedFromContent()
        +addTOFavorites()
        +removeOldestFavorite()
        +viewAllFavorites()
    }
    class Message
    class Contact
    class FileStorage {
        +load(SarahaService)
        +save(SarahaService)
    }

    SarahaService "1" o-- "*" User
    User "1" *-- "1" ContactService
    User "1" *-- "1" ReceivedAndFavorites
    User "1" o-- "*" Message : sent
    ContactService "1" o-- "*" Contact
    ReceivedAndFavorites "1" o-- "*" Message
    FileStorage ..> SarahaService : persists
```

Both `Main` (console) and `GUI` (Swing) are thin front-ends: they create a `SarahaService`, load data through `FileStorage`, and delegate every action to the same business-logic layer.

---

## Getting Started

### Prerequisites

- **JDK 11 or newer** (the code uses `String.isBlank()`).
- No external libraries or build tools required.

### Clone the Repository

```bash
git clone https://github.com/<your-username>/Saraha-modified-ds-java.git
cd Saraha-modified-ds-java
```

### Compile

From the project root:

```bash
javac final_project/*.java
```

### Run

**Graphical interface:**

```bash
java final_project.GUI
```

**Console interface:**

```bash
java final_project.Main
```

> **Tip:** Run both commands from the same directory. The data files `users_data.txt` and `saraha_state.txt` are created in the current working directory, so using the same location keeps your data consistent between the two interfaces.

### Running in VS Code

Open the project folder, open `final_project/GUI.java` (or `Main.java`), and click **Run** above the `main` method.

---

## Usage

### Console Menu

**Before login**

| Option | Action |
| --- | --- |
| `1` | Register |
| `2` | Login |
| `0` | Exit |

**After login**

| Option | Action |
| --- | --- |
| `1` | Send a message |
| `2` | Undo last sent message |
| `3` | View sent messages (latest → oldest) |
| `4` | View received messages from a specific user |
| `5` | Add a contact (only if they sent you a message) |
| `6` | Remove a contact |
| `7` | Search for a contact |
| `8` | View all contacts (sorted by message count) |
| `9` | Add a received message to favorites |
| `10` | Remove the oldest favorite message |
| `11` | View all favorite messages |
| `12` | Logout |
| `0` | Exit (saves data) |

### GUI Walkthrough

1. **Create an account** using the *Create Account* tab, then switch to *Sign In*.
2. Use **Send Message** to write to another user. Pick a recipient from the quick-select chips or type their ID.
3. Open the **Inbox** to filter by sender, reply, or star a message as a favorite.
4. In **Contacts**, add users who have messaged you and watch the ranking update automatically.
5. In **Favorites**, manage the FIFO queue — the oldest favorite is always highlighted as *next out*.
6. Click **Save Data** at any time, or simply close the window to save automatically.

---

## Data Persistence

Data is stored in two plain-text files, using `|` as a field separator.

**`users_data.txt`**

```text
USER|<id>|<username>|<password>
```

**`saraha_state.txt`**

```text
SENT|<owner>|<senderId>|<receiverId>|<content>
RECV|<owner>|<senderId>|<receiverId>|<content>
CONTACT|<owner>|<contactId>|<contactUsername>|<messageCount>
FAV|<owner>|<senderId>|<receiverId>|<content>
```

- Special characters (`\`, `|`, and newlines) are **escaped** so message content can never corrupt a record.
- Sent messages are written **oldest → newest** so that the stack order is restored exactly on load.
- Favorites are written in **FIFO order**, and each one is re-linked to its original inbox message when possible.
- Data is loaded **once at startup** and saved **once on exit** (console option `0`, closing the GUI window, or the GUI's *Save Data* button).

---

## Design Decisions & Business Rules

- **Contact eligibility:** a user can be added as a contact only if they have sent at least one message to you.
- **Contact message count:** the number of messages sent *to* the contact plus the number received *from* them. It is updated on every send and undo.
- **Undo is global:** undoing a message also removes it from the receiver's inbox and favorites and decrements both users' contact counters.
- **Removing a contact** does not delete any messages.
- **Favorites are unique:** the same message cannot be favorited twice.
- **Validation:** unknown receivers, self-messages, and blank messages are rejected with clear feedback.

---

## Known Limitations

- Passwords are stored in **plain text** — acceptable for a coursework prototype, not for production.
- Persistence is file-based and not safe for concurrent access by multiple running instances.
- The GUI uses the **Segoe UI** font; on systems without it, Java falls back to a default font and spacing may differ slightly.
- Favorite lookup (`Queue.contains`) and message removal on undo are O(n) operations.

---

## Future Improvements

- Hash passwords (e.g., with BCrypt or PBKDF2) before saving.
- Replace text files with an embedded database such as SQLite.
- Add timestamps to messages and sort/filter by date.
- Add unit tests (JUnit) for the service layer.
- Support message deletion and blocking users.
- Provide a Maven or Gradle build for one-command compile and run.

---

## Team

Developed as a collaborative Data Structures course project, with each member owning one module before integration.

| Member | Module |
| --- | --- |
| _Name 1_ | Users & Sent Messages |
| _Name 2_ | Contacts & Search/Sort |
| _Name 3_ | Received & Favorites |

---

## License

This project was created for educational purposes. Add your preferred license here (for example, [MIT](https://opensource.org/licenses/MIT)).