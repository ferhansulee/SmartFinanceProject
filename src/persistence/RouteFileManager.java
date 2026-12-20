package persistence;

import algorithms.FinancialRouteGraph;
import algorithms.FinancialRouteGraph.ConnectionData;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

public class RouteFileManager {

    private final String fileName = "connections.csv";

    public void saveConnections(FinancialRouteGraph graph) throws IOException {

        Path path = Paths.get(fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8)) {

            for (ConnectionData connection : graph.getConnections()) {

                String source = Base64.getEncoder().encodeToString(
                        connection.getSource().getBytes(StandardCharsets.UTF_8));

                String destination = Base64.getEncoder().encodeToString(
                        connection.getDestination().getBytes(StandardCharsets.UTF_8));

                writer.write(source + ";" + destination + ";" + connection.getCost());
                writer.newLine();
            }
        }
    }

    public void loadConnections(FinancialRouteGraph graph) throws IOException {

        Path path = Paths.get(fileName);

        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split(";");

                if (parts.length != 3) {
                    continue;
                }

                try {
                    String source = new String(
                            Base64.getDecoder().decode(parts[0]),
                            StandardCharsets.UTF_8);

                    String destination = new String(
                            Base64.getDecoder().decode(parts[1]),
                            StandardCharsets.UTF_8);

                    double cost = Double.parseDouble(parts[2]);

                    graph.addConnection(source, destination, cost);

                } catch (IllegalArgumentException e) {
                    System.out.println("Hatalı bağlantı kaydı atlandı: " + line);
                }
            }
        }
    }
}