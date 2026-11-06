package by.it.group551001.gaiduk.lesson12;

public class MyRbMap {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean color;

        Node(Integer key, String value, boolean color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private Node root;
    private int size;

    // ---------- Вспомогательные методы красно-черного дерева ----------

    private boolean isRed(Node x) {
        return x != null && x.color == RED;
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void fixAfterInsertion(Node z) {
        z.color = RED;
        while (z != root && isRed(z.parent)) {
            if (z.parent == z.parent.parent.left) {
                Node y = z.parent.parent.right;
                if (isRed(y)) {
                    z.parent.color = BLACK;
                    y.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node y = z.parent.parent.left;
                if (isRed(y)) {
                    z.parent.color = BLACK;
                    y.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    private void fixAfterDeletion(Node x) {
        while (x != root && !isRed(x)) {
            if (x == x.parent.left) {
                Node sib = x.parent.right;
                if (isRed(sib)) {
                    sib.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    sib = x.parent.right;
                }
                if (!isRed(sib.left) && !isRed(sib.right)) {
                    sib.color = RED;
                    x = x.parent;
                } else {
                    if (!isRed(sib.right)) {
                        if (sib.left != null) sib.left.color = BLACK;
                        sib.color = RED;
                        rotateRight(sib);
                        sib = x.parent.right;
                    }
                    sib.color = x.parent.color;
                    x.parent.color = BLACK;
                    if (sib.right != null) sib.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node sib = x.parent.left;
                if (isRed(sib)) {
                    sib.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    sib = x.parent.left;
                }
                if (!isRed(sib.left) && !isRed(sib.right)) {
                    sib.color = RED;
                    x = x.parent;
                } else {
                    if (!isRed(sib.left)) {
                        if (sib.right != null) sib.right.color = BLACK;
                        sib.color = RED;
                        rotateLeft(sib);
                        sib = x.parent.left;
                    }
                    sib.color = x.parent.color;
                    x.parent.color = BLACK;
                    if (sib.left != null) sib.left.color = BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        if (x != null) x.color = BLACK;
    }

    private Node findNode(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur;
        }
        return null;
    }

    // ---------- put ----------

    public String put(Integer key, String value) {
        Node parent = null;
        Node cur = root;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else {
                String old = cur.value;
                cur.value = value;
                return old;
            }
        }

        Node newNode = new Node(key, value, RED);
        newNode.parent = parent;
        if (parent == null) {
            root = newNode;
        } else if (cmp < 0) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }

        size++;
        fixAfterInsertion(newNode);
        return null;
    }

    // ---------- get ----------

    public String get(Integer key) {
        Node n = findNode(key);
        return n == null ? null : n.value;
    }

    // ---------- containsKey ----------

    public boolean containsKey(Integer key) {
        return findNode(key) != null;
    }

    // ---------- containsValue ----------

    public boolean containsValue(String value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node n, String value) {
        if (n == null) return false;
        if (value == null) {
            if (n.value == null) return true;
        } else {
            if (value.equals(n.value)) return true;
        }
        return containsValue(n.left, value) || containsValue(n.right, value);
    }

    // ---------- remove ----------

    public String remove(Integer key) {
        Node z = findNode(key);
        if (z == null) return null;

        String old = z.value;

        Node y = z;
        Node x;
        boolean yOriginalColor = y.color;

        if (z.left == null) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                if (x != null) x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        if (yOriginalColor == BLACK) {
            fixAfterDeletion(x);
        }

        size--;
        return old;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        if (v != null) {
            v.parent = u.parent;
        }
    }

    private Node minimum(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private Node maximum(Node n) {
        while (n.right != null) n = n.right;
        return n;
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

    // ---------- firstKey / lastKey ----------

    public Integer firstKey() {
        if (root == null) return null;
        return minimum(root).key;
    }

    public Integer lastKey() {
        if (root == null) return null;
        return maximum(root).key;
    }

    // ---------- headMap / tailMap ----------

    public MyRbMap headMap(Integer toKey) {
        MyRbMap map = new MyRbMap();
        addHead(root, toKey, map);
        return map;
    }

    private void addHead(Node n, Integer toKey, MyRbMap map) {
        if (n == null) return;
        if (n.key.compareTo(toKey) < 0) {
            map.put(n.key, n.value);
            addHead(n.left, toKey, map);
            addHead(n.right, toKey, map);
        } else {
            addHead(n.left, toKey, map);
        }
    }

    public MyRbMap tailMap(Integer fromKey) {
        MyRbMap map = new MyRbMap();
        addTail(root, fromKey, map);
        return map;
    }

    private void addTail(Node n, Integer fromKey, MyRbMap map) {
        if (n == null) return;
        if (n.key.compareTo(fromKey) >= 0) {
            map.put(n.key, n.value);
            addTail(n.left, fromKey, map);
            addTail(n.right, fromKey, map);
        } else {
            addTail(n.right, fromKey, map);
        }
    }

    // ---------- toString ----------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2); // убираем последнюю ", "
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