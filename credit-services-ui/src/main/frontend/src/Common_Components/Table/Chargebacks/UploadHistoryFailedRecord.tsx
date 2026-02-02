import * as React from "react";
import {ChargebackParseError} from "../../../Chargeback_Portal/UploadHistory/Chargebacks_UploadHistory";
import CreditServicesGlobals from "../../../interfaces/global";
import {RefundParseError} from "../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
const {DFR_CHARGEBACK_STRING, CSV_FILE_HEADERS, DISPLAYED_CSV_FILE_HEADERS} = CreditServicesGlobals;

type UploadHistoryFailedRecordProps = {
    fileUploadId: string | number,
    errorIndex: number,
    parsedError: ChargebackParseError | RefundParseError
    errorLine: number,
    fileName: string,
    fileType: string
}

function getPdeDisplayObject(rawPde: string[], csvFileHeaders: string[]): Record<string, string> {
    let pdeDisplayRecord: Record<string, string> = {};
    CSV_FILE_HEADERS.forEach((header, index) => {
        if(Object.keys(DISPLAYED_CSV_FILE_HEADERS).includes(header)){
            if(header == "chargebackAmount"){
                const amountNumber = Number(rawPde[index]);
                pdeDisplayRecord["Amount"] = DISPLAYED_CSV_FILE_HEADERS[header] +
                    amountNumber.format_money();
            }
            else {
                pdeDisplayRecord[DISPLAYED_CSV_FILE_HEADERS[header]] = rawPde[index] != "null" ? rawPde[index] : "";
            }
        }
    })
    return pdeDisplayRecord;
}

export function UploadHistoryFailedRecord(props: UploadHistoryFailedRecordProps): JSX.Element {
    let pdeDisplayObj: Record<string, string>;
    if(props.fileType === "chargeback"){
        if((props.parsedError as ChargebackParseError).rawPde && props.fileName.includes(DFR_CHARGEBACK_STRING)){
            pdeDisplayObj = getPdeDisplayObject((props.parsedError as ChargebackParseError).rawPde.split("|"), CSV_FILE_HEADERS);
        }
    }
    return (
            <>
                <tr
                    key={`parse-errors-${props.fileUploadId}-${props.errorIndex}`}
                    style={{backgroundColor: "#ffdcdc", borderBottom: "2px solid whitesmoke"}}
                >
                    <td>{props.errorLine}</td>
                    <td>Line #{props.parsedError.line}</td>
                    <td>{props.parsedError.message}</td>
                </tr>
                {((props.parsedError as ChargebackParseError).rawPde && props.fileName.includes(DFR_CHARGEBACK_STRING)) && props.fileType === "chargeback" &&
                    <tr
                        style={{backgroundColor: "#ffdcdc", borderBottom: "2px solid whitesmoke"}}
                    >
                        <td colSpan={3}>
                            <>
                                <table style={{tableLayout: 'fixed'}}>
                                    <thead>
                                    <tr
                                        style={{backgroundColor: "#ffdcdc", borderBottom: "2px solid whitesmoke"}}
                                    >
                                        {Object.keys(pdeDisplayObj).map((header) =>(
                                            <th
                                                style={{
                                                    width: '200px',
                                                    overflow: 'hidden',
                                                    maxWidth: '200px',
                                                    textOverflow: 'ellipsis'
                                                }}
                                                title={header}
                                            >
                                                {header}
                                            </th>
                                        ))}
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {Object.values(pdeDisplayObj).map((value: string) => (
                                        <td>{value}</td>
                                    ))}
                                    </tbody>
                                </table>
                            </>
                        </td>
                    </tr>
                }
            </>
        );
}