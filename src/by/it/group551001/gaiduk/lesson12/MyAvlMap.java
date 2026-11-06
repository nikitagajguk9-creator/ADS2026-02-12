package by.it.group551001.gaiduk.lesson12;

/**
 * Map на основе AVL-дерева. Ключи — Integer, значения — String.
 * Все операции — O(log n) за счет балансировки.
 */
public class MyAvlMap {

    /** Узел дерева: ключ, значение, потомки, высота поддерева. */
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

    /** Высота узла (0 для null). */
    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    /** Пересчет высоты узла по потомкам. */
    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    /** Фактор баланса: height(left) - height(right). Норма [-1, 0, 1]. */
    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    /** Малый правый поворот (когда левое поддерево перевешивает). */
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    /** Малый левый поворот (когда правое поддерево перевешивает). */
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        updateHeight(x);
        updateHeight(y);
        return y;
    }

    /** Балансировка узла: LL, LR, RR, RL повороты при необходимости. */
    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        if (bf > 1) {
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left); // LR
            }
            return rotateRight(n); // LL
        }
        if (bf < -1) {
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right); // RL
            }
            return rotateLeft(n); // RR
        }
        return n;
    }

    // ---------- put ----------

    /** Вставка. Возвращает старое значение или null. */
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
            old[0] = n.value; // ключ уже есть
            n.value = value;
            return n;
        }
        return balance(n);
    }

    // ---------- get ----------

    /** Поиск значения по ключу (null, если нет). */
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

    /** Проверка наличия ключа. */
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

    /** Удаление. Возвращает удаленное значение или null. */
    public String remove(Integer key) {
        String[] old = new String[1];
        root = remove(root, key, old);
        return old[0];
    }

    private Node remove(Node n, Integer key, String[] old) {
        if (n == null) return null; // не найден

        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = remove(n.left, key, old);
        } else if (cmp > 0) {
            n.right = remove(n.right, key, old);
        } else {
            old[0] = n.value;
            size--;

            // 0-1 потомок
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;

            // 2 потомка: берем минимум из правого поддерева
            Node min = n.right;
            while (min.left != null) {
                min = min.left;
            }
            n.key = min.key;
            n.value = min.value;
            n.right = removeMin(n.right);
        }
        return balance(n);
    }

    /** Удаление минимального узла в поддереве. */
    private Node removeMin(Node n) {
        if (n.left == null) return n.right;
        n.left = removeMin(n.left);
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

    /** Формат {k1=v1, k2=v2, ...} — ключи по возрастанию (in-order). */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2); // убираем ", "
        }
        sb.append("}");
        return sb.toString();
    }

    /** Симметричный обход: лево -> узел -> право. */
    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append('=').append(n.value).append(", ");
        inOrder(n.right, sb);
    }
}