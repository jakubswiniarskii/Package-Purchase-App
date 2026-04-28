public abstract class GBPackage {
    protected String bundleName;
    protected int periods;
    protected double unitPrice;

    public GBPackage(String bundleName, int periods) {
        this.bundleName = bundleName;
        this.periods = periods;
        this.unitPrice = -1;
    }

    public String getBundleName() {
        return bundleName;
    }

    public int getPeriods() {
        return periods;
    }

    public void setPeriods(int periods) {
        this.periods = periods;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public abstract PackageType getType();

    @Override
    public String toString() {
        String priceStr = (unitPrice >= 0) ? String.format("%.0f", unitPrice) : "ceny brak";
        String okresStr = (periods == 1) ? "okres" : "okresy";
        return bundleName + ", typ: " + getType().getPolishName() + ", ile: " + periods + " " + okresStr + ",cena  " + priceStr;
    }
}
