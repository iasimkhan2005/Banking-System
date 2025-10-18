🟡 Task 2 – New Features Explanation

This section explains the funds transfer implementation and the Bank Administrator interface introduced in Task 2.

1️⃣ Intra-Customer Funds Transfer

The intra-customer transfer allows a customer to transfer money between their own accounts

(e.g., from a Savings Account to a Checking Account).

Implementation Logic:

After successful login, the customer selects the source account.

From the account menu, they choose “Transfer to another of your accounts.”

The system lists all other accounts owned by the same customer.

The user provides the destination account number and amount.

The system validates:

The destination account exists.

It belongs to the same customer.

The transfer amount is positive.

The system calls withdraw(amount) on the source account and deposit(amount) on the destination.

Transaction entries with TransactionType.TRANSFER and TransactionStatus.SUCCESS are added to both accounts.

A receipt is printed for the debit and credit sides of the transaction.

This logic reuses polymorphic deposit and withdraw methods of BankAccount, ensuring that

business rules such as minimum balance (SavingsAccount) and overdraft limit (CheckingAccount)

are automatically enforced.

2️⃣ Cross-Customer Funds Transfer

The cross-customer transfer enables a customer to transfer money to another customer's account

within the same bank.

Implementation Logic:

The user selects “Transfer to another customer's account.” from the account menu.

They enter the destination account number and amount.

The system validates:

The destination account exists in the Bank.

The amount is positive.

The system then performs the transfer using a shared helper method:

Withdraws from the source account.

Deposits into the destination account if withdrawal succeeds.

Transaction entries are recorded in both source (debit) and destination (credit) accounts.

A receipt is printed for both transactions.

By centralizing the logic in a performTransfer(source, dest, amount) method, code duplication is avoided.

All account-specific rules continue to apply through polymorphism.

3️⃣ Bank Administrator Interface

A new Admin Portal was introduced with a separate login flow (admin / password) to

clearly separate customer operations from administrative functions.

Admin Functionalities:

View All Customers: Lists all registered customers and their accounts by calling Bank.getAllCustomers().

View All Accounts: Displays all accounts managed by the bank, including type, account number, owner, and balance via Bank.getAllAccounts().

Create New Account for Existing Customer: Uses Bank.findCustomer() to retrieve a customer and Bank.createAccountForCustomer() to add new accounts.

Unblock Customer Accounts: Calls Bank.unblockCustomer(customerId) which internally invokes Customer.unblock() to reset failed login attempts and remove blocks.

Interaction with Bank Object:

The Admin interface never manipulates collections directly.

All operations go through the Bank class to maintain data consistency and encapsulation.

The Bank acts as the central controller, while ATM provides the user/admin interface.

These features extend the original Task 1 system with more complex operations and administrative controls,

while maintaining clean class responsibilities, modularity, and data integrity.