public class SimpleList<T> {
    private static class Node<T>{T v;Node<T> n;Node(T v){this.v=v;}}
    private Node<T> head,tail; private int size;
    public void add(T v){Node<T>x=new Node<T>(v);if(tail==null)head=x;else tail.n=x;tail=x;size++;}
    public void addFirst(T v){Node<T>x=new Node<T>(v);x.n=head;head=x;if(tail==null)tail=x;size++;}
    public T removeFirst(){if(head==null)return null;T v=head.v;head=head.n;if(--size==0)tail=null;return v;}
    public T get(int i){if(i<0||i>=size)throw new IndexOutOfBoundsException();Node<T>x=head;while(i-->0)x=x.n;return x.v;}
    public int size(){return size;}
    public void clear(){head=tail=null;size=0;}
}
