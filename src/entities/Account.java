package entities;

public class Account {
    private int accNo;
    private int ownerId;
    private double balance;
    private String state;

    public Account(int ownerId, double balance) {
        this.ownerId = ownerId;
        this.balance = balance;
        this.state = "ACTIVE";
    }

    public Account() {}

    public int getAccNo() { return accNo; }
    public void setAccNo(int accNo) { this.accNo = accNo; }
    public int getOwnerId() { return ownerId; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}
