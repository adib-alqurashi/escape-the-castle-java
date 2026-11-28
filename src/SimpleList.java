/**
 * A minimal singly linked list. It replaces the Java collection classes,
 * which the project brief does not allow.
 *
 * @param <T> the element type
 */
public class SimpleList<T> {
    private static class Node<T> {
        private final T value;
        private Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /**
     * Appends an element at the end of the list in constant time.
     *
     * @param value the element to append
     */
    public void add(T value) {
        Node<T> node = new Node<T>(value);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /**
     * Inserts an element at the front of the list in constant time.
     *
     * @param value the element to insert
     */
    public void addFirst(T value) {
        Node<T> node = new Node<T>(value);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node;
        }
        size++;
    }

    /**
     * Inserts an element at the given position.
     *
     * @param index the position, from 0 to size
     * @param value the element to insert
     */
    public void add(int index, T value) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException();
        }
        if (index == 0) {
            addFirst(value);
            return;
        }
        if (index == size) {
            add(value);
            return;
        }
        Node<T> previous = head;
        for (int i = 1; i < index; i++) {
            previous = previous.next;
        }
        Node<T> node = new Node<T>(value);
        node.next = previous.next;
        previous.next = node;
        size++;
    }

    /**
     * Removes the first element.
     *
     * @return the removed element, or null when the list is empty
     */
    public T removeFirst() {
        if (head == null) {
            return null;
        }
        T value = head.value;
        head = head.next;
        size--;
        if (size == 0) {
            tail = null;
        }
        return value;
    }

    /**
     * @param index the position of the element
     * @return the element at the given position
     */
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException();
        }
        Node<T> node = head;
        for (int i = 0; i < index; i++) {
            node = node.next;
        }
        return node.value;
    }

    /**
     * @return the number of elements
     */
    public int size() {
        return size;
    }
}
