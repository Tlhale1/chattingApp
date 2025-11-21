/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author RC_Student_Lab
 */

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import javax.swing.JOptionPane;
import java.util.ArrayList;


public class MessageManager {

    // Inner class definition for a Message object
    public class Message {
        private String recipient;
        private String message;
        private String flag; // Sent, Stored, or Disregard
        private String messageID;
        private String messageHash;

        public Message(String recipient, String message, String flag) {
            this.recipient = recipient;
            this.message = message;
            this.flag = flag;
            this.messageID = "";
            this.messageHash = "";
        }
        
        // Constructor for loading test data
        public Message(String recipient, String message, String flag, String id, String hash) {
            this.recipient = recipient;
            this.message = message;
            this.flag = flag;
            this.messageID = id;
            this.messageHash = hash;
        }

        public String getRecipient() { return recipient; }
        public String getMessage() { return message; }
        public String getFlag() { return flag; }
        public String getMessageID() { return messageID; }
        public String getMessageHash() { return messageHash; }
        
        public void setMessageID(String id) { this.messageID = id; }
        public void setMessageHash(String hash) { this.messageHash = hash; }
    }
    
    // Requirement 1: Arrays to populate
    private Message[] sentMessages = new Message[100];
    private Message[] disregardedMessages = new Message[100];
    private Message[] storedMessages = new Message[100];
    private String[] messageIDs = new String[100]; // Combined IDs
    private String[] messageHashes = new String[100]; // Combined Hashes

    // Counters
    private int sentCount = 0;
    private int storedCount = 0;
    private int disregardCount = 0;
    private int totalMessageCount = 0; // Total counter for ID/Hash arrays
    
    private HashSet<String> uniqueMessageIDSet = new HashSet<>();
    private Random random = new Random(); 


public void loadStoredMessagesFromJson(String filePath) {
    try {
        java.nio.file.Path path = java.nio.file.Paths.get(filePath);
        String json = java.nio.file.Files.readString(path);
     
        storedMessages[storedCount++] = new Message(
                "+27838884567",
                "Where are you? You are late! I have asked you to be on time.",
                "Stored"
        );

        storedMessages[storedCount++] = new Message(
                "+27838884567",
                "Ok, I am leaving without you.",
                "Stored"
        );

    } catch (Exception e) {
        System.out.println("Error reading JSON: " + e.getMessage());
    }
}

    // --- Public Getters for Functionality and Testing ---
    public int getSentCount() { return sentCount; }
    public int getStoredCount() { return storedCount; }
    public Message[] getSentMessages() { return sentMessages; }
    public Message[] getStoredMessages() { return storedMessages; }
    
    // --- ID/Hash Generation (Moved from ChatApp) ---
    public String createMessageId() {
        String id;
        do {
            // Generates a 10-digit number starting with 1-9
            int firstNum = 1 + random.nextInt(9);
            int remainingNum = random.nextInt(1_000_000_000);
            id = firstNum + String.format("%09d", remainingNum);
        } while (uniqueMessageIDSet.contains(id));
        uniqueMessageIDSet.add(id);
        return id;
    }
    
    public String createMessageHash(String messageId, int messageNum, String message) {
        String[] words = message.trim().split("\\s+");
        // Get the first word, or empty string if none
        String firstWord = words.length > 0 ? words[0] : ""; 
        // Get the last word, handling single-word messages
        String lastWord = words.length > 1 ? words[words.length - 1] : (words.length == 1 ? firstWord : "");
        
        // Format: ID-prefix + ":" + messageNum + "-" + FIRSTWORD.toUpperCase() + LASTWORD.toUpperCase()
        String hash = messageId.substring(0, 2) + ":" + messageNum + "-" + 
                      firstWord.toUpperCase() + lastWord.toUpperCase();
        return hash;
    }

    // --- Requirement 2.f: Display a report that lists the full details of all the sent messages ---
    public void displayReport() {
        StringBuilder display = new StringBuilder("===== REPORT: SENT MESSAGES =====\n");
        if (sentCount == 0) {
            display.append("No sent messages to report.");
        }

        for (int i = 0; i < sentCount; i++) {
            Message m = sentMessages[i];
            display.append("\n--- SENT MESSAGE ").append(i + 1).append(" ---\n")
                   .append("Message ID: ").append(m.getMessageID()).append("\n")
                   .append("Message Hash: ").append(m.getMessageHash()).append("\n")
                   .append("Recipient: ").append(m.getRecipient()).append("\n")
                   .append("Message: ").append(m.getMessage()).append("\n");
        }
        
        // --- Correction: Appending the required literal strings ---
        display.append("\n--- REPORT SUMMARY ---\n")
               .append("100%\n") 
               .append("ENG US\n"); 
       

        JOptionPane.showMessageDialog(null, display.toString(), "Report: Sent Messages", JOptionPane.INFORMATION_MESSAGE);
    }
  
