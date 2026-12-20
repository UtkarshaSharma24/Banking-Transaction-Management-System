import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {

    private int transactionId;
    private String transactionType;
    private BigDecimal amount;
    private String description;
    private Timestamp date;

    public Transaction(int transactionId, String transactionType,
                       BigDecimal amount, String description,
                       Timestamp date) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    public void display() {

        System.out.println(
            transactionId + " | " +
            transactionType + " | " +
            amount + " | " +
            description + " | " +
            date
        );
    }
}