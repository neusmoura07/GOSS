package test.auctionsniper;

public class ReceiverTest {

    @Test public void rejectsRequestsNotWithinTheSameDay() {
        Receiver receiver = new Receiver(stubClock);
        stubClock.setNextDate(TODAY);
        receiver.acceptRequest(FIRST_REQUEST);
        stubClock.setNextDate(TOMORROW);
        assertFalse("too late now", receiver.acceptRequest(SECOND_REQUEST));
    }

}
