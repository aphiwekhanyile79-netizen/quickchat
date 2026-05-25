/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package quickchat;

/**
 *
 * @author Student
 */
import java.util.regex.Pattern;
import java.util.Scanner;

public class login {
    // Stored user credentials
    private String storedUsername;
    private String storedPassword;
    private String storedCellNumber;
    private String firstName;
    private String lastName;
    
    // Default constructor
    public login() {
        this.storedUsername = "";
        this.storedPassword = "";
        this.storedCellNumber = "";
        this.firstName = "";
        this.lastName = "";
    }
    
    // Parameterized constructor
    public login(String username, String password, String cellNumber, String firstName, String lastName) {
        this.storedUsername = username;
        this.storedPassword = password;
        this.storedCellNumber = cellNumber;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    
    /**
     * Method to check if username contains underscore and is no more than 5 characters long
     * Reference: Based on standard Java regex patterns
     * @param username The username to validate
     * @return true if username is valid, false otherwise
     */
    public boolean checkUserName(String username) {
        // Username must contain underscore and be max 5 characters
        // Pattern: any characters, must include underscore, total length <= 5
        if (username == null || username.length() > 5) {
            return false;
        }
        return username.contains("_");
    }
    
    /**
     * Method to check password complexity:
     * - At least 8 characters long
     * - Contains a capital letter
     * - Contains a number
     * - Contains a special character
     * @param password The password to validate
     * @return true if password meets all requirements, false otherwise
     */
    public boolean checkPasswordComplexity(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasCapital = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;
        
        // Check each character
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasCapital = true;
            } else if (Character.isDigit(c)) {
                hasNumber = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecial = true;
            }
        }
        
        return hasCapital && hasNumber && hasSpecial;
    }
    
    /**
     * Method to validate South African cell phone number
     * Must contain international country code (+27) followed by 9-10 digits
    
     */
    public boolean checkCellPhoneNumber(String cellNumber) {
        // Regex for SA cell number with international code
        // Pattern: +27 followed by 9 digits (starts with 6,7,8)
        // The total length after +27 should be 9 digits (10 characters total including +)
        String regex = "^\\+27[6-8][0-9]{8}$";
        return cellNumber != null && Pattern.matches(regex, cellNumber);
    }
    
    /**
     * Returns registration messages based on validation
     * @param username The username to register
     * @param password The password to register
     * @param cellNumber The cell number to register
     * @return Appropriate registration message
     */
    public String registerUser(String username, String password, String cellNumber) {
        boolean validUsername = checkUserName(username);
        boolean validPassword = checkPasswordComplexity(password);
        boolean validCell = checkCellPhoneNumber(cellNumber);
        
        if (!validUsername) {
            return "Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.";
        } else if (!validPassword) {
            return "Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.";
        } else if (!validCell) {
            return "Cell phone number incorrectly formatted or does not contain international code.";
        } else {
            this.storedUsername = username;
            this.storedPassword = password;
            this.storedCellNumber = cellNumber;
            return "User registered successfully!";
        }
    }
    
    /**
     * Verifies login credentials
     * @param username The entered username
     * @param password The entered password
     * @return true if credentials match stored values
     */
    public boolean loginUser(String username, String password) {
        return this.storedUsername.equals(username) && this.storedPassword.equals(password);
    }
    
    /**
     * Returns login status message
     * @param username The entered username
     * @param password The entered password
     * @return Success or failure message
     */
    public String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Welcome " + firstName + " " + lastName + " it is great to see you again.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
    
    // Getter methods
    public String getStoredUsername() { return storedUsername; }
    public String getStoredPassword() { return storedPassword; }
    public String getStoredCellNumber() { return storedCellNumber; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    
    // Setter methods
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
}

