package test.java;

import org.junit.*;
import javax.persistence.*;
import java.util.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PersistentCustomerBaseTest {
    final EntityManagerFactory factory =
            Persistence.createEntityManagerFactory("example");
    final EntityManager entityManager = factory.createEntityManager();
    final JPATransactor transactor = new JPATransactor(entityManager);
    final PersistentCustomerBase customerBase = new PersistentCustomerBase(entityManager);

    @Before
    public void cleanDatabase() throws Exception {
        new DatabaseCleaner(entityManager).clean();
    }

    @Test
    public void findsCustomersWithCreditCardsThatAreAboutToExpire() throws Exception {
        Date deadline = date("6 Jun 2009");

        addCustomers(
                aCustomer().withName("Alice (Expired)")
                        .withPaymentMethods(aCreditCard().withExpiryDate(date("1 Jan 2009"))),
                aCustomer().withName("Bob (Expired)")
                        .withPaymentMethods(aCreditCard().withExpiryDate(date("5 Jun 2009"))),
                aCustomer().withName("Carol (Valid)")
                        .withPaymentMethods(aCreditCard().withExpiryDate(deadline)),
                aCustomer().withName("Dave (Valid)")
                        .withPaymentMethods(aCreditCard().withExpiryDate(date("7 Jun 2009")))
        );

        assertCustomersExpiringOn(deadline,
                containsInAnyOrder(customerNamed("Alice (Expired)"),
                        customerNamed("Bob (Expired)")));
    }

    private void addCustomers(final CustomerBuilder... customers) throws Exception {
        transactor.perform(() -> {
            for (CustomerBuilder c : customers)
                customerBase.addCustomer(c.build());
        });
    }

    private void assertCustomersExpiringOn(final Date date,
                                           final org.hamcrest.Matcher<Iterable<Customer>> matcher)
            throws Exception {
        transactor.perform(() ->
                assertThat(customerBase.customersWithExpiredCreditCardsAt(date), matcher)
        );
    }

    // Helpers de exemplo (não mostrados no livro)
    private Date date(String str) { return new Date(str); }
}

