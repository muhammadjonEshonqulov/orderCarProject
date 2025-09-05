package uz.ordercar.domain.enums;

public enum OrderStatus {
    YANGI("Yangi"),
    JARAYONDA("Jarayonda"),
    YETKAZILDI("Yetkazildi"),
    BEKOR_QILINDI("Bekor qilindi");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}