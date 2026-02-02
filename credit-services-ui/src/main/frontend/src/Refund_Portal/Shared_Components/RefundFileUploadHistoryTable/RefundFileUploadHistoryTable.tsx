
import * as React from "react";
import "./RefundFileUploadHistoryTable.scss";

import "react-bootstrap-table-next/dist/react-bootstrap-table2.min.css";


import { RefundFileUploadRecord } from "../../UploadHistory/Refunds_UploadHistory";

export interface RefundFileUploadHistoryTableAction {
	name: string;
	text: string;
	colour: string;
	action(event: React.MouseEvent, refund_file_upload_record: RefundFileUploadRecord, ...argument_list: unknown[]): void;
	preaction?(refund_file_upload_record: RefundFileUploadRecord): boolean;
	component?(refund_file_upload_record: RefundFileUploadRecord): React.ReactElement;
	disabled?(refund_file_upload_record: RefundFileUploadRecord): boolean;
	show?(refund_file_upload_record: RefundFileUploadRecord): boolean;
}
