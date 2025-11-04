package auctionsniper;

public class LoggingXMPPFailureReporter implements XMPPFailureReporter {
    private final Logger logger;
    public LoggingXMPPFailureReporter(Logger logger) {
        this.logger = logger;
    }

    public void cannotTranslateMessage(String auctionId, String failedMessage, Exception exception) {
        logger.severe(auctionId + " Could not translate message \"" + failedMessage +
                "\" because \"" + exception + "\"");
    }
}

