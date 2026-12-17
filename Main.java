


import java.util.*;
import java.io.*;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static Graph city = new Graph();
    static HashTable directory = new HashTable();

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("          CITYLINK PRO");
        System.out.println("   SMART CITY NETWORK PLANNER");
        System.out.println("======================================");

        loadCity();

        int choice;

        do {
            System.out.println("\n========== CITYLINK PRO MAIN MENU ==========");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph)");
            System.out.println("3. Network Check (BFS & DFS)");
            System.out.println("4. Fibre Network Planner (MST)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1: locationMenu(); break;
                case 2: mapMenu(); break;
                case 3: networkMenu(); break;
                case 4: mstMenu(); break;
                case 5: emergencyMenu(); break;
                case 6: fireStationMenu(); break;
                case 0:
                    System.out.println("Thank you for using CityLink Pro!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 0);
    }

    // SAFE INPUT METHODS

    static int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        int n = sc.nextInt();
        sc.nextLine();
        return n;
    }

    static double readDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("Enter a valid distance: ");
            sc.next();
        }
        double n = sc.nextDouble();
        sc.nextLine();
        return n;
    }

    static String readName() {
        return sc.nextLine().trim();
    }

    static int getIndex(String name) {
        return directory.search(name);
    }

    static int askLocation(String message) {
        System.out.print(message);
        String name = readName();
        int index = getIndex(name);

        if (index == -1) {
            System.out.println("Location not found!");
        }
        return index;
    }

    // LOAD CITY FROM FILE

    static void loadCity() {

        try {
            BufferedReader br = new BufferedReader(
                    new FileReader("city.txt"));

            String first = br.readLine();

            if (first == null) {
                throw new IOException("Empty city file.");
            }

            StringTokenizer st = new StringTokenizer(first);
            int n = Integer.parseInt(st.nextToken());
            int m = Integer.parseInt(st.nextToken());

            for (int i = 0; i < n; i++) {
                StringTokenizer line =
                        new StringTokenizer(br.readLine());

                String name = line.nextToken();
                String type = line.nextToken();

                city.addLocation(name, type);
            }

            for (int i = 0; i < m; i++) {
                StringTokenizer line =
                        new StringTokenizer(br.readLine());

                String from = line.nextToken();
                String to = line.nextToken();
                double distance =
                        Double.parseDouble(line.nextToken());

                int u = getIndex(from);
                int v = getIndex(to);

                if (u == -1 || v == -1) {
                    throw new IOException("Unknown location in road.");
                }

                city.addRoad(u, v, distance);
            }

            br.close();

            System.out.println("\nCity data loaded successfully!");
            System.out.println("Locations: " + city.locations.size());
            System.out.println("Roads: " + city.roadCount());

        } catch (Exception e) {
            System.out.println("\nError loading city.txt: " +
                    e.getMessage());
            System.out.println("Check that city.txt is in the project folder.");
        }
    }

    // MODULE 1: LOCATION DIRECTORY

    static void locationMenu() {

        int choice;

        do {
            System.out.println("\n------ LOCATION DIRECTORY ------");
            System.out.println("1. Search Location");
            System.out.println("2. Add Location");
            System.out.println("3. Delete Location");
            System.out.println("4. Display Hash Table");
            System.out.println("5. Display All Locations");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter location name: ");
                    String name = readName();
                    int index = getIndex(name);

                    if (index == -1) {
                        System.out.println("Location not found!");
                    } else {
                        Location loc = city.locations.get(index);

                        System.out.println("Name: " + loc.name);
                        System.out.println("Type: " +
                                (loc.type.equals("H") ?
                                "Hospital" : "Normal"));

                        System.out.println("Connected roads:");

                        for (Edge e : city.adj.get(index)) {
                            System.out.println(
                                    city.locations.get(e.to).name +
                                    " - " + e.weight + " km");
                        }
                    }
                    break;

                case 2:
                    System.out.print("Enter new location name: ");
                    String newName = readName();

                    if (getIndex(newName) != -1) {
                        System.out.println("Location already exists!");
                        break;
                    }

                    System.out.print("Type (H = Hospital, N = Normal): ");
                    String type = readName().toUpperCase();

                    if (!type.equals("H") && !type.equals("N")) {
                        System.out.println("Invalid type!");
                        break;
                    }

                    city.addLocation(newName, type);
                    System.out.println("Location added successfully!");
                    break;

                case 3:
                    System.out.print("Enter location to delete: ");
                    String deleteName = readName();
                    int deleteIndex = getIndex(deleteName);

                    if (deleteIndex == -1) {
                        System.out.println("Location not found!");
                    } else {
                        city.deleteLocation(deleteIndex);
                        System.out.println("Location deleted successfully!");
                    }
                    break;

                case 4:
                    directory.display();
                    break;

                case 5:
                    city.displayLocations();
                    break;
            }

        } while (choice != 0);
    }

    // MODULE 2: CITY MAP

    static void mapMenu() {

        int choice;

        do {
            System.out.println("\n------ CITY MAP ------");
            System.out.println("1. Display Adjacency List");
            System.out.println("2. Display Adjacency Matrix");
            System.out.println("3. Add Road");
            System.out.println("4. Remove Road");
            System.out.println("5. City Statistics");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    city.displayList();
                    break;

                case 2:
                    city.displayMatrix();
                    break;

                case 3: {
                    int u = askLocation("Enter starting location: ");
                    if (u == -1) break;

                    int v = askLocation("Enter ending location: ");
                    if (v == -1) break;

                    System.out.print("Enter road distance (km): ");
                    double d = readDouble();

                    if (d <= 0) {
                        System.out.println("Distance must be positive!");
                    } else if (u == v) {
                        System.out.println("A road cannot connect a location to itself.");
                    } else {
                        city.addRoad(u, v, d);
                        System.out.println("Road added successfully!");
                    }
                    break;
                }

                case 4: {
                    int u = askLocation("Enter first location: ");
                    if (u == -1) break;

                    int v = askLocation("Enter second location: ");
                    if (v == -1) break;

                    if (city.removeRoad(u, v)) {
                        System.out.println("Road removed!");
                    } else {
                        System.out.println("Road does not exist!");
                    }
                    break;
                }

                case 5:
                    city.statistics();
                    break;
            }

        } while (choice != 0);
    }

    // MODULE 3: BFS AND DFS

    static void networkMenu() {

        int choice;

        do {
            System.out.println("\n------ NETWORK CHECK ------");
            System.out.println("1. BFS Traversal");
            System.out.println("2. DFS Traversal");
            System.out.println("3. Check Connectivity");
            System.out.println("4. Fewest Roads Between Locations");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            choice = readInt();

            switch (choice) {

                case 1: {
                    int start = askLocation("Starting location: ");
                    if (start != -1) city.bfs(start);
                    break;
                }

                case 2: {
                    int start = askLocation("Starting location: ");
                    if (start != -1) city.dfs(start);
                    break;
                }

                case 3:
                    city.connectedComponents();
                    break;

                case 4: {
                    int u = askLocation("Starting location: ");
                    if (u == -1) break;

                    int v = askLocation("Destination: ");
                    if (v == -1) break;

                    city.fewestRoads(u, v);
                    break;
                }
            }

        } while (choice != 0);
    }

    // MODULE 4: KRUSKAL AND PRIM

    static void mstMenu() {

        int choice;

        do {
            System.out.println("\n------ FIBRE NETWORK PLANNER ------");
            System.out.println("1. Kruskal Algorithm");
            System.out.println("2. Prim Algorithm");
            System.out.println("3. Compare Both Algorithms");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            choice = readInt();

            if (choice == 1) {
                city.kruskal();
            } else if (choice == 2) {
                int start = askLocation("Enter central office: ");
                if (start != -1) city.prim(start);
            } else if (choice == 3) {
                double k = city.kruskal();
                int start = askLocation("Enter central office: ");
                if (start != -1) {
                    double p = city.prim(start);
                    if (k >= 0 && p >= 0) {
                        System.out.println("\nKruskal total: " + k + " km");
                        System.out.println("Prim total: " + p + " km");
                        System.out.println("Totals are equal: " +
                                (Math.abs(k - p) < 0.000001));
                    }
                }
            }

        } while (choice != 0);
    }

    // MODULE 5: DIJKSTRA EMERGENCY DISPATCH

    static void emergencyMenu() {

        int emergency = askLocation("Enter emergency location: ");
        if (emergency == -1) return;

        ArrayList<Integer> hospitals = new ArrayList<Integer>();

        for (int i = 0; i < city.locations.size(); i++) {
            if (city.locations.get(i).type.equals("H")) {
                hospitals.add(i);
            }
        }

        if (hospitals.isEmpty()) {
            System.out.println("No hospital is available!");
            return;
        }

        int bestHospital = -1;
        double bestDistance = Double.POSITIVE_INFINITY;

        for (int h : hospitals) {
            PathResult result = city.dijkstra(h);

            if (result.dist[emergency] < bestDistance) {
                bestDistance = result.dist[emergency];
                bestHospital = h;
            }
        }

        if (bestHospital == -1 ||
                Double.isInfinite(bestDistance)) {
            System.out.println("Emergency location cannot be reached from any hospital!");
            return;
        }

        System.out.println("\nNearest hospital: " +
                city.locations.get(bestHospital).name);

        System.out.println("Shortest ambulance route:");
        city.printPath(city.dijkstra(bestHospital), emergency);

        System.out.println("Distance: " + bestDistance + " km");

        System.out.print("\nDo you want to close a road? (yes/no): ");
        String answer = readName();

        if (answer.equalsIgnoreCase("yes")) {

            int u = askLocation("Enter first road location: ");
            if (u == -1) return;

            int v = askLocation("Enter second road location: ");
            if (v == -1) return;

            if (!city.removeRoad(u, v)) {
                System.out.println("Road does not exist!");
                return;
            }

            System.out.println("Road closed successfully!");

            PathResult updated = city.dijkstra(bestHospital);

            if (Double.isInfinite(updated.dist[emergency])) {
                System.out.println("Emergency location is now unreachable!");
            } else {
                System.out.println("\nNew ambulance route:");
                city.printPath(updated, emergency);

                System.out.println("New distance: " +
                        updated.dist[emergency] + " km");

                System.out.println("Additional distance: " +
                        (updated.dist[emergency] - bestDistance) +
                        " km");
            }
        }
    }

    // MODULE 6: FLOYD-WARSHALL

    static void fireStationMenu() {

        int n = city.locations.size();

        if (n == 0) {
            System.out.println("No locations available!");
            return;
        }

        city.floydWarshall();

        int choice;

        do {
            System.out.println("\n------ FIRE STATION PLANNER ------");
            System.out.println("1. Display All-Pairs Distance Table");
            System.out.println("2. Find Shortest Path");
            System.out.println("3. Recommend Fire Station Location");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    city.displayFloyd();
                    break;

                case 2: {
                    int u = askLocation("Starting location: ");
                    if (u == -1) break;

                    int v = askLocation("Destination: ");
                    if (v == -1) break;

                    city.printFloydPath(u, v);
                    break;
                }

                case 3:
                    city.recommendFireStation();
                    break;
            }

        } while (choice != 0);
    }
}

