package auctionsniper.concurrency;

public class AtomicBigCounter {
    private BigInteger count = BigInteger.ZERO;
    public synchronized BigInteger count() { return count; }
    public synchronized void inc() { count = count.add(BigInteger.ONE); }
}


test/auctionsniper/concurrency/AtomicBigCounterTests.java

public class AtomicBigCounterTests {
    final AtomicBigCounter counter = new AtomicBigCounter();

    @Test
    public void canIncrementCounterFromMultipleThreadsSimultaneously() throws InterruptedException {
        MultithreadedStressTester stressTester = new MultithreadedStressTester(25000);
        stressTester.stress(() -> counter.inc());
        stressTester.shutdown();

        assertThat("final count", counter.count(),
                equalTo(BigInteger.valueOf(stressTester.totalActionCount())));
    }
}


