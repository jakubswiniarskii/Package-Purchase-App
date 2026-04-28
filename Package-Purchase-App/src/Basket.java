import java.util.ArrayList;
import java.util.List;

public class Basket {
    private List<GBPackage> packages;

    public Basket() {
        packages = new ArrayList<>();
    }

    public void addPackage(GBPackage bundle) {
        packages.add(bundle);
    }

    public List<GBPackage> getPackages() {
        return packages;
    }

    @Override
    public String toString() {
        if (packages.isEmpty())
            return "-- pusto";
        StringBuilder sb = new StringBuilder();
        for (GBPackage bundle : packages) {
            sb.append(bundle).append("\n");
        }
        return sb.toString();
    }
}
