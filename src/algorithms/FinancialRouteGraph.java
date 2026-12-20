package algorithms;

import java.util.*;
import model.AccountType;

public class FinancialRouteGraph {

    private Map<String, List<Edge>> graph;

    public FinancialRouteGraph() {
        graph = new HashMap<>();
    }

    // HESAP EKLEME

    public void addAccount(String accountName) {

        if (accountName == null || accountName.trim().isEmpty()) {
            throw new IllegalArgumentException("Hesap adi bos olamaz.");
        }

        graph.putIfAbsent(accountName, new ArrayList<>());
    }

    // HESAP SİLME

    public boolean removeAccount(String accountName) {

        if (accountName == null || !graph.containsKey(accountName)) {
            return false;
        }

        // Hesabın kendi bağlantılarını sil.
        graph.remove(accountName);

        // Diğer hesaplardan bu hesaba gelen bağlantıları sil.
        for (List<Edge> edges : graph.values()) {

            edges.removeIf(edge ->
                    edge.destination.equals(accountName)
            );
        }

        return true;
    }

    // TRANSFER ÜCRETİ HESAPLAMA

    public double calculateTransferFee(
            AccountType source,
            AccountType destination) {

        if (source == AccountType.NAKIT) {
            return 5;
        }

        if (source == AccountType.BANKA_HESABI) {

            if (destination == AccountType.BANKA_HESABI) return 2;
            if (destination == AccountType.DIJITAL_CUZDAN) return 3;
            if (destination == AccountType.NAKIT) return 5;
            if (destination == AccountType.BIRIKIM_HESABI) return 2;
            if (destination == AccountType.YATIRIM_HESABI) return 4;
        }

        if (source == AccountType.DIJITAL_CUZDAN) {

            if (destination == AccountType.DIJITAL_CUZDAN) return 1;
            if (destination == AccountType.BANKA_HESABI) return 4;
            if (destination == AccountType.NAKIT) return 4;
            if (destination == AccountType.BIRIKIM_HESABI) return 3;
            if (destination == AccountType.YATIRIM_HESABI) return 4;
        }

        if (source == AccountType.BIRIKIM_HESABI) {

            if (destination == AccountType.NAKIT) return 5;
            if (destination == AccountType.BANKA_HESABI) return 2;
            if (destination == AccountType.DIJITAL_CUZDAN) return 3;
            if (destination == AccountType.BIRIKIM_HESABI) return 2;
            if (destination == AccountType.YATIRIM_HESABI) return 3;
        }

        if (source == AccountType.YATIRIM_HESABI) {

            if (destination == AccountType.NAKIT) return 6;
            if (destination == AccountType.BANKA_HESABI) return 4;
            if (destination == AccountType.DIJITAL_CUZDAN) return 4;
            if (destination == AccountType.BIRIKIM_HESABI) return 3;
            if (destination == AccountType.YATIRIM_HESABI) return 2;
        }

        return 0;
    }

    // BAĞLANTI EKLEME

    public void addConnection(
            String source,
            String destination,
            double cost) {

        if (!graph.containsKey(source) || !graph.containsKey(destination)) {
            throw new IllegalArgumentException("Hesap bulunamadi.");
        }

        if (source.equals(destination)) {
            throw new IllegalArgumentException(
                    "Ayni hesap arasinda baglanti kurulamaz."
            );
        }

        if (cost < 0 || !Double.isFinite(cost)) {
            throw new IllegalArgumentException(
                    "Gecersiz transfer ucreti."
            );
        }

        // Aynı bağlantı varsa ücretini güncelle.
        for (Edge edge : graph.get(source)) {

            if (edge.destination.equals(destination)) {
                edge.cost = cost;
                return;
            }
        }

        graph.get(source).add(new Edge(destination, cost));
    }

    // BAĞLANTI SİLME

    public boolean removeConnection(
            String source,
            String destination) {

        if (!graph.containsKey(source)) {
            return false;
        }

        return graph.get(source).removeIf(
                edge -> edge.destination.equals(destination)
        );
    }

    // BAĞLANTILARI LİSTELEME

    public ArrayList<ConnectionData> getConnections() {

        ArrayList<ConnectionData> connections = new ArrayList<>();

        for (Map.Entry<String, List<Edge>> entry : graph.entrySet()) {

            String source = entry.getKey();

            for (Edge edge : entry.getValue()) {

                connections.add(
                        new ConnectionData(
                                source,
                                edge.destination,
                                edge.cost
                        )
                );
            }
        }

        return connections;
    }

    // DİJKSTRA ALGORİTMASI

    public RouteResult findCheapestRoute(
            String start,
            String destination) {

        if (!graph.containsKey(start)
                || !graph.containsKey(destination)) {
            return null;
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        for (String account : graph.keySet()) {
            distances.put(account, Double.MAX_VALUE);
        }

        distances.put(start, 0.0);

        PriorityQueue<NodeDistance> queue =
                new PriorityQueue<>(
                        Comparator.comparingDouble(n -> n.distance)
                );

        queue.add(new NodeDistance(start, 0));

        while (!queue.isEmpty()) {

            NodeDistance current = queue.poll();

            if (current.distance > distances.get(current.account)) {
                continue;
            }

            if (current.account.equals(destination)) {
                break;
            }

            for (Edge edge : graph.get(current.account)) {

                double newDistance =
                        current.distance + edge.cost;

                if (newDistance < distances.get(edge.destination)) {

                    distances.put(edge.destination, newDistance);

                    previous.put(
                            edge.destination,
                            current.account
                    );

                    queue.add(
                            new NodeDistance(
                                    edge.destination,
                                    newDistance
                            )
                    );
                }
            }
        }

        if (distances.get(destination) == Double.MAX_VALUE) {
            return null;
        }

        ArrayList<String> path = new ArrayList<>();

        String current = destination;

        while (current != null) {

            path.add(current);

            current = previous.get(current);
        }

        Collections.reverse(path);

        return new RouteResult(
                path,
                distances.get(destination)
        );
    }

    // KENAR SINIFI

    private static class Edge {

        String destination;
        double cost;

        Edge(String destination, double cost) {
            this.destination = destination;
            this.cost = cost;
        }
    }

    // ÖNCELİK KUYRUĞU SINIFI

    private static class NodeDistance {

        String account;
        double distance;

        NodeDistance(String account, double distance) {
            this.account = account;
            this.distance = distance;
        }
    }

    // BAĞLANTI BİLGİSİ

    public static class ConnectionData {

        private String source;
        private String destination;
        private double cost;

        public ConnectionData(
                String source,
                String destination,
                double cost) {

            this.source = source;
            this.destination = destination;
            this.cost = cost;
        }

        public String getSource() {
            return source;
        }

        public String getDestination() {
            return destination;
        }

        public double getCost() {
            return cost;
        }
    }

    // SONUÇ SINIFI

    public static class RouteResult {

        private ArrayList<String> path;
        private double totalCost;

        public RouteResult(
                ArrayList<String> path,
                double totalCost) {

            this.path = path;
            this.totalCost = totalCost;
        }

        public ArrayList<String> getPath() {
            return path;
        }

        public double getTotalCost() {
            return totalCost;
        }
    }
}