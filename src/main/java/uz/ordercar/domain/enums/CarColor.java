package uz.ordercar.domain.enums;

public enum CarColor {
    WHITE("Oq"),
    BLACK("Qora"),
    RED("Qizil"),
    BLUE("Ko'k"),
    GRAY("Kulrang"),
    SILVER("Kumush"),
    GREEN("Yashil"),
    YELLOW("Sariq"),
    BROWN("Jigarrang"),
    ORANGE("To'q sariq");

    private final String displayName;

    CarColor(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}