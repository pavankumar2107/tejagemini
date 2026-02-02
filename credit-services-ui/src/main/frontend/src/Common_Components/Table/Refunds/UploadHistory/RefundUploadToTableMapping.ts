import {RefundFileUploadRecord} from "../../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
import {RefundUploadHistoryRefundRecordsElement} from "./RefundUploadHistoryRefundRecordsElement";
import {RefundFileUploaderAndHistoryBadge} from "./RefundFileUploaderAndHistoryBadge";
import {RefundFileUploadsActions} from "./RefundFileUploadsActions";
import {
    RefundFileUploadHistoryTableAction
} from "../../../../Refund_Portal/Shared_Components/RefundFileUploadHistoryTable/RefundFileUploadHistoryTable";

export type RefundUploadTableData = {
    fileName: string,
    status: string,
    refundRecords: JSX.Element,
    uploaderAndTimestamp: JSX.Element,
    actions: JSX.Element,
    uploadRecord: RefundFileUploadRecord
}

export function mapRefundUploadToTableData(
    record: RefundFileUploadRecord,
    uploadActions: RefundFileUploadHistoryTableAction[]
): RefundUploadTableData {
    const fileName = record.filename;
    const status = record.status ?? "UNKNOWN";
    const refundRecords = RefundUploadHistoryRefundRecordsElement(record);
    const uploaderAndTimestamp = RefundFileUploaderAndHistoryBadge(record);
    const actions = RefundFileUploadsActions(record, uploadActions);
    let data = {
        fileName,
        status,
        refundRecords,
        uploaderAndTimestamp,
        actions,
        uploadRecord : record
    }

    return data;
}