import java.util.*;

public class GenomeCluster {
    public Map<String, Genome> genomeMap = new HashMap<>();

    public void addGenome(Genome genome) {
        genomeMap.put(genome.id, genome);
    }

    public boolean contains(String genomeId) {
        return genomeMap.containsKey(genomeId);
    }

    public Genome getMinEvolutionGenome() {
        Genome minGenome = null;
        int minFactor = Integer.MAX_VALUE;

        for (Genome genome : genomeMap.values()) {
            if (genome.evolutionFactor < minFactor) {
                minFactor = genome.evolutionFactor;
                minGenome = genome;
            }
        }

        return minGenome;
    }

    public int dijkstra(String startId, String endId) {
        if (!genomeMap.containsKey(startId) || !genomeMap.containsKey(endId)) return -1;

        Map<String, Integer> distances = new HashMap<>();
        PriorityQueue<String> queue = new PriorityQueue<>(Comparator.comparingInt(distances::get));
        Set<String> visited = new HashSet<>();

        for (String id : genomeMap.keySet()) {
            distances.put(id, Integer.MAX_VALUE);
        }

        distances.put(startId, 0);
        queue.add(startId);

        while (!queue.isEmpty()) {
            String currentId = queue.poll();
            if (visited.contains(currentId)) continue;
            visited.add(currentId);

            Genome current = genomeMap.get(currentId);

            for (Genome.Link link : current.links) {
                String neighborId = link.target;
                if (!genomeMap.containsKey(neighborId)) continue;

                int newDist = distances.get(currentId) + link.adaptationFactor;
                if (newDist < distances.get(neighborId)) {
                    distances.put(neighborId, newDist);
                    queue.add(neighborId);
                }
            }
        }

        int result = distances.get(endId);
        return result == Integer.MAX_VALUE ? -1 : result;
    }
}
