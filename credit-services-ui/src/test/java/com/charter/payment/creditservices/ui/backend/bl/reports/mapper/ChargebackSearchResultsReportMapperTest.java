package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ChargebackSearchResultsReportMapperTest
 */
@RunWith(MockitoJUnitRunner.class)
public class ChargebackSearchResultsReportMapperTest {

    ChargebackSearchResultsReportMapper mapper;

    @Before
    public void intialize(){
        mapper = new ChargebackSearchResultsReportMapper();
    }


    @Test
    public void test_ChargebackSearchToExport_setsAllExpectedFields() {
        // given
        ChargebackTransactionModel chargebackTransactionModel = createCCChargebackTransactionModel();
        
        // when
        List<String> results = mapper.map(Arrays.asList(chargebackTransactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);

        CreditCardChargebackModel chargebackModel = chargebackTransactionModel.getChargeback();
        PaymentModel paymentModel = chargebackTransactionModel.getTransaction().getPaymentTransaction();
        CreditCardModel ccModel = (CreditCardModel)paymentModel.getPayment().getPaymentMethodInfo();
        assertThat(exportedTransAsString)
            .doesNotContain("EXPORT_FAILED")
            .contains(paymentModel.getAllocations().get(0).getScDivId())
            .contains(paymentModel.getAllocations().get(0).getBan())
            .contains(paymentModel.getAllocations().get(0).getBillerInstanceId())
            .contains(paymentModel.getCpsTransId())
            .contains(paymentModel.getAmount().toString())
            .contains(paymentModel.getAccountHolderName().getCombinedName())
            .contains(paymentModel.getPayment().getPaymentMethodIdentifier().toString())

            .contains(chargebackModel.getSource().toString())
            .contains(chargebackModel.getSequenceNumber())
            .contains(chargebackModel.getChargebackAmount().toString())
            .contains(chargebackModel.getChargebackStatus().toString())
            .contains(chargebackModel.getChargebackResult().toString())
            .contains(chargebackModel.getChargebackRepresentment().toString())
            .contains(chargebackModel.getChargebackInitiatedDate().toString())
            .contains(chargebackModel.getResponseDueDate().toString())

            .contains(ccModel.getCardLastFour())
            .contains(ccModel.getCardAuth().getAuthCode())
            .contains(ccModel.getCardAuth().getAuthToken())
            .contains(ccModel.getCardType().toString())
        ;
    }

    @Test
    public void test_ChargebackSearchToExport_setsAllEFTFields() {
        // given
        ChargebackTransactionModel chargebackTransactionModel = createEFTChargebackTransactionModel();
        // when
        List<String> results = mapper.map(Arrays.asList(chargebackTransactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) chargebackTransactionModel.getTransaction().getPaymentTransaction().getPayment().getPaymentMethodInfo();

        assertThat(exportedTransAsString)
            .doesNotContain("EXPORT_FAILED")
            .contains(eft.getMaskedAccountNumber())
        ;
    }

    // EPS-7036 null accountHolderName from EFT spms were causing export failures
    // added null safe checks for child objects to avoid most export line failure
    @Test
    public void test_ChargebackSearchToExport_NullFields() {
        // given
        AllocationModel allocation = new AllocationModel();
        allocation.setAmount(null);
        allocation.setBan(null);
        allocation.setBillerInstanceId(null);
        allocation.setOriginalAmount(null);
        allocation.setScDivId(null);
        allocation.setSoloAccountNumber(null);

        ChargebackTransactionModel transactionModel = createCCChargebackTransactionModel();
        transactionModel.getTransaction().getPaymentTransaction().setAccountHolderName(null);
        transactionModel.getTransaction().getPaymentTransaction().setStatus(null);
        transactionModel.getTransaction().getPaymentTransaction().setTimestamp(null);
        transactionModel.getTransaction().getPaymentTransaction().setAmount(null);
        transactionModel.getChargeback().setAllocations(Arrays.asList(allocation));
        transactionModel.getTransaction().getPaymentTransaction().getPayment().setPaymentMethodIdentifier(null);

        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel));
        // then
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
        .doesNotContain("EXPORT_FAILED") //Export Still not failed
        ;
    }

