public class NutritionFact {
    
    private String Name;
    // Double is used instead of double because some nutrition facts don't have a value, 
    // so we need to check for null
    private Double Value;
    private String LabelValue;

    public String getName() {
        return Name;
    }

    public Double getValue() {
        return Value;
    }

    public String getLabelValue() {
        return LabelValue;
    }

}
