public class Free extends GBPackage{
    public Free(String bundleName) {
        super(bundleName, 1);
    }

    @Override
    public PackageType getType() {
        return PackageType.FREE;
    }
}
