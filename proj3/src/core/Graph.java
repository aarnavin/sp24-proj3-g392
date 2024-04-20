package core;

import java.util.ArrayList;
import java.util.Random;

public class Graph {
    private static int width;
    private static int height;
    private ArrayList<ArrayList<Integer>> adjacencyList;
    private static final long SEED = 2873123;
    private static final Random RANDOM = new Random(SEED);

    public Graph(int width, int height) {
        this.width = width;
        this.height = height;
        adjacencyList = new ArrayList<>();
        buildGraph();
    }

    private void buildGraph() {
        // Initialize adjacency list
        for (int i = 0; i < width * height; i++) {
            adjacencyList.add(new ArrayList<>());
        }

        // Add edges based on grid connectivity
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (isValid(x, y)) {
                    int nodeIndex = getNodeIndex(x, y);
                    // Check adjacent positions (Credits to ChatGPT for this part of the method)
                    int[] dx = {1, -1, 0, 0};
                    int[] dy = {0, 0, 1, -1};
                    for (int i = 0; i < 4; i++) {
                        int nx = x + dx[i];
                        int ny = y + dy[i];
                        if (isValid(nx, ny)) {
                            // Randomly determine whether to add an edge
                            if (RANDOM.nextDouble() < 0.5) { // Adjust the probability as needed
                                int neighborIndex = getNodeIndex(nx, ny);
                                adjacencyList.get(nodeIndex).add(neighborIndex);
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean isValid(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public static int getNodeIndex(int x, int y) {
        return x * height + y;
    }

    public boolean isNode(int x, int y) {
        // Convert coordinates to node index
        int nodeIndex = getNodeIndex(x, y);
        // Check if the node index is within the bounds of the adjacency list
        return nodeIndex >= 0 && nodeIndex < adjacencyList.size();
    }

    public static int getWidth() {
        return width;
    }

    public static int getHeight() {
        return height;
    }

<<<<<<< HEAD
}
=======
}
>>>>>>> ff4e4a64a5745ca5e22498d485ce9bdc3eb4e357
