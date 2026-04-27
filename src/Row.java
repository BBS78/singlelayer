import java.util.Arrays;

public class Row {
    double[] attributes;
    String classification;
    String text;

    public Row(double[] attributes, String classification, String text){
        this.attributes = attributes;
        this.classification = classification;
        this.text = text;
    }

    public Row(){};

    @Override
    public String toString() {
        return "Row{" +
                "attributes=" + Arrays.toString(attributes) +
                ", classification='" + classification + '\'' +
                '}';
    }
}
