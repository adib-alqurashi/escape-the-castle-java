/**
 * A singly linked list with a tail pointer. It stores the inventory, the doors
 * of a room, the missions, and the leaderboard records. It replaces the Java
 * collection classes, which the project brief does not allow.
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

    /**
     * A forward-only traversal that visits every element once, so that a full
     * pass over the list costs O(n) instead of O(n^2) with repeated get calls.
     *
     * @param <T> the element type
     */
    public static class Cursor<T> {
        private Node<T> node;

        private Cursor(Node<T> node) {
            this.node = node;
        }

        public boolean hasNext() {
            return node != null;
        }

        public T next() {
            T value = node.value;
            node = node.next;
            return value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /**
     * @return a cursor positioned before the first element
     */
    public Cursor<T> cursor() {
        return new Cursor<T>(head);
    }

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
     * Inserts an element at the given position in O(position) time.
     *
     * @param index the position, from 0 to size
     * @param value the element to insert
     */
    public void add(int index, T value) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException();
        }
        if (index == size) {
            add(value);
            return;
        }
        Node<T> node = new Node<T>(value);
        if (index == 0) {
            node.next = head;
            head = node;
        } else {
            Node<T> previous = head;
            for (int i = 1; i < index; i++) {
                previous = previous.next;
            }
            node.next = previous.next;
            previous.next = node;
        }
        size++;
    }

    /**
     * Removes the first occurrence of the given object, compared by identity.
     *
     * @param value the element to remove
     * @return true if the element was found and removed
     */
    public boolean remove(T value) {
        Node<T> previous = null;
        Node<T> node = head;
        while (node != null) {
            if (node.value == value) {
                if (previous == null) {
                    head = node.next;
                } else {
                    previous.next = node.next;
                }
                if (node == tail) {
                    tail = previous;
                }
                size--;
                return true;
            }
            previous = node;
            node = node.next;
        }
        return false;
    }

    /**
     * @param index the position of the element
     * @return the element at the given position, in O(index) time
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
