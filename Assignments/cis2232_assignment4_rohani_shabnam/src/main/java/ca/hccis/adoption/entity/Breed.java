package ca.hccis.adoption.entity;

public class Breed {
    private String id;
    private String name;
    private String bred_for;
    private String breed_group;
    private String life_span;
    private String temperament;
    private String origin;
    private Measure weight;
    private Measure height;
    private Image image;

    public static class Measure { private String imperial; private String metric; /* getters */ }
    public static class Image   { private String url; /* getter */ }

    //Getters
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getBred_for() {
        return bred_for;
    }

    public String getBreed_group() {
        return breed_group;
    }
    public String getLife_span() {
        return life_span;
    }
    public String getTemperament() {
        return temperament;
    }
    public String getOrigin() {
        return origin;
    }
    public Measure getWeight() {
        return weight;
    }
    public Measure getHeight() {
        return height;
    }
    public Image getImage() {
        return image;
    }

}
