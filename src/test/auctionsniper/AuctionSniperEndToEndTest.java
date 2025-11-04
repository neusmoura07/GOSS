package test.auctionsniper;

import auctionsniper.ApplicationRunner;
import auctionsniper.FakeAuctionServer;
import auctionsniper.SniperListener;
import auctionsniper.SnipersTableModel;
import org.junit.After;
import org.junit.Test;

public class AuctionSniperEndToEndTest {
    private final FakeAuctionServer auction = new FakeAuctionServer("item-54321");
    private final ApplicationRunner application = new ApplicationRunner();

    @Test
    public void sniperJoinsAuctionUntilAuctionCloses() throws Exception {
        auction.startSellingItem();
        application.startBiddingIn(auction);
        auction.hasReceivedJoinRequestFromSniper();
        auction.announceClosed();
        application.showsSniperHasLostAuction();
    }

    @Test
    public void sniperMakesAHigherBidButLoses() throws Exception {
        auction.startSellingItem();
        application.startBiddingIn(auction);

        auction.hasReceivedJoinRequestFrom(ApplicationRunner.SNIPER_XMPP_ID);
        auction.reportPrice(1000, 98, "other bidder");
        application.hasShownSniperIsBidding(1000, 1098);
        auction.hasReceivedBid(1098, ApplicationRunner.SNIPER_XMPP_ID);

        auction.announceClosed();
        application.showsSniperHasLostAuction();
    }

    @Test
    public void sniperWinsAuctionByBiddingHigher() throws Exception {
        auction.startSellingItem();
        application.startBiddingIn(auction);
        auction.hasReceivedJoinRequestFrom(ApplicationRunner.SNIPER_XMPP_ID);

        auction.reportPrice(1000, 98, "other bidder");
        application.hasShownSniperIsBidding(1000, 1098);

        auction.hasReceivedBid(1098, ApplicationRunner.SNIPER_XMPP_ID);

        auction.reportPrice(1098, 97, ApplicationRunner.SNIPER_XMPP_ID);
        application.hasShownSniperIsWinning( 1098);
        auction.announceClosed();
        application.showsSniperHasWonAuction(1098);
    }

    @After
    public void stopAuction() {
        auction.stop();
    }

    @After public void StopApplication() {
        application.stop();
    }

    @Test
    public void test() {
        SnipersTableModel m = new SnipersTableModel();
        assert m.getColumnCount() == 4;
        Object v0 = m.getValueAt(0, 0);
        Object v1 = m.getValueAt(0, 1);
        Object v2 = m.getValueAt(0, 2);
        Object v3 = m.getValueAt(0, 3);
    }

    @Test public void sniperReportsInvalidAuctionMessageAndStopsRespondingToEvents()
            throws Exception
    {
        String brokenMessage = "a broken message";
        auction.startSellingItem();
        auction2.startSellingItem();
        application.startBiddingIn(auction, auction2);
        auction.hasReceivedJoinRequestFrom(ApplicationRunner.SNIPER_XMPP_ID);
        auction.reportPrice(500, 20, "other bidder");
        auction.hasReceivedBid(520, ApplicationRunner.SNIPER_XMPP_ID);
        auction.sendInvalidMessageContaining(brokenMessage);
        application.showsSniperHasFailed(auction);
        auction.reportPrice(520, 21, "other bidder");
        waitForAnotherAuctionEvent();
        application.reportsInvalidMessage(auction, brokenMessage);
        application.showsSniperHasFailed(auction);
    }
    private void waitForAnotherAuctionEvent() throws Exception {
        auction2.hasReceivedJoinRequestFrom(ApplicationRunner.SNIPER_XMPP_ID);
        auction2.reportPrice(600, 6, "other bidder");
        application.hasShownSniperIsBidding(auction2, 600, 606);
    }

}
