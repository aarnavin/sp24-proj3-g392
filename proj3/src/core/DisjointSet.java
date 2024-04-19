package core;

import java.util.HashSet;
import java.util.Set;

public class DisjointSet {
    private int[] parent;
    private int size;
    /* Creates a UnionFind data structure holding N items. Initially, all
       items are in disjoint sets. */
    public DisjointSet(int N) {
        parent = new int[N];
        size = N;
        for (int i = 0; i < N; i++) {
            parent[i] = -1;
        }
    }

    /* Returns the size of the set V belongs to. */
    public int sizeOf(int v) {
        int root = find(v);
        return - parent[root];
    }

    /* Returns the parent of V. If V is the root of a tree, returns the
       negative size of the tree for which V is the root. */
    public int parent(int v) {
        return parent[v];
    }

    /* Returns true if nodes/vertices V1 and V2 are connected. */
    public boolean connected(int v1, int v2) {
        return find(v1) == find(v2);
    }

    /* Returns the root of the set V belongs to. Path-compression is employed
       allowing for fast search-time. If invalid items are passed into this
       function, throw an IllegalArgumentException. */
    public int find(int v) {
        if (v > size) {
            throw new IllegalArgumentException("Out of range!");
        }
        if (parent[v] <= -1) {
            return v;
        } else {
            Set<Integer> used = new HashSet<>();
            while (parent[v] > -1) {
                used.add(v);
                v = parent[v];
            }
            for (int i : used) {
                parent[i] = v;
            }
        }
        return v;
    }

    /* Connects two items V1 and V2 together by connecting their respective
       sets. V1 and V2 can be any element, and a union-by-size heuristic is
       used. If the sizes of the sets are equal, tie break by connecting V1's
       root to V2's root. Union-ing an item with itself or items that are
       already connected should not change the structure. */
    public void union(int v1, int v2) {
        if (v1 < 0 || v2 < 0 || v1 > size || v2 > size) {
            throw new IllegalArgumentException("Out of range!");
        }
        if (connected(v1, v2)) {
            return;
        }
        int v1_parent = find(v1);
        int v2_parent = find(v2);
        int v1_parent_size = parent[v1_parent];
        int v2_parent_size = parent[v2_parent];
        if (v1_parent_size < v2_parent_size) {
            parent[v1_parent] = v1_parent_size + v2_parent_size;
            parent[v2_parent] = v1_parent;
            // if v1 root is less negative than v2 root, or tie break case, connect v1 root to v2 root
        } else {
            parent[v1_parent] = v2_parent;
            parent[v2_parent] = v2_parent_size + v1_parent_size;
        }
    }

    // @Source Chat GPT
    public boolean allConnected() {
        int root = find(0); // Find the root of the first element
        // Check if all other elements have the same root
        for (int i = 1; i < size; i++) {
            if (find(i) != root) {
                return false; // If any element has a different root, return false
            }
        }
        return true; // If all elements have the same root, return true
    }
}
