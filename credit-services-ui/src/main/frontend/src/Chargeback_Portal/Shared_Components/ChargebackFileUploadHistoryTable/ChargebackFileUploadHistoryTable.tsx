
import * as React from "react";
import "./ChargebackFileUploadHistoryTable.scss";

import "react-bootstrap-table-next/dist/react-bootstrap-table2.min.css";
import BootstrapTable, { Column } from "react-bootstrap-table-next";

import { Container, Badge, Button } from "react-bootstrap";

import * as CSS from "csstype";
import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import TablePagination from "../../../Common_Components/Components/TablePagination/TablePagination";

import { ChargebackFileUploadRecord, ChargebackFileUploadStatus, ChargebackFileUploadStatusIcons } from "../../UploadHistory/Chargebacks_UploadHistory";
import CreditServicesGlobals from "../../../interfaces/global";
import { APIResponsePagination } from "research";
import CSV_FILE_HEADERS = CreditServicesGlobals.CSV_FILE_HEADERS;
import DFR_CHARGEBACK_STRING = CreditServicesGlobals.DFR_CHARGEBACK_STRING;
import DISPLAYED_CSV_FILE_HEADERS = CreditServicesGlobals.DISPLAYED_CSV_FILE_HEADERS;

//import * as CSS from "csstype";