// LOCATION CLASS

class Location {
    String name;
    String type;

    Location(String name, String type) {
        this.name = name;
        this.type = type;
    }
}

// HASH TABLE WITH SEPARATE CHAINING

class HashTable {

    static class Entry {
        String key;
        int index;

        Entry(String key, int index) {
            this.key = key;
            this.index = index;
        }
    }

    ArrayList<Entry>[] buckets;
    int size = 0;
    int collisions = 0;

    @SuppressWarnings("unchecked")
    HashTable() {
        buckets = new ArrayList[11];

        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = new ArrayList<Entry>();
        }
    }

    int hashFunction(String key) {
        int hash = 0;

        for (int i = 0; i < key.length(); i++) {
            hash = (hash * 31 + key.charAt(i)) % buckets.length;
        }

        return Math.abs(hash);
    }

    void insert(String key, int index) {

        int bucket = hashFunction(key);

        for (Entry e : buckets[bucket]) {
            if (e.key.equalsIgnoreCase(key)) {
                e.index = index;
                return;
            }
        }

        if (!buckets[bucket].isEmpty()) {
            collisions++;
        }

        buckets[bucket].add(new Entry(key, index));
        size++;
    }

    int search(String key) {

        int bucket = hashFunction(key);

        for (Entry e : buckets[bucket]) {
            if (e.key.equalsIgnoreCase(key)) {
                return e.index;
            }
        }

        return -1;
    }

    void delete(String key) {

        int bucket = hashFunction(key);

        Iterator<Entry> it = buckets[bucket].iterator();

        while (it.hasNext()) {
            Entry e = it.next();

            if (e.key.equalsIgnoreCase(key)) {
                it.remove();
                size--;
                return;
            }
        }
    }

    void rebuild(ArrayList<Location> locations) {

        for (int i = 0; i < buckets.length; i++) {
            buckets[i].clear();
        }

        size = 0;
        collisions = 0;

        for (int i = 0; i < locations.size(); i++) {
            insert(locations.get(i).name, i);
        }
    }

    void display() {

        System.out.println("\n========== HASH TABLE ==========");

        for (int i = 0; i < buckets.length; i++) {

            System.out.print("Bucket " + i + ": ");

            if (buckets[i].isEmpty()) {
                System.out.print("Empty");
            }

            for (Entry e : buckets[i]) {
                System.out.print(
                        "[" + e.key + " -> " + e.index + "] ");
            }

            System.out.println();
        }

        double loadFactor = (double) size / buckets.length;

        System.out.println("Total entries: " + size);
        System.out.println("Collisions: " + collisions);
        System.out.println("Load factor: " + loadFactor);
    }
}

