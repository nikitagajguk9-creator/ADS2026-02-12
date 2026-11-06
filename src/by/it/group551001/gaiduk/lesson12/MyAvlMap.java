package by.it.group551001.gaiduk.lesson12;

public class MyAvlMap {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        int height;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    // ---------- AVL helpers ----------

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        if (bf > 1) {
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        if (bf < -1) {
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    // ---------- put ----------

    public String put(Integer key, String value) {
        String[] old = new String[1];
        root = put(root, key, value, old);
        return old[0];
    }

    private Node put(Node n, Integer key, String value, String[] old) {
        if (n == null) {
            size++;
            return new Node(key, value);
        }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = put(n.left, key, value, old);
        } else if (cmp > 0) {
            n.right = put(n.right, key, value, old);
        } else {
            old[0] = n.value;
            n.value = value;
            return n;
        }
        return balance(n);
    }

    // ---------- get ----------

    public String get(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur.value;
        }
        return null;
    }

    // ---------- containsKey ----------

    public boolean containsKey(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return true;
        }
        return false;
    }

    // ---------- remove ----------

    public String remove(Integer key) {
        String[] old = new String[1];
        root = remove(root, key, old);
        return old[0];
    }

    private Node remove(Node n, Integer key, String[] old) {
        if (n == null) {
            return null;
        }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = remove(n.left, key, old);
        } else if (cmp > 0) {
            n.right = remove(n.right, key, old);
        } else {
            old[0] = n.value;
            size--;

            if (n.left == null) return n.right;
            if (n.right == null) return n.left;

            Node min = n.right;
            while (min.left != null) {
                min = min.left;
            }

            n.key = min.key;
            n.value = min.value;

            String[] dummy = new String[1];
            n.right = removeMin(n.right, dummy);
        }
        return balance(n);
    }

    private Node removeMin(Node n, String[] old) {
        if (n.left == null) {
            old[0] = n.value;
            return n.right;
        }
        n.left = removeMin(n.left, old);
        return balance(n);
    }

    // ---------- size / clear / isEmpty ----------

    public int size() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // ---------- toString ----------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2); // убираем последнюю запятую и пробел ", "
        }
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append('=').append(n.value).append(", ");
        inOrder(n.right, sb);
    }
}