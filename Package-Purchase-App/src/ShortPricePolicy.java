public class ShortPricePolicy implements PricePolicy {
    private int price1, price2, price3, threshold;

    public ShortPricePolicy(int price1, int price2, int price3, int threshold) {
        this.price1 = price1;
        this.price2 = price2;
        this.price3 = price3;
        this.threshold = threshold;
    }

    @Override
    public double getUnitPrice(Client client, int period) {
        if (period == 1)
            return price1;
        else if (period == 2 && period <= threshold)
            return price2;
        else if (period >= threshold + 1)
            return price3;
        return price1;
    }
}