// EDGE CLASS

class Edge {
    int to;
    double weight;

    Edge(int to, double weight) {
        this.to = to;
        this.weight = weight;
    }
}

// PATH RESULT FOR DIJKSTRA

class PathResult {
    double[] dist;
    int[] parent;

    PathResult(double[] dist, int[] parent) {
        this.dist = dist;
        this.parent = parent;
    }
}

// GRAPH CLASS

class Graph {

    ArrayList<Location> locations =
            new ArrayList<Location>();

    ArrayList<ArrayList<Edge>> adj =
            new ArrayList<ArrayList<Edge>>();

    double[][] matrix;

    void addLocation(String name, String type) {

        locations.add(new Location(name, type));
        adj.add(new ArrayList<Edge>());

        rebuildHash();
    }

    void deleteLocation(int index) {

        locations.remove(index);
        adj.remove(index);

        for (ArrayList<Edge> list : adj) {

            Iterator<Edge> it = list.iterator();

            while (it.hasNext()) {
                Edge e = it.next();

                if (e.to == index) {
                    it.remove();
                } else if (e.to > index) {
                    e.to--;
                }
            }
        }

        rebuildHash();
    }

    void rebuildHash() {
        Main.directory.rebuild(locations);
    }

    void addRoad(int u, int v, double weight) {

        if (findEdge(u, v) != null) {
            System.out.println("Road already exists. Remove it first to change its distance.");
            return;
        }

        adj.get(u).add(new Edge(v, weight));
        adj.get(v).add(new Edge(u, weight));
    }

