package by.it.group551001.gaiduk.lesson12;

public class MySplayMap {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    // ---------- Splay операции ----------

    private void rotate(Node x) {
        Node p = x.parent;
        Node g = p.parent;

        if (p.left == x) {
            p.left = x.right;
            if (x.right != null) x.right.parent = p;
            x.right = p;
        } else {
            p.right = x.left;
            if (x.left != null) x.left.parent = p;
            x.left = p;
        }

        p.parent = x;
        x.parent = g;

        if (g != null) {
            if (g.left == p) g.left = x;
            else g.right = x;
        } else {
            root = x;
        }
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;

            if (g == null) {
                // Zig
                rotate(x);
            } else if ((g.left == p && p.left == x) || (g.right == p && p.right == x)) {
                // Zig-Zig
                rotate(p);
                rotate(x);
            } else {
                // Zig-Zag
                rotate(x);
                rotate(x);
            }
        }
    }

    // ---------- Поиск ----------

    private Node findNode(Integer key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else {
                splay(cur);
                return root;
            }
        }
        if (last != null) {
            splay(last);
        }
        return null;
    }

    // ---------- put ----------

    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }

        Node cur = root;
        Node parent = null;

        while (cur != null) {
            parent = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                cur = cur.right;
            } else {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
        }

        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (key.compareTo(parent.key) < 0) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }

        size++;
        splay(newNode);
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
        Node n = findNode(key);
        if (n == null) return null;

        String old = n.value;

        Node leftTree = n.left;
        Node rightTree = n.right;

        if (leftTree != null) leftTree.parent = null;
        if (rightTree != null) rightTree.parent = null;

        if (leftTree == null) {
            root = rightTree;
        } else {
            // Ищем максимум в левом поддереве
            Node maxLeft = leftTree;
            while (maxLeft.right != null) {
                maxLeft = maxLeft.right;
            }
            // Поднимаем максимум наверх
            splay(maxLeft);
            maxLeft.right = rightTree;
            if (rightTree != null) rightTree.parent = maxLeft;
            root = maxLeft;
        }

        size--;
        return old;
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
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        splay(cur);
        return root.key;
    }

    public Integer lastKey() {
        if (root == null) return null;
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        splay(cur);
        return root.key;
    }

    // ---------- headMap / tailMap ----------

    public MySplayMap headMap(Integer toKey) {
        MySplayMap map = new MySplayMap();
        addHead(root, toKey, map);
        return map;
    }

    private void addHead(Node n, Integer toKey, MySplayMap map) {
        if (n == null) return;
        if (n.key.compareTo(toKey) < 0) {
            map.put(n.key, n.value);
            addHead(n.left, toKey, map);
            addHead(n.right, toKey, map);
        } else {
            addHead(n.left, toKey, map);
        }
    }

    public MySplayMap tailMap(Integer fromKey) {
        MySplayMap map = new MySplayMap();
        addTail(root, fromKey, map);
        return map;
    }

    private void addTail(Node n, Integer fromKey, MySplayMap map) {
        if (n == null) return;
        if (n.key.compareTo(fromKey) >= 0) {
            map.put(n.key, n.value);
            addTail(n.left, fromKey, map);
            addTail(n.right, fromKey, map);
        } else {
            addTail(n.right, fromKey, map);
        }
    }

    // ---------- lowerKey / floorKey / ceilingKey / higherKey ----------

    public Integer lowerKey(Integer key) {
        Integer res = null;
        Node cur = root;
        while (cur != null) {
            if (key.compareTo(cur.key) > 0) {
                res = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return res;
    }

    public Integer floorKey(Integer key) {
        Integer res = null;
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                return cur.key;
            } else if (cmp > 0) {
                res = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return res;
    }

    public Integer ceilingKey(Integer key) {
        Integer res = null;
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                return cur.key;
            } else if (cmp < 0) {
                res = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return res;
    }

    public Integer higherKey(Integer key) {
        Integer res = null;
        Node cur = root;
        while (cur != null) {
            if (key.compareTo(cur.key) < 0) {
                res = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return res;
    }

    // ---------- toString ----------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2);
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