package resources.transactions.mapper;

import com.charter.payment.archive.persist.domain.views.ArchivedTransaction;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionsListViewResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionViewQueryAPIMapper;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionViewQueryAPIMapperImpl;
import com.charter.payment.testing.TestObjectGenerator;
import lombok.SneakyThrows;
import org.assertj.core.api.SoftAssertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {ArchivedTransactionViewQueryAPIMapperImpl.class, TestObjectGenerator.class})
public class ArchivedTransactionViewQueryMapperTests {
    @Autowired
    TestObjectGenerator tog;
    @Autowired
    ArchivedTransactionViewQueryAPIMapper archivedTransactionViewQueryAPIMapper;

    private SoftAssertions softly;

    @Before
    public void setup() {
        softly = new SoftAssertions();
    }

    @After
    public void shutdown() {
        softly.assertAll();
    }

    @Test
    public void shouldMapArchivedTransactionListToPaymentTransactionViewListResource() {
        ArchivedTransaction archivedTransaction = generate(ArchivedTransaction.class);
        List<ArchivedTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedTransaction);
        List<PaymentTransactionsListViewResource> result = archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionViewListResource(archivedTransactionList);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.size()).isEqualTo(1);
    }

    @Test
    public void shouldMapArchivedTransactionListToPaymentTransactionResourceList() {
        ArchivedTransaction archivedTransaction = generate(ArchivedTransaction.class);
        List<ArchivedTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedTransaction);
        List<PaymentTransactionResource> result = archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionResourceList(archivedTransactionList);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.size()).isEqualTo(1);
    }

    @SneakyThrows
    private <T> T generate(Class<T> clazz) {
        T t = tog.generate(clazz, "json/" + clazz.getSimpleName() + ".json");
        return t;
    }

    private <T> List<T> generateList(Class<T> clazz) {
        String s = "json/" + clazz.getSimpleName() + "List.json";

        return tog.<T>generateList(clazz, "json/" + clazz.getSimpleName() + "List.json");
    }
}
