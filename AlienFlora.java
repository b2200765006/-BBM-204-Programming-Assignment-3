import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.util.*;

public class AlienFlora {
    private File xmlFile;
    private List<GenomeCluster> clusters = new ArrayList<>();
    private Map<String, GenomeCluster> genomeIdToCluster = new HashMap<>();

    public AlienFlora(File xmlFile) {
        this.xmlFile = xmlFile;
    }

    public void readGenomes() {
        System.out.println("##Start Reading Flora Genomes##");

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList genomeList = doc.getElementsByTagName("genome");
            Map<String, Genome> allGenomes = new HashMap<>();


            for (int i = 0; i < genomeList.getLength(); i++) {
                Element genomeElement = (Element) genomeList.item(i);
                String id = genomeElement.getElementsByTagName("id").item(0).getTextContent();
                int evolutionFactor = Integer.parseInt(genomeElement.getElementsByTagName("evolutionFactor").item(0).getTextContent());
                Genome genome = new Genome(id, evolutionFactor);


                NodeList linkList = genomeElement.getElementsByTagName("link");
                for (int j = 0; j < linkList.getLength(); j++) {
                    Element link = (Element) linkList.item(j);
                    String target = link.getElementsByTagName("target").item(0).getTextContent();
                    int adaptationFactor = Integer.parseInt(link.getElementsByTagName("adaptationFactor").item(0).getTextContent());
                    genome.addLink(target, adaptationFactor);
                }

                allGenomes.put(id, genome);
            }

            Set<String> visited = new HashSet<>();

            for (String id : allGenomes.keySet()) {
                if (!visited.contains(id)) {
                    GenomeCluster cluster = new GenomeCluster();
                    dfs(id, allGenomes, visited, cluster);
                    clusters.add(cluster);
                    for (String gid : cluster.genomeMap.keySet()) {
                        genomeIdToCluster.put(gid, cluster);
                    }
                }
            }

            System.out.println("Number of Genome Clusters: " + clusters.size());

            List<List<String>> clusterContents = new ArrayList<>();
            for (GenomeCluster cluster : clusters) {
                List<String> ids = new ArrayList<>(cluster.genomeMap.keySet());

                clusterContents.add(ids);
            }
            System.out.println("For the Genomes: " + clusterContents);
            System.out.println("##Reading Flora Genomes Completed##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void dfs(String id, Map<String, Genome> allGenomes, Set<String> visited, GenomeCluster cluster) {
        visited.add(id);
        Genome genome = allGenomes.get(id);
        cluster.addGenome(genome);

        for (Genome.Link link : genome.links) {
            String target = link.target;
            if (allGenomes.containsKey(target) && !visited.contains(target)) {
                dfs(target, allGenomes, visited, cluster);
            }
        }


        for (Genome other : allGenomes.values()) {
            for (Genome.Link link : other.links) {
                if (link.target.equals(id) && !visited.contains(other.id)) {
                    dfs(other.id, allGenomes, visited, cluster);
                }
            }
        }
    }

    public void evaluateEvolutions() {
        System.out.println("##Start Evaluating Possible Evolutions##");

        List<Double> results = new ArrayList<>();
        int certified = 0;
        int total = 0;

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList pairList = doc.getElementsByTagName("possibleEvolutionPairs").item(0).getChildNodes();

            for (int i = 0; i < pairList.getLength(); i++) {
                if (pairList.item(i).getNodeType() != Node.ELEMENT_NODE) continue;

                Element pair = (Element) pairList.item(i);
                String firstId = pair.getElementsByTagName("firstId").item(0).getTextContent();
                String secondId = pair.getElementsByTagName("secondId").item(0).getTextContent();

                total++;
                GenomeCluster cluster1 = genomeIdToCluster.get(firstId);
                GenomeCluster cluster2 = genomeIdToCluster.get(secondId);

                if (cluster1 != null && cluster2 != null && cluster1 != cluster2) {
                    Genome min1 = cluster1.getMinEvolutionGenome();
                    Genome min2 = cluster2.getMinEvolutionGenome();
                    double value = (min1.evolutionFactor + min2.evolutionFactor) / 2.0;
                    results.add(value);
                    certified++;
                } else {
                    results.add(-1.0);
                }
            }

            System.out.println("Number of Possible Evolutions: " + total);
            System.out.println("Number of Certified Evolution: " + certified);
            System.out.println("Evolution Factor for Each Evolution Pair: " + results);
            System.out.println("##Evaluated Possible Evolutions##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void evaluateAdaptations() {
        System.out.println("##Start Evaluating Possible Adaptations##");

        List<Integer> results = new ArrayList<>();
        int certified = 0;
        int total = 0;

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList pairList = doc.getElementsByTagName("possibleAdaptationPairs").item(0).getChildNodes();

            for (int i = 0; i < pairList.getLength(); i++) {
                if (pairList.item(i).getNodeType() != Node.ELEMENT_NODE) continue;

                Element pair = (Element) pairList.item(i);
                String firstId = pair.getElementsByTagName("firstId").item(0).getTextContent();
                String secondId = pair.getElementsByTagName("secondId").item(0).getTextContent();

                total++;
                GenomeCluster cluster1 = genomeIdToCluster.get(firstId);
                GenomeCluster cluster2 = genomeIdToCluster.get(secondId);

                if (cluster1 != null && cluster2 != null && cluster1 == cluster2) {
                    int pathCost = cluster1.dijkstra(firstId, secondId);
                    results.add(pathCost);
                    if (pathCost != -1) certified++;
                } else {
                    results.add(-1);
                }
            }

            System.out.println("Number of Possible Adaptations: " + total);
            System.out.println("Number of Certified Adaptations: " + certified);
            System.out.println("Adaptation Factor for Each Adaptation Pair: " + results);
            System.out.println("##Evaluated Possible Evolutions##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
