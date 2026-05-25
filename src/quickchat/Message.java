/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package quickchat;

/**
 *
 * @author Student
 */

import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.nio.file.*;

/**
 * This class represents a single text message. It handles things like
 * generating a unique ID, checking message length, creating a hash,
 * and deciding whether to send, store, or just discard the message.
 * Also keeps track of all messages ever sent or stored, and saves them
 * to a JSON file so nothing gets lost when the program restarts.
 */
public class Message {
  
    // Some constants to avoid magic numbers everywhere
    private static final int MAX_MESSAGE_LENGTH = 250;     // max character 250
    private static final int MESSAGE_ID_LENGTH = 10;       // 10 digits tracking number
    private static final int SEND_OPTION = 1;              // User presses 1 to send
    private static final int STORE_OPTION = 2;             // User presses 2 to store
    private static final int DISCARD_OPTION = 3;           // User presses 3 to discard
    private static final long MIN_ID = 1_000_000_000L;     // Smallest 10-digit number
    private static final long MAX_ID = 9_999_999_999L;     // Largest 10-digit number
    
    // Stuff that belongs to a single message
    private String messageID;          // Unique ID for this message
    private int messageNumber;         // sequence number (1,2,3...)
    private String recipient;          // reciever (cell number)
    private String messageText;        // The actual words
    private String messageHash;        // code to identify the message
    private boolean isSent;            // is the message send
    private boolean isStored;          // is the message stored
    
    // Stuff that belongs to the whole class – shared across all messages
    private static final List<Message> sentMessages = new ArrayList<>();   // messages that got sent
    private static final List<Message> storedMessages = new ArrayList<>(); // messages saved for later
    private static int totalMessagesSent = 0;        // Amount of messages sent
    private static int nextMessageNumber = 1;        // Next number to assign to a new message 
    
    private final Random random = new Random();            // For generating random IDs
    
    /**
     * That's up to the user to decide later.
     */
    public Message() {
        this.messageID = generateMessageID();   // Give it a new 10-digit ID
        this.isSent = false;                   // Not sent until someone says so
        this.isStored = false;                 // Not stored either
        this.messageNumber = 0;                // Will be set when we actually do something with it
    }
    
    /**
     * Makes a random 10-digit ID. Uses a wide range so chances of collision are tiny.
     * Returns a string like "4283917502".
     */
    private String generateMessageID() {
        long range = MAX_ID - MIN_ID + 1;
        long id = MIN_ID + (long)(random.nextDouble() * range);
        return String.valueOf(id);
    }
    
    /**
     * Checks that the message ID is indeed 10 characters long.
     * Honestly, this is just a sanity check – our generator always makes proper IDs.
     * @return 
     */
    public boolean checkMessageID() {
        return this.messageID != null && this.messageID.length() == MESSAGE_ID_LENGTH;
    }
    
