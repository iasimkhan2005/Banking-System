import java.util.HashMap;

public class Bank {
   private HashMap<String, Customer> customers;
   private HashMap<String, BankAccount> accounts;

   public Bank() {
      customers = new HashMap<>();
      accounts = new HashMap<>();
   }

   public Customer findCustomer(String customerId) {
      return customers.get(customerId);
   }

   public BankAccount findAccount(String accountNumber) {
      return accounts.get(accountNumber);
   }

   public void registerCustomer(Customer customer) {
      customers.put(customer.getCustomerId(), customer);
   }

   public void registerAccount(BankAccount account) {
      accounts.put(account.getAccountNumber(), account);
   }

   public boolean isCustomerIdTaken(String customerId) {
      return customers.containsKey(customerId);
   }

   public boolean isAccountNumberTaken(String accountNumber) {
      return accounts.containsKey(accountNumber);
   }

   public void showAllCustomers() {
      if (customers.isEmpty()) {
         System.out.println("No customers registered yet.");
         return;
      }
      System.out.println("\n--- Registered Customers ---");
      for (Customer c : customers.values()) {
         System.out.println("ID: " + c.getCustomerId() + " | Name: " + c.getName());
      }
   }
}
