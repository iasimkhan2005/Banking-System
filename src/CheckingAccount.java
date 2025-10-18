
public class CheckingAccount extends BankAccount {
    private static final double OVERDRAFT_LIMIT = -5000.0;

    public CheckingAccount(String accountNumber, String customerId, double initialBalance) {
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
        if (balance - amount < OVERDRAFT_LIMIT) {
            transactions.add(new Transaction(Transaction.TransactionType.WITHDRAWAL, amount, accountNumber, Transaction.TransactionStatus.FAILED_INSUFFICIENT_FUNDS));
            throw new InsufficientFundsException("Cannot withdraw. Overdraft limit exceeded.");
        }
        balance -= amount;
        transactions.add(new Transaction(Transaction.TransactionType.WITHDRAWAL, amount, accountNumber, Transaction.TransactionStatus.SUCCESS));
        System.out.println("Withdrawal successful. New balance: " + balance);
    }
}
