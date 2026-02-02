import * as React from "react";
import { BaseTable } from "../BaseTable";
import { createColumnHelper, Row } from "@tanstack/react-table";
import { basicMultiSelectFilter } from "../../Forms/TableFilter/MultiSelectFilterFunctions";
import { Badge, Button } from "react-bootstrap";
import Icon from "../../Shared_Page_Parts/Icon";
import "./ReturnTable.scss";
import {
	ReturnFileUploadRecord,
	ReturnFileUploadStatus,
	ReturnFileUploadStatusIcons,
} from "../../../Returns_Portal/UploadHistory/Returns_UploadHistory";
import { ReturnsUploadHistoryExpandedInfo } from "./ReturnsUploadHistoryExpandedInfo";
import "./ReturnFileUploadHistoryTable.scss";

export type ReturnsUploadHistoryTableProps = {
	fileHistory: ReturnFileUploadRecord[];
	downloadPendingRecordsHandler: (row: ReturnFileUploadRecord) => void;
};

export function ReturnsUploadHistoryTable({
	fileHistory,
	downloadPendingRecordsHandler
}: ReturnsUploadHistoryTableProps): JSX.Element {
	const columnHelper = createColumnHelper<ReturnFileUploadRecord>();

	const returnsTransactionColumns = [
		columnHelper.accessor("source", {
			header: "Source",
			cell: (info) => <Badge variant="secondary" className="text-wrap">{info.getValue().remove_underscores()}</Badge>,
			meta: {
				filterVariant: "select-multi",
				simpleHeaderName: "Source",
			},
			filterFn: basicMultiSelectFilter,
		}),
		columnHelper.accessor("filename", {
			header: () => "File",
			cell: (info) => info.getValue(),
			meta: {
				simpleHeaderName: "File",
			},
			enableSorting: false,
			enableColumnFilter: false,
		}),
		columnHelper.accessor("status", {
			header: () => "Status",
			cell: (info) => (
				<div className="return-file-success-failure-record">
					<Badge className={`w-100 record-${info.getValue() && info.getValue().toLowerCase()}`} variant="secondary">
						{
							info.getValue() !== ReturnFileUploadStatus.UNKNOWN ?
								<>
									<Icon
										name={ReturnFileUploadStatusIcons[info.getValue()]}
									/>
									&nbsp;
								</>
								:
								""
						}
						<span>{info.getValue() ? info.getValue() : "UNKNOWN"}</span>
					</Badge>
					{
						info.getValue() === ReturnFileUploadStatus.FAIL
							? <pre className="mb-0 return-file-record-error-details">
							{info.row.original.error_details}
						</pre>
							: ""
					}
				</div>
			),
			meta: {
				filterVariant: "select-multi",
				simpleHeaderName: "Status",
			},
			filterFn: basicMultiSelectFilter,
			enableSorting: false,
		}),
		columnHelper.accessor("parse_errors", {
			header: () => "Returns Records",
			cell: (info) => (
				<pre className="mb-0">
				TOTAL:		{info.row.original.total_records_count}<br />
				PROCESSED:	{info.row.original.processed_records_count}<br />
				ERRORS:		{info.row.original.failed_records_count}<br />
				UNPROCESSED:	{info.row.original.unprocessed_records_count}
			</pre>
			),
			meta: {
				simpleHeaderName: "Returns Records",
			},
			enableSorting: false,
			enableColumnFilter: false,
		}),
		columnHelper.accessor("uploader", {
			header: "Uploader & Timestamp",
			cell: (info) => {
				const uploader = info.getValue();

				return (
					<div className="return-records-uploader">
						{
							(uploader && uploader.ID) ?
								<Badge className="w-100" variant="secondary">{uploader.name.combined_name} ({uploader.ID})</Badge>
								:
								<Badge className="w-100" variant="info">Downloaded via SFTP</Badge>
						}
						<Badge className="w-100" variant="dark">{new Date(info.row.original.upload_timestamp).toUTCDateTimeString()}</Badge>
					</div>
				);
			},
			meta: {
				simpleHeaderName: "Uploader & Timestamp",
			},
			sortingFn: (
				rowA,
				rowB,
				_columnId: keyof ReturnFileUploadRecord,
			): number => {
				return new Date(rowA.original.upload_timestamp).getTime() - new Date(rowB.original.upload_timestamp).getTime();
			},
			enableColumnFilter: false,
		}),
		columnHelper.accessor("unprocessed_records_count", {
			header: "Actions",
			cell: (info) => {
				return info.getValue() > 0
					? <Button
						size="sm"
						variant="info"
						onClick={(e): void => {
							e.stopPropagation();
							downloadPendingRecordsHandler(info.row.original);
						}}>
						Download Unprocessed Records
					</Button>
					: <></>;
			},
			meta: {
				simpleHeaderName: "Actions",
			},
			enableSorting: false,
			enableColumnFilter: false,
		}),
	];

	return (
		<BaseTable
			columns={returnsTransactionColumns}
			data={fileHistory}
			getRowId={(row: ReturnFileUploadRecord): string => "" + row.id}
			getRowCanExpand={(): boolean => true}
			id="search-results-table"
			renderSubComponent={({
				row,
			}: {
				row: Row<ReturnFileUploadRecord>;
			}): JSX.Element => (
				row.original.failed_records_count > 0 ?
				<ReturnsUploadHistoryExpandedInfo
					row={row.original}
				/> :
				<em>No errors.</em>
			)}
		/>
	);
}
