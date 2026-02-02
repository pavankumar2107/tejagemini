import {
    ChargebackFileUploadRecord,
    ChargebackParseError, getChargebackFileErrors
} from "../../../Chargeback_Portal/UploadHistory/Chargebacks_UploadHistory";
import * as React from "react";
import {UploadHistoryFailedRecord} from "./UploadHistoryFailedRecord";
import {
    getRefundFileErrors,
    RefundFileUploadRecord,
    RefundParseError
} from "../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";

import "./ChargebackFileUploadHistoryTable.scss";

interface UploadHistoryFailedRecordsProps {
    row: ChargebackFileUploadRecord | RefundFileUploadRecord;
    fileType: string;
}


export function UploadHistoryFailedRecords(props: UploadHistoryFailedRecordsProps): JSX.Element {
    const row = props.row;
    const [parsedErrors, setParsedErrors] = React.useState<RefundParseError[] | ChargebackParseError[]>([]);
    const [isLoading, setIsLoading] = React.useState(true);
    const [retrieveFailed, setRetrieveFailed] = React.useState(false)
    const isRefundFile = props.fileType === "refund";
    const fileUploadId = isRefundFile ? (row as RefundFileUploadRecord).refund_file_upload_id : (row as ChargebackFileUploadRecord).chargeback_file_upload_id;
    const failedToRetrieveString = isRefundFile ? `Failed to retrieve parse errors for refund file with ID = ${(row as RefundFileUploadRecord).refund_file_upload_id}`
        : `Failed to retrieve parse errors for chargeback file with ID = ${(row as ChargebackFileUploadRecord).id}`;


    React.useEffect(() => {
        if(isRefundFile){
            getRefundFileErrors(row as RefundFileUploadRecord)
                .then((data) => setParsedErrors(data))
                .catch((e) => setRetrieveFailed(true))
                .finally(() => setIsLoading(false));
        }
        else {
            getChargebackFileErrors(row as ChargebackFileUploadRecord)
                .then((data) => setParsedErrors(data))
                .catch((e) => setRetrieveFailed(true))
                .finally(() => setIsLoading(false));
        }
    }, [row])

    if(isLoading){
        return <em>Loading Failed Records...</em>
    }
    else if(retrieveFailed){
        return (
            <div
                className="chargebacks-upload-history-errors-table"
                style={{
                    backgroundColor: "#ffdcdc",
                    width: "100%"
                }}
            >
                <em>{failedToRetrieveString}</em>
            </div>
        );
    }
    else {
        return parsedErrors.length > 0 ? (
            <table className="chargebacks-upload-history-errors-table">
                <thead>
                    <tr>
                        <th>Error #</th>
                        <th>Line #</th>
                        <th>Error Message</th>
                    </tr>
                </thead>
                <tbody>
                {parsedErrors.map((parsedError, idx) => {
                    return <UploadHistoryFailedRecord fileUploadId={fileUploadId} errorIndex={idx} parsedError={parsedError} errorLine={parsedError.line} fileName={row.filename} fileType={"chargeback"}/>
                })}
                </tbody>
            </table>
        ) : <em>No errors.</em>;
    }
}