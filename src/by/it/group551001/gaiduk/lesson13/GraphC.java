package by.it.group551001.gaiduk.lesson13;

import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();

        // Исходный граф и транспонированный граф
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> reverseGraph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        // Парсинг строки
        if (!input.isEmpty()) {
            String[] edges = input.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);

                graph.putIfAbsent(from, new ArrayList<>());
                graph.get(from).add(to);

                reverseGraph.putIfAbsent(to, new ArrayList<>());
                reverseGraph.get(to).add(from);
            }
        }

        // 1. Первый проход DFS по исходному графу для заполнения стека
        Set<String> visited = new HashSet<>();
        Stack<String> stack = new Stack<>();
        for (String vertex : allVertices) {
            if (!visited.contains(vertex)) {
                dfs1(vertex, graph, visited, stack);
            }
        }

        // 2. Второй проход DFS по транспонированному графу
        visited.clear();
        List<List<String>> components = new ArrayList<>();

        while (!stack.isEmpty()) {
            String vertex = stack.pop();
            if (!visited.contains(vertex)) {
                List<String> component = new ArrayList<>();
                dfs2(vertex, reverseGraph, visited, component);
                // Сортируем вершины внутри компоненты лексикографически
                Collections.sort(component);
                components.add(component);
            }
        }

        // 3. Вывод результата
        // Компоненты были найдены в порядке от стоков к истокам, поэтому выводим с конца
        StringBuilder sb = new StringBuilder();
        for (int i = components.size() - 1; i >= 0; i--) {
            List<String> comp = components.get(i);
            for (String v : comp) {
                sb.append(v);
            }
            sb.append("\n");
        }
        System.out.print(sb.toString());

        scanner.close();
    }

    // Первый DFS: заполнение стека по времени выхода
    private static void dfs1(String vertex, Map<String, List<String>> graph, Set<String> visited, Stack<String> stack) {
        visited.add(vertex);
        List<String> neighbors = graph.getOrDefault(vertex, Collections.emptyList());
        // Сортируем соседей, чтобы обход был детерминированным (хотя на итог это не влияет)
        Collections.sort(neighbors);

        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor, graph, visited, stack);
            }
        }
        stack.push(vertex);
    }

    // Второй DFS: сбор компоненты в транспонированном графе
    private static void dfs2(String vertex, Map<String, List<String>> reverseGraph, Set<String> visited, List<String> component) {
        visited.add(vertex);
        component.add(vertex);

        List<String> neighbors = reverseGraph.getOrDefault(vertex, Collections.emptyList());
        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, reverseGraph, visited, component);
            }
        }
    }
}