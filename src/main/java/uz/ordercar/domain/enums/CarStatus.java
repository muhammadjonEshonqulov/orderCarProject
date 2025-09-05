package uz.ordercar.domain.enums;

public enum CarStatus {
    AVAILABLE("Mavjud"),
    RESERVED("Band qilingan"),
    SOLD("Sotilgan"),
    IN_PRODUCTION("Ishlab chiqarishda"),
    MAINTENANCE("Ta'mirlash");

    private final String displayName;

    CarStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
