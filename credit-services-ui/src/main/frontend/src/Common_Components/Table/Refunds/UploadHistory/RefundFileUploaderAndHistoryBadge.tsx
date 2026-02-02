import {RefundFileUploadRecord} from "../../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
import * as React from "react";
import {Badge} from "react-bootstrap";

export function RefundFileUploaderAndHistoryBadge(record: RefundFileUploadRecord){
    return (
        <div className="refunds-records-uploader">
            <Badge variant="secondary">{record.uploader?.name && record.uploader?.name?.combined_name || <em>Unknown Name</em>} ({record.uploader?.ID || "User missing"})</Badge>
            <Badge variant="dark">{new Date(record.upload_timestamp).toUTCDateTimeString()}</Badge>
        </div>
    );
}