    @Test
    public void test_ChargebackSearchToExport_FailedExport() {
        // given
        ChargebackTransactionModel transactionModel = createCCChargebackTransactionModel();
        transactionModel.getTransaction().getPaymentTransaction().setPayment(null);
        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel));
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
        .contains("EXPORT_FAILED") //Export Still not failed
        .contains(transactionModel.getTransaction().getPaymentTransaction().getCpsTransId())
        ;
    }
    

    private ChargebackTransactionModel createCCChargebackTransactionModel()
    {
        ChargebackTransactionModel chargebackTransaction = new ChargebackTransactionModel();
        TransactionModel transModel = new TransactionModel();
        PaymentModel paymentModel = new PaymentModel();
        paymentModel.setAllocations(Arrays.asList(createAllocation()));

        paymentModel.setAmount(new BigDecimal("111.11"));
        paymentModel.setAccountHolderName(createNamePartsModel());


        PaymentInfoModel pInfoModel = new PaymentInfoModel();
        pInfoModel.setChannel(UUID.randomUUID().toString());
        pInfoModel.setPaymentDepositType(PaymentDepositType.DEPOSIT);
        pInfoModel.setPaymentMethodIdentifier(PaymentMethodIdentifier.CC);
        pInfoModel.setPaymentMethodInfo(createCardModel());
    
        paymentModel.setPayment(pInfoModel);
        paymentModel.setCpsTransId(UUID.randomUUID().toString());

        
        paymentModel.setCpsTransId(UUID.randomUUID().toString());
        paymentModel.setRefundable(true);
        paymentModel.setStatus(TransactionStatus.COMPLETE);
        paymentModel.setTimestamp(Instant.now());

        transModel.setPaymentTransaction(paymentModel);
        

        chargebackTransaction.setTransaction(transModel);
        chargebackTransaction.setChargeback(createCreditCardChargebackModel());

        return chargebackTransaction;
    }


    private CreditCardChargebackModel createCreditCardChargebackModel()
    {
        CreditCardChargebackModel chargebackModel = new CreditCardChargebackModel();
        chargebackModel.setSource(ChargebackSource.CHASE);
        chargebackModel.setSequenceNumber(UUID.randomUUID().toString());
        chargebackModel.setChargebackAmount(BigDecimal.TEN);
        chargebackModel.setChargebackStatus(ChargebackStatus.FINALIZED);
        chargebackModel.setChargebackResult(ChargebackResult.WON);
        chargebackModel.setChargebackRepresentment(ChargebackRepresentmentStatus.ACCEPTED);
        chargebackModel.setChargebackInitiatedDate(LocalDate.now());
        chargebackModel.setResponseDueDate(LocalDate.now().plusDays(Long.parseLong("1")));
        chargebackModel.setAllocations(Arrays.asList(createAllocation()));

        return chargebackModel;
    }

    private CreditCardModel createCardModel()
    {

        CreditCardModel ccModel = new CreditCardModel();
        CreditCardAuthModel cardAuth = new CreditCardAuthModel();

        ccModel.setCardLastFour("0000");
        ccModel.setCardType(CCType.VISA);
        cardAuth.setAuthCode(UUID.randomUUID().toString());
        cardAuth.setAuthToken(UUID.randomUUID().toString());
        ccModel.setCardAuth(cardAuth);
    
        return ccModel;
    }

    private NamePartsModel createNamePartsModel()
    {
        NamePartsModel accountHolderName = new NamePartsModel();
        accountHolderName.setForename(UUID.randomUUID().toString());
        accountHolderName.setSurname(UUID.randomUUID().toString());
        accountHolderName.setCombinedName(UUID.randomUUID().toString());
        return accountHolderName;
    }

    private AllocationModel createAllocation(){
        BillerNotificationModel billerNotification = new BillerNotificationModel();
        billerNotification.setBillerNotificationStatus(BillerNotificationStatus.NOTIFIED);

        AllocationModel allocation = new AllocationModel();
        allocation.setAmount(new BigDecimal("100.00"));
        allocation.setBan(UUID.randomUUID().toString());
        allocation.setBillerInstanceId(UUID.randomUUID().toString());
        allocation.setOriginalAmount(new BigDecimal("100.00"));
        allocation.setScDivId("CHTR.8357");
        allocation.setSoloAccountNumber("12345");
        allocation.setBillerNotifications(Arrays.asList(billerNotification));

        return allocation;
    }

    private ChargebackTransactionModel createEFTChargebackTransactionModel(){
        ChargebackTransactionModel eftChargebackTransactionModel = createCCChargebackTransactionModel();
        
        ElectronicFundsTransferModel eftpmethodInfo = new ElectronicFundsTransferModel();
        eftpmethodInfo.setMaskedAccountNumber("XXXX4444");

        eftChargebackTransactionModel.getTransaction().getPaymentTransaction().getPayment().setPaymentMethodInfo(eftpmethodInfo);
        eftChargebackTransactionModel.getTransaction().getPaymentTransaction().getPayment().setPaymentMethodIdentifier(PaymentMethodIdentifier.EFT);

        return eftChargebackTransactionModel;
    }


}