package test.java;

import org.junit.*;
import javax.persistence.*;
import java.util.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class PersistabilityTest {
    final EntityManager entityManager;
    final JPATransactor transactor;

    public PersistabilityTest() {
        EntityManagerFactory factory = Persistence.createEntityManagerFactory("example");
        this.entityManager = factory.createEntityManager();
        this.transactor = new JPATransactor(entityManager);
    }

    final List<Builder<?>> persistentObjectBuilders = Arrays.asList(
            new AddressBuilder(),
            new PayMateDetailsBuilder(),
            new CreditCardDetailsBuilder(),
            new AuctionSiteBuilder(),
            new AuctionSiteCredentialsBuilder().forSite(persisted(new AuctionSiteBuilder())),
            new CustomerBuilder()
                    .usingAuctionSites(new AuctionSiteCredentialsBuilder()
                            .forSite(persisted(new AuctionSiteBuilder())))
                    .withPaymentMethods(new CreditCardDetailsBuilder(), new PayMateDetailsBuilder())
    );

    @Test
    public void roundTripsPersistentObjects() throws Exception {
        for (Builder<?> builder : persistentObjectBuilders) {
            assertCanBePersisted(builder);
        }
    }

    private void assertCanBePersisted(Builder<?> builder) throws Exception {
        Object original = persistedObjectFrom(builder);
        assertReloadsWithSameStateAs(original);
    }

    private Object persistedObjectFrom(final Builder<?> builder) throws Exception {
        final Object[] holder = new Object[1];
        transactor.perform(() -> {
            Object obj = builder.build();
            entityManager.persist(obj);
            holder[0] = obj;
        });
        return holder[0];
    }

    private void assertReloadsWithSameStateAs(final Object original) throws Exception {
        transactor.perform(() -> {
            Object reloaded = entityManager.find(original.getClass(), idOf(original));
            assertThat(reloaded, hasSamePersistentFieldsAs(original));
        });
    }

    private <T> Builder<T> persisted(final Builder<T> builder) {
        return new Builder<T>() {
            public T build() {
                T entity = builder.build();
                entityManager.persist(entity);
                return entity;
            }
        };
    }
}


