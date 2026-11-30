public class BankAccount {
    private int balance = 1000;


    // Object level lock
    // lock belongs to the current object (this).
    public synchronized void withdraw(int amt) {
        System.out.println(
                Thread.currentThread().getName() + " entered withdraw()"
        );

        balance = balance - amt;
        System.out.println(
                Thread.currentThread().getName() + " balance: " + balance
        );
    }

    // class level lock
    // lock belongs to BankAccount.class

    public static synchronized void bankAnnouncement(){
        System.out.println(
                Thread.currentThread().getName()+" entered announcement()"
        );

        System.out.println("Bank-wide announcement running....");
    }
}
