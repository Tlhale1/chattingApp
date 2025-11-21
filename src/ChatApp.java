/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import javax.swing.JOptionPane;
import java.util.Arrays; 

public class ChatApp {

   
    String registeredUser;
    String registeredPassword;
    String registeredName; 
    String registeredSurname;
    String registeredCellNumber;
    String currentRecipientName; // Used for display during a session
    String senderName;

 public ChatApp() {
    messageManager = new MessageManager();
    loadTestData();
}
    private MessageManager messageManager;

    // Accumulators - kept for session summary display
    private int totalMessagesSentAccumulator = 0; 

    /**
     * Checks if the given input string starts with a capital letter.
     * @param input The string to validate (Name or Surname).
     * @param fieldName The name of the field (for display in error message).
     * @return true if the input starts with a capital letter, false otherwise.
     */
    private boolean checkCapitalizedInput(String input, String fieldName) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        char firstChar = input.charAt(0);
        if (Character.isUpperCase(firstChar)) {
            return true;
        } else {
            JOptionPane.showMessageDialog(null, 
                fieldName + " must start with a capital letter.", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // --- Registration (Uses checkCapitalizedInput and external Validation class) ---
    public void registerUser() {
        String userName;
        String userPassword;
        String userCellNumber;
        String name;
        String surname;

        // 1. Get and Validate Name
        do {
            name = JOptionPane.showInputDialog("Enter your Name. Must start with a capital letter.");
            if (name == null) return;
        } while (!checkCapitalizedInput(name, "Name"));
        
        // 2. Get and Validate Surname
        do {
            surname = JOptionPane.showInputDialog("Enter your Surname. Must start with a capital letter.");
            if (surname == null) return;
        } while (!checkCapitalizedInput(surname, "Surname"));
        
        // 3. Get and Validate Username (Assuming Validation.checkUsername exists)
        do {
            userName = JOptionPane.showInputDialog("Enter your username. Please ensure that your username contains an underscore and is no more than five characters in length.");
            if (userName == null) return;
        } while (!Validation.checkUsername(userName));

        // 4. Get and Validate Password (Assuming Validation.checkPassword exists)
        do {
            userPassword = JOptionPane.showInputDialog("Enter your password. Please ensue thatit is at least 8 characters and contain a capital letter, a lowercase letter, a number, and a special character");
            if (userPassword == null) return;
        } while (!Validation.checkPassword(userPassword));

        // 5. Get and Validate Cell Number (Assuming Validation.checkCellPhoneNumber exists)
        do {
            userCellNumber = JOptionPane.showInputDialog("Enter your cellphone number.Please use +27XXXXXXXXX or 0XXXXXXXXX");
            if (userCellNumber == null) return;
        } while (!Validation.checkCellPhoneNumber(userCellNumber));

        // Store all registered details
        registeredName = name;
        registeredSurname = surname;
        registeredUser = userName;
        registeredPassword = userPassword;
        registeredCellNumber = userCellNumber;

        JOptionPane.showMessageDialog(null, "Registration successful! Welcome, " + registeredName + " " + registeredSurname + ". You can now log in.");
    }
    
    // --- Sign In ---
    public void logIn() {
        if (registeredUser == null || registeredPassword == null) {
            JOptionPane.showMessageDialog(null, "You need to register before logging in.");
            return;
        }

        String userName = JOptionPane.showInputDialog("Enter your username to log in! Please ensure that your username contains an underscore and is no more than five characters in length ");
        String userPassword = JOptionPane.showInputDialog("Enter your password to log in!");
        
        if (userName == null || userPassword == null) {
            return; 
        }

        if (userName.equals(registeredUser) && userPassword.equals(registeredPassword)) {
            String welcomeMessage = "Welcome to ChatBot, " + registeredName + "!";
            String[] options = {"Send message", "View Messages", "Display Report", "Search", "Delete Message", "Exit"};
            
            // Loop for post-sign-in menu
            while(true) {
                int choice = JOptionPane.showOptionDialog(null, welcomeMessage, "Options",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

                switch (choice) {
                    case 0 -> sendMessage();
                    case 1 -> viewMessages();
                    case 2 -> messageManager.displayReport(); // New
                    case 3 -> searchMenu(); // New
                    case 4 -> deleteMessageMenu(); // New
                    case 5, JOptionPane.CLOSED_OPTION -> System.exit(0);
                    default -> { return; } // Back to main menu on escape/close
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Incorrect credentials. Try again!");
        }
    }

    // --- Send Message (Updated to use MessageManager) ---
    public void sendMessage() {
        String recipientNumber;
        do {
            recipientNumber = JOptionPane.showInputDialog("Enter recipient's number. Please use +27XXXXXXXXX or 0XXXXXXXXX");
            if (recipientNumber == null) return;
        } while (!Validation.checkCellPhoneNumber(recipientNumber));
        
        String nameInput = JOptionPane.showInputDialog("Enter recipient's Name (e.g., John):");
        if (nameInput == null) return;
        currentRecipientName = nameInput; // Temporarily store the name for this session

        String messageNumber = JOptionPane.showInputDialog("How many messages would you like to send?");
        if (messageNumber == null) return;

        try {
            int messageCount = Integer.parseInt(messageNumber);
            
            for (int i = 0; i < messageCount; i++) {
                String message;
                do {
                    message = JOptionPane.showInputDialog(
                            String.format("Enter your message (%d of %d). Max 250 characters:", i + 1, messageCount));
                    if (message == null) return;

                    if (message.length() > 250) {
                        JOptionPane.showMessageDialog(null, "Please enter a message of less than 250 characters.");
                    } else {
                        JOptionPane.showMessageDialog(null, "Message accepted");
                    }
                } while (message.length() > 250);

                String[] options = {"Send", "Store", "Disregard"};
                int action = JOptionPane.showOptionDialog(null, "Choose an action:", "Message Options",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

                String flag = switch (action) {
                    case 0 -> "Sent";
                    case 1 -> "Stored";
                    case 2 -> "Disregard";
                    default -> null; 
                };
                
                if (flag != null) {
                    // Create Message object and pass to MessageManager
                    MessageManager.Message msg = messageManager.new Message(recipientNumber, message, flag);
                    messageManager.addMessage(msg);
                    
                    if ("Sent".equals(flag)) {
                        totalMessagesSentAccumulator++;
                        JOptionPane.showMessageDialog(null, messageManager.getLatestMessageDetails(flag, currentRecipientName), "Message Sent Details", JOptionPane.INFORMATION_MESSAGE);
                    } else if ("Stored".equals(flag)) {
                        JOptionPane.showMessageDialog(null, messageManager.getLatestMessageDetails(flag, currentRecipientName), "Message Stored Details", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                         JOptionPane.showMessageDialog(null, "Message disregarded.");
                    }
                }
            }
            
            
            JOptionPane.showMessageDialog(null, 
                "Message sending session complete.\n" +
                "TOTAL MESSAGES SENT ACCUMULATED: " + messageManager.getSentCount(),
                "Session Summary", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Please enter a valid number", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void loadTestData() {
    MessageManager.Message m1 = messageManager.new Message("+27834557896",
            "Did you get the cake?", "Sent");
    messageManager.addMessage(m1);

    MessageManager.Message m2 = messageManager.new Message("+27838884567",
            "Where are you? You are late! I have asked you to be on time.", "Stored");
    messageManager.addMessage(m2);

    MessageManager.Message m3 = messageManager.new Message("+27834484567",
            "Yohoooo, I am at your gate.", "Disregard");
    messageManager.addMessage(m3);

    MessageManager.Message m4 = messageManager.new Message("0838884567",
            "It is dinner time!", "Sent");
    messageManager.addMessage(m4);

    MessageManager.Message m5 = messageManager.new Message("+27838884567",
            "Ok, I am leaving without you.", "Stored");
    messageManager.addMessage(m5);
}
    // --- View Messages (Delegates to MessageManager) ---
    public void viewMessages() {
        String[] viewOptions = {"View Sent Messages", "View Stored Messages", "View Disregarded Messages", "Back to Menu"};
        int choice = JOptionPane.showOptionDialog(null, 
            "What would you like to view?", 
            "View Message Options",
            JOptionPane.DEFAULT_OPTION, 
            JOptionPane.QUESTION_MESSAGE, 
            null, 
            viewOptions, 
            viewOptions[0]);
        
        switch (choice) {
            case 0 -> messageManager.printSentMessages(currentRecipientName);
            case 1 -> messageManager.printStoredMessages(currentRecipientName);
            case 2 -> messageManager.printDisregardedMessages();
            case 3, JOptionPane.CLOSED_OPTION -> { /* return to sign-in loop */ }
        }
    }
    
  
    public void searchMenu() {
        String[] searchOptions = {"Longest Sent Message", "Search by Message ID", "Search by Recipient", "Back to Menu"};
        int choice = JOptionPane.showOptionDialog(null, 
            "What do you want to search?", 
            "Search Options",
            JOptionPane.DEFAULT_OPTION, 
            JOptionPane.QUESTION_MESSAGE, 
            null, 
            searchOptions, 
            searchOptions[0]);
        
        switch (choice) {
            case 0 -> { // Longest Sent Message
                String longest = messageManager.getLongestSentMessage();
                JOptionPane.showMessageDialog(null, "Longest Sent Message:\n" + longest, "Result", JOptionPane.INFORMATION_MESSAGE);
            }
            case 1 -> { // Search by Message ID
                String id = JOptionPane.showInputDialog("Enter the Message ID:");
                if (id != null) {
                    String result = messageManager.searchByID(id, currentRecipientName);
                    JOptionPane.showMessageDialog(null, result, "Result", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            case 2 -> { // Search by Recipient
                String recipient = JOptionPane.showInputDialog("Enter the Recipient's Cell Number:");
                if (recipient != null) {
                    String result = messageManager.searchByRecipient(recipient);
                    JOptionPane.showMessageDialog(null, "Messages for " + recipient + ":\n" + result, "Result", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            case 3, JOptionPane.CLOSED_OPTION -> { /* return to sign-in loop */ }
        }
    }
    
    // --- Delete Message Menu (Delegates to MessageManager) ---
    public void deleteMessageMenu() {
        String hash = JOptionPane.showInputDialog("Enter the Message Hash to delete a message (Stored messages only):");
        if (hash != null) {
            String result = messageManager.deleteMessage(hash);
            JOptionPane.showMessageDialog(null, result, "Deletion Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}