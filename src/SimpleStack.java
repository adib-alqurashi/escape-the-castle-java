/**
 * A last-in, first-out stack built on its own linked nodes. It stores the
 * action history, so that undo always reverses the most recent action first.
 *
 * @param <T> the element type
 */
public class SimpleStack<T> {
    private static class Node<T> {
        private final T value;
        private final Node<T> below;

        Node(T value, Node<T> below) {
            this.value = value;
            this.below = below;
        }
    }

    private Node<T> top;
    private int size;

    /**
     * Pushes an element in constant time.
     *
     * @param value the element to push
     */
    public void push(T value) {
        top = new Node<T>(value, top);
        size++;
    }

    /**
     * Removes the top element in constant time.
     *
     * @return the removed element, or null when the stack is empty
     */
    public T pop() {
        if (top == null) {
            return null;
        }
        T value = top.value;
        top = top.below;
        size--;
        return value;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }
}
