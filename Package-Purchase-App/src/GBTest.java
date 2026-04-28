public class GBTest {
    static int price(String bundleName, Basket basket) {
        int sum = 0;
        for (GBPackage bundle : basket.getPackages()) {
            if (bundle.getBundleName().equals(bundleName))
                sum += bundle.getPeriods() * (int) bundle.getUnitPrice();
        }
        return sum;
    }


    public static void main(String[] args) {

        PriceList priceList = PriceList.getPricelist();
        priceList.add(PackageType.SHORT, "5GB", 20, 15, 10, 3);
        priceList.add(PackageType.MID, "10GB", 25, 20, 2);
        priceList.add(PackageType.LONG, "30GB", 35, 30);
        priceList.add(PackageType.FREE, "1GB");


        Client lte = new Client("lte", 200, Client.YES);
        lte.add(new Short("5GB", 4));
        lte.add(new Mid("10GB", 3));
        lte.add(new Long("30GB", 2));
        lte.add(new Free("2GB"));  // Uwaga: przy pakiecie FREE wymuszamy 1 okres

        System.out.println("Lista życzeń klienta lte:");
        System.out.println(lte.getWishlist());

        Basket basketLte = lte.getBasket();
        lte.pack();

        System.out.println("Po przepakowaniu, lista życzeń klienta:");
        System.out.println(lte.getWishlist());
        System.out.println("Po przepakowaniu, koszyk klienta lte:");
        System.out.println(basketLte);

        System.out.println("Pakiety 5GB w koszyku klienta lte kosztowały: " + price("5GB", basketLte));

        // Klient lte płaci kartą – prowizja 2%, opcja partialAllowed = false
        lte.pay(Client.PaymentMethod.CARD, false);
        System.out.println("Po zapłaceniu, klientowi lte zostało: " + String.format("%.2f", lte.getWallet()) + " zł");
        System.out.println("Po zapłaceniu, koszyk klienta lte:");
        System.out.println(lte.getBasket());

        // Klient gsm
        Client gsm = new Client("gsm", 65, Client.NO);
        gsm.add(new Mid("10GB", 2));
        gsm.add(new Long("30GB", 1));

        System.out.println("Lista życzeń klienta gsm:");
        System.out.println(gsm.getWishlist());

        Basket basketGsm = gsm.getBasket();
        gsm.pack();

        System.out.println("Po przepakowaniu, lista życzeń klienta gsm:");
        System.out.println(gsm.getWishlist());
        System.out.println("Po przepakowaniu, koszyk klienta gsm:");
        System.out.println(gsm.getBasket());

        // Klient gsm płaci przelewem (bez prowizji), opcja partialAllowed = true
        gsm.pay(Client.PaymentMethod.TRANSFER, true);
        System.out.println("Po zapłaceniu, klientowi gsm zostało: " + String.format("%.2f", gsm.getWallet()) + " zł");
        System.out.println("Po zapłaceniu, koszyk klienta gsm:");
        System.out.println(basketGsm);

        // Zwrot: klient gsm zwraca 1 okres z pakietu LONG "30GB"
        gsm.returnGB(PackageType.LONG, "30GB", 1);
        System.out.println("Po zwrocie, klientowi gsm zostało: " + String.format("%.2f", gsm.getWallet()) + " zł");
        System.out.println("Po zwrocie, koszyk klienta gsm:");
        System.out.println(basketGsm);
    }
}