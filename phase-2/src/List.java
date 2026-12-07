/** Cursor-based List ADT from CSC212. */
public interface List<T> {
    void findFirst();
    void findNext();
    T retrieve();
    void update(T element);
    void insert(T element);
    void remove();
    boolean full();
    boolean empty();
    boolean last();
}
