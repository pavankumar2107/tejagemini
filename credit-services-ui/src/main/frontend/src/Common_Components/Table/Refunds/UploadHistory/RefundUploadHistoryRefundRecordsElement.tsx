import {RefundFileUploadRecord} from "../../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
import * as React from "react";

export function RefundUploadHistoryRefundRecordsElement(record: RefundFileUploadRecord){
    return (
        <pre className={"m=0"}>
            TOTAL:			{record.total_records_count}<br />
            PROCESSED:		{record.processed_records_count}<br />
            UNPROCESSED:		{(record.unprocessed_records_count)}<br />
            NUMBER OF ERRORS:	{record.failed_refunds_records_count}
        </pre>
    );
}