public enum PackageType {
    SHORT("krótkoterminowy"),
    MID("średniokresowy"),
    LONG("długoterminowy"),
    FREE("darmowy");

    private String polishName;

    PackageType(String polishName) {
        this.polishName = polishName;
    }

    public String getPolishName() {
        return polishName;
    }
}
