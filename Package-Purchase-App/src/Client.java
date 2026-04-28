import java.util.ArrayList;
import java.util.List;

public class Client {
    private String id;
    private double wallet;
    private boolean subscription;
    private WishList wishlist;
    private Basket basket;
    private List<PurchasedItem> lastTransaction;

    public static final boolean YES = true;
    public static final boolean NO = false;

    public Client(String id, double wallet, boolean subscription) {
        this.id = id;
        this.wallet = wallet;
        this.subscription = subscription;
        wishlist = new WishList();
        basket = new Basket();
        lastTransaction = new ArrayList<>();
    }

    public void add(GBPackage bundle){
        PricePolicy policy = PriceList.getPricelist().getPolicy(bundle.getType(), bundle.getBundleName());
        if (policy != null) {
            double unit = policy.getUnitPrice(this, bundle.getPeriods());
            bundle.setUnitPrice(unit);
        }
        wishlist.addPackage(bundle);
    }

    public WishList getWishlist() {
            return wishlist;
    }

    public Basket getBasket() {
        return basket;
    }
    public boolean hasSubscription(){
        return subscription;
    }

    public void pack() {
        PriceList priceList = PriceList.getPricelist();
        List<GBPackage> toRemove = new ArrayList<>();
        for (GBPackage bundle : wishlist.getPackages()) {
            PricePolicy policy = priceList.getPolicy(bundle.getType(), bundle.getBundleName());
            if (policy != null) {
                double unitPrice = policy.getUnitPrice(this, bundle.getPeriods());
                bundle.setUnitPrice(unitPrice);
                basket.addPackage(bundle);
                toRemove.add(bundle);
            }
        }
        wishlist.getPackages().removeAll(toRemove);
    }

    public enum PaymentMethod {
        CARD, TRANSFER
    }
    public static class PurchasedItem {
        public PackageType type;
        public String bundleName;
        public int periods;
        public double unitPrice;

        public PurchasedItem(PackageType type, String bundleName, int periods, double unitPrice) {
            this.type = type;
            this.bundleName = bundleName;
            this.periods = periods;
            this.unitPrice = unitPrice;
        }

        public double getTotalPrice() {
            return periods * unitPrice;
        }

        @Override
        public String toString() {
            String okresStr=(periods == 1) ? "okres" : "okresy";
            return bundleName + ", typ: " + type.getPolishName() + ", ile: " + periods + " " + okresStr + ", cena " +
                    ((unitPrice >= 0) ? unitPrice : "ceny brak");
        }
    }

