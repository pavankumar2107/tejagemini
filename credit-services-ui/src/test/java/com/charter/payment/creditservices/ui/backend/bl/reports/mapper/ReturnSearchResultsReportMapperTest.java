package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.charter.payment.creditservices.ui.backend.api.model.AllocationModel;
import com.charter.payment.creditservices.ui.backend.api.model.EFTReturnReasonCodeModel;
import com.charter.payment.creditservices.ui.backend.api.model.ElectronicFundsTransferModel;
import com.charter.payment.creditservices.ui.backend.api.model.ElectronicFundsTransferReturnModel;
import com.charter.payment.creditservices.ui.backend.api.model.NamePartsModel;
import com.charter.payment.creditservices.ui.backend.api.model.PaymentInfoModel;
import com.charter.payment.creditservices.ui.backend.api.model.PaymentModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentDepositType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodIdentifier;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ReturnSearchResultsReportMapperTest
 */
@RunWith(MockitoJUnitRunner.class)
public class ReturnSearchResultsReportMapperTest {

    ReturnSearchResultsReportMapper mapper;

    @Before
    public void intialize(){
        mapper = new ReturnSearchResultsReportMapper();
    }



    @Test
    public void test_ReturnSearchToExport_setsAllExpectedFields() {
        // given
        TransactionModel transactionModel = createEFTTransactionModel();
        ElectronicFundsTransferModel eftModel = (ElectronicFundsTransferModel) transactionModel.getPaymentTransaction().getPayment().getPaymentMethodInfo();
        EFTReturnReasonCodeModel reasonCode = createEFTReturnReasonCodeModel();
        Map<String,EFTReturnReasonCodeModel> reasonCodes = new HashMap<>();
        reasonCodes.put(eftModel.getEFTReturn().getReturnReasonCode(), reasonCode);
        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel), reasonCodes);
        // then
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        
        assertThat(exportedTransAsString)
            .doesNotContain("EXPORT_FAILED")
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getScDivId())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBan())
            .contains(transactionModel.getPaymentTransaction().getAllocations().get(0).getBillerInstanceId())
            .contains(transactionModel.getPaymentTransaction().getCpsTransId())
            .contains(transactionModel.getPaymentTransaction().getAccountHolderName().getCombinedName())
            .contains(transactionModel.getPaymentTransaction().getPayment().getPaymentMethodIdentifier().toString())
            .contains(eftModel.getMaskedAccountNumber())
            .contains(eftModel.getEFTReturn().getSequenceNumber())
            .contains(eftModel.getEFTReturn().getReturnAmount().toString())
            .contains(eftModel.getEFTReturn().getReturnFee().toString())
            .contains(eftModel.getEFTReturn().getReturnTimestamp().atZone(ZoneOffset.UTC).toLocalDate().toString())
            .contains(eftModel.getEFTReturn().getForteReturnTimestamp().atZone(ZoneOffset.UTC).toLocalDate().toString())
            .contains(eftModel.getEFTReturn().getReturnReasonCode())
            .contains(eftModel.getEFTReturn().getReturnType().toString())
            .contains(eftModel.getEFTReturn().getReturnStatus().toString())
            .contains(reasonCode.getValue())
        ;
    }

        // EPS-7036 null accountHolderName from spms were causing export failures
        // added null safe checks for child objects to avoid export line failure
        @Test
        public void test_ReturnSearchToExport_NullFields() {
            // given
            TransactionModel transactionModel = createEFTTransactionModel();
            Map<String,EFTReturnReasonCodeModel> reasonCodes = new HashMap<>();
    
            transactionModel.getPaymentTransaction().setAccountHolderName(null);
            transactionModel.getPaymentTransaction().setTimestamp(null);
            ElectronicFundsTransferModel eftpmethodInfo = new ElectronicFundsTransferModel();
            eftpmethodInfo.setEFTReturn(new ElectronicFundsTransferReturnModel());
            transactionModel.getPaymentTransaction().getPayment().setPaymentMethodInfo(eftpmethodInfo);
    
            // when
            List<String> results = mapper.map(Arrays.asList(transactionModel), reasonCodes);
            // then
            assertThat(results).isNotEmpty();
            String exportedTransAsString = results.get(0);
            assertThat(exportedTransAsString).doesNotContain("EXPORT_FAILED");
        }
    


    @Test
    public void test_ReturnSearchToExport_ForteDate_NotYetReceived() {
        // given
        // Non Admin/AdminFee return and empty forteDttm
        TransactionModel transactionModelWithNullForte = createEFTTransactionModel();
        ElectronicFundsTransferModel eftModelNullForte = (ElectronicFundsTransferModel) transactionModelWithNullForte.getPaymentTransaction().getPayment().getPaymentMethodInfo();
        eftModelNullForte.getEFTReturn().setForteReturnTimestamp(null);
        eftModelNullForte.getEFTReturn().setReturnType(ReturnType.NSF);
        
        Map<String,EFTReturnReasonCodeModel> reasonCodes = new HashMap<>();
        // when
        List<String> results = mapper.map(Arrays.asList(transactionModelWithNullForte), reasonCodes);
        // then
        assertThat(results).isNotEmpty();
        
        assertThat(results.get(0))
            .doesNotContain("EXPORT_FAILED")
            .contains("Not Yet Received");
    }

    @Test
    public void test_ReturnSearchToExport_setsNAForteDateForAdmins() {
        // given
        TransactionModel transactionModelWithAdminReturn = createEFTTransactionModel();
        TransactionModel transactionModelWithAdminFeeReturn = createEFTTransactionModel();

        ElectronicFundsTransferModel eftModelAdminReturn = (ElectronicFundsTransferModel) transactionModelWithAdminReturn.getPaymentTransaction().getPayment().getPaymentMethodInfo();
        eftModelAdminReturn.getEFTReturn().setForteReturnTimestamp(null);
        eftModelAdminReturn.getEFTReturn().setReturnType(ReturnType.ADMIN);

        ElectronicFundsTransferModel eftModelAdminFeeReturn = (ElectronicFundsTransferModel) transactionModelWithAdminFeeReturn.getPaymentTransaction().getPayment().getPaymentMethodInfo();
        eftModelAdminFeeReturn.getEFTReturn().setForteReturnTimestamp(null);
        eftModelAdminFeeReturn.getEFTReturn().setReturnType(ReturnType.ADMIN_FEE);

        Map<String,EFTReturnReasonCodeModel> reasonCodes = new HashMap<>();
        // when
        List<String> results = mapper.map(Arrays.asList(transactionModelWithAdminReturn, transactionModelWithAdminFeeReturn), reasonCodes);
        // then
        assertThat(results).isNotEmpty();
        
        assertThat(results.get(0))
            .doesNotContain("EXPORT_FAILED")
            .contains("N/A");
        assertThat(results.get(1))
            .doesNotContain("EXPORT_FAILED")
            .contains("N/A");
    }

    @Test
    public void test_ReturnSearchToExport_nullEftReturn_ExportFailed() {
        // given
        TransactionModel transactionModel = createEFTTransactionModel();

        ElectronicFundsTransferModel eftpmethodInfo = new ElectronicFundsTransferModel();
        transactionModel.getPaymentTransaction().getPayment().setPaymentMethodInfo(eftpmethodInfo);

        // when
        List<String> results = mapper.map(Arrays.asList(transactionModel), new HashMap<>());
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

        paymentModel.setAccountHolderName(createNamePartsModel());
        paymentModel.setAllocations(Arrays.asList(createAllocation()));

        PaymentInfoModel pInfoModel = new PaymentInfoModel();
        pInfoModel.setChannel(UUID.randomUUID().toString());
        pInfoModel.setPaymentDepositType(PaymentDepositType.DEPOSIT);
        pInfoModel.setPaymentMethodIdentifier(PaymentMethodIdentifier.EFT);
        pInfoModel.setSpmId("spmId");

        ElectronicFundsTransferModel eftpmethodInfo = new ElectronicFundsTransferModel();
        eftpmethodInfo.setMaskedAccountNumber("XXXX4444");
        eftpmethodInfo.setEFTReturn(createEftReturnsModel());

        pInfoModel.setPaymentMethodInfo(eftpmethodInfo);
    
        paymentModel.setPayment(pInfoModel);
        paymentModel.setCpsTransId(UUID.randomUUID().toString());

        transModel.setPaymentTransaction(paymentModel);

        return transModel;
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
        AllocationModel allocation = new AllocationModel();
        allocation.setAmount(new BigDecimal("100.00"));
        allocation.setBan(UUID.randomUUID().toString());
        allocation.setBillerInstanceId(UUID.randomUUID().toString());
        allocation.setOriginalAmount(new BigDecimal("100.00"));
        allocation.setScDivId("CHTR.8357");
        allocation.setSoloAccountNumber("12345");
        return allocation;
    }

    private ElectronicFundsTransferReturnModel createEftReturnsModel(){
        ElectronicFundsTransferReturnModel eftReturn = new ElectronicFundsTransferReturnModel();
        eftReturn.setSequenceNumber(UUID.randomUUID().toString());
        eftReturn.setReturnAmount(new BigDecimal("100.00"));
        eftReturn.setReturnFee(new BigDecimal("25.00"));
        eftReturn.setReturnTimestamp(Instant.now());
        eftReturn.setForteReturnTimestamp(Instant.now());
        eftReturn.setReturnType(ReturnType.NSF);
        eftReturn.setReturnStatus(ReturnStatus.COMPLETE);
        eftReturn.setReturnReasonCode("01");
        return eftReturn;
    }
    private EFTReturnReasonCodeModel createEFTReturnReasonCodeModel(){
        EFTReturnReasonCodeModel reasonCodeModel = new EFTReturnReasonCodeModel();
        reasonCodeModel.setName("01");
        reasonCodeModel.setDetail(UUID.randomUUID().toString());
        reasonCodeModel.setValue("ReasonCodeValue");
        return reasonCodeModel;
    }
}