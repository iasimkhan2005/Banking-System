
public class SavingsAccount extends BankAccount {
    private static final double MIN_BALANCE = 1000.0;

    public SavingsAccount(String accountNumber, String customerId, double initialBalance) {
        super(accountNumber, customerId, initialBalance);
    }

    @Override
    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Transaction(Transaction.TransactionType.DEPOSIT, amount, accountNumber, Transaction.TransactionStatus.SUCCESS));
        System.out.println("Deposit successful. New balance: " + balance);
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (balance - amount < MIN_BALANCE) {
            transactions.add(new Transaction(Transaction.TransactionType.WITHDRAWAL, amount, accountNumber, Transaction.TransactionStatus.FAILED_INSUFFICIENT_FUNDS));
            throw new InsufficientFundsException("Cannot withdraw. Minimum balance must be maintained.");
        }
        balance -= amount;
        transactions.add(new Transaction(Transaction.TransactionType.WITHDRAWAL, amount, accountNumber, Transaction.TransactionStatus.SUCCESS));
        System.out.println("Withdrawal successful. New balance: " + balance);
    }
}
