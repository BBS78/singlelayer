import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Main {

    public static void main(String[] args){

        ArrayList<Row> trainingSet = new ArrayList<Row>();
        ArrayList<Row> testSet = new ArrayList<Row>();

        ArrayList<Perceptron> network = new ArrayList<Perceptron>();

        double a = 0.01;

        HashMap<String, Integer> answMap = new HashMap<String, Integer>();
        HashMap<Integer, String> revAnswMap = new HashMap<Integer, String>();

        Scanner s = new Scanner(System.in);

        loop: while (true){
            System.out.println("\n==========================\nChose any option by entering the number: " +
                    "\n1. Input the training and test sets" +
                    "\n2. Train network for n epochs" +
                    "\n3. Test network" +
                    "\n4. Change learning rate" +
                    "\n5. Enter own text" +
                    "\n6. Show languages" +
                    "\n input '0' to finish the program");
            System.out.print(">> ");
            int userInput = Integer.parseInt(s.nextLine());
            System.out.println();

            switch(userInput){
                case 1:
                    System.out.print("Enter training set path: ");
                    String path = s.nextLine();
                    trainingSet = inputSet(path, answMap, revAnswMap);

                    System.out.print("Enter test set path: ");
                    path = s.nextLine();
                    testSet = inputSet(path, answMap, revAnswMap);

                    network.clear();
                    for (int i = 0; i < answMap.size(); i++) {
                        network.add(new Perceptron(26, a));
                    }

                    System.out.println("Network created. Number of perceptrons: " + network.size());
                    break;

                case 2:
                    if (trainingSet.size() == 0) {
                        System.out.println("First input training set.");
                        break;
                    }

                    if (network.size() == 0) {
                        for (int i = 0; i < answMap.size(); i++) {
                            network.add(new Perceptron(26, a));
                        }
                    }

                    System.out.print("Enter number of epochs: ");
                    int n = Integer.parseInt(s.nextLine());

                    for (int i = 0; i < n; i++) {
                        int errCounter = 0;

                        for (Row r : trainingSet) {
                            int d = answMap.get(r.classification);
                            int y = predictNetwork(network, r.attributes);

                            if (y != d) errCounter++;

                            for (int j = 0; j < network.size(); j++) {
                                int expected;

                                if (j == d) {
                                    expected = 1;
                                } else {
                                    expected = 0;
                                }

                                network.get(j).train(r.attributes, expected);
                            }
                        }

                        System.out.println("Epoch " + (i + 1) + ": " + errCounter + " errors");
                    }
                    break;

                case 3:
                    if (testSet.size() == 0 || network.size() == 0) {
                        System.out.println("First input sets and train network.");
                        break;
                    }

                    int corrCounter = 0;

                    System.out.print("Display incorrectly classified texts? y/n: ");
                    String displayWrong = s.nextLine();

                    for (Row r : testSet){
                        int d = answMap.get(r.classification);
                        int y = predictNetwork(network, r.attributes);

                        if (d == y){
                            corrCounter++;
                        } else if (displayWrong.equals("y")) {
                            System.out.println("\nWrong classification:");
                            System.out.println("Expected: " + r.classification);
                            System.out.println("Predicted: " + revAnswMap.get(y));
                            System.out.println("Text: " + shortText(r.text));
                        }
                    }

                    double accuracy = 100.0 * corrCounter / testSet.size();
                    System.out.println("\nAccuracy: " + accuracy + "%");
                    break;

                case 4:
                    System.out.println("Current learning rate: " + a);
                    System.out.print("Enter new value: ");
                    double newA = Double.parseDouble(s.nextLine());
                    a = newA;

                    for (Perceptron p : network) {
                        p.setA(newA);
                    }

                    System.out.println("Learning rate was set to " + newA);
                    break;

                case 5:
                    if (network.size() == 0) {
                        System.out.println("First train network.");
                        break;
                    }

                    System.out.println("Enter your text:");
                    System.out.print(">>> ");
                    String line = s.nextLine();

                    double[] vector = textToVector(line);
                    int prediction = predictNetwork(network, vector);
                    String predictedClass = revAnswMap.get(prediction);

                    System.out.println("Predicted language: " + predictedClass);
                    break;

                case 6:
                    for (int i = 0; i < revAnswMap.size(); i++) {
                        System.out.println(i + " -> " + revAnswMap.get(i));
                    }
                    break;

                case 0:
                    System.out.println("Finishing...");
                    break loop;
            }
        }
    }

    private static int predictNetwork(ArrayList<Perceptron> network, double[] attributes) {
        int bestIndex = 0;
        double bestValue = network.getFirst().predict(attributes);

        for (int i = 1; i < network.size(); i++) {
            double value = network.get(i).predict(attributes);

            if (value > bestValue) {
                bestValue = value;
                bestIndex = i;
            }
        }

        return bestIndex;
    }

    private static ArrayList<Row> inputSet(String path, HashMap<String, Integer> answMap, HashMap<Integer, String> revAnswMap) {
        ArrayList<Row> output = new ArrayList<Row>();

        try(BufferedReader br = new BufferedReader(new FileReader(path))){
            String l;

            while ((l = br.readLine()) != null){
                String[] row = l.split(",", 2);

                if (row.length < 2) continue;

                Row r = new Row();
                r.classification = row[0].trim();
                r.text = cleanText(row[1]);
                r.attributes = textToVector(r.text);

                if (!answMap.containsKey(r.classification)) {
                    int value = answMap.size();
                    answMap.put(r.classification, value);
                    revAnswMap.put(value, r.classification);
                }

                output.add(r);
            }
        }catch (IOException e){
            e.printStackTrace();
        }

        System.out.println(output.size()+ " element(s) added.");
        return output;
    }

    private static String cleanText(String text) {
        text = text.trim();

        if (text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1);
        }

        text = text.replace("\"\"", "\"");

        return text;
    }

    private static double[] textToVector(String text) {
        double[] vector = new double[26];

        text = text.toLowerCase();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c >= 'a' && c <= 'z') {
                int index = c - 'a';
                vector[index]++;
            }
        }

        double length = 0.0;

        for (int i = 0; i < vector.length; i++) {
            length += vector[i] * vector[i];
        }

        length = Math.sqrt(length);

        if (length != 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] = vector[i] / length;
            }
        }

        return vector;
    }

    private static String shortText(String text) {
        if (text.length() > 200) {
            return text.substring(0, 200) + "...";
        }

        return text;
    }
}
