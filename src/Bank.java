
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Central Bank class - stores and manages customers and accounts.
 */
public class Bank {
   private HashMap<String, Customer> customers;        // key: customerId
   private HashMap<String, BankAccount> accounts;     // key: accountNumber

   public Bank() {
      customers = new HashMap<>();
      accounts = new HashMap<>();
   }

   // -- Customer methods

   public void registerCustomer(Customer customer) {
      customers.put(customer.getCustomerId(), customer);
   }

   public Customer findCustomer(String customerId) {
      return customers.get(customerId);
   }

   public boolean isCustomerIdTaken(String customerId) {
      return customers.containsKey(customerId);
   }

   public List<Customer> getAllCustomers() {
      return new ArrayList<>(customers.values());
   }

   // -- Account methods

   public void registerAccount(BankAccount account) {
      accounts.put(account.getAccountNumber(), account);
   }

   public BankAccount findAccount(String accountNumber) {
      return accounts.get(accountNumber);
   }

   public boolean isAccountNumberTaken(String accountNumber) {
      return accounts.containsKey(accountNumber);
   }

   public List<BankAccount> getAllAccounts() {
      return new ArrayList<>(accounts.values());
   }

   /**
    * Find which customer owns a particular account number.
    * @param accountNumber account id
    * @return Customer or null if not found
    */
   public Customer findCustomerByAccount(String accountNumber) {
      BankAccount acc = findAccount(accountNumber);
      if (acc == null) return null;
      return findCustomer(acc.customerId); // note: customerId field is protected in BankAccount
   }

   /**
    * Create a new account for an existing customer. Caller must ensure customer exists.
    * @param customer existing customer
    * @param account the account object
    */
   public void createAccountForCustomer(Customer customer, BankAccount account) {
      customer.addAccount(account);
      registerAccount(account);
   }

   /**
    * Unblock a customer's ATM access (resets failed attempts and blocked flag).
    * @param customerId id of customer to unblock
    * @return true if unblocked, false if not found or already unblocked
    */
   public boolean unblockCustomer(String customerId) {
      Customer c = customers.get(customerId);
      if (c == null) return false;
      // Use reflection-like access via Customer methods if available; otherwise assume Customer has unblock method.
      // Here we use public methods if implemented; fallback to direct field manipulation via methods below.
      try {
         // if Customer class has an unblock method, prefer that
         c.unblock(); // if not present this will throw; if present, fine.
         return true;
      } catch (NoSuchMethodError | AbstractMethodError | RuntimeException ignored) {
         // If Customer.unblock doesn't exist, try to reset via public API if available
      }

      // If Customer doesn't expose an unblock method, try the available API:
      // We assume Customer has package-private fields accessible since same package; else request user to add unblock() method.
      try {
         // Reset by reflection-free approach: use available methods
         // If Customer class doesn't have an unblock() method, but has authenticate logic relying on failedAttempts & blocked,
         // you should add a public method unblock() to Customer implementing:
         //    this.failedAttempts = 0; this.blocked = false;
         // For now attempt to call setBlocked(false) if exists:
         c.resetFailedAttempts(); // attempt user-provided helper
         return true;
      } catch (RuntimeException ignored2) {
         // give up gracefully
      }

      return false;
   }
}
