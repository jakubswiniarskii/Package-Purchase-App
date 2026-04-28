public class FreePricePolicy implements PricePolicy {
    @Override
    public double getUnitPrice(Client client, int period) {
        return 0;
    }
}