    Edge findEdge(int u, int v) {

        for (Edge e : adj.get(u)) {
            if (e.to == v) return e;
        }

        return null;
    }

    boolean removeRoad(int u, int v) {

        Edge e1 = findEdge(u, v);
        Edge e2 = findEdge(v, u);

        if (e1 == null || e2 == null) return false;

        adj.get(u).remove(e1);
        adj.get(v).remove(e2);

        return true;
    }

    int roadCount() {

        int count = 0;

        for (ArrayList<Edge> list : adj) {
            count += list.size();
        }

        return count / 2;
    }

    void displayLocations() {

        for (int i = 0; i < locations.size(); i++) {
            Location l = locations.get(i);

            System.out.println(i + ". " + l.name +
                    " (" + l.type + ")");
        }
    }

    void displayList() {

        System.out.println("\nADJACENCY LIST");

        for (int i = 0; i < locations.size(); i++) {

            System.out.print(locations.get(i).name + " -> ");

            for (Edge e : adj.get(i)) {
                System.out.print(
                        locations.get(e.to).name +
                        "(" + e.weight + " km) ");
            }

            System.out.println();
        }
    }

    void displayMatrix() {

        int n = locations.size();

        matrix = new double[n][n];

        for (int i = 0; i < n; i++) {
            Arrays.fill(matrix[i], 0);
        }

        for (int i = 0; i < n; i++) {
            for (Edge e : adj.get(i)) {
                matrix[i][e.to] = e.weight;
            }
        }

        System.out.println("\nADJACENCY MATRIX");

        System.out.print("        ");

        for (Location l : locations) {
            System.out.printf("%-12s", l.name);
        }

        System.out.println();

        for (int i = 0; i < n; i++) {

            System.out.printf("%-8s", locations.get(i).name);

            for (int j = 0; j < n; j++) {
                System.out.printf("%-12.1f", matrix[i][j]);
            }

            System.out.println();
        }

        System.out.println("0 means no road; diagonal is also 0.");
    }

