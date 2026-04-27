import java.util.Random;

public class Perceptron {

    private double[] weights;
    private double bias;
    private double a;

    public Perceptron(int i, double a) {
        this.a = a;
        this.weights = new double[i];
        Random rand = new Random();
        this.bias = rand.nextDouble() - 0.5;

        for (int j = 0; j < i; j++) {
            weights[j] = rand.nextDouble() - 0.5;
        }
    }

    public double predict(double[] x) {
        double sum = 0.0;

        for (int i = 0; i < weights.length; i++) {
            sum += weights[i] * x[i];
        }

        sum -= bias;

        return sum;
    }

    public void train(double[] x, int d) {
        double y = predict(x);

        for (int i = 0; i < weights.length; i++) {
            weights[i] += a * (d - y) * x[i];
        }

        bias -= a * (d - y);
    }

    public double[] getWeights() {
        return weights;
    }

    public double getBias() {
        return bias;
    }
    public double getA() {
        return a;
    }
    public void setA(double a){
        this.a = a;
    }
}