    public void pay(PaymentMethod method, boolean partialAllowed) {
        lastTransaction.clear();
        double fullCost = 0;
        for (GBPackage bundle : basket.getPackages()){
            PricePolicy policy = PriceList.getPricelist().getPolicy(bundle.getType(), bundle.getBundleName());
            if (policy != null) {
                fullCost += policy.getTotalPrice(this, bundle.getPeriods());
            }
        }

        double commissionFactor = (method == PaymentMethod.CARD) ? 1.02 : 1.0;
        double fullCostWithComm = fullCost * commissionFactor;

        if (fullCostWithComm <= wallet) {
            wallet -= fullCostWithComm;
            for (GBPackage bundle : new ArrayList<>(basket.getPackages())) {
                lastTransaction.add(new PurchasedItem(bundle.getType(), bundle.getBundleName(), bundle.getPeriods(), bundle.getUnitPrice()));
            }
            basket.getPackages().clear();
        } else if (!partialAllowed) {
            System.out.println("Brak wystarczających środków. Płatność nieudana.");
        } else {
            List<GBPackage> bundleList = basket.getPackages();
            int n = bundleList.size();
            int[] bestChoice = new int[n];
            int[] currentChoice = new int[n];
            double[] bestTotal = new double[]{0};
            bestCombination(0, n, bundleList, currentChoice, 0, commissionFactor, wallet, bestChoice, bestTotal);
            double totalPaid = 0;
            for (int i = 0; i < n; i++) {
                GBPackage bundle = bundleList.get(i);
                int periodsPurchased = bestChoice[i];
                double cost = getCostForPackage(bundle, periodsPurchased);
                totalPaid += cost;
            }
            double totalPaidWithComm = totalPaid * commissionFactor;
            wallet -= totalPaidWithComm;

            List<GBPackage> newBasket = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                GBPackage bundle = bundleList.get(i);
                int purchased = bestChoice[i];
                int remaining = bundle.getPeriods() - purchased;
                if (purchased > 0)
                    lastTransaction.add(new PurchasedItem(bundle.getType(), bundle.getBundleName(), purchased, getUnitPriceForPurchased(bundle, purchased)));
                if (remaining > 0) {
                    PricePolicy policy = PriceList.getPricelist().getPolicy(bundle.getType(), bundle.getBundleName());
                    double newUnitPrice = (policy != null) ? policy.getUnitPrice(this, remaining) : bundle.getUnitPrice();
                    bundle.setPeriods(remaining);
                    bundle.setUnitPrice(newUnitPrice);
                    newBasket.add(bundle);
                }
            }
            basket.getPackages().clear();
            basket.getPackages().addAll(newBasket);
        }
    }

    private void bestCombination(int idx, int n, List<GBPackage> bundleList, int[] currentChoice, double currentSum, double commissionFactor,
                                 double wallet, int[] bestChoice, double[] bestTotal) {
        if (idx == n) {
            double totalWithComm = currentSum * commissionFactor;
            if (totalWithComm <= wallet && currentSum > bestTotal[0]) {
                bestTotal[0] = currentSum;
                System.arraycopy(currentChoice, 0, bestChoice, 0, n);
            }
            return;
        }
        GBPackage bundle = bundleList.get(idx);
        for (int x = 0; x <= bundle.getPeriods(); x++) {
            double cost = getCostForPackage(bundle, x);
            currentChoice[idx] = x;
            bestCombination(idx + 1, n, bundleList, currentChoice, currentSum + cost, commissionFactor, wallet, bestChoice, bestTotal);
        }
    }
    private double getCostForPackage(GBPackage bundle, int x) {
        if (x == 0)
            return 0;
        PricePolicy policy = PriceList.getPricelist().getPolicy(bundle.getType(), bundle.getBundleName());
        if (policy == null)
            return 0;
        return policy.getUnitPrice(this, x) * x;
    }
    private double getUnitPriceForPurchased(GBPackage bundle, int x) {
        if (x == 0)
            return 0;
        PricePolicy policy = PriceList.getPricelist().getPolicy(bundle.getType(), bundle.getBundleName());
        if (policy == null)
            return 0;
        return policy.getUnitPrice(this, x);
    }

    public double getWallet() {
        return wallet;
    }

    public void returnGB(PackageType type, String bundleName, int periods) {
        int toReturn = periods;
        List<PurchasedItem> remainingTransaction = new ArrayList<>();
        for (PurchasedItem item : lastTransaction) {
            if (toReturn <= 0) {
                remainingTransaction.add(item);
                continue;
            }
            if (item.type == type && item.bundleName.equals(bundleName)) {
                if (item.periods <= toReturn) {
                    wallet += item.getTotalPrice();
                    toReturn -= item.periods;
                    GBPackage returnedBundle = createPackage(item.type, item.bundleName, item.periods);
                    returnedBundle.setUnitPrice(item.unitPrice);
                    basket.addPackage(returnedBundle);
                } else {
                    wallet += item.unitPrice * toReturn;
                    GBPackage returnedbundle = createPackage(item.type, item.bundleName, toReturn);
                    returnedbundle.setUnitPrice(item.unitPrice);
                    basket.addPackage(returnedbundle);
                    int remaining = item.periods - toReturn;
                    remainingTransaction.add(new PurchasedItem(item.type, item.bundleName, remaining, item.unitPrice));
                    toReturn = 0;
                }
            } else {
                remainingTransaction.add(item);
            }
        }
        lastTransaction = remainingTransaction;
    }

    private GBPackage createPackage(PackageType type, String bundleName, int periods) {
        switch (type) {
            case SHORT:
                return new Short(bundleName, periods);
            case MID:
                return new Mid(bundleName, periods);
            case LONG:
                return new Long(bundleName, periods);
            case FREE:
                return new Free(bundleName);
            default:
                return null;
        }
    }
}