    void statistics() {

        int busiest = -1;
        int max = -1;

        for (int i = 0; i < locations.size(); i++) {

            int degree = adj.get(i).size();

            if (degree > max) {
                max = degree;
                busiest = i;
            }
        }

        System.out.println("Total locations: " + locations.size());
        System.out.println("Total roads: " + roadCount());

        if (busiest != -1) {
            System.out.println("Busiest junction: " +
                    locations.get(busiest).name);
            System.out.println("Connected roads: " + max);
        }
    }

    // BREADTH FIRST SEARCH

    void bfs(int start) {

        boolean[] visited = new boolean[locations.size()];
        Queue<Integer> q = new LinkedList<Integer>();

        visited[start] = true;
        q.add(start);

        System.out.print("BFS Order: ");

        while (!q.isEmpty()) {

            int u = q.remove();

            System.out.print(locations.get(u).name + " -> ");

            for (Edge e : adj.get(u)) {

                if (!visited[e.to]) {
                    visited[e.to] = true;
                    q.add(e.to);
                }
            }
        }

        System.out.println("END");
    }

    // DEPTH FIRST SEARCH

    void dfs(int start) {

        boolean[] visited = new boolean[locations.size()];

        System.out.print("DFS Order: ");
        dfsHelper(start, visited);
        System.out.println("END");
    }

    void dfsHelper(int u, boolean[] visited) {

        visited[u] = true;

        System.out.print(locations.get(u).name + " -> ");

        for (Edge e : adj.get(u)) {
            if (!visited[e.to]) {
                dfsHelper(e.to, visited);
            }
        }
    }

    // CONNECTED COMPONENTS

    void connectedComponents() {

        int n = locations.size();
        boolean[] visited = new boolean[n];
        int components = 0;

        for (int i = 0; i < n; i++) {

            if (!visited[i]) {

                components++;

                System.out.print("\nArea " + components + ": ");

                Queue<Integer> q = new LinkedList<Integer>();

                q.add(i);
                visited[i] = true;

                while (!q.isEmpty()) {

                    int u = q.remove();

                    System.out.print(locations.get(u).name + " ");

                    for (Edge e : adj.get(u)) {

                        if (!visited[e.to]) {
                            visited[e.to] = true;
                            q.add(e.to);
                        }
                    }
                }
            }
        }

        System.out.println();

        if (components == 1) {
            System.out.println("The whole city is connected!");
        } else {
            System.out.println("The city is NOT connected.");
            System.out.println("Separate areas: " + components);
        }
    }

