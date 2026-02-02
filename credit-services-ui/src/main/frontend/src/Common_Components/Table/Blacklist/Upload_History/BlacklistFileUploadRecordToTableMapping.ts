import { BlacklistFileUploadRecord, BlacklistFileUploadStatus, BlacklistParseError } from "../../../../Blacklist_Portal/UploadHistory/Blacklist_UploadHistory";
import { TimestampDetails } from "../../TableColumnHelper.types";


export type blacklistFileUploadRecordTableData = {
    filename?: string;
    uploadDetails?: {
        uploadedBy: string;
        uploadedTime: Date;
    }
    recordProcessedCount?: {
        totalProcessed: number;
        success: number;
        failed: number;
    }
    fileStatus?: BlacklistFileUploadStatus;
    failedRecords?: BlacklistParseError[];
    totalBlacklistCount?: number;
    successfulBlacklistCount?: number;
    failedBlacklistCount?: number;
    uploadRecord: BlacklistFileUploadRecord;
}

export function mapFileUploadRecordToTableData(fileUploadRecord: BlacklistFileUploadRecord): blacklistFileUploadRecordTableData {
    const filename = fileUploadRecord.filename;
    const recordProcessedCount = {
        totalProcessed: fileUploadRecord.successfulBlacklistCount + fileUploadRecord.failedBlacklistCount,
        success: fileUploadRecord.successfulBlacklistCount,
        failed: fileUploadRecord.failedBlacklistCount
    }
    const fileStatus = fileUploadRecord.fileStatus;
    const failedRecords = fileUploadRecord.failedRecords;
    const uploadDetails = {
        uploadedBy: fileUploadRecord.uploadedBy,
        uploadedTime: fileUploadRecord.uploadedAt
    }
    const data = {
        filename,
        uploadDetails,
        recordProcessedCount,
        fileStatus,
        failedRecords,
        uploadRecord: fileUploadRecord
    }
    return data;
}