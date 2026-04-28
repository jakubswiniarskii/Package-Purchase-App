public class Short extends GBPackage {

    public Short(String bundleName, int periods) {
        super(bundleName, periods);
    }

    @Override
    public PackageType getType() {
        return PackageType.SHORT;
    }
}
