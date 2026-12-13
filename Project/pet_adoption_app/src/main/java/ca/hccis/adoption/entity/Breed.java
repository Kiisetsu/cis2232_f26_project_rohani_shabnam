package ca.hccis.adoption.entity;

import com.google.gson.annotations.SerializedName;

/**
 * A dog breed as returned by TheDogAPI.
 * <p>
 * Gson fills the fields from the JSON. The {@link SerializedName} annotations map the
 * API's snake_case names to Java camelCase names. Thymeleaf reads the values through
 * the getters, including the getters on the nested {@link Measure} and {@link Image}.
 *
 * @author Shabnam Rohani
 */
public class Breed {

    private String id;
    private String name;
    @SerializedName("bred_for")
    private String bredFor;
    @SerializedName("breed_group")
    private String breedGroup;
    @SerializedName("life_span")
    private String lifeSpan;
    private String temperament;
    private String origin;
    private Measure weight;
    private Measure height;
    private Image image;

    /**
     * A measurement given in imperial and metric units.
     */
    public static class Measure {
        private String imperial;
        private String metric;

        /**
         * Gets the imperial value.
         *
         * @return the value in imperial units (pounds or inches)
         */
        public String getImperial() {
            return imperial;
        }

        /**
         * Gets the metric value.
         *
         * @return the value in metric units (kilograms or centimetres)
         */
        public String getMetric() {
            return metric;
        }
    }

    /**
     * The photo of a breed.
     */
    public static class Image {
        private String url;

        /**
         * Gets the photo address.
         *
         * @return the url of the photo
         */
        public String getUrl() {
            return url;
        }
    }

    /**
     * Gets the id.
     *
     * @return the breed id
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the name.
     *
     * @return the breed name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the purpose the breed was bred for.
     *
     * @return what the breed was bred for
     */
    public String getBredFor() {
        return bredFor;
    }

    /**
     * Gets the breed group.
     *
     * @return the breed group, e.g. Working or Toy
     */
    public String getBreedGroup() {
        return breedGroup;
    }

    /**
     * Gets the life span.
     *
     * @return the typical life span, e.g. "10 - 12 years"
     */
    public String getLifeSpan() {
        return lifeSpan;
    }

    /**
     * Gets the temperament.
     *
     * @return the typical temperament
     */
    public String getTemperament() {
        return temperament;
    }

    /**
     * Gets the origin.
     *
     * @return where the breed comes from
     */
    public String getOrigin() {
        return origin;
    }

    /**
     * Gets the weight.
     *
     * @return the typical weight
     */
    public Measure getWeight() {
        return weight;
    }

    /**
     * Gets the height.
     *
     * @return the typical height
     */
    public Measure getHeight() {
        return height;
    }

    /**
     * Gets the photo.
     *
     * @return the breed photo
     */
    public Image getImage() {
        return image;
    }
}
