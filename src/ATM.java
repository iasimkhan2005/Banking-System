import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * ATM class - handles user menus, customer flows, transfers and an admin portal.
 */
public class ATM {
    private Bank bank;
    private Scanner scanner;

    // Admin credentials (simple hardcoded for lab)
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "password";

    public ATM(Bank bank) {
        this.bank = bank;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            System.out.println("\n=== ATM System ===");
            System.out.println("1. Register New Customer");
            System.out.println("2. Customer Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Show All Customers");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": registerCustomer(); break;
                case "2": customerLogin(); break;
                case "3": adminLogin(); break;
                case "4": showAllCustomers(); break;
                case "5": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid option. Try again."); break;
            }
        }
    }

    // ------------------ Customer & Account Flows ------------------

    private void registerCustomer() {
        System.out.println("\n--- Register New Customer ---");
        String customerId;
        while (true) {
            System.out.print("Enter desired Customer ID (no spaces): ");
            customerId = scanner.nextLine().trim();
            if (customerId.isEmpty()) {
                System.out.println("Customer ID cannot be empty.");
                continue;
            }
            if (bank.isCustomerIdTaken(customerId)) {
                System.out.println("That ID is already taken. Try another.");
            } else {
                break;
            }
        }
        System.out.print("Full name: ");
        String name = scanner.nextLine().trim();
        String pin;
        while (true) {
            System.out.print("Set a 4-digit PIN: ");
            pin = scanner.nextLine().trim();
            if (pin.matches("\\d{4}")) break;
            System.out.println("PIN must be exactly 4 digits.");
        }

        Customer customer = new Customer(customerId, name, pin);
        bank.registerCustomer(customer);
        System.out.println("Customer registered successfully!");

        System.out.print("Create an account for this customer now? (y/n): ");
        String resp = scanner.nextLine().trim();
        if (resp.equalsIgnoreCase("y")) {
            createAccountForCustomer(customer);
        }
    }

    private void createAccountForCustomer(Customer customer) {
        while (true) {
            System.out.println("\nSelect account type:");
            System.out.println("1. Savings Account");
            System.out.println("2. Checking Account");
            System.out.println("3. Cancel");
            System.out.print("Choice: ");
            String opt = scanner.nextLine().trim();
            if (opt.equals("3")) return;

            double initial = 0.0;
            try {
                System.out.print("Initial deposit amount: ");
                initial = Double.parseDouble(scanner.nextLine().trim());
                if (initial < 0) {
                    System.out.println("Amount cannot be negative.");
                    continue;
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Try again.");
                continue;
            }

            String accNum;
            do {
                accNum = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            } while (bank.isAccountNumberTaken(accNum));

            BankAccount newAcc = null;
            if (opt.equals("1")) {
                newAcc = new SavingsAccount(accNum, customer.getCustomerId(), initial);
            } else if (opt.equals("2")) {
                newAcc = new CheckingAccount(accNum, customer.getCustomerId(), initial);
            } else {
                System.out.println("Invalid type selected.");
                continue;
            }

            bank.createAccountForCustomer(customer, newAcc);
            System.out.println("Account created: " + accNum + " for customer " + customer.getCustomerId());

            System.out.print("Create another account for this customer? (y/n): ");
            String again = scanner.nextLine().trim();
            if (!again.equalsIgnoreCase("y")) break;
        }
    }

    private void customerLogin() {
        System.out.println("\n--- Customer Login ---");
        System.out.print("Customer ID: ");
        String customerId = scanner.nextLine().trim();
        Customer customer = bank.findCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        System.out.print("PIN: ");
        String pin = scanner.nextLine().trim();

        try {
            if (!customer.authenticate(pin)) {
                System.out.println("Incorrect PIN.");
                return;
            }
        } catch (AccountBlockedException e) {
            System.out.println("Access blocked: " + e.getMessage());
            return;
        }

        if (customer.getAccounts().isEmpty()) {
            System.out.println("No accounts found. Let's create one for you.");
            createAccountForCustomer(customer);
        }

        showAccountSelectionMenu(customer);
    }

    private void showAccountSelectionMenu(Customer customer) {
        while (true) {
            System.out.println("\n--- Accounts for " + customer.getName() + " (" + customer.getCustomerId() + ") ---");
            List<BankAccount> accounts = customer.getAccounts();
            for (int i = 0; i < accounts.size(); i++) {
                BankAccount acc = accounts.get(i);
                System.out.println((i + 1) + ". " + acc.getAccountNumber() + " - Balance: " + acc.getBalance() + " (" + acc.getClass().getSimpleName() + ")");
            }
            System.out.println((accounts.size() + 1) + ". Create New Account");
            System.out.println((accounts.size() + 2) + ". Logout");
            System.out.print("Choose: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input.");
                continue;
            }

            if (choice == accounts.size() + 1) {
                createAccountForCustomer(customer);
            } else if (choice == accounts.size() + 2) {
                System.out.println("Logged out.");
                return;
            } else if (choice > 0 && choice <= accounts.size()) {
                handleAccountMenu(accounts.get(choice - 1), customer);
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void handleAccountMenu(BankAccount account, Customer customer) {
        while (true) {
            System.out.println("\n--- Account: " + account.getAccountNumber() + " (" + account.getClass().getSimpleName() + ") ---");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. View Transactions");
            System.out.println("5. Transfer Funds (to another of your accounts)");
            System.out.println("6. Transfer Funds (to another customer's account)");
            System.out.println("7. Back");
            System.out.print("Choose: ");
            String opt = scanner.nextLine().trim();

            switch (opt) {
                case "1":
                    System.out.println("Balance: " + account.getBalance());
                    break;
                case "2":
                    depositToAccount(account);
                    break;
                case "3":
                    withdrawFromAccount(account);
                    break;
                case "4":
                    account.printTransactionHistory();
                    break;
                case "5":
                    transferWithinCustomer(account, customer);
                    break;
                case "6":
                    transferToOtherCustomer(account);
                    break;
                case "7":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void depositToAccount(BankAccount account) {
        try {
            System.out.print("Enter deposit amount: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }
            account.deposit(amount);
            printReceipt("DEPOSIT", amount, account.getAccountNumber(), account.getBalance());
        } catch (NumberFormatException ex) {
            System.out.println("Invalid amount.");
        }
    }

    private void withdrawFromAccount(BankAccount account) {
        try {
            System.out.print("Enter withdrawal amount: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }
            try {
                account.withdraw(amount);
                printReceipt("WITHDRAWAL", amount, account.getAccountNumber(), account.getBalance());
            } catch (InsufficientFundsException e) {
                System.out.println("Failed: " + e.getMessage());
            }
        } catch (NumberFormatException ex) {
            System.out.println("Invalid amount.");
        }
    }

    // Transfer between accounts owned by the same customer
    private void transferWithinCustomer(BankAccount source, Customer owner) {
        List<BankAccount> accounts = owner.getAccounts();
        if (accounts.size() < 2) {
            System.out.println("You need at least two accounts to transfer between them.");
            return;
        }
        System.out.println("Select destination account:");
        for (int i = 0; i < accounts.size(); i++) {
            BankAccount acc = accounts.get(i);
            if (acc.getAccountNumber().equals(source.getAccountNumber())) continue;
            System.out.println((i + 1) + ". " + acc.getAccountNumber() + " (" + acc.getClass().getSimpleName() + ") - Balance: " + acc.getBalance());
        }
        System.out.print("Enter destination account number: ");
        String destAccNo = scanner.nextLine().trim();
        BankAccount dest = bank.findAccount(destAccNo);
        if (dest == null) {
            System.out.println("Destination account not found.");
            return;
        }
        if (!dest.customerId.equals(owner.getCustomerId())) {
            System.out.println("That account is not owned by you. Use cross-customer transfer option.");
            return;
        }

        try {
            System.out.print("Enter amount to transfer: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }
            performTransfer(source, dest, amount);
            System.out.println("Transfer successful.");
        } catch (NumberFormatException ex) {
            System.out.println("Invalid amount.");
        }
    }

    // Transfer to other customer's account by account number
    private void transferToOtherCustomer(BankAccount source) {
        System.out.print("Enter destination account number: ");
        String destAccNo = scanner.nextLine().trim();
        BankAccount dest = bank.findAccount(destAccNo);
        if (dest == null) {
            System.out.println("Destination account not found.");
            return;
        }
        try {
            System.out.print("Enter amount to transfer: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }
            performTransfer(source, dest, amount);
            System.out.println("Transfer successful.");
        } catch (NumberFormatException ex) {
            System.out.println("Invalid amount.");
        }
    }

    /**
     * Performs the movement of money and logs transactions on both accounts.
     */
    private void performTransfer(BankAccount source, BankAccount dest, double amount) {
        // withdraw from source (obey account rules)
        try {
            source.withdraw(amount);
            // if withdraw successful, deposit to destination
            dest.deposit(amount);

            // Log transfer transactions (two entries: debit and credit)
            Transaction t1 = new Transaction(Transaction.TransactionType.TRANSFER, amount, source.getAccountNumber(), Transaction.TransactionStatus.SUCCESS);
            source.transactions.add(t1);

            Transaction t2 = new Transaction(Transaction.TransactionType.TRANSFER, amount, dest.getAccountNumber(), Transaction.TransactionStatus.SUCCESS);
            dest.transactions.add(t2);

            // Print receipts for both sides
            printReceipt("TRANSFER (DEBIT)", amount, source.getAccountNumber(), source.getBalance());
            printReceipt("TRANSFER (CREDIT)", amount, dest.getAccountNumber(), dest.getBalance());

        } catch (InsufficientFundsException e) {
            // Log failed transaction on source
            Transaction tFail = new Transaction(Transaction.TransactionType.TRANSFER, amount, source.getAccountNumber(), Transaction.TransactionStatus.FAILED_INSUFFICIENT_FUNDS);
            source.transactions.add(tFail);
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    private void printReceipt(String type, double amount, String accountNumber, double newBalance) {
        System.out.println("\n--- Receipt ---");
        System.out.println("Type: " + type);
        System.out.println("Account: " + accountNumber);
        System.out.println("Amount: " + amount);
        System.out.println("New Balance: " + newBalance);
        System.out.println("Time: " + java.time.LocalDateTime.now());
        System.out.println("---------------\n");
    }

    private void showAllCustomers() {
        List<Customer> customers = bank.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers registered yet.");
            return;
        }
        System.out.println("\n--- Customers ---");
        for (Customer c : customers) {
            System.out.println("ID: " + c.getCustomerId() + " | Name: " + c.getName() + " | Accounts: " + c.getAccounts().size());
        }
    }


    // ------------------ Admin Portal ------------------

    private void adminLogin() {
        System.out.println("\n--- Admin Login ---");
        System.out.print("Username: ");
        String user = scanner.nextLine().trim();
        System.out.print("Password: ");
        String pass = scanner.nextLine().trim();

        if (ADMIN_USER.equals(user) && ADMIN_PASS.equals(pass)) {
            System.out.println("Welcome, admin.");
            adminMenu();
        } else {
            System.out.println("Invalid admin credentials.");
        }
    }

    private void adminMenu() {
        while (true) {
            System.out.println("\n--- Admin Portal ---");
            System.out.println("1. View All Customers");
            System.out.println("2. View All Accounts");
            System.out.println("3. Create New Account for Existing Customer");
            System.out.println("4. Unblock Customer Account");
            System.out.println("5. Logout");
            System.out.print("Choose: ");
            String opt = scanner.nextLine().trim();

            switch (opt) {
                case "1":
                    adminViewCustomers();
                    break;
                case "2":
                    adminViewAccounts();
                    break;
                case "3":
                    adminCreateAccountForCustomer();
                    break;
                case "4":
                    adminUnblockCustomer();
                    break;
                case "5":
                    System.out.println("Admin logged out.");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void adminViewCustomers() {
        List<Customer> customers = bank.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers.");
            return;
        }
        System.out.println("\n--- All Customers ---");
        for (Customer c : customers) {
            System.out.println("ID: " + c.getCustomerId() + " | Name: " + c.getName());
            for (BankAccount acc : c.getAccounts()) {
                System.out.println("   - " + acc.getAccountNumber() + " (" + acc.getClass().getSimpleName() + ") : " + acc.getBalance());
            }
        }
    }

    private void adminViewAccounts() {
        List<BankAccount> accounts = bank.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts.");
            return;
        }
        System.out.println("\n--- All Accounts ---");
        for (BankAccount a : accounts) {
            System.out.println("Account: " + a.getAccountNumber() + " | Type: " + a.getClass().getSimpleName()
                    + " | CustomerID: " + a.customerId + " | Balance: " + a.getBalance());
        }
    }

    private void adminCreateAccountForCustomer() {
        System.out.print("Enter existing customer ID: ");
        String id = scanner.nextLine().trim();
        Customer c = bank.findCustomer(id);
        if (c == null) {
            System.out.println("Customer not found.");
            return;
        }
        createAccountForCustomer(c);
    }

    private void adminUnblockCustomer() {
        System.out.print("Enter customer ID to unblock: ");
        String id = scanner.nextLine().trim();
        Customer c = bank.findCustomer(id);
        if (c == null) {
            System.out.println("Customer not found.");
            return;
        }

        // We expect Customer class to expose an unblock() method. If not present, admin can't unblock.
        try {
            c.unblock(); // please add this method to Customer.java if not present
            System.out.println("Customer " + id + " has been unblocked.");
        } catch (RuntimeException e) {
            // fallback: try resetFailedAttempts
            try {
                c.resetFailedAttempts();
                System.out.println("Customer " + id + " has been unblocked (via reset).");
            } catch (RuntimeException ex) {
                System.out.println("Unable to unblock customer - please implement Customer.unblock() or Customer.resetFailedAttempts()");
            }
        }
    }

    // ------------------ main ------------------

    public static void main(String[] args) {
        Bank bank = new Bank();
        ATM atm = new ATM(bank);
        atm.start();
    }
}
