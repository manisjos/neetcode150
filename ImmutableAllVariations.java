public class ImmutableAllVariations {

//    What makes this immutable?
//            1. Class is final, so nobody can extend it and introduce mutable behaviour.
//              2. Fields are private.
//            3. Fields are final.
//            4. No setters.
//            5. All fields are initialized through the constructor.
//          6. No mutable internal objects are exposed.

//    public final class Trade {
//
//        private final String tradeId;
//        private final double amount;
//        private final String currency;
//
//        public Trade(String tradeId,
//                     double amount,
//                     String currency) {
//
//            this.tradeId = tradeId;
//            this.amount = amount;
//            this.currency = currency;
//        }
//
//        public String getTradeId() {
//            return tradeId;
//        }
//
//        public double getAmount() {
//            return amount;
//        }
//
//        public String getCurrency() {
//            return currency;
//        }
//    }




//    Step 2: What if the class contains a mutable object?

//    public class Trade {
//
//        private final String tradeId;
//        private final Date tradeDate;
//
//        public Trade(String tradeId, Date tradeDate) {
//            this.tradeId = tradeId;
//            this.tradeDate = tradeDate;
//        }
//
//        public Date getTradeDate() {
//            return tradeDate;
//        }
//    }

//    Is this immutable?
//
//    No!
//
//    Even though tradeDate is final, the Date object itself is mutable.
//
//    Someone can do this:
//    Date date = new Date();
//
//    Trade trade = new Trade("T101", date);
//
//      // External modification
//      date.setTime(0);
//
//      // Internal state of trade has changed!
//    Even the getter exposes the internal mutable object.


//    Step 3: Correct implementation – Defensive copying

//    public final class Trade {
//
//        private final String tradeId;
//        private final Date tradeDate;
//
//        public Trade(String tradeId, Date tradeDate) {
//
//            this.tradeId = tradeId;
//
//            this.tradeDate =
//                    new Date(tradeDate.getTime());
//        }
//
//        public String getTradeId() {
//            return tradeId;
//        }
//
//        public Date getTradeDate() {
//
//            return new Date(tradeDate.getTime());
//        }
//    }

//    Notice two defensive copies:
//            - Constructor: Protects against external modification.
//            - Getter: Protects internal state from modification through returned references.

//    What is defensive copying?
//    Defensive copying is creating a detached clone/copy of a mutable object at trust boundaries (entering constructors and leaving getters) so that external code cannot mutate internal state through shared references.
//
//    Constructor (Input): Copy incoming mutable arguments before validating them to prevent TOCTOU (Time-of-Check to Time-of-Use) race conditions where another thread mutates the object between validation and assignment.
//
//    Getter (Output): Return a fresh copy (or unmodifiable view/copy) so the caller cannot alter the internal instance.

//
//    Why are immutable objects naturally thread-safe?
//    Concurrency bugs arise from shared mutable state.
//    Because an immutable object's state is fixed at construction and never changes:No Race Conditions: Multiple threads can read fields concurrently without locks, synchronized blocks, or volatile reads.Safe Publication Guarantee (JMM): Under the Java Memory Model (JSR-133), if an object is properly constructed (i.e., the this reference does not escape during construction), all threads are guaranteed to see the initialized values of its final fields without explicit synchronization.6. How does Java's String class achieve immutability?java.lang.String enforces immutability through five structural design choices:final class: public final class String prevents subclassing and method overriding.private final backing array: Internally stores characters in private final byte[] value (Java 9+ Compact Strings; char[] in Java 8 and earlier) and private final byte coder.No mutator methods or exposed references: Methods like substring(), concat(), and replace() always return a new String instance rather than modifying value. The internal byte[] is never returned directly.Defensive copying on construction: Constructors like new String(char[] value) use Arrays.copyOf() so external changes to the input array do not affect the String.Cached hash safety: Because value never changes, String safely caches its hashCode() in a non-final private int hash field (benign data race) for $O(1)$ subsequent lookups in hash-based collections.

}
