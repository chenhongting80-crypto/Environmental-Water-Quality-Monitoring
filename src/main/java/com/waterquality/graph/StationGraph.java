package com.waterquality.graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class StationGraph {

    // Each station ID points to a list of connected station IDs.
    private final Map<String, List<String>> adjacencyList = new HashMap<>();

    public void addStation(String stationId) {
        adjacencyList.putIfAbsent(stationId, new ArrayList<>());
    }

    public void addConnection(String fromStationId, String toStationId) {
        addStation(fromStationId);
        addStation(toStationId);
        adjacencyList.get(fromStationId).add(toStationId);
        adjacencyList.get(toStationId).add(fromStationId);
    }

    public List<String> bfs(String startStationId) {
        if (!adjacencyList.containsKey(startStationId)) {
            return Collections.emptyList();
        }

        List<String> visitedOrder = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        Queue<String> queue = new ArrayDeque<>();
        queue.add(startStationId);
        visited.add(startStationId);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            visitedOrder.add(current);
            for (String neighbor : sortedNeighbors(current)) {
                if (visited.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }
        return visitedOrder;
    }

    public List<String> dfs(String startStationId) {
        if (!adjacencyList.containsKey(startStationId)) {
            return Collections.emptyList();
        }

        List<String> visitedOrder = new ArrayList<>();
        dfsRecursive(startStationId, new LinkedHashSet<>(), visitedOrder);
        return visitedOrder;
    }

    private void dfsRecursive(String stationId, Set<String> visited, List<String> visitedOrder) {
        visited.add(stationId);
        visitedOrder.add(stationId);
        for (String neighbor : sortedNeighbors(stationId)) {
            if (!visited.contains(neighbor)) {
                dfsRecursive(neighbor, visited, visitedOrder);
            }
        }
    }

    private List<String> sortedNeighbors(String stationId) {
        List<String> neighbors = new ArrayList<>(adjacencyList.getOrDefault(stationId, List.of()));
        Collections.sort(neighbors);
        return neighbors;
    }

    public Map<String, List<String>> getAdjacencyList() {
        Map<String, List<String>> copy = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : adjacencyList.entrySet()) {
            copy.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return copy;
    }
}
