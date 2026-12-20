import java.math.BigDecimal;

public class Account {

    private int accountId;
    private String accountHolder;
    private String accountNumber;
    private BigDecimal balance;

    public Account(int accountId, String accountHolder,
                   String accountNumber, BigDecimal balance) {

        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}