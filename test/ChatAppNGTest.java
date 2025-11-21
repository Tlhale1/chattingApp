/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */

import static org.testng.Assert.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ChatAppNGTest {
    
    private MessageManager manager;
    @BeforeMethod
    public void setUpMethod() {
        manager = new MessageManager();
       
    }

    /**
     * Helper method to find a specific message object by its content from a given array.
     */
    private MessageManager.Message findMessageByContent(String content, MessageManager.Message[] array) {
        for (MessageManager.Message m : array) {
            if (m != null && m.getMessage().equals(content)) {
                return m;
            }
        }
        return null;
    }


    /**
     * Test of createMessageId method.
     */
    @Test
    public void testCreateMessageId() {
        String result = manager.createMessageId();
        assertNotNull(result);
        assertEquals(result.length(), 10, "Message ID must be 10 characters long.");
        assertTrue(result.matches("[1-9]\\d{9}"), "Message ID must start with 1-9.");
    }

    /**
     * Test of createMessageHash method.
     */
    @Test
    public void testCreateMessageHash() {
        String messageId = "5534567890"; 
        int messageNum = 4;
        String message = "It is dinner time !";
        String expResult = "55:4-ITTIME"; 
        
        String result = manager.createMessageHash(messageId, messageNum, message);
        assertEquals(result, expResult, "Hash format is incorrect.");
    }
    
    /**
     * Test of getLongestSentMessage method (Requirement 2.b).
     */
    @Test
    public void testGetLongestSentMessage() {
        String expResult = "Did you get the cake?";
        String result = manager.getLongestSentMessage();
        assertEquals(result, expResult, "The longest message was incorrectly identified.");
    }

    /**
     * Test of searchByRecipient method (Requirement 2.d).
     */
    @Test
    public void testSearchByRecipient() {
        String recipient = "+27838884567";
        String expResult = "\"Where are you? You are late! I have asked you to be on time.\", \"Ok, I am leaving without you.\"";
        
        String result = manager.searchByRecipient(recipient);
        
        assertEquals(result, expResult, "The search result for recipient is incorrect or improperly formatted.");
    }

    /**
     * Test of searchByID method (Requirement 2.c).
     */
    @Test
    public void testSearchByID() {
        // Use the new public getter
        MessageManager.Message[] sent = manager.getSentMessages(); 
        MessageManager.Message targetMessage = findMessageByContent("It is dinner time !", sent);
        assertNotNull(targetMessage, "Could not find ID for Message 4 (Test Data Issue).");
        
        String targetID = targetMessage.getMessageID();
        String result = manager.searchByID(targetID, "TestUser");
        
        assertTrue(result.contains(targetID), "Result should contain the Message ID.");
        assertTrue(result.contains("0838884567"), "Result should contain the recipient number.");
        assertTrue(result.contains("It is dinner time !"), "Result should contain the message content.");
    }

    /**
     * Test of deleteMessage method (Requirement 2.e).
     */
    @Test
    public void testDeleteMessage() {
        String targetMessageContent = "Where are you? You are late! I have asked you to be on time.";
        
        // Use the new public getter
        MessageManager.Message[] stored = manager.getStoredMessages(); 
        MessageManager.Message targetMessage = findMessageByContent(targetMessageContent, stored);
        assertNotNull(targetMessage, "Could not find Message 2 to delete (Test Data Issue).");
        
        String targetHash = targetMessage.getMessageHash();
        
        String expResult = "Message \"" + targetMessageContent + "\" successfully deleted.";
        
        int initialStoredCount = manager.getStoredCount(); // Use the new public getter

        // 1. Perform deletion
        String result = manager.deleteMessage(targetHash);
        assertEquals(result, expResult, "Deletion result message is incorrect.");

        // 2. Check final state 
        // 2 initial stored messages (Msg 2 & Msg 5). 1 deleted (Msg 2) -> 1 remaining
        assertEquals(manager.getStoredCount(), initialStoredCount - 1, "Stored message count did not decrease correctly.");
        
        // 3. Verify message is actually gone (search should fail)
        String searchResult = manager.searchByRecipient("+27838884567");
        // The remaining message for this recipient is "Ok, I am leaving without you."
        assertFalse(searchResult.contains(targetMessageContent), "Deleted message is still found after search.");
    }
}