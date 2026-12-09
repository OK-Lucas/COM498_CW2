public class LinkedStack<T> implements StackInterface<T> {

    // what each method does is listed in StackInterface

    private MyNode<T> topNode;
    private int numEntries;

    public LinkedStack() {
        topNode = null;
        numEntries = 0;
    }

    public boolean push(T newEntry) {
        MyNode<T> newNode = new MyNode<>(newEntry);
        newNode.setNext(topNode);
        topNode = newNode;
        numEntries++;
        return true;
    }

    public T pop() {
        T top = null;
        if (!isEmpty()) {
            top = topNode.getData();
            topNode = topNode.getNext();
            numEntries--;
        }
        return top;
    }

    public T peek() {
        T top = null;
        if (!isEmpty()) {
            top = topNode.getData();
        }
        return top;
    }

    public boolean isEmpty() {
        return numEntries == 0;
    }

    public int size() {
        return numEntries;
    }

    public boolean clear() {
        topNode = null;
        numEntries = 0;
        return isEmpty();
    }


} // end class