    /**
     * Takes a cell phone number, validates it using the Login class's method,
     * and if it's good, saves it as the recipient. Returns a friendly message.
     * @param recipient
     * @return 
     */
    public String setAndValidateRecipient(String recipient) {
        login loginValidator = new login();   // We need a Login object to use its validator
        if (loginValidator.checkCellPhoneNumber(recipient)) {
            this.recipient = recipient;       // Store it – it's valid
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
    }
    
    /**
     * Just sets the recipient without any checks. Use setAndValidateRecipient instead unless you know what you're doing.
     * @param recipient
     */
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
    
    /**
     * Creates a hash for the message. The hash is made from:
     * - First two digits of the message ID
     * - The message number (assigned when we send or store)
     * - The first and last words of the message text (cleaned of punctuation)
     * Returns the hash in uppercase, or an error if something's missing.
     * @return 
     */
    public String createMessageHash() {
        // We need all three pieces – no shortcuts
        if (this.messageID == null || this.messageText == null || this.messageNumber == 0) {
            return "ERROR: Cannot generate hash - missing message ID, text, or number";
        }
        
        String firstTwo = this.messageID.substring(0, 2);
        String[] words = this.messageText.split("\\s+");
        
        // Just in case the message is empty (though our validation should prevent that)
        if (words.length == 0) {
            this.messageHash = firstTwo + ":" + this.messageNumber + ":EMPTY";
            return this.messageHash.toUpperCase();
        }
        
        // Strip away any punctuation from the first and last words
        String firstWord = words[0].replaceAll("[^a-zA-Z0-9]", "");
        String lastWord = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");
        
        this.messageHash = firstTwo + ":" + this.messageNumber + ":" + firstWord + lastWord;
        return this.messageHash.toUpperCase();
    }
    
    /**
     * Checks the length of the message. If it's 250 characters or less, we store it.
     * Otherwise we tell the user how many characters they need to cut.
     * @param message
     * @return 
     */
    public String validateMessageLength(String message) {
        if (message.length() <= MAX_MESSAGE_LENGTH) {
            this.messageText = message;   // Good to go
            return "Message ready to send.";
        } else {
            int excess = message.length() - MAX_MESSAGE_LENGTH;
            return "Message exceeds " + MAX_MESSAGE_LENGTH + " characters by " + excess + "; please reduce the size.";
        }
    }
    
    /**
     * The main action handler. Based on the user's choice (1, 2, or 3),
     * we either send, store, or discard the message.
     * @param choice
     * @return 
     */
    public String handleMessageAction(int choice) {
        return switch (choice) {
            case SEND_OPTION -> sendMessage();
            case STORE_OPTION -> storeMessage();
            case DISCARD_OPTION -> discardMessage();
            default -> "Invalid option selected.";
        };
    }
    
    /**
     * Actually sends the message. Assigns a number, updates counters,
     * adds to the sent list, and saves everything to file.
     */
    private String sendMessage() {
        this.isSent = true;
        this.messageNumber = nextMessageNumber++;   // Give it the next available number
        totalMessagesSent++;                        // One more sent message
        this.messageHash = createMessageHash();     // Generate hash now that we have a number
        sentMessages.add(this);                     // Keep it in memory
        
        saveAllMessagesToFile();                    // Also write to disk so we don't lose it
        return "Message successfully sent.";
    }
    
    /**
     * Stores the message without sending it. Same as send, but goes to a different list.
     */
    private String storeMessage() {
        this.isStored = true;
        this.messageNumber = nextMessageNumber++;   // Numbers are shared between sent and stored
        this.messageHash = createMessageHash();
        storedMessages.add(this);
        
        saveAllMessagesToFile();
        return "Message successfully stored.";
    }
    
    /**
     * Discards the message – we just say it's gone and do nothing else.
     * The object will be cleaned up by Java's garbage collector later.
     */
    private String discardMessage() {
        return "Message has been discarded and will not be saved.";
    }
    
    /**
     * Writes all sent and stored messages to a file called "messages.json".
     * Also saves the counters so we can pick up where we left off next time.
     * This method overwrites the whole file every time – simpler that way.
     */
    private void saveAllMessagesToFile() {
        try {
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"totalMessagesSent\": ").append(totalMessagesSent).append(",\n");
            json.append("  \"nextMessageNumber\": ").append(nextMessageNumber).append(",\n");
            json.append("  \"sentMessages\": [\n");
            
            // Write each sent message as a JSON object
            for (int i = 0; i < sentMessages.size(); i++) {
                Message msg = sentMessages.get(i);
                json.append("    {\n");
                json.append("      \"messageID\": \"").append(escapeJson(msg.messageID)).append("\",\n");
                json.append("      \"messageNumber\": ").append(msg.messageNumber).append(",\n");
                json.append("      \"recipient\": \"").append(escapeJson(msg.recipient)).append("\",\n");
                json.append("      \"messageText\": \"").append(escapeJson(msg.messageText)).append("\",\n");
                json.append("      \"messageHash\": \"").append(escapeJson(msg.messageHash)).append("\",\n");
                json.append("      \"timestamp\": ").append(System.currentTimeMillis()).append("\n");
                json.append("    }");
                if (i < sentMessages.size() - 1) json.append(",");
                json.append("\n");
            }
            
            json.append("  ],\n");
            json.append("  \"storedMessages\": [\n");
            
            // Same for stored messages
            for (int i = 0; i < storedMessages.size(); i++) {
                Message msg = storedMessages.get(i);
                json.append("    {\n");
                json.append("      \"messageID\": \"").append(escapeJson(msg.messageID)).append("\",\n");
                json.append("      \"messageNumber\": ").append(msg.messageNumber).append(",\n");
                json.append("      \"recipient\": \"").append(escapeJson(msg.recipient)).append("\",\n");
                json.append("      \"messageText\": \"").append(escapeJson(msg.messageText)).append("\",\n");
                json.append("      \"messageHash\": \"").append(escapeJson(msg.messageHash)).append("\",\n");
                json.append("      \"timestamp\": ").append(System.currentTimeMillis()).append("\n");
                json.append("    }");
                if (i < storedMessages.size() - 1) json.append(",");
                json.append("\n");
            }
            
            json.append("  ]\n");
            json.append("}");
            
            // Write everything to the file 
            try (FileWriter file = new FileWriter("messages.json")) {
                file.write(json.toString());
            }
        } catch (IOException e) {
            System.err.println("Error saving messages: " + e.getMessage());
        }
    }
    