    // FEWEST ROADS USING BFS

    void fewestRoads(int start, int end) {

        int n = locations.size();
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        boolean[] visited = new boolean[n];

        Queue<Integer> q = new LinkedList<Integer>();

        q.add(start);
        visited[start] = true;

        while (!q.isEmpty()) {

            int u = q.remove();

            if (u == end) break;

            for (Edge e : adj.get(u)) {

                if (!visited[e.to]) {

                    visited[e.to] = true;
                    parent[e.to] = u;
                    q.add(e.to);
                }
            }
        }

        if (!visited[end]) {
            System.out.println("No route exists!");
            return;
        }

        ArrayList<Integer> path = new ArrayList<Integer>();

        for (int v = end; v != -1; v = parent[v]) {
            path.add(v);
        }

        Collections.reverse(path);

        System.out.print("Fewest-roads route: ");

        for (int v : path) {
            System.out.print(locations.get(v).name + " -> ");
        }

        System.out.println("END");
        System.out.println("Number of roads: " + (path.size() - 1));
    }

    // COLLECT ALL ROADS

    ArrayList<Road> getRoads() {

        ArrayList<Road> roads = new ArrayList<Road>();

        for (int i = 0; i < locations.size(); i++) {

            for (Edge e : adj.get(i)) {

                if (i < e.to) {
                    roads.add(new Road(i, e.to, e.weight));
                }
            }
        }

        return roads;
    }

    // KRUSKAL ALGORITHM

    double kruskal() {

        int n = locations.size();

        if (n == 0) return -1;

        ArrayList<Road> roads = getRoads();

        Collections.sort(roads,
                new Comparator<Road>() {
                    public int compare(Road a, Road b) {
                        return Double.compare(a.weight, b.weight);
                    }
                });

        DisjointSet ds = new DisjointSet(n);

        double total = 0;
        int accepted = 0;

        System.out.println("\nKRUSKAL ALGORITHM");

        for (Road r : roads) {

            if (ds.find(r.u) != ds.find(r.v)) {

                ds.union(r.u, r.v);

                total += r.weight;
                accepted++;

                System.out.println("ACCEPTED: " +
                        locations.get(r.u).name + " - " +
                        locations.get(r.v).name +
                        " = " + r.weight + " km (joins two components)");

            } else {

                System.out.println("REJECTED: " +
                        locations.get(r.u).name + " - " +
                        locations.get(r.v).name +
                        " = " + r.weight + " km (would create a cycle)");
            }
        }

        if (accepted != n - 1) {
            System.out.println("City is disconnected. A complete MST is impossible.");
            return -1;
        }

        System.out.println("Selected roads: " + accepted);
        System.out.println("Minimum cable length: " + total + " km");

        return total;
    }

    // PRIM ALGORITHM

    double prim(int start) {

        int n = locations.size();

        if (n == 0) return -1;

        boolean[] visited = new boolean[n];

        MinHeap heap = new MinHeap();

        heap.add(new HeapNode(start, -1, 0));

        double total = 0;
        int accepted = 0;

        System.out.println("\nPRIM ALGORITHM");

        while (!heap.isEmpty()) {

            HeapNode node = heap.removeMin();

            int u = node.vertex;

            if (visited[u]) continue;

            visited[u] = true;

            if (node.parent != -1) {

                accepted++;
                total += node.weight;

                System.out.println("SELECTED: " +
                        locations.get(node.parent).name + " - " +
                        locations.get(u).name + " = " +
                        node.weight + " km");
            }

            for (Edge e : adj.get(u)) {

                if (!visited[e.to]) {
                    heap.add(new HeapNode(
                            e.to, u, e.weight));
                }
            }
        }

        if (accepted != n - 1) {
            System.out.println("City is disconnected. A complete MST is impossible.");
            return -1;
        }

        System.out.println("Central office: " +
                locations.get(start).name);
        System.out.println("Selected roads: " + accepted);
        System.out.println("Minimum cable length: " + total + " km");

        return total;
    }

