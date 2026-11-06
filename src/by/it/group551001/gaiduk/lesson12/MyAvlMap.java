package by.it.group551001.gaiduk.lesson12;

/**
 * Реализация ассоциативного массива (Map) на основе самобалансирующегося
 * AVL-дерева. Ключи — Integer, значения — String.
 * Гарантирует логарифмическую сложность операций O(log n) благодаря
 * поддержанию баланса высот левого и правого поддеревьев.
 */
public class MyAvlMap {

    /**
     * Внутренний класс — узел дерева.
     * Хранит ключ, значение, ссылки на потомков и высоту поддерева.
     */
    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        int height; // Высота поддерева, корнем которого является этот узел

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1; // Новый узел — лист, высота = 1
        }
    }

    private Node root; // Корень дерева
    private int size;  // Количество элементов в дереве

    // ---------- AVL helpers (вспомогательные методы для балансировки) ----------

    /**
     * Возвращает высоту узла. Для null возвращает 0.
     */
    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    /**
     * Пересчитывает высоту узла как 1 + максимум из высот потомков.
     * Вызывается после изменения структуры дерева.
     */
    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    /**
     * Вычисляет фактор баланса (balance factor) узла:
     * height(левый) - height(правый).
     * В корректном AVL-дереве значение всегда в диапазоне [-1, 0, 1].
     */
    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    /**
     * Малый правый поворот.
     * Применяется, когда левое поддерево перевешивает (bf > 1).
     *     y                x
     *    / \              / \
     *   x   C    -->     A   y
     *  / \                  / \
     * A   B                B   C
     */
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        // Переставляем ссылки
        x.right = y;
        y.left = t2;

        // Обновляем высоты снизу вверх: сначала y, затем x
        updateHeight(y);
        updateHeight(x);
        return x; // Новый корень поддерева
    }

    /**
     * Малый левый поворот.
     * Применяется, когда правое поддерево перевешивает (bf < -1).
     *   x                  y
     *  / \                / \
     * A   y      -->     x   C
     *    / \            / \
     *   B   C          A   B
     */
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        // Переставляем ссылки
        y.left = x;
        x.right = t2;

        // Обновляем высоты снизу вверх: сначала x, затем y
        updateHeight(x);
        updateHeight(y);
        return y; // Новый корень поддерева
    }

    /**
     * Балансирует узел: обновляет высоту и при необходимости выполняет
     * одинарные или двойные повороты в зависимости от фактора баланса.
     */
    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        // Левое поддерево слишком высокое
        if (bf > 1) {
            // Случай LR (Left-Right): двойной поворот
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left);
            }
            // Случай LL (Left-Left): одинарный правый поворот
            return rotateRight(n);
        }
        // Правое поддерево слишком высокое
        if (bf < -1) {
            // Случай RL (Right-Left): двойной поворот
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            // Случай RR (Right-Right): одинарный левый поворот
            return rotateLeft(n);
        }
        return n; // Баланс в норме — ничего не меняем
    }

    // ---------- put (вставка элемента) ----------

    /**
     * Вставляет пару ключ-значение.
     * Возвращает предыдущее значение для этого ключа или null, если ключа не было.
     * (Аналогично поведению java.util.Map.put)
     */
    public String put(Integer key, String value) {
        // Массив из одного элемента — способ вернуть "старое значение" из рекурсии
        String[] old = new String[1];
        root = put(root, key, value, old);
        return old[0];
    }

    private Node put(Node n, Integer key, String value, String[] old) {
        // Базовый случай: дошли до пустого места — создаем новый узел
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
            // Ключ уже существует — заменяем значение, сохраняя старое
            old[0] = n.value;
            n.value = value;
            return n;
        }
        // На обратном пути из рекурсии балансируем узел
        return balance(n);
    }

    // ---------- get (поиск значения по ключу) ----------

    /**
     * Итеративный поиск значения по ключу. Возвращает null, если ключ не найден.
     */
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

    // ---------- containsKey (проверка наличия ключа) ----------

    /**
     * Проверяет, содержится ли ключ в дереве.
     */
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

    // ---------- remove (удаление по ключу) ----------

    /**
     * Удаляет элемент по ключу.
     * Возвращает удаленное значение или null, если такого ключа не было.
     */
    public String remove(Integer key) {
        String[] old = new String[1];
        root = remove(root, key, old);
        return old[0];
    }

    private Node remove(Node n, Integer key, String[] old) {
        if (n == null) {
            return null; // Ключ не найден
        }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = remove(n.left, key, old);
        } else if (cmp > 0) {
            n.right = remove(n.right, key, old);
        } else {
            // Нашли узел для удаления
            old[0] = n.value;
            size--;

            // Случай 1: нет левого потомка — заменяем на правого
            if (n.left == null) return n.right;
            // Случай 2: нет правого потомка — заменяем на левого
            if (n.right == null) return n.left;

            // Случай 3: есть оба потомка.
            // Находим минимальный узел в правом поддереве (преемник)
            Node min = n.right;
            while (min.left != null) {
                min = min.left;
            }

            // Копируем ключ и значение преемника в текущий узел
            n.key = min.key;
            n.value = min.value;

            // Удаляем преемника из правого поддерева
            String[] dummy = new String[1];
            n.right = removeMin(n.right, dummy);
        }
        // На обратном пути балансируем
        return balance(n);
    }

    /**
     * Удаляет минимальный узел в поддереве (используется в remove).
     */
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

    /**
     * Возвращает строковое представление в формате {k1=v1, k2=v2, ...}
     * благодаря симметричному (in-order) обходу элементы идут по возрастанию ключа.
     */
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

    /**
     * Симметричный обход: левое поддерево -> узел -> правое поддерево.
     * Дает отсортированный по ключу порядок.
     */
    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append('=').append(n.value).append(", ");
        inOrder(n.right, sb);
    }
}