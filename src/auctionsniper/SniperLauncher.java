package auctionsniper;

public class SniperLauncher implements UserRequestListener {
    private final AuctionHouse auctionHouse;
    private final SniperCollector collector;

    public void joinAuction(Item item) {
        Auction auction = auctionHouse.auctionFor(item);
        AuctionSniper sniper = new AuctionSniper(item, auction);
        portfolio.addSniper(sniper);
        auction.addAuctionEventListener(sniper);
        auction.join();
    }

}
