public interface PricePolicy {
    double getUnitPrice(Client client, int period);

    default double getTotalPrice(Client client, int period) {
        return getUnitPrice(client, period) * period;
    }
}
