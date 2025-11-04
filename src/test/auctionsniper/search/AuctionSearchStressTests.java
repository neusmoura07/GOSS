package test.auctionsniper.search;

@RunWith(JMock.class)
public class AuctionSearchStressTests {
    private static final int NUMBER_OF_AUCTION_HOUSES = 4;
    private static final int NUMBER_OF_SEARCHES = 8;
    private static final Set<String> KEYWORDS = setOf("sheep", "cheese");

    final Synchroniser synchroniser = new Synchroniser();
    final Mockery context = new JUnit4Mockery() {{
        setThreadingPolicy(synchroniser);
    }};

    final AuctionSearchConsumer consumer = context.mock(AuctionSearchConsumer.class);
    final States searching = context.states("searching");
    final ExecutorService executor = Executors.newCachedThreadPool();
    final AuctionSearch search = new AuctionSearch(executor, auctionHouses(), consumer);

    private List<AuctionHouse> auctionHouses() {
        ArrayList<AuctionHouse> houses = new ArrayList<>();
        for (int i = 0; i < NUMBER_OF_AUCTION_HOUSES; i++) {
            StubAuctionHouse house = new StubAuctionHouse("house" + i);
            house.willReturnSearchResults(KEYWORDS,
                    asList(new AuctionDescription(house, "id" + i, "description")));
            houses.add(house);
        }
        return houses;
    }

    @Test(timeout=500)
    public void onlyOneAuctionSearchFinishedNotificationPerSearch() throws Exception {
        context.checking(new Expectations() {{
            ignoring(consumer).auctionSearchFound(with(anyResults()));
        }});

        for (int i = 0; i < NUMBER_OF_SEARCHES; i++) {
            completeASearch();
        }
    }

    private void completeASearch() throws InterruptedException {
        searching.startsAs("in progress");
        context.checking(new Expectations() {{
            exactly(1).of(consumer).auctionSearchFinished();
            then(searching.is("done"));
        }});

        search.search(KEYWORDS);
        synchroniser.waitUntil(searching.is("done"));
    }

    @After
    public void cleanUp() throws InterruptedException {
        executor.shutdown();
        executor.awaitTermination(1, SECONDS);
    }
}
