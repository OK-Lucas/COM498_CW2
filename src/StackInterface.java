public interface StackInterface<T> {

    // Adds a new entry to the top of this stack.
    public boolean push(T newEntry);

    // Removes and returns this stack's top entry.
    public T pop();

    // Retrieves this stack's top entry.
    public T peek();

    // Detects whether this stack is empty.
    public boolean isEmpty();

    // Returns the number of entries in this stack.
    public int size();

    // Removes all entries from this stack.
    public boolean clear();

} // end interface