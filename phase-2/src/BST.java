/** An ordinary, unbalanced BST. Only the key's compareTo determines ordering. */
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
    private BSTNode<K, T> root;
    private BSTNode<K, T> current;
    private int count;

    public BST() {
        root = current = null;
        count = 0;
    }

    @Override
    public boolean empty() {
        return root == null;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public T retrieve() {
        return current.data;
    }

    @Override
    public boolean findKey(K key) {
        BSTNode<K, T> node = root;
        while (node != null) {
            current = node;
            int order = key.compareTo(node.key);
            if (order == 0) {
                return true;
            }
            node = order < 0 ? node.left : node.right;
        }
        // On a miss, current is the prospective parent, as in the course BST.
        return false;
    }

    @Override
    public boolean insert(K key, T data) {
        BSTNode<K, T> previous = current;
        if (findKey(key)) {
            current = previous;
            return false;
        }
        BSTNode<K, T> node = new BSTNode<>(key, data);
        if (root == null) {
            root = node;
        } else if (key.compareTo(current.key) < 0) {
            current.left = node;
        } else {
            current.right = node;
        }
        current = node;
        count++;
        return true;
    }

    @Override
    public boolean removeKey(K key) {
        BSTNode<K, T> parent = null;
        BSTNode<K, T> node = root;
        while (node != null) {
            int order = key.compareTo(node.key);
            if (order == 0) {
                break;
            }
            parent = node;
            node = order < 0 ? node.left : node.right;
        }
        if (node == null) {
            return false;
        }

        // With two children, move the in-order successor up and unlink its old node.
        if (node.left != null && node.right != null) {
            parent = node;
            BSTNode<K, T> successor = node.right;
            while (successor.left != null) {
                parent = successor;
                successor = successor.left;
            }
            node.key = successor.key;
            node.data = successor.data;
            node = successor;
        }
        BSTNode<K, T> child = node.left != null ? node.left : node.right;
        if (parent == null) {
            root = child;
        } else if (parent.left == node) {
            parent.left = child;
        } else {
            parent.right = child;
        }
        count--;
        current = root;
        return true;
    }

    @Override
    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode<K, T> node, LinkedList<T> result) {
        if (node != null) {
            inOrder(node.left, result);
            result.insert(node.data);
            inOrder(node.right, result);
        }
    }

    @Override
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<>();
        if (low.compareTo(high) <= 0) {
            rangeSearch(root, low, high, result);
        }
        return result;
    }

    private void rangeSearch(BSTNode<K, T> node, K low, K high, LinkedList<T> result) {
        if (node == null) {
            return;
        }
        int lower = low.compareTo(node.key);
        int upper = high.compareTo(node.key);
        if (lower < 0) {
            rangeSearch(node.left, low, high, result);
        }
        if (lower <= 0 && upper >= 0) {
            result.insert(node.data);
        }
        if (upper > 0) {
            rangeSearch(node.right, low, high, result);
        }
    }

    @Override
    public int height() {
        return height(root);
    }

    private int height(BSTNode<K, T> node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    @Override
    public int nbKeyComp(K key) {
        BSTNode<K, T> node = root;
        int comparisons = 0;
        while (node != null) {
            comparisons++;
            int order = key.compareTo(node.key);
            if (order == 0) {
                break;
            }
            node = order < 0 ? node.left : node.right;
        }
        return comparisons;
    }
}
