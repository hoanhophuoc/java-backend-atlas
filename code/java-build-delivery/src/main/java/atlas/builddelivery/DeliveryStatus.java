package atlas.builddelivery;

public record DeliveryStatus(String service, String version, String readiness) {
}
