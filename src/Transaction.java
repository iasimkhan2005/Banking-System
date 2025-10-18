
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    public enum TransactionType { DEPOSIT, WITHDRAWAL, TRANSFER }
    public enum TransactionStatus { SUCCESS, FAILED_INSUFFICIENT_FUNDS, FAILED_INVALID_ACCOUNT }

    private String transactionId;
    private TransactionType type;
    private double amount;
    private LocalDateTime dateTime;
    private String accountNumber;
    private TransactionStatus status;

    public Transaction(TransactionType type, double amount, String accountNumber, TransactionStatus status) {
        this.transactionId = UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
        this.accountNumber = accountNumber;
        this.status = status;
    }

    @Override
    public String toString() {
        return "Transaction ID: " + transactionId +
                ", Type: " + type +
                ", Amount: " + amount +
                ", Date: " + dateTime +
                ", Account: " + accountNumber +
                ", Status: " + status;
    }
}
