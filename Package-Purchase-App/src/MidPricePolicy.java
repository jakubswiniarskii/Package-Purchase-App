public class MidPricePolicy implements PricePolicy {
    private int price1, price2, threshold;

    public MidPricePolicy(int price1, int price2, int threshold) {
        this.price1 = price1;
        this.price2 = price2;
        this.threshold = threshold;
    }

    @Override
    public double getUnitPrice(Client client, int period) {
        if (period <= threshold)
            return price1;
        else
            return price2;
    }
}