    // DIJKSTRA ALGORITHM

    PathResult dijkstra(int start) {

        int n = locations.size();

        double[] dist = new double[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);

        PriorityQueue<DijkstraNode> pq =
                new PriorityQueue<DijkstraNode>(
                        new Comparator<DijkstraNode>() {
                            public int compare(DijkstraNode a,
                                               DijkstraNode b) {
                                return Double.compare(a.distance, b.distance);
                            }
                        });

        dist[start] = 0;
        pq.add(new DijkstraNode(start, 0));

        while (!pq.isEmpty()) {

            DijkstraNode node = pq.poll();
            int u = node.vertex;

            if (visited[u]) continue;
            visited[u] = true;

            for (Edge e : adj.get(u)) {

                double newDistance = dist[u] + e.weight;

                if (newDistance < dist[e.to]) {

                    dist[e.to] = newDistance;
                    parent[e.to] = u;

                    pq.add(new DijkstraNode(e.to, newDistance));
                }
            }
        }

        return new PathResult(dist, parent);
    }

    // PRINT DIJKSTRA ROUTE

    void printPath(PathResult result, int destination) {

        if (Double.isInfinite(result.dist[destination])) {
            System.out.println("No route available!");
            return;
        }

        ArrayList<Integer> path = new ArrayList<Integer>();

        int current = destination;

        while (current != -1) {
            path.add(current);
            current = result.parent[current];
        }

        Collections.reverse(path);

        for (int i = 0; i < path.size(); i++) {

            System.out.print(locations.get(path.get(i)).name);

            if (i < path.size() - 1) {
                System.out.print(" -> ");
            }
        }

        System.out.println();
    }

    // FLOYD-WARSHALL ALGORITHM

    double[][] fwDist;
    int[][] next;

    void floydWarshall() {

        int n = locations.size();

        fwDist = new double[n][n];
        next = new int[n][n];

        for (int i = 0; i < n; i++) {

            for (int j = 0; j < n; j++) {

                if (i == j) {
                    fwDist[i][j] = 0;
                    next[i][j] = j;
                } else {
                    fwDist[i][j] = Double.POSITIVE_INFINITY;
                    next[i][j] = -1;
                }
            }
        }

        for (int i = 0; i < n; i++) {

            for (Edge e : adj.get(i)) {

                fwDist[i][e.to] = e.weight;
                next[i][e.to] = e.to;
            }
        }

        for (int k = 0; k < n; k++) {

            for (int i = 0; i < n; i++) {

                for (int j = 0; j < n; j++) {

                    if (!Double.isInfinite(fwDist[i][k]) &&
                            !Double.isInfinite(fwDist[k][j]) &&
                            fwDist[i][k] + fwDist[k][j] < fwDist[i][j]) {

                        fwDist[i][j] =
                                fwDist[i][k] + fwDist[k][j];

                        next[i][j] = next[i][k];
                    }
                }
            }
        }
    }

    void displayFloyd() {

        System.out.println("\nALL-PAIRS SHORTEST DISTANCES");

        System.out.print("        ");

        for (Location l : locations) {
            System.out.printf("%-12s", l.name);
        }

        System.out.println();

        for (int i = 0; i < locations.size(); i++) {

            System.out.printf("%-8s", locations.get(i).name);

            for (int j = 0; j < locations.size(); j++) {

                if (Double.isInfinite(fwDist[i][j])) {
                    System.out.printf("%-12s", "INF");
                } else {
                    System.out.printf("%-12.1f", fwDist[i][j]);
                }
            }

            System.out.println();
        }
    }

    void printFloydPath(int u, int v) {

        if (next[u][v] == -1) {
            System.out.println("No path exists between these locations!");
            return;
        }

        System.out.print("Shortest path: ");

        int current = u;

        System.out.print(locations.get(current).name);

        while (current != v) {

            current = next[current][v];

            if (current == -1) {
                System.out.println("\nNo path exists!");
                return;
            }

            System.out.print(" -> " + locations.get(current).name);
        }

        System.out.println();
        System.out.println("Distance: " + fwDist[u][v] + " km");
    }

