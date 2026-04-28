public class LongPricePolicy implements PricePolicy {
    private int nonSubPrice, subPrice;

    public LongPricePolicy(int nonSubPrice, int subPrice) {
        this.nonSubPrice = nonSubPrice;
        this.subPrice = subPrice;
    }

    @Override
    public double getUnitPrice(Client client, int period) {
        return client.hasSubscription()?subPrice:nonSubPrice;
    }
}
