package test.java;

import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matcher;
import java.io.File;

public class AsyncAssertions {
    public static void assertEventually(Probe probe) throws InterruptedException {
        new Poller(1000L, 100L).check(probe);
    }

    public static Probe fileLength(String path, final Matcher<Integer> matcher) {
        final File file = new File(path);
        return new Probe() {
            private long lastLength = -1;

            public void sample() {
                lastLength = file.length();
            }

            public boolean isSatisfied() {
                return lastLength != -1 && matcher.matches((int) lastLength);
            }

            public void describeFailureTo(org.hamcrest.Description d) {
                d.appendText("length was ").appendValue(lastLength);
            }
        };
    }
}

