public class SingletonWithAllVariations {


    // 1. Eager Initialization
//    public class DatabaseConfig {
//
//        private static final DatabaseConfig INSTANCE =
//                new DatabaseConfig();
//
//        private DatabaseConfig() {
//        }
//
//        public static DatabaseConfig getInstance() {
//            return INSTANCE;
//        }
//    }

//    Advantages:
//            - Thread-safe without explicit synchronization.
//            - Simple implementation.
//    Disadvantages:
//            - Instance is created even if nobody uses it.
//- Cannot easily handle expensive initialization that should be deferred.



//    2. Lazy Initialization
//    public class DatabaseConfig {
//
//        private static DatabaseConfig instance;
//
//        private DatabaseConfig() {
//        }
//
//        public static DatabaseConfig getInstance() {
//
//            if (instance == null) {
//                instance = new DatabaseConfig();
//            }
//
//            return instance;
//        }
//    }

//    Not thread-safe
//    Imagine two threads:
//    Thread 1	                Thread 2
//    Checks instance == null
//                              Checks instance == null
//    Creates object A
//                              Creates object B
//    Returns A	                Returns B
//
//    Two objects have been created. Singleton is broken.



//    Implementation 3: Synchronized method
//    public class DatabaseConfig {
//        private static DatabaseConfig instance;
//        private DatabaseConfig{
//
//        }
//        public static synchronized DatabaseConfig getInstance(){
//            if(instance==null){
//                instance = new DatabaseConfig();
//            }
//            return instance;
//        }
//    }

//    Now only one thread can execute the method at a time.
//   Disadvantage: Every invocation acquires the monitor lock, even after the instance has been created.






//    Implementation 4: Double-checked locking
//        public class DatabaseConfig{
//            private static volatile DatabaseConfig instance;
//            private DatabaseConfig(){
//            }
//            private static DatabaseConfig getInstance(){
//                if(instance==null){
//
//                    synchronized (DatabaseConfig.class){
//
//                        if(instance==null){
//                            instance= new DatabaseConfig();
//                        }
//                    }
//                }
//                return instance;
//            }
//        }


//    Why two null checks?
// - First check: Avoid acquiring the lock on every invocation.
// - Second check: Another thread might have created the instance while the current thread was waiting for the lock.

//    Why is volatile necessary?
//
//    This is where an interviewer may go deeper.
//
//    Object creation is conceptually composed of three operations:
//            1. Allocate memory.
//            2. Initialize the object.
//3. Assign the reference to the variable.
//    Without appropriate ordering guarantees, another thread could observe a reference before the object is fully initialized.
//
//    volatile provides visibility and ordering guarantees through the Java Memory Model.
//
//    It establishes a happens-before relationship between a volatile write and subsequent reads of that variable.




//    Implementation 5: Bill Pugh Singleton
//    public class DatabaseConfig {
//
//        private DatabaseConfig() {
//        }
//
//        private static class Holder {
//            private static final DatabaseConfig INSTANCE =
//                    new DatabaseConfig();
//        }
//
//        public static DatabaseConfig getInstance() {
//            return Holder.INSTANCE;
//        }
//    }

//    Why is this interesting?
//            - Lazy initialization.
//            - Thread-safe.
//- No explicit synchronized method.
//- JVM class initialization guarantees thread safety.


//    Implementation 6: Enum Singleton
//        public enum DatabaseConfig {
//
//            INSTANCE;
//
//            public void connect() {
//                System.out.println("Connecting...");
//            }
//        }

//    Usage:
//            DatabaseConfig.INSTANCE.connect();

//Enum Singleton is particularly robust because Java provides serialization guarantees and prevents ordinary reflective instantiation of enum constants.



//    Q Can serialization break Singleton?
//
//    Yes. Deserialization of a normal Serializable Singleton can create another object.
//
//    One solution is:
//    protected Object readResolve() {
//        return getInstance();
//    }
//
//
//    This tells Java serialization to return the existing instance.

}
