public class Mid extends GBPackage{

    public Mid(String bundleName, int periods) {
        super(bundleName, periods);
    }

    @Override
    public PackageType getType() {
        return PackageType.MID;
    }
}
