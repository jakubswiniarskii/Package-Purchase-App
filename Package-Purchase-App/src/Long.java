public class Long extends GBPackage{
    public Long(String bundleName, int periods) {
        super(bundleName, periods);
    }

    @Override
    public PackageType getType() {
        return PackageType.LONG;
    }
}
