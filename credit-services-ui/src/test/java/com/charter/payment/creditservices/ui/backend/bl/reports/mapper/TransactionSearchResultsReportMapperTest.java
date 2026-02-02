package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import com.charter.payment.creditservices.ui.backend.api.model.AllocationModel;
import com.charter.payment.creditservices.ui.backend.api.model.CreditCardAuthModel;
import com.charter.payment.creditservices.ui.backend.api.model.CreditCardModel;
import com.charter.payment.creditservices.ui.backend.api.model.ElectronicFundsTransferModel;
import com.charter.payment.creditservices.ui.backend.api.model.NamePartsModel;
import com.charter.payment.creditservices.ui.backend.api.model.PaymentInfoModel;
import com.charter.payment.creditservices.ui.backend.api.model.PaymentModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.CCType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentDepositType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodIdentifier;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TransactionStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TransactionSearchResultsReportMapperTest
 */
@RunWith(MockitoJUnitRunner.class)
public class TransactionSearchResultsReportMapperTest {

    TransactionSearchResultsReportMapper mapper;

    @Before
    public void intialize(){
        mapper = new TransactionSearchResultsReportMapper();
    }

    @Test
    public void test_TransSearchToExport_nullPaymentMethodInfo() {
        // given
        TransactionModel transactionModel = createEFTTransactionModel();
        transactionModel.getPaymentTransaction().getPayment().setPaymentMethodInfo(null);
        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
            .doesNotContain("EXPORT_FAILED")
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getScDivId())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBan())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBillerInstanceId())
            .contains(transactionModel.getPaymentTransaction().getCpsTransId())
            .contains(transactionModel.getPaymentTransaction().getTimestamp().atZone(ZoneOffset.UTC).toLocalDate().toString())
            .contains(transactionModel.getPaymentTransaction().getAmount().toString())
            .contains(transactionModel.getPaymentTransaction().getAccountHolderName().getCombinedName())
            .contains(transactionModel.getPaymentTransaction().getStatus().toString())
            .contains(transactionModel.getPaymentTransaction().getPayment().getChannel())
            .contains("UNKNOWN")
        ;
    }


    @Test
    public void test_TransSearchToExport_setsEFTPaymentMethodFields() {
        // given
        TransactionModel transactionModel = createEFTTransactionModel();
        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
            .doesNotContain("EXPORT_FAILED")
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getScDivId())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBan())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBillerInstanceId())
            .contains(transactionModel.getPaymentTransaction().getCpsTransId())
            .contains(transactionModel.getPaymentTransaction().getTimestamp().atZone(ZoneOffset.UTC).toLocalDate().toString())
            .contains(transactionModel.getPaymentTransaction().getAmount().toString())
            .contains(transactionModel.getPaymentTransaction().getAccountHolderName().getCombinedName())
            .contains(transactionModel.getPaymentTransaction().getStatus().toString())
            .contains(transactionModel.getPaymentTransaction().getPayment().getChannel())
            .contains(transactionModel.getPaymentTransaction().getPayment().getPaymentMethodIdentifier().toString())
            .contains(((ElectronicFundsTransferModel)transactionModel.getPaymentTransaction().getPayment().getPaymentMethodInfo()).getMaskedAccountNumber())
        ;
    }

    @Test
    public void test_TransSearchToExport_CCPaymentMethod() {
        // given
        TransactionModel transactionModel = createCCTransactionModel();
        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
            .doesNotContain("EXPORT_FAILED")
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getScDivId())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBan())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBillerInstanceId())
            .contains(transactionModel.getPaymentTransaction().getCpsTransId())
            .contains(transactionModel.getPaymentTransaction().getTimestamp().atZone(ZoneOffset.UTC).toLocalDate().toString())
            .contains(transactionModel.getPaymentTransaction().getAmount().toString())
            .contains(transactionModel.getPaymentTransaction().getAccountHolderName().getCombinedName())
            .contains(transactionModel.getPaymentTransaction().getStatus().toString())
            .contains(transactionModel.getPaymentTransaction().getPayment().getChannel())
            .contains(transactionModel.getPaymentTransaction().getPayment().getPaymentMethodIdentifier().toString())
            .contains(((CreditCardModel)transactionModel.getPaymentTransaction().getPayment().getPaymentMethodInfo()).getCardLastFour())
            .contains(((CreditCardModel)transactionModel.getPaymentTransaction().getPayment().getPaymentMethodInfo()).getCardType().toString())
            .contains(((CreditCardModel)transactionModel.getPaymentTransaction().getPayment().getPaymentMethodInfo()).getCardAuth().getAuthCode())
            .contains(((CreditCardModel)transactionModel.getPaymentTransaction().getPayment().getPaymentMethodInfo()).getCardAuth().getAuthToken())
        ;
    }


    // EPS-7036 null accountName causing export failures
    @Test
    public void test_TransSearchToExport_PaymentTransactionMissingFields() {
        // given
        TransactionModel transactionModel = createEFTTransactionModel();
        transactionModel.getPaymentTransaction().setAccountHolderName(null);
        transactionModel.getPaymentTransaction().setStatus(null);
        transactionModel.getPaymentTransaction().setTimestamp(null);
        
        transactionModel.getPaymentTransaction().getPayment().setPaymentMethodInfo( new ElectronicFundsTransferModel());

        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString).doesNotContain("EXPORT_FAILED");
    }

    @Test
    public void test_TransSearchToExport_nullEftReturn_ExportFailed() {
        // given
        TransactionModel transactionModel = createEFTTransactionModel();
        transactionModel.getPaymentTransaction().setPayment(null);

        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
            .contains("EXPORT_FAILED")
            .contains(transactionModel.getPaymentTransaction().getCpsTransId());
    }

    private TransactionModel createEFTTransactionModel()
    {
        TransactionModel transModel = new TransactionModel();
        PaymentModel paymentModel = new PaymentModel();

        NamePartsModel accountHolderName = new NamePartsModel();
        accountHolderName.setForename(UUID.randomUUID().toString());
        accountHolderName.setSurname(UUID.randomUUID().toString());
        accountHolderName.setCombinedName(UUID.randomUUID().toString());
        paymentModel.setAccountHolderName(accountHolderName);

        AllocationModel allocation = new AllocationModel();
        allocation.setAmount(new BigDecimal("100.00"));
        allocation.setBan(UUID.randomUUID().toString());
        allocation.setBillerInstanceId(UUID.randomUUID().toString());
        allocation.setOriginalAmount(new BigDecimal("100.00"));
        allocation.setScDivId("CHTR.8357");
        allocation.setSoloAccountNumber("12345");
        paymentModel.setAllocations(Arrays.asList(allocation));

        PaymentInfoModel pInfoModel = new PaymentInfoModel();
        pInfoModel.setChannel(UUID.randomUUID().toString());
        pInfoModel.setPaymentDepositType(PaymentDepositType.DEPOSIT);
        pInfoModel.setPaymentMethodIdentifier(PaymentMethodIdentifier.EFT);
        pInfoModel.setSpmId("spmId");

        ElectronicFundsTransferModel eftpmethodInfo = new ElectronicFundsTransferModel();
        eftpmethodInfo.setMaskedAccountNumber("XXXX4444");
        pInfoModel.setPaymentMethodInfo(eftpmethodInfo);
    
        paymentModel.setPayment(pInfoModel);

        paymentModel.setAmount(new BigDecimal("100.00"));
        paymentModel.setCpsTransId(UUID.randomUUID().toString());
        paymentModel.setRefundable(true);
        paymentModel.setStatus(TransactionStatus.COMPLETE);
        paymentModel.setTimestamp(Instant.now());

        Map<String, String> paymentOrigin = new HashMap<>();
        paymentModel.setPaymentOrigin(paymentOrigin);

        transModel.setPaymentTransaction(paymentModel);

        return transModel;
    }

    private TransactionModel createCCTransactionModel()
    {
        TransactionModel ccTransactionModel = createEFTTransactionModel();

        CreditCardModel ccPaymentMethodInfo = new CreditCardModel();
        CreditCardAuthModel cardAuth = new CreditCardAuthModel();

        ccPaymentMethodInfo.setCardLastFour("0000");
        ccPaymentMethodInfo.setCardType(CCType.VISA);
        cardAuth.setAuthCode(UUID.randomUUID().toString());
        cardAuth.setAuthToken(UUID.randomUUID().toString());
        ccPaymentMethodInfo.setCardAuth(cardAuth);
    
        ccTransactionModel.getPaymentTransaction().getPayment().setPaymentMethodInfo(ccPaymentMethodInfo);
        ccTransactionModel.getPaymentTransaction().getPayment().setPaymentMethodIdentifier(PaymentMethodIdentifier.CC);

        return ccTransactionModel;
    }
}