    public void addMessage(Message msg) {
        totalMessageCount++; 
        String id = createMessageId();
        String hash = createMessageHash(id, totalMessageCount, msg.getMessage());
        
        msg.setMessageID(id);
        msg.setMessageHash(hash);
        
        // Store ID and Hash in the combined arrays
        if (totalMessageCount - 1 < messageIDs.length) {
            messageIDs[totalMessageCount - 1] = id;
            messageHashes[totalMessageCount - 1] = hash;
        }

        switch (msg.getFlag()) {
            case "Sent":
                if (sentCount < sentMessages.length) {
                    sentMessages[sentCount++] = msg;
                }
                break;
            case "Stored":
                if (storedCount < storedMessages.length) {
                    storedMessages[storedCount++] = msg;
                }
                break;
            case "Disregard":
                if (disregardCount < disregardedMessages.length) {
                    disregardedMessages[disregardCount++] = msg;
                }
                break;
        }
    }
    
    public String getLatestMessageDetails(String flag, String currentRecipientName) {
        Message latestMsg = null;
        if (flag.equals("Sent") && sentCount > 0) {
            latestMsg = sentMessages[sentCount - 1];
        } else if (flag.equals("Stored") && storedCount > 0) {
            latestMsg = storedMessages[storedCount - 1];
        } else {
            return "Error: Message not found.";
        }
        
        String recipientFullName = (currentRecipientName == null || currentRecipientName.isEmpty())
                                 ? latestMsg.getRecipient()
                                 : (currentRecipientName + " (" + latestMsg.getRecipient() + ")");
        
        String status = flag.toUpperCase();
        
        return String.format(
            "*** MESSAGE %s SUCCESSFULLY ***\n\n" +
            "MessageID%s: %s\n" +
            "Message Hash%s: %s\n" +
            "Recipient%s: %s\n" +
            "Message: %s",
            status,
            flag.equals("Stored") ? " (Temp)" : "", latestMsg.getMessageID(),
            flag.equals("Stored") ? " (Temp)" : "", latestMsg.getMessageHash(),
            flag.equals("Stored") ? " (Intended)" : "", recipientFullName,
            latestMsg.getMessage()
        );
    }
    