    /**
     * Takes a string and escapes any characters that would break JSON syntax.
     * Handles backslashes, quotes, newlines, etc.
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
    
    /**
     * Loads saved messages from "messages.json" when the program starts.
     * If the file doesn't exist, we just start fresh.
     * This is a bit of a hacky parser – in real life we'd use a JSON library,
     * but it works for the format we're saving.
     */
    public static void loadMessagesFromFile() {
        File file = new File("messages.json");
        if (!file.exists()) {
            return;  // No previous data, nothing to load
        }
        
        try {
            String content = new String(Files.readAllBytes(Paths.get("messages.json")));
            
            // Clear whatever we have in memory before loading
            sentMessages.clear();
            storedMessages.clear();
            
            // Find totalMessagesSent value
            int totalSentIndex = content.indexOf("\"totalMessagesSent\":");
            if (totalSentIndex != -1) {
                int start = content.indexOf(":", totalSentIndex) + 1;
                int end = content.indexOf(",", start);
                if (end == -1) end = content.indexOf("}", start);
                String numStr = content.substring(start, end).trim();
                totalMessagesSent = Integer.parseInt(numStr);
            }
            
            // Find nextMessageNumber value
            int nextNumIndex = content.indexOf("\"nextMessageNumber\":");
            if (nextNumIndex != -1) {
                int start = content.indexOf(":", nextNumIndex) + 1;
                int end = content.indexOf(",", start);
                if (end == -1) end = content.indexOf("}", start);
                String numStr = content.substring(start, end).trim();
                nextMessageNumber = Integer.parseInt(numStr);
            }
            
            // Parse the array of sent messages
            int sentStart = content.indexOf("\"sentMessages\":");
            if (sentStart != -1) {
                int arrayStart = content.indexOf("[", sentStart);
                int arrayEnd = findMatchingBracket(content, arrayStart);
                String sentArray = content.substring(arrayStart + 1, arrayEnd);
                parseMessageArray(sentArray, sentMessages);
            }
            
            // Parse the array of stored messages
            int storedStart = content.indexOf("\"storedMessages\":");
            if (storedStart != -1) {
                int arrayStart = content.indexOf("[", storedStart);
                int arrayEnd = findMatchingBracket(content, arrayStart);
                String storedArray = content.substring(arrayStart + 1, arrayEnd);
                parseMessageArray(storedArray, storedMessages);
            }
            
        } catch (IOException e) {
            System.err.println("Error loading messages: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Error parsing number from JSON: " + e.getMessage());
        }
    }
    
    /**
     * Helper that takes a JSON array text (without the outer brackets)
     * and turns each message object into a real Message object, adding it to the given list.
     */
    private static void parseMessageArray(String arrayText, List<Message> targetList) {
        int braceLevel = 0;
        int startObj = -1;
        for (int i = 0; i < arrayText.length(); i++) {
            char c = arrayText.charAt(i);
            if (c == '{') {
                if (braceLevel == 0) {
                    startObj = i;  // Found the start of a message object
                }
                braceLevel++;
            } else if (c == '}') {
                braceLevel--;
                if (braceLevel == 0 && startObj != -1) {
                    String objJson = arrayText.substring(startObj, i + 1);
                    Message msg = parseSingleMessage(objJson);
                    if (msg != null) {
                        targetList.add(msg);
                    }
                    startObj = -1;
                }
            }
        }
    }
    
