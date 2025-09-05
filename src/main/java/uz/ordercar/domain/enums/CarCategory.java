package uz.ordercar.domain.enums;

public enum CarCategory {
    SEDAN("Sedan"),
    SUV("SUV"),
    HATCHBACK("Hetchbek"),
    CROSSOVER("Krossover"),
    PICKUP("Pikap"),
    COUPE("Kupe"),
    MINIVAN("Miniven"),
    CONVERTIBLE("Kabriolet");

    private final String displayName;

    CarCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}