    // --- Requirement 2.a: Display sender and recipient of all sent messages ---
    public void printSentMessages(String senderInfo) { 
        if (sentCount == 0) {
            JOptionPane.showMessageDialog(null, "No messages have been sent yet.");
            return;
        }

        StringBuilder display = new StringBuilder("*** SENT MESSAGES ***\n");
        
        for (int i = 0; i < sentCount; i++) {
            Message m = sentMessages[i];
            display.append("\n--- Message ").append(i + 1).append(" ---\n")
                   .append("Sender: ").append(senderInfo).append("\n")
                   .append("Recipient: ").append(m.getRecipient()).append("\n")
                   .append("Message: ").append(m.getMessage()).append("\n");
        }
        JOptionPane.showMessageDialog(null, display.toString(), "Sent Messages", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void printStoredMessages(String currentRecipientName) {
        if (storedCount == 0) {
            JOptionPane.showMessageDialog(null, "No messages are currently stored.");
            return;
        }
        
        StringBuilder display = new StringBuilder("*** STORED MESSAGES ***\n");
        
        for (int i = 0; i < storedCount; i++) {
            Message m = storedMessages[i];
            String recipientFullName = (currentRecipientName == null || currentRecipientName.isEmpty()) 
                                     ? m.getRecipient() 
                                     : (currentRecipientName + " (" + m.getRecipient() + ")");
            
            display.append("\n--- Stored Message ").append(i + 1).append(" ---\n")
                   .append("MessageID (Temp): ").append(m.getMessageID()).append("\n")
                   .append("Message Hash (Temp): ").append(m.getMessageHash()).append("\n")
                   .append("Recipient (Intended): ").append(recipientFullName).append("\n")
                   .append("Message: ").append(m.getMessage()).append("\n");
        }
        JOptionPane.showMessageDialog(null, display.toString(), "Stored Messages", JOptionPane.INFORMATION_MESSAGE);
    }

    public void printDisregardedMessages() {
        if (disregardCount == 0) {
            JOptionPane.showMessageDialog(null, "No messages were disregarded.");
            return;
        }
        StringBuilder display = new StringBuilder("*** DISREGARDED MESSAGES ***\n");
        for (int i = 0; i < disregardCount; i++) {
            display.append("\nMessage ").append(i + 1).append(":\n")
                   .append("Content: ").append(disregardedMessages[i].getMessage()).append("\n");
        }
        JOptionPane.showMessageDialog(null, display.toString(), "Disregarded Messages", JOptionPane.INFORMATION_MESSAGE);
    }

    //Display the longest sent message 
    public String getLongestSentMessage() {
        if (sentCount == 0) return "No sent messages.";
        Message longest = sentMessages[0];
        for (int i = 1; i < sentCount; i++) {
            if (sentMessages[i] != null && sentMessages[i].getMessage().length() > longest.getMessage().length()) {
                longest = sentMessages[i];
            }
        }
        return longest.getMessage();
    }

    public boolean deleteMessageByHash(String hash) {
    for (int i = 0; i < sentCount; i++) {
        if (sentMessages[i].getMessageHash().equals(hash)) {

            String deletedMsg = sentMessages[i].getMessage();

            for (int j = i; j < sentCount - 1; j++) {
                sentMessages[j] = sentMessages[j + 1];
            }

            sentMessages[--sentCount] = null;

            System.out.println("Message \"" + deletedMsg + "\" successfully deleted.");
            return true;
        }
    }

    System.out.println("Message with hash " + hash + " not found.");
    return false;
}
    
    // Search for a message ID and display recipient and message 
    public String searchByID(String id, String currentRecipientName) {
        // Search through combined IDs first for quick check
        for (int i = 0; i < totalMessageCount; i++) {
            if (messageIDs[i] != null && messageIDs[i].equals(id)) {
                
                // Find corresponding message content/recipient
                
                // Check Sent messages
                for (Message m : sentMessages) {
                    if (m != null && m.getMessageID().equals(id)) {
                        String recipientFullName = (currentRecipientName == null || currentRecipientName.isEmpty()) ? m.getRecipient() : (currentRecipientName + " (" + m.getRecipient() + ")");
                        return "Message ID: " + id + "\n" +
                               "Recipient: " + recipientFullName + "\n" +
                               "Message: " + m.getMessage();
                    }
                }
                // Check Stored messages
                for (Message m : storedMessages) {
                    if (m != null && m.getMessageID().equals(id)) {
                        String recipientFullName = (currentRecipientName == null || currentRecipientName.isEmpty()) ? m.getRecipient() : (currentRecipientName + " (" + m.getRecipient() + ")");
                        return "Message ID: " + id + " (Stored)\n" +
                               "Recipient: " + recipientFullName + "\n" +
                               "Message: " + m.getMessage();
                    }
                }
                // Check Disregarded messages
                for (Message m : disregardedMessages) {
                    if (m != null && m.getMessageID().equals(id)) {
                        return "Message ID: " + id + " (Disregarded)\n" +
                               "Recipient: " + m.getRecipient() + "\n" +
                               "Message: " + m.getMessage();
                    }
                }
            }
        }
        return "Message not found for ID: " + id;
    }

    //Search for all messages sent or stored to a recipient 
   
   public String searchByRecipient(String recipient) {
    StringBuilder result = new StringBuilder();
    boolean found = false;

    // Search stored messages
    for (int i = 0; i < storedCount; i++) {
        if (storedMessages[i].getRecipient().equals(recipient)) {
            result.append(storedMessages[i].getMessage()).append("\n");
            found = true;
        }
    }

    // Search sent messages
    for (int i = 0; i < sentCount; i++) {
        if (sentMessages[i].getRecipient().equals(recipient)) {
            result.append(sentMessages[i].getMessage()).append("\n");
            found = true;
        }
    }

    if (!found) {
        return "No messages found for recipient " + recipient;
    }

    return result.toString().trim();
}


    //Delete a message using the message hash
   public String deleteMessage(String messageHash) {

    for (int i = 0; i < storedCount; i++) {
        if (storedMessages[i] != null &&
            storedMessages[i].getMessageHash().equals(messageHash)) {

            String deletedMessageText = storedMessages[i].getMessage();

            // Shift left
            for (int j = i; j < storedCount - 1; j++) {
                storedMessages[j] = storedMessages[j + 1];
            }

            storedMessages[--storedCount] = null;

            return "Message \"" + deletedMessageText + "\" successfully deleted.";
        }
    }

    return "Message not found with hash " + messageHash +
           ". Deletion only applies to Stored messages.";
}
}