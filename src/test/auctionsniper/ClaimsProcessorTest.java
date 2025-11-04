package test.auctionsniper;

public class ClaimsProcessorTest {

    @Test public void decidesCasesWhenFirstPartyIsReady() {
        context.checking(new Expectations() {{
            allowing(firstPart).isReady(); will(returnValue(true));
            allowing(organizer).getAdjudicator(); will(returnValue(adjudicator));
            allowing(adjudicator).findCase(firstParty, issue); will(returnValue(case));
                one(thirdParty).proceedWith(case);
        }});
        claimsProcessor.adjudicateIfReady(thirdParty, issue);
    }

}
