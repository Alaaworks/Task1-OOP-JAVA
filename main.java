import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// ==========================================
// 1. Message Class
// ==========================================
class Message {
    private User sender;
    private User receiver;
    private String content;
    private boolean isEdited; 

    public Message(User sender, User receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.isEdited = false;
    }

    public User getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String newContent) {
        this.content = newContent;
        this.isEdited = true; 
    }

    @Override
    public String toString() {
        String editedTag = isEdited ? " (Edited)" : "";
        if (receiver == null) {
            return "From " + sender.getName() + " [BROADCAST]: " + content + editedTag;
        }
        return "From " + sender.getName() + ": " + content + editedTag;
    }
}

// ==========================================
// 2. User Abstract Class (Base Class)
// ==========================================
abstract class User {
    private String name;
    private List<Message> inbox;

    public User(String name) {
        this.name = name;
        this.inbox = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void receiveMessage(Message message) {
        inbox.add(message);
    }

    public List<Message> getInbox() {
        return inbox;
    }

    public abstract String getUserType();
}

// ==========================================
// 3. RegularUser & AdminUser Classes
// ==========================================
class RegularUser extends User {
    public RegularUser(String name) {
        super(name);
    }

    @Override
    public String getUserType() {
        return "Regular";
    }
}

class AdminUser extends User {
    public AdminUser(String name) {
        super(name);
    }

    @Override
    public String getUserType() {
        return "Admin";
    }
}

// ==========================================
// 4. ChatSystem Class (System Manager)
// ==========================================
class ChatSystem {
    private List<User> users;
    private Scanner scanner;

    public ChatSystem() {
        users = new ArrayList<>();
        scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Chat System Menu ---");
            System.out.println("1. Create User");
            System.out.println("2. Send Message");
            System.out.println("3. View Messages");
            System.out.println("4. Edit Message (Admin Only)");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline character

            switch (choice) {
                case 1:
                    createUser();
                    break;
                case 2:
                    sendMessage();
                    break;
                case 3:
                    viewMessages();
                    break;
                case 4:
                    editMessage();
                    break;
                case 5:
                    running = false;
                    System.out.println("Exiting system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void createUser() {
        System.out.print("Enter user name: ");
        String name = scanner.nextLine();

        System.out.println("Select User Type:");
        System.out.println("1. Regular User");
        System.out.println("2. Admin User");
        System.out.print("Choice: ");
        int type = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        User newUser;
        if (type == 2) {
            newUser = new AdminUser(name);
            System.out.println("Admin User '" + name + "' created successfully!");
        } else {
            newUser = new RegularUser(name);
            System.out.println("Regular User '" + name + "' created successfully!");
        }
        users.add(newUser);
    }

    private void sendMessage() {
        if (users.isEmpty()) {
            System.out.println("No users in the system yet!");
            return;
        }

        System.out.print("Enter sender name: ");
        String senderName = scanner.nextLine();
        User sender = findUser(senderName);

        if (sender == null) {
            System.out.println("Sender not found!");
            return;
        }

        if (sender instanceof AdminUser) {
            System.out.println("As an Admin, do you want to:");
            System.out.println("1. Send direct message");
            System.out.println("2. Broadcast message to all users");
            System.out.print("Choice: ");
            int adminChoice = scanner.nextInt();
            scanner.nextLine(); 

            if (adminChoice == 2) {
                System.out.print("Enter broadcast message: ");
                String content = scanner.nextLine();
                Message broadcastMsg = new Message(sender, null, content);
                
                for (User u : users) {
                    if (!u.getName().equalsIgnoreCase(sender.getName())) {
                        u.receiveMessage(broadcastMsg);
                    }
                }
                System.out.println("Message broadcasted to everyone!");
                return;
            }
        }

        System.out.print("Enter receiver name: ");
        String receiverName = scanner.nextLine();
        User receiver = findUser(receiverName);

        if (receiver == null) {
            System.out.println("Receiver not found!");
            return;
        }

        System.out.print("Enter message content: ");
        String content = scanner.nextLine();

        Message msg = new Message(sender, receiver, content);
        receiver.receiveMessage(msg);
        System.out.println("Message sent successfully!");
    }

    private void viewMessages() {
        System.out.print("Enter user name to view their messages: ");
        String name = scanner.nextLine();
        User user = findUser(name);

        if (user == null) {
            System.out.println("User not found!");
            return;
        }

        System.out.println("\n" + user.getName() + " (" + user.getUserType() + ") received:");
        List<Message> inbox = user.getInbox();
        
        if (inbox.isEmpty()) {
            System.out.println("No messages yet.");
        } else {
            for (Message msg : inbox) {
                System.out.println(msg.toString());
            }
        }
    }

    
    private void editMessage() {
        System.out.print("Enter your name (Admin authorization): ");
        String adminName = scanner.nextLine();
        User admin = findUser(adminName);

        if (admin == null || !(admin instanceof AdminUser)) {
            System.out.println("Access Denied! Only Admin users can edit messages.");
            return;
        }

        System.out.print("Enter the name of the user whose inbox you want to edit: ");
        String targetName = scanner.nextLine();
        User targetUser = findUser(targetName);

        if (targetUser == null) {
            System.out.println("User not found!");
            return;
        }

        List<Message> inbox = targetUser.getInbox();
        if (inbox.isEmpty()) {
            System.out.println("This user has no messages to edit.");
            return;
        }

        System.out.println("\nMessages for " + targetUser.getName() + ":");
        for (int i = 0; i < inbox.size(); i++) {
            System.out.println((i + 1) + ". " + inbox.get(i).toString());
        }

        System.out.print("Enter the message number you want to edit: ");
        int msgIndex = scanner.nextInt() - 1; 
        scanner.nextLine(); 

        if (msgIndex < 0 || msgIndex >= inbox.size()) {
            System.out.println("Invalid message number!");
            return;
        }

        System.out.print("Enter the new message content: ");
        String newContent = scanner.nextLine();

        inbox.get(msgIndex).setContent(newContent);
        System.out.println("Message edited successfully!");
    }

    private User findUser(String name) {
        for (User u : users) {
            if (u.getName().equalsIgnoreCase(name)) {
                return u;
            }
        }
        return null;
    }
}

// ==========================================
// 5. Main Class
// ==========================================
public class Main {
    public static void main(String[] args) {
        ChatSystem chat = new ChatSystem();
        chat.start();
    }
}