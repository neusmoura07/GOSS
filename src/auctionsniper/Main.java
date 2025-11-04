package auctionsniper;

import org.jivesoftware.smack.Chat;
import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.XMPPException;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import static java.text.MessageFormat.format;


public class Main {
    @SuppressWarnings("unused") private Chat notToBeGCd;

    private static final int ARG_HOSTNAME = 0;
    private static final int ARG_USERNAME = 1;
    private static final int ARG_PASSWORD = 2;
    private static final int ARG_ITEM_ID = 3;
    public static final String AUCTION_RESOURCE = "Auction";
    public static final String ITEM_ID_AS_LOGIN = "auction-%s";
    public static final String AUCTION_ID_FORMAT =
            ITEM_ID_AS_LOGIN + "@%s/" + AUCTION_RESOURCE;

    public static final String MAIN_WINDOW_NAME = "Auction Sniper Main";
    public static final String SNIPER_STATUS_NAME = "sniperStatus";

    public static final String JOIN_COMMAND_FORMAT = "SOLVersion: 1.1; Command: JOIN;";
    public static final String BID_COMMAND_FORMAT = "SOLVersion: 1.1; Command: BID; Price: %d;";
    private MainWindow ui;

    public Main(SniperPortfolio portfolio) throws Exception {
        startUserInterface(portfolio);
    }

    public static void main(String... args) throws Exception {
        // Cria o sistema de leilões (conexão XMPP)
        XMPPAuctionHouse auctionHouse = XMPPAuctionHouse.connect(
                args[ARG_HOSTNAME], args[ARG_USERNAME], args[ARG_PASSWORD]
        );

        // Cria o portfólio e a interface
        SniperPortfolio portfolio = new SniperPortfolio();
        Main main = new Main(portfolio);

        // Garante que a conexão fecha ao encerrar o app
        main.disconnectWhenUICloses(auctionHouse);

        // Conecta a UI com o lançador de Snipers
        main.addUserRequestListener(new SniperLauncher(auctionHouse, portfolio));
    }

    private void joinAuction(XMPPConnection connection, String itemId) {
        Chat chat = connection.getChatManager().createChat(auctionId(itemId, connection), null);
        notToBeGCd.add(chat);
        Auction auction = new XMPPAuction(chat);
        chat.addMessageListener(new AuctionMessageTranslator(
                connection.getUser(),
                new AuctionSniper(itemId, auction, new SwingThreadSniperListener(snipers))
        ));
        auction.join();
    }

    private void startUserInterface(final SniperPortfolio portfolio) throws Exception {
        SwingUtilities.invokeAndWait(() -> ui = new MainWindow(portfolio));
    }

    private void disconnectWhenUICloses(final XMPPAuctionHouse auctionHouse) {
        ui.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                auctionHouse.disconnect();
            }
        });
    }

    private void addUserRequestListener(UserRequestListener listener) {
        ui.addUserRequestListener(listener);
    }

    private void addUserRequestListenerFor(final XMPPConnection connection) {
        ui.addUserRequestListener(new UserRequestListener() {
            @Override
            public void joinAuction(String itemId) {
                snipers.addSniper(SniperSnapshot.joining(itemId));

                Chat chat = connection.getChatManager().createChat(auctionId(itemId, connection), null);
                notToBeGCd.add(chat);

                Auction auction = new XMPPAuction(chat);
                chat.addMessageListener(new AuctionMessageTranslator(
                        connection.getUser(),
                        new AuctionSniper(itemId, auction, new SwingThreadSniperListener(snipers))
                ));

                auction.join();
            }
        });
    }


    private static XMPPConnection connection(String hostname, String username, String password) throws XMPPException {
        XMPPConnection connection = new XMPPConnection(hostname);
        connection.connect();
        connection.login(username,password, AUCTION_RESOURCE);
        return connection;
    }

    private static String auctionId(String itemId, XMPPConnection connection) {
        return String.format(AUCTION_ID_FORMAT, itemId, connection.getServiceName());
    }

    private void startUserInterface() throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                ui = new MainWindow();
            }
        });
    }

    public void auctionClosed() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                ui.showStatus(MainWindow.STATUS_LOST);
            }
        });
    }

        public void currentPrice ( int price, int increment){

        }

        public void sniperLost () {
        ui.showStatus(MainWindow.STATUS_LOST);
        }

    public class XMPPAuction implements Auction {
        private final Announcer<AuctionEventListener> auctionEventListeners = Announcer.to(AuctionEventListener.class);
        private final Chat chat;

        public XMPPAuction(XMPPConnection connection, String itemId) {
            chat = connection.getChatManager().createChat(
                    auctionId(itemId, connection),
                    new AuctionMessageTranslator(connection.getUser(), auctionEventListeners.announce())
            );
        }

        public void bid(int amount) {
            sendMessage(String.format(BID_COMMAND_FORMAT, amount));
        }

        public void join() {
            sendMessage(JOIN_COMMAND_FORMAT);
        }

        private void sendMessage(final String message) {
            try {
                chat.sendMessage(message);
            } catch (XMPPException e) {
                e.printStackTrace();
            }
        }

        private AuctionEventListener chatDisconnectorFor(final AuctionMessageTranslator translator) {
            return new AuctionEventListener() {
                public void auctionFailed() {
                    chat.removeMessageListener(translator);
                }
                public void auctionClosed() {}
                public void currentPrice(int price, int increment, PriceSource priceSource) {}
            };
        }

    }

    public class SniperStateDisplayer implements SniperListener {
        private final MainWindow ui;

        public SniperStateDisplayer(MainWindow ui) {
            this.ui = ui;
        }

        @Override
        public void sniperBidding(final SniperState state) {
            SwingUtilities.invokeLater(() ->
                    ui.sniperStatusChanged(state, MainWindow.STATUS_BIDDING)
            );
        }

        @Override
        public void sniperWinning(final SniperState state) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    ui.sniperStatusChanged(state, MainWindow.STATUS_WINNING);
                }
            });
        }

        @Override
        public void sniperLost() {
            SwingUtilities.invokeLater(() ->
                    ui.showStatus(MainWindow.STATUS_LOST)
            );
        }

        @Override
        public void sniperWon() {
            SwingUtilities.invokeLater(() ->
                    ui.showStatus(MainWindow.STATUS_WON)
            );
        }


    }


}