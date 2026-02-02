import {
    ChargebackFileUploadRecord,
    ChargebackFileUploadStatus
} from "../../../../Chargeback_Portal/UploadHistory/Chargebacks_UploadHistory";
import CreditServicesGlobals from "global";


export type ChargebackUploadHistoryTableData = {
    uploadRecord: ChargebackFileUploadRecord,
    fileName: string,
    status: ChargebackFileUploadStatus,
    uploader: CreditServicesGlobals.BasicUser,
};

export function mapChargebackUploadHistoryToTableData(chargebackFileUploadRecord: ChargebackFileUploadRecord): ChargebackUploadHistoryTableData {
    const uploadRecord = chargebackFileUploadRecord;
    const fileName = chargebackFileUploadRecord.filename;
    const status = chargebackFileUploadRecord.status;
    const uploader = chargebackFileUploadRecord.uploader;
    return {
        uploadRecord,
        fileName,
        status,
        uploader,
    };
}