export interface ChargebackFileUploadHistoryTableAction {
	name: string;
	text: string;
	colour: string;
	action(event: React.MouseEvent, chargeback_file_upload_record: ChargebackFileUploadRecord, ...argument_list: unknown[]): void;
	preaction?(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean;
	component?(chargeback_file_upload_record: ChargebackFileUploadRecord): React.ReactElement;
	disabled?(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean;
	show?(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean;
}

function ChargebackFileUploadHistoryTable(props: {
	id: string;
	results: {
		records: ChargebackFileUploadRecord[];
		pagination: APIResponsePagination;
	};
	show_assigned_to?: boolean;
	actions: ChargebackFileUploadHistoryTableAction[];
	onSortChange(field: string, order: string): void;
	onPageChange(page: number): void;
}): React.ReactElement {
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

	const columns: Column<string>[] = [
		{
			dataField: "filename",
			text: "File",
			formatter: (cell: string, _row: ChargebackFileUploadRecord): React.ReactElement => {
				return (
					<pre className="mb-0 pre-wrap force-word-break">
						{cell}
					</pre>
				);
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { minWidth: "200px" };
			}
		},
		{
			dataField: "status",
			text: "Status",
			formatter: (cell: ChargebackFileUploadStatus, row: ChargebackFileUploadRecord): React.ReactElement => {
				return (
					<div className="chargeback-file-success-failure-record">
						<Badge className={`record-${cell && cell.toLowerCase()}`} variant="secondary">
							{
								cell ?
									<>
										<Icon
											name={ChargebackFileUploadStatusIcons[cell]}
										/>
										&nbsp;
									</>
									:
									""
							}
							<span>{cell ? cell : "UNKNOWN"}</span>
						</Badge>
						{
							cell == ChargebackFileUploadStatus.FAIL ?
								<pre className="mb-0 chargeback-file-record-error-details">
									{row.error_details && row.error_details || <em>Unknown Error</em>}
								</pre>
								:
								""
						}
					</div>
				);
			}
		},
		{
			dataField: "total_records_count",
			text: "Chargeback Records",
			formatter: (_cell: never, row: ChargebackFileUploadRecord): React.ReactElement => {
				return (
					<pre className="mb-0">
						TOTAL:			{row.total_records_count}<br />
						PROCESSED:		{row.processed_records_count}<br />
						UNPROCESSED:		{(row.unprocessed_records_count)}<br />
						FAILED REFUNDS:		{(row.failed_refunds_records_count)}<br />
						NUMBER OF ERRORS:	{row.parse_errors.length}
					</pre>
				);
			}
		},
		{
			dataField: "uploader",
			text: "Uploader & Timestamp",
			formatter: (cell: CreditServicesGlobals.BasicUser, row: ChargebackFileUploadRecord): React.ReactElement => {
				return (
					<div className="chargebacks-records-uploader">
						{
							cell ?
								<Badge variant="secondary">{cell?.name && cell.name.combined_name || <em>Unknown Name</em>} ({cell?.ID})</Badge>
								:
								<Badge variant="info">Automated download.</Badge>
						}
						<Badge variant="dark">{new Date(row.upload_timestamp).toUTCDateTimeString()}</Badge>
					</div>
				);
			}
		},
		{
			dataField: "chargeback_file_upload_id",
			isDummyField: true,
			text: "Actions",
			formatter: (_cell: never, row: ChargebackFileUploadRecord, index: number): React.ReactElement => {
				return (
					<div
						className="d-inline-block"
						onClick={(e: React.MouseEvent): void => {
							e.preventDefault();
							e.stopPropagation();
						}}>
						{
							props.actions.map(function (action: ChargebackFileUploadHistoryTableAction, index: number) {
								if (action.show) {
									if (!action.show(row)) {
										return;
									}
								}
								return (
									<>
										<span key={index}>
											{	
												action.component ? action.component(row) : 
													<Button
														size="sm"
														variant={action.colour as "info" || "info"}
														onClick={
															((e: React.MouseEvent): void => {
																action.action(e, row);
															})
														}
														disabled={action.disabled ? action.disabled(row) : false}>
														{action.text}
													</Button>
											}
										</span>
										{props.actions.length - 1 > index ? <>&nbsp;</> : ""}
									</>
								);
							})
						}
					</div>
				);
			}
		}
	];

	const expand_row = {
		renderer: (row: ChargebackFileUploadRecord): React.ReactElement => {

			if (row.parse_errors.length > 0) {
				const error_rows: React.ReactElement[] = [];

				for (const error_index in row.parse_errors) {
					let pdeDisplayObj: Record<string, string>;
					if(row.parse_errors[error_index].rawPde && row.filename.includes(DFR_CHARGEBACK_STRING)){
						pdeDisplayObj = getPdeDisplayObject(row.parse_errors[error_index].rawPde.split("|"), CSV_FILE_HEADERS);
					}

					const error_line = parseInt(error_index) + 1;
					error_rows.push(
						<>
							<tr key={`parse-errors-${row.chargeback_file_upload_id}-${error_index}`}>
								<td>{error_line}</td>
								<td>Line #{row.parse_errors[error_index].line}</td>
								<td>{row.parse_errors[error_index].message}</td>
							</tr>
							{(row.parse_errors[error_index].rawPde && row.filename.includes(DFR_CHARGEBACK_STRING)) &&
								<tr>
									<td colSpan={3}>
										<>
											<table style={{tableLayout: 'fixed'}}>
												<thead>
													<tr>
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

				return (
					<table className="chargebacks-upload-history-errors-table">
						<thead>
							<th>Error #</th>
							<th>Line #</th>
							<th>Error Message</th>
						</thead>
						<tbody>
							{error_rows}
						</tbody>
					</table>
				);
			} else {
				return (<em>No errors.</em>);
			}
		}
	};

	return (
		<div id={props.id} className="mt-2">
			<Container fluid={true}>

				{
					props.results && props.results.records && props.results.records.length > 0 ?
						<>
							<BootstrapTable
								keyField="chargeback_file_upload_id"
								data={ props.results.records }
								columns={ columns }
								expandRow={ expand_row }
								rowClasses="transaction-row chargeback-file-record-row"
							/>
							<TablePagination
								pagination={props.results.pagination}
								onPageChange={props.onPageChange}
							/>
						</>
						:
						<em>No results to display.</em>

				}

			</Container>
		</div>
	);

}

export default ChargebackFileUploadHistoryTable;