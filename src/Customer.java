
import java.util.ArrayList;

public class Customer {
    private String customerId;
    private String name;
    private String pin;
    private int failedAttempts;
    private boolean blocked;
    private ArrayList<BankAccount> accounts;

    public Customer(String customerId, String name, String pin) {
        this.customerId = customerId;
        this.name = name;
        this.pin = pin;
        this.accounts = new ArrayList<>();
        this.failedAttempts = 0;
        this.blocked = false;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void addAccount(BankAccount account) {
        accounts.add(account);
    }

    public ArrayList<BankAccount> getAccounts() {
        return accounts;
    }

    public void unblock() {
        this.failedAttempts = 0;
        this.blocked = false;
    }
    public void resetFailedAttempts() {
        this.failedAttempts = 0;
    }

    public boolean authenticate(String pin) throws AccountBlockedException {
        if (blocked) throw new AccountBlockedException("Account is blocked due to multiple failed attempts.");
        if (this.pin.equals(pin)) {
            failedAttempts = 0;
            return true;
        } else {
            failedAttempts++;
            if (failedAttempts >= 3) blocked = true;
            return false;
        }
    }
}
