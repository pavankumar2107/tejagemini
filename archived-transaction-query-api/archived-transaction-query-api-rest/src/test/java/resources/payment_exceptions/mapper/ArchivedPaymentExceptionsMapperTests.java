package resources.payment_exceptions.mapper;

import com.charter.payment.archive.persist.domain.ArchivedChargebackPaymentException;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsMapper;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsMapperImpl;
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
@ContextConfiguration( classes = { ArchivedPaymentExceptionsMapperImpl.class, TestObjectGenerator.class} )
public class ArchivedPaymentExceptionsMapperTests {

    @Autowired
    TestObjectGenerator tog;
    @Autowired
    ArchivedPaymentExceptionsMapper mapper;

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
    public void shouldMapArchivedChargebackPaymentExceptionListToChargebackRecordResourceList(){
        ArchivedChargebackPaymentException  archivedChargebackPaymentException = generate(ArchivedChargebackPaymentException.class);
        List<ArchivedChargebackPaymentException> archivedChargebackPaymentExceptions = new ArrayList<>();
        archivedChargebackPaymentExceptions.add(archivedChargebackPaymentException);
        // Altering archivedChargebackPaymentException to have same chargeback with different chargeback event
        archivedChargebackPaymentException.setEventType("CHALLENGED_WON");
        archivedChargebackPaymentExceptions.add(archivedChargebackPaymentException);

        softly.assertThat(mapper.mapArchivedChargebackPaymentExceptionListToChargebackRecordResourceList(
                archivedChargebackPaymentExceptions)).isNotNull().isNotEmpty().hasSize(1);

    }

    @Test
    public void shouldMapArchivedChargebackPaymentExceptionListToChargebackRecordResourceListSortedOnChargebackDate(){
        ArchivedChargebackPaymentException  archivedChargebackPaymentException1 = generate(ArchivedChargebackPaymentException.class);
        List<ArchivedChargebackPaymentException> archivedChargebackPaymentExceptions = new ArrayList<>();
        archivedChargebackPaymentExceptions.add(archivedChargebackPaymentException1);
        // altering charge back to have a different chargeback date and different  id
        ArchivedChargebackPaymentException  archivedChargebackPaymentException2 = generate(ArchivedChargebackPaymentException.class);
        archivedChargebackPaymentException2.setChargebackDate(archivedChargebackPaymentException1.getChargebackDate().plusDays(10));
        archivedChargebackPaymentException2.setId(archivedChargebackPaymentException1.getId()+1);
        archivedChargebackPaymentExceptions.add(archivedChargebackPaymentException2);
        List<ChargebackRecordResource> mappedArchivedChargebackPaymentException = mapper.mapArchivedChargebackPaymentExceptionListToChargebackRecordResourceList(
                archivedChargebackPaymentExceptions);
        //asset the chargeback date is sorted in reverse order
        softly.assertThat(mappedArchivedChargebackPaymentException.get(0).getChargebackDate()).isAfter(mappedArchivedChargebackPaymentException.get(1).getChargebackDate());
    }
    @SneakyThrows
    private <T> T generate(Class<T> clazz) {
        T t = tog.generate(clazz, "json/" + clazz.getSimpleName() + ".json");
        return t;
    }
}
