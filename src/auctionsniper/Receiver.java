package auctionsniper;

public class Receiver {

    public boolean acceptRequest(Request request) {
        if (sameDayChecker.hasExpired()) {
            return false;
        }
        // process request
        return true;
    }


}
