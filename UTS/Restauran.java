import java.util.*;

class Restaurant {
    String name;
    double foodQuality;
    double serviceQuality;
    double tip;

    public Restaurant(String name, double foodQuality, double serviceQuality) {
        this.name = name;
        this.foodQuality = foodQuality;
        this.serviceQuality = serviceQuality;
        this.tip = 0;
    }

    @Override
    public String toString() {
        return String.format("%s (Food: %.1f, Service: %.1f, Tip: %.2f%%)",
                name, foodQuality, serviceQuality, tip);
    }
}

class FuzzyLogic {
    public static double triangularMembership(double x, double a, double b, double c) {
        if (x <= a || x >= c)
            return 0;
        if (x == b)
            return 1;
        if (x < b)
            return (x - a) / (b - a);
        return (c - x) / (c - b);
    }

    public static Map<String, Double> fuzzifyFoodQuality(double value) {
        Map<String, Double> membership = new HashMap<>();
        membership.put("Bad", triangularMembership(value, 0, 0, 5));
        membership.put("Good", triangularMembership(value, 5, 10, 10));
        return membership;
    }

    public static Map<String, Double> fuzzifyServiceQuality(double value) {
        Map<String, Double> membership = new HashMap<>();
        membership.put("Poor", triangularMembership(value, 0, 0, 5));
        membership.put("Excellent", triangularMembership(value, 5, 10, 10));
        return membership;
    }

    public static Map<String, Double> fuzzifyTip(double value) {
        Map<String, Double> membership = new HashMap<>();
        membership.put("Low", triangularMembership(value, 0, 0, 10));
        membership.put("High", triangularMembership(value, 10, 20, 20));
        return membership;
    }

    public static Map<String, Double> inferenceRules(Map<String, Double> food, Map<String, Double> service) {
        Map<String, Double> tipOutput = new HashMap<>();

        double rule1 = Math.max(service.get("Poor"), food.get("Bad"));
        tipOutput.put("Low", rule1);

        double rule2 = Math.min(service.get("Excellent"), food.get("Good"));
        tipOutput.put("High", rule2);

        return tipOutput;
    }

    public static double defuzzify(Map<String, Double> tipMembership) {
        double numerator = 0;
        double denominator = 0;

        double lowCentroid = 5; // Centroid Low: (0, 0, 10)
        double highCentroid = 15; // Centroid High: (10, 20, 20)

        numerator += tipMembership.get("Low") * lowCentroid;
        numerator += tipMembership.get("High") * highCentroid;

        denominator += tipMembership.get("Low");
        denominator += tipMembership.get("High");

        return denominator > 0 ? numerator / denominator : 10;
    }

    public static double calculateTip(double foodQuality, double serviceQuality) {
        Map<String, Double> foodMembership = fuzzifyFoodQuality(foodQuality);
        Map<String, Double> serviceMembership = fuzzifyServiceQuality(serviceQuality);
        Map<String, Double> tipOutput = inferenceRules(foodMembership, serviceMembership);
        return defuzzify(tipOutput);
    }
}

class SearchAlgorithms {
    public static Restaurant blindSearchBFS(List<Restaurant> restaurants, double targetTip) {
        Queue<Restaurant> queue = new LinkedList<>(restaurants);
        Restaurant bestMatch = null;
        double minDiff = Double.MAX_VALUE;

        System.out.println("\n=== BLIND SEARCH (BFS) ===");
        while (!queue.isEmpty()) {
            Restaurant r = queue.poll();
            double diff = Math.abs(r.tip - targetTip);
            System.out.printf("Memeriksa: %s (Tip: %.2f%%, Selisih: %.2f)\n",
                    r.name, r.tip, diff);

            if (diff < minDiff) {
                minDiff = diff;
                bestMatch = r;
            }
        }
        return bestMatch;
    }

    public static Restaurant heuristicSearchAStar(List<Restaurant> restaurants, double targetTip) {
        PriorityQueue<Map.Entry<Restaurant, Double>> pq = new PriorityQueue<>(
                Comparator.comparingDouble(Map.Entry::getValue));
        for (Restaurant r : restaurants) {
            double heuristic = Math.abs(r.tip - targetTip);
            pq.offer(new AbstractMap.SimpleEntry<>(r, heuristic));
        }

        System.out.println("\n=== HEURISTIC SEARCH (A*) ===");
        Restaurant bestMatch = null;
        while (!pq.isEmpty()) {
            Map.Entry<Restaurant, Double> entry = pq.poll();
            Restaurant r = entry.getKey();
            double heuristic = entry.getValue();

            System.out.printf("Memeriksa: %s (Tip: %.2f%%, Heuristic: %.2f)\n",
                    r.name, r.tip, heuristic);

            if (bestMatch == null) {
                bestMatch = r;
            }
        }
        return bestMatch;
    }

    public static Restaurant greedyBFS(List<Restaurant> restaurants, double targetTip) {
        System.out.println("\n=== GREEDY BEST FIRST SEARCH ===");

        Restaurant bestMatch = null;
        double minDiff = Double.MAX_VALUE;

        List<Restaurant> sorted = new ArrayList<>(restaurants);
        sorted.sort(Comparator.comparingDouble(r -> Math.abs(r.tip - targetTip)));

        for (Restaurant r : sorted) {
            double diff = Math.abs(r.tip - targetTip);
            System.out.printf("Memeriksa: %s (Tip: %.2f%%, Selisih: %.2f)\n",
                    r.name, r.tip, diff);

            if (diff < minDiff) {
                minDiff = diff;
                bestMatch = r;
                break; // Greedy: ambil yang pertama kali terbaik
            }
        }
        return bestMatch;
    }
}

public class RestaurantRecommendationSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        List<Restaurant> restaurants = Arrays.asList(
                new Restaurant("Restoran A", 3, 2),
                new Restaurant("Restoran B", 7, 8),
                new Restaurant("Restoran C", 9, 9),
                new Restaurant("Restoran D", 2, 3),
                new Restaurant("Restoran E", 8, 6));
        System.out.println("=== KALKULASI TIP DENGAN FUZZY LOGIC ===");
        for (Restaurant r : restaurants) {
            r.tip = FuzzyLogic.calculateTip(r.foodQuality, r.serviceQuality);
            System.out.printf("%s -> Tip: %.2f%%\n", r.name, r.tip);
        }
        System.out.print("\nMasukkan target Food Quality (0-10): ");
        double targetFood = scanner.nextDouble();
        System.out.print("Masukkan target Service Quality (0-10): ");
        double targetService = scanner.nextDouble();

        double targetTip = FuzzyLogic.calculateTip(targetFood, targetService);
        System.out.printf("\nTarget Tip yang diharapkan: %.2f%%\n", targetTip);

        System.out.println("\n" + "=".repeat(50));
        Restaurant result1 = SearchAlgorithms.blindSearchBFS(restaurants, targetTip);
        System.out.println("HASIL BFS: " + result1);

        System.out.println("\n" + "=".repeat(50));
        Restaurant result2 = SearchAlgorithms.heuristicSearchAStar(restaurants, targetTip);
        System.out.println("HASIL A*: " + result2);

        System.out.println("\n" + "=".repeat(50));
        Restaurant result3 = SearchAlgorithms.greedyBFS(restaurants, targetTip);
        System.out.println("HASIL GREEDY BFS: " + result3);

        scanner.close();
    }
}

