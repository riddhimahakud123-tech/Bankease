
package entities;

public class Customer {
    private int customerId;
    private String fullName;
    private String emailId;
    private String secretKey;
    private boolean admin;

    public Customer(String fullName, String emailId, String secretKey, boolean admin) {
        this.fullName = fullName;
        this.emailId = emailId;
        this.secretKey = secretKey;
        this.admin = admin;
    }

    public Customer() {}

    // Getters & setters
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getFullName() { return fullName; }
    public String getEmailId() { return emailId; }
    public String getSecretKey() { return secretKey; }
    public boolean isAdmin() { return admin; }
}
