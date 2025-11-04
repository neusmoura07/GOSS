package test.java;

public class Poller {
    private long timeoutMillis;
    private long pollDelayMillis;

    public Poller(long timeoutMillis, long pollDelayMillis) {
        this.timeoutMillis = timeoutMillis;
        this.pollDelayMillis = pollDelayMillis;
    }

    public void check(Probe probe) throws InterruptedException {
        Timeout timeout = new Timeout(timeoutMillis);
        while (!probe.isSatisfied()) {
            if (timeout.hasTimedOut()) {
                throw new AssertionError("Probe failed: " + probe.toString());
            }
            Thread.sleep(pollDelayMillis);
            probe.sample();
        }
    }
}
