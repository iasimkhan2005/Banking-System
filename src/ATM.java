import java.util.Scanner;
import java.util.UUID;

public class ATM {
    private Bank bank;
    private Scanner scanner;

    public ATM(Bank bank) {
        this.bank = bank;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            System.out.println("\n=== Welcome to the ATM System ===");
            System.out.println("1. Register New Customer");
            System.out.println("2. Login");
            System.out.println("3. Show All Customers");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    registerCustomer();
                    break;
                case "2":
                    login();
                    break;
                case "3":
                    bank.showAllCustomers();
                    break;
                case "4":
                    System.out.println("Thank you for using the ATM. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void registerCustomer() {
        System.out.println("\n=== Customer Registration ===");
        String customerId;
        while (true) {
            System.out.print("Enter Customer ID: ");
            customerId = scanner.nextLine();
            if (bank.isCustomerIdTaken(customerId)) {
                System.out.println("This Customer ID is already taken. Try another.");
            } else {
                break;
            }
        }

        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Set a 4-digit PIN: ");
        String pin = scanner.nextLine();

        Customer customer = new Customer(customerId, name, pin);
        bank.registerCustomer(customer);

        System.out.println("Do you want to create an account for this customer now? (y/n)");
        String resp = scanner.nextLine();
        if (resp.equalsIgnoreCase("y")) {
            createAccountForCustomer(customer);
        }
        System.out.println("Customer registered successfully!");
    }

    private void createAccountForCustomer(Customer customer) {
        while (true) {
            System.out.println("\nSelect Account Type:");
            System.out.println("1. Savings Account");
            System.out.println("2. Checking Account");
            System.out.println("3. Cancel");
            System.out.print("Choose: ");
            String option = scanner.nextLine();

            if (option.equals("3")) return;

            System.out.print("Enter initial deposit amount: ");
            double amount = Double.parseDouble(scanner.nextLine());

            String accNumber;
            do {
                accNumber = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            } while (bank.isAccountNumberTaken(accNumber));

            BankAccount account = null;
            if (option.equals("1")) {
                account = new SavingsAccount(accNumber, customer.getCustomerId(), amount);
            } else if (option.equals("2")) {
                account = new CheckingAccount(accNumber, customer.getCustomerId(), amount);
            } else {
                System.out.println("Invalid option.");
                continue;
            }

            customer.addAccount(account);
            bank.registerAccount(account);
            System.out.println("Account created successfully! Account Number: " + accNumber);

            System.out.print("Do you want to create another account? (y/n): ");
            String again = scanner.nextLine();
            if (!again.equalsIgnoreCase("y")) break;
        }
    }

    private void login() {
        System.out.println("\n=== Login ===");
        System.out.print("Enter Customer ID: ");
        String customerId = scanner.nextLine();
        Customer customer = bank.findCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer not found!");
            return;
        }

        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        try {
            if (customer.authenticate(pin)) {
                if (customer.getAccounts().isEmpty()) {
                    System.out.println("You don't have any accounts yet. Let's create one!");
                    createAccountForCustomer(customer);
                }
                showAccountMenu(customer);
            } else {
                System.out.println("Incorrect PIN.");
            }
        } catch (AccountBlockedException e) {
            System.out.println(e.getMessage());
        }
    }

    private void showAccountMenu(Customer customer) {
        while (true) {
            System.out.println("\n=== Account Selection ===");
            for (int i = 0; i < customer.getAccounts().size(); i++) {
                BankAccount acc = customer.getAccounts().get(i);
                System.out.println((i + 1) + ". " + acc.getAccountNumber() + " (Balance: " + acc.getBalance() + ")");
            }
            System.out.println((customer.getAccounts().size() + 1) + ". Add New Account");
            System.out.println((customer.getAccounts().size() + 2) + ". Logout");
            System.out.print("Choose: ");
            int choice = Integer.parseInt(scanner.nextLine());

            if (choice == customer.getAccounts().size() + 1) {
                createAccountForCustomer(customer);
            } else if (choice == customer.getAccounts().size() + 2) {
                System.out.println("Logged out successfully!");
                return;
            } else if (choice > 0 && choice <= customer.getAccounts().size()) {
                handleAccountOperations(customer.getAccounts().get(choice - 1));
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void handleAccountOperations(BankAccount selected) {
        while (true) {
            System.out.println("\n--- Account Menu (" + selected.getAccountNumber() + ") ---");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. View Transaction History");
            System.out.println("5. Go Back");
            System.out.print("Choose: ");
            String opt = scanner.nextLine();

            switch (opt) {
                case "1":
                    System.out.println("Current Balance: " + selected.getBalance());
                    break;
                case "2":
                    System.out.print("Enter deposit amount: ");
                    double dep = Double.parseDouble(scanner.nextLine());
                    selected.deposit(dep);
                    break;
                case "3":
                    System.out.print("Enter withdrawal amount: ");
                    double w = Double.parseDouble(scanner.nextLine());
                    try {
                        selected.withdraw(w);
                    } catch (InsufficientFundsException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "4":
                    selected.printTransactionHistory();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        ATM atm = new ATM(bank);
        atm.start();
    }
}
