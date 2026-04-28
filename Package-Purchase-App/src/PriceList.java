import java.util.HashMap;
import java.util.Map;

public class PriceList {
    private static PriceList instance = new PriceList();
    private Map<String, PricePolicy> policies;

    private PriceList() {
        policies = new HashMap<>();
    }

    public static PriceList getPricelist(){
        return instance;
    }

    private String key(PackageType type, String bundleName){
        return type + "_" + bundleName;
    }

    public void add(PackageType type, String bundleName, int price1,int price2, int price3, int threshold){
        if (type != PackageType.SHORT)
            throw new IllegalArgumentException("Metoda dotyczy tylko pakietów SHORT");
        policies.put(key(type, bundleName), new ShortPricePolicy(price1, price2, price3, threshold));
    }

    public void add(PackageType type, String bundleName, int price1,int price2, int threshold){
        if (type != PackageType.MID)
            throw new IllegalArgumentException("Metoda dotyczy tylko pakietów MID");
        policies.put(key(type, bundleName), new MidPricePolicy(price1, price2, threshold));
    }

    public void add(PackageType type, String bundleName, int nonSubPrice, int subPrice){
        if (type != PackageType.LONG)
            throw new IllegalArgumentException("Metoda dotyczy tylko pakietów LONG");
        policies.put(key(type, bundleName), new LongPricePolicy(nonSubPrice, subPrice));
    }

    public void add(PackageType type, String bundleName) {
        if (type != PackageType.FREE)
            throw new IllegalArgumentException("Metoda dotyczy tylko pakietów FREE");
        policies.put(key(type, bundleName), new FreePricePolicy());
    }

    public PricePolicy getPolicy(PackageType type, String bundleName){
        return policies.get(key(type, bundleName));
    }


}
