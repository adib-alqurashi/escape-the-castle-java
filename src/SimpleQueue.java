public class SimpleQueue<T>{private SimpleList<T> l=new SimpleList<T>();public void enqueue(T x){l.add(x);}public T dequeue(){return l.removeFirst();}public boolean isEmpty(){return l.size()==0;}}
