package test.auctionsniper;

public class ShowTest {

    @Test public void sumsTotalRunningTime() {
        Show show = new Show();
        Video video1 = new Video(40);
        Video video2 = new Video(23);
        show.add(video1);
        show.add(video2);
        assertEquals(63, show.runningTime());
    }

}