    /**
     * Parses a single JSON object (like {"messageID":"123", ...}) and returns a Message object.
     * Not super robust, but good enough for our own saved format.
     */
    private static Message parseSingleMessage(String json) {
        try {
            Message msg = new Message();  // Gets a new ID, but we'll overwrite it
            msg.messageID = extractJsonString(json, "messageID");
            msg.messageNumber = extractJsonInt(json, "messageNumber");
            msg.recipient = extractJsonString(json, "recipient");
            msg.messageText = extractJsonString(json, "messageText");
            msg.messageHash = extractJsonString(json, "messageHash");
            // We don't store isSent/isStored in the file – we'll set them based on which list this message ends up in
            msg.isSent = false;
            msg.isStored = false;
            return msg;
        } catch (Exception e) {
            System.err.println("Error parsing message: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Finds a string value for a given key in a JSON object.
     * Example: key "recipient" returns "5551234"
     */
    private static String extractJsonString(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return "";
        int startQuote = json.indexOf("\"", keyIndex + searchKey.length());
        if (startQuote == -1) return "";
        int endQuote = startQuote + 1;
        while (endQuote < json.length()) {
            if (json.charAt(endQuote) == '"' && json.charAt(endQuote - 1) != '\\') {
                break;
            }
            endQuote++;
        }
        if (endQuote >= json.length()) return "";
        return json.substring(startQuote + 1, endQuote);
    }
    
    /**
     * Finds an integer value for a given key in a JSON object.
     * Example: key "messageNumber" returns 42
     */
    private static int extractJsonInt(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return 0;
        int start = keyIndex + searchKey.length();
        // Skip any whitespace
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) end++;
        if (end > start) {
            try {
                return Integer.parseInt(json.substring(start, end));
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }
    
    /**
     * Finds the matching closing bracket for an opening bracket at a given position.
     * Handles nested brackets, because JSON can have objects inside arrays.
     */
    private static int findMatchingBracket(String str, int openIndex) {
        char open = str.charAt(openIndex);
        char close = (open == '[') ? ']' : '}';
        int depth = 1;
        for (int i = openIndex + 1; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == open) depth++;
            else if (c == close) {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }
    
    /**
     * Returns a nicely formatted string of all sent messages.
     * If none have been sent, says so.
     * @return 
     */
    public String displaySentMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent yet.";
        }
        
        StringBuilder output = new StringBuilder("\n=== SENT MESSAGES ===\n");
        for (Message msg : sentMessages) {
            output.append("Message ID: ").append(msg.messageID).append("\n");
            output.append("Message Number: ").append(msg.messageNumber).append("\n");
            output.append("Message Hash: ").append(msg.messageHash).append("\n");
            output.append("Recipient: ").append(msg.recipient).append("\n");
            output.append("Message: ").append(msg.messageText).append("\n");
            output.append("------------------------\n");
        }
        output.append("Total messages sent: ").append(totalMessagesSent).append("\n");
        return output.toString();
    }
    
    /**
     * Returns a nicely formatted string of all stored messages (not sent).
     * If none, says so.
     * @return 
     */
    public String displayStoredMessages() {
        if (storedMessages.isEmpty()) {
            return "No messages have been stored yet.";
        }
        
        StringBuilder output = new StringBuilder("\n=== STORED MESSAGES ===\n");
        for (Message msg : storedMessages) {
            output.append("Message ID: ").append(msg.messageID).append("\n");
            output.append("Message Number: ").append(msg.messageNumber).append("\n");
            output.append("Message Hash: ").append(msg.messageHash).append("\n");
            output.append("Recipient: ").append(msg.recipient).append("\n");
            output.append("Message: ").append(msg.messageText).append("\n");
            output.append("------------------------\n");
        }
        return output.toString();
    }
    
    /**
     * Wipes all messages from memory and resets the counters.
     * Does NOT delete the JSON file – if you load again, old messages will come back.
     * Use with caution.
     */
    public static void clearAllMessages() {
        sentMessages.clear();
        storedMessages.clear();
        totalMessagesSent = 0;
        nextMessageNumber = 1;
    }
    
    // Getters – because sometimes you just need to know
    public String getMessageID() { return messageID; }
    public String getRecipient() { return recipient; }
    public String getMessageText() { return messageText; }
    public String getMessageHash() { return messageHash; }
    public boolean isSent() { return isSent; }
    public boolean isStored() { return isStored; }
    public int getMessageNumber() { return messageNumber; }
    public static int getTotalMessagesSent() { return totalMessagesSent; }
    
    // Setters – mostly for testing, don't use them unless you really have to
    public void setMessageText(String text) { this.messageText = text; }
    public void setMessageNumber(int number) { this.messageNumber = number; }
    public void setMessageHash(String hash) { this.messageHash = hash; }
}