    // FIRE STATION RECOMMENDATION

    void recommendFireStation() {

        int bestLocation = -1;
        double minimumMaximumDistance =
                Double.POSITIVE_INFINITY;

        for (int i = 0; i < locations.size(); i++) {

            double farthest = 0;
            boolean canReachAll = true;

            for (int j = 0; j < locations.size(); j++) {

                if (Double.isInfinite(fwDist[i][j])) {
                    canReachAll = false;
                    break;
                }

                if (fwDist[i][j] > farthest) {
                    farthest = fwDist[i][j];
                }
            }

            if (canReachAll &&
                    farthest < minimumMaximumDistance) {

                minimumMaximumDistance = farthest;
                bestLocation = i;
            }
        }

        if (bestLocation == -1) {
            System.out.println("No single location can reach every area.");
        } else {

            System.out.println("\nRECOMMENDED FIRE STATION LOCATION");

            System.out.println("Location: " +
                    locations.get(bestLocation).name);

            System.out.println("Farthest distance: " +
                    minimumMaximumDistance + " km");
        }
    }
}

// ROAD CLASS

class Road {
    int u, v;
    double weight;

    Road(int u, int v, double weight) {
        this.u = u;
        this.v = v;
        this.weight = weight;
    }
}

// DISJOINT SET / UNION-FIND

class DisjointSet {

    int[] parent;
    int[] rank;

    DisjointSet(int n) {

        parent = new int[n];
        rank = new int[n];

        for (int i = 0; i < n; i++) {
            parent[i] = i;
            rank[i] = 0;
        }
    }

    int find(int x) {

        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }

        return parent[x];
    }

    void union(int x, int y) {

        int rootX = find(x);
        int rootY = find(y);

        if (rootX == rootY) return;

        if (rank[rootX] < rank[rootY]) {
            parent[rootX] = rootY;
        } else if (rank[rootX] > rank[rootY]) {
            parent[rootY] = rootX;
        } else {
            parent[rootY] = rootX;
            rank[rootX]++;
        }
    }
}

// CUSTOM MIN-HEAP FOR PRIM

class HeapNode {
    int vertex;
    int parent;
    double weight;

    HeapNode(int vertex, int parent, double weight) {
        this.vertex = vertex;
        this.parent = parent;
        this.weight = weight;
    }
}

class MinHeap {

    ArrayList<HeapNode> heap = new ArrayList<HeapNode>();

    boolean isEmpty() {
        return heap.isEmpty();
    }

    void add(HeapNode node) {

        heap.add(node);

        int i = heap.size() - 1;

        while (i > 0) {

            int p = (i - 1) / 2;

            if (heap.get(p).weight <= heap.get(i).weight) {
                break;
            }

            swap(i, p);
            i = p;
        }
    }

    HeapNode removeMin() {

        if (heap.isEmpty()) return null;

        HeapNode result = heap.get(0);
        HeapNode last = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {

            heap.set(0, last);

            int i = 0;

            while (true) {

                int left = 2 * i + 1;
                int right = 2 * i + 2;
                int smallest = i;

                if (left < heap.size() &&
                        heap.get(left).weight <
                        heap.get(smallest).weight) {
                    smallest = left;
                }

                if (right < heap.size() &&
                        heap.get(right).weight <
                        heap.get(smallest).weight) {
                    smallest = right;
                }

                if (smallest == i) break;

                swap(i, smallest);
                i = smallest;
            }
        }

        return result;
    }

    void swap(int i, int j) {

        HeapNode temp = heap.get(i);

        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}

// PRIORITY QUEUE NODE FOR DIJKSTRA

class DijkstraNode {

    int vertex;
    double distance;

    DijkstraNode(int vertex, double distance) {
        this.vertex = vertex;
        this.distance = distance;
    }
}


