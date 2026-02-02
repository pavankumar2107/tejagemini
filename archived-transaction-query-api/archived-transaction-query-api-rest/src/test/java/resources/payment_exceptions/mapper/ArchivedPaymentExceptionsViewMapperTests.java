package resources.payment_exceptions.mapper;

import com.charter.payment.archive.persist.domain.ArchivedReturnPaymentException;

import com.charter.payment.archive.persist.domain.views.ArchivedChargeback;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
//import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.MisappliedPaymentRequestResource;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
//import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;

import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RefundRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ReturnRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapperImpl;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration( classes = { ArchivedPaymentExceptionsViewMapperImpl.class, TestObjectGenerator.class} )
public class ArchivedPaymentExceptionsViewMapperTests {

    @Autowired
    TestObjectGenerator tog;
    @Autowired
    ArchivedPaymentExceptionsViewMapper mapper;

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

    public void shouldMapArchivedRefundPaymentExceptionToRefundRequestResource(){
        ArchivedReturnedTransaction archivedReturnPaymentException = generate(ArchivedReturnedTransaction.class);
        ReturnRecordResource result = mapper.mapArchivedReturnPaymentExceptionViewToReturnRecordResource(archivedReturnPaymentException);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.getReturnEvents()).isNotNull();
        softly.assertThat(result.getOriginalDepositTransactionId().equalsIgnoreCase(archivedReturnPaymentException.getTransId()));
    }

    @Test
    public void shouldMapArchivedRefundPaymentExceptionViewToRefundRequestResource(){
        ArchivedRefundTransaction archivedRefundPaymentException = generate(ArchivedRefundTransaction.class);
        RefundRequestResource result = mapper.mapArchivedRefundPaymentExceptionViewToRefundRequestResource(archivedRefundPaymentException);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.getPaymentAllocations()).isNotNull();
        softly.assertThat(result.getOriginalDepositTransactionId().equals(archivedRefundPaymentException.getTransId()));
    }

    @Test
    public void shouldMapArchivedReturnPaymentExceptionViewListToReturnRecordResourceList(){
        List<ArchivedReturnedTransaction> archivedReturnPaymentExceptionList = new ArrayList<>();
        ArchivedReturnedTransaction archivedReturnedTransaction =  generate(ArchivedReturnedTransaction.class);
        archivedReturnPaymentExceptionList.add(archivedReturnedTransaction);
        archivedReturnPaymentExceptionList.add(archivedReturnedTransaction);
        List<ReturnRecordResource> result = mapper.mapArchivedReturnPaymentExceptionviewListToReturnRecordResourceList(archivedReturnPaymentExceptionList);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.size()).isEqualTo(1);

    }

    @Test
    public void shouldMapArchivedMisappliedPaymentToMisappliedPaymentResource() {
        ArchivedMisappliedPayment archivedMisappliedPayment = generate(ArchivedMisappliedPayment.class);
        MisappliedPaymentRequestResource result = mapper.mapArchivedMisappliedPaymentToMisappliedPaymentRequestResource(archivedMisappliedPayment);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.getOriginalDepositTransactionId().equals(archivedMisappliedPayment.getTransactionId()));
    }

    @Test
    public void shouldMapArchivedMisappliedPaymentListToMisappliedPaymentResourceList() {
        List<ArchivedMisappliedPayment> archivedMisappliedPaymentList = new ArrayList<>();
        ArchivedMisappliedPayment map = generate(ArchivedMisappliedPayment.class);
        archivedMisappliedPaymentList.add(map);
        archivedMisappliedPaymentList.add(map);
        List<MisappliedPaymentRequestResource> result = mapper.mapArchivedMisappliedPaymentsToMisappliedPaymentRequestResources(archivedMisappliedPaymentList);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.size()).isEqualTo(2);
    }

    @Test
    public void testMapArchivedChargebackTransactionToChargebackRecordResource(){
        ArchivedChargeback archivedChargeback = generate(ArchivedChargeback.class);
        ChargebackRecordResource result = mapper.mapArchivedChargebackToChargebackRecordResource(archivedChargeback);
        softly.assertThat(result).isNotNull();
        softly.assertThat(result.getDepositTransactionId().equals(archivedChargeback.getTransactionId()));
    }

    @Test
    public void testMapArchivedChargebackTransactionListToChargebackRecordResourceList(){
        List<ArchivedChargeback> archivedChargebacks = new ArrayList<>();
        ArchivedChargeback archivedChargeback = generate(ArchivedChargeback.class);
        archivedChargeback.setPeCreatedAt(Instant.parse("2023-02-06T16:10:05.642792Z"));
        archivedChargebacks.add(archivedChargeback);
        archivedChargebacks.add(archivedChargeback);

        List<ChargebackRecordResource> result = mapper.mapArchivedChargebackListToChargebackRecordResourceList(archivedChargebacks);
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