public class ReverseALinkedList {
//    We need three variables:
//    prev - Keeps track of the previous node
//    current - Node we are currently processing
//    next - Temporarily saves the next node

    public static Node reverse(Node head) {
        Node prev = null;
        // since Node 1 being the last in the new reversed structure
        // hence prev = null

        Node current = head;

        while (current != null) {

            // 1. Save the next node before changing the current node's pointer.
            Node next = current.next;

            // 2. Reverse the pointer
            current.next = prev;

            // 3. Move prev forward
            prev = current;

            // 4. Move current forward
            current = next; // incrementing index position to process
        }
        return prev;
    }

    public static void main(String[] args) {
        Node head = new Node(1);
        head.next = new Node(2);
        head.next.next = new Node(3);


        printLL("Before",head);
        head = reverse(head);
        printLL("After",head);
    }

    static void printLL(String lbl, Node head) {
        StringBuilder sb = new StringBuilder(lbl).append(": ");
        Node curr = head;
        while (curr != null) {
            sb.append(curr.data).append(" -> ");
            curr = curr.next;
        }
        sb.append("null");
        System.out.println(sb);
    }
}
