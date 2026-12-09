public class MyNode<T> {
    private T data;
    private MyNode<T> next;

    public MyNode(T cData) {
        data = cData;
        next = null;
    }

    // getter methods
    public T getData() {
        return data;
    }

    public MyNode<T> getNext() {
        return next;
    }

    // setter methods
    public boolean setData(T cData) {
        data = cData;
        return true;
    }

    public boolean setNext(MyNode<T> cNext) {
        next = cNext;
        return true;
    }

} // end class