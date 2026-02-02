import {
    RefundFileUploadRecord, RefundFileUploadStatus,
    RefundFileUploadStatusIcons
} from "../../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
import * as React from "react";
import {Badge} from "react-bootstrap";
import Icon from "../../../Shared_Page_Parts/Icon";

export function RefundUploadStatusBadge({record} : {record: RefundFileUploadRecord}){
    return (
        <div>
            <Badge className={`record-${record.status && record.status.toLowerCase()}`} variant="secondary">
                {
                    record.status ?
                        <>
                            <Icon
                                name={RefundFileUploadStatusIcons[record.status]}
                            />
                            &nbsp;
                        </>
                        :
                        ""
                }
                <span>{record.status ? record.status : "UNKNOWN"}</span>
            </Badge>
            {
                record.status == RefundFileUploadStatus.FAIL ?
                    <pre className="mb-0 refund-file-record-error-details">
									{record.error_details && record.error_details || <em>Unknown Error</em>}
								</pre>
                    :
                    ""
            }
        </div>
    );
}