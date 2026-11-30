public class LockDemo {
    public static void main(String[] args) {

        BankAccount ac1 = new BankAccount();
        BankAccount ac2 = new BankAccount();

        // 2 threads using the SAME object

        Thread t1 = new Thread(
                () -> ac1.withdraw(100), "Thread-1"
        );

        Thread t2 = new Thread(
                () -> ac1.withdraw(200), "Thread-2"
        );

        // Two threads calling the CLASS-level method
        Thread t3 = new Thread(
                BankAccount::bankAnnouncement, "Thread-3"
        );

        Thread t4 = new Thread(
                BankAccount::bankAnnouncement, "Thread-4"
        );

        t1.start();
        t2.start(); // waits since t1 is calling same object instace
        t3.start();
        t4.start(); // wait since t3 is calling same static this


// the below will execute together fine
//        What happens now?
//                Both can execute simultaneously
//        Why?
//        Thread	Method	Lock
//        Thread-1	withdraw()	account1
//        Thread-2	bankAnnouncement()	BankAccount.class
//
//        Different locks. Therefore, they do not block each other.

//        BankAccount account1 = new BankAccount();
//
//        Thread t1 = new Thread(
//                () -> account1.withdraw(100), "Thread-1"
//        );
//
//        Thread t2 = new Thread(
//                () -> BankAccount.bankAnnouncement(), "Thread-2"
//        );
//
//        t1.start();
//        t2.start();






//        Object-level
//        public synchronized void method()
//
//        Lock = this (current object)
//
//        One object, one monitor.
//
//
//                Class-level
//        public static synchronized void method()
//
//        Lock = BankAccount.class
//
//        One class, one class monitor per defining class loader.
    }
}
