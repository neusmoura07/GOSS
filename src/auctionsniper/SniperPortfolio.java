package auctionsniper;

public class SniperPortfolio implements SniperCollector {
    private final List<AuctionSniper> snipers = new ArrayList<>();

    public void addSniper(AuctionSniper sniper) {
        snipers.add(sniper);
        notifyListeners(sniper);
    }
}
