import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Chargebacks_UploadHistory.scss";

import { Container, Row, Col } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { toast } from "react-toastify";
import { APIResponseContainer, APIResponsePagination } from "research";
import { ChargebackFileUploadHistoryTableAction } from "../Shared_Components/ChargebackFileUploadHistoryTable/ChargebackFileUploadHistoryTable";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { ReportGenerationStatus } from "../../enums/research";
import CSV_FILE_HEADERS = CreditServicesGlobals.CSV_FILE_HEADERS;
import DFR_CHARGEBACK_STRING = CreditServicesGlobals.DFR_CHARGEBACK_STRING;
import {
	BaseChargebackUploadHistoryTable
} from "../../Common_Components/Table/Chargebacks/UploadHistory/BaseChargebackUploadHistoryTable";

export interface ChargebackParseError {
	line: number;
	message: string;
	rawPde: string;
}

export enum ChargebackFileUploadStatus {
	SUCCESS = "SUCCESS",
	PARTIAL_SUCCESS = "PARTIAL_SUCCESS",
	FAIL = "FAIL",
	PROCESSING = "PROCESSING"
}

export enum ChargebackFileUploadStatusIcons {
	SUCCESS = "ki-checkmark",
	PARTIAL_SUCCESS = "ki-asterisk",
	FAIL = "ki-x-alt",
	PROCESSING = "ki-more-horz"
}

export interface ChargebackFileUploadRecord {
	id: number;
	chargeback_file_upload_id: string;
	total_records_count: number;
	processed_records_count: number;
	unprocessed_records_count: number;
	unprocessed_file_download_url: string;
	failed_refunds_records_count: number;
	filename: string;
	upload_timestamp: Date;
	uploader: CreditServicesGlobals.BasicUser;
	status: ChargebackFileUploadStatus;
	error_details?: string;
	parse_errors: ChargebackParseError[];
	processed_report_available: boolean;
	failed_records_count: number;
}

export async function getChargebackFileErrors(uploadRecord: ChargebackFileUploadRecord): Promise<ChargebackParseError[]> {
	let fileErrors: ChargebackParseError[];
	try {
		const response = await fetch(
			`${BASE_URI}/api/chargebacks/files/${uploadRecord.id}/errors`
		);
		if(!response.ok){
			throw new Error("Error retrieving failed chargeback file records");
		}
		fileErrors = await response.json();
		return fileErrors;
	}
	catch (e) {
		console.error("Error", e);
		toast.error(
			<div className="toast-format">
				<Icon name="ki-caution-circle"/> <span>Error!</span>
				<div>Unable to get chargebacks file error records.</div>
			</div>
			, {
				autoClose: 5000
			}
		);
		throw e;
	}
}

function Chargebacks_UploadHistory(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const [state, set_state] = React.useState({
		display_results: false,
		results: {
			records: [] as ChargebackFileUploadRecord[],
			pagination: null as APIResponsePagination
		},
		chargeback_file_errors_modal_errors: [] as ChargebackParseError[],
		chargeback_file_errors_modal_show: false,
		sort_field: "",
		sort_order: ""
	});

	function get_results(page  = 1): Promise<APIResponseContainer<ChargebackFileUploadRecord[]>> {
		return new Promise<APIResponseContainer<ChargebackFileUploadRecord[]>>((resolve, reject) => {
			fetch(
				IS_DEV_MODE === "true" ?
					"/public/chargebacks-upload-records.json"
					:
					`${BASE_URI}/api/chargebacks/files`
			)
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((data) => {
					resolve(data);
				})
				.catch((error) => {
					reject(error);
				});
		});
	}

	function onSortChange(field: string, order: string): void {
		console.debug("SORT CHANGED");

		const modified_state = { ... state };
		modified_state.sort_field = field;
		modified_state.sort_order = order;
		set_state(modified_state);
	}

	function onPageChange(page: number): void {
		const modified_state = { ... state };
		modified_state.display_results = false;
		set_state(modified_state);

		get_results(page)
			.then((results) => {
				if (results) {
					const modified_state = { ...state };
					const {body, ...pagination} = results;
					modified_state.results.records = body;
					modified_state.results.pagination = pagination;
					modified_state.display_results = true;
					set_state(modified_state);
				}
			})
			.catch((error) => {
				const modified_state = { ...state };
				modified_state.results.records = [];
				modified_state.results.pagination = null;
				modified_state.display_results = true;
				set_state(modified_state);

				console.error("Unable to get chargeback files:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get chargeback files.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	}

	React.useEffect(() => {
		get_results()
			.then((results) => {
				if (results) {
					const modified_state = { ...state };
					const {body, ...pagination} = results;
					modified_state.results.records = body;
					modified_state.results.pagination = pagination;
					modified_state.display_results = true;
					set_state(modified_state);
				}
			})
			.catch((error) => {
				const modified_state = { ...state };
				modified_state.display_results = true;
				set_state(modified_state);

				console.error("Unable to get chargebacks file upload records:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get chargebacks file upload records.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	function disable_unprocessed_download(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean {
		if (chargeback_file_upload_record.unprocessed_records_count > 0) {
			return false;
		} else {
			return true;
		}
	}

	function disable_errors_download(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean {
		return chargeback_file_upload_record.failed_records_count <= 0;
	}

	function show_errors_download(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean {
		return chargeback_file_upload_record.failed_records_count > 0;
	}

	function show_unprocessed_download(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean {
		if (chargeback_file_upload_record.unprocessed_records_count > 0) {
			return true;
		} else {
			return false;
		}
	}

	function download_unprocessed(_event: React.MouseEvent, chargeback_file_upload_record: ChargebackFileUploadRecord): void {
		if (!disable_unprocessed_download(chargeback_file_upload_record)) {
			window.location.href = `${BASE_URI}/api/chargebacks/files/${chargeback_file_upload_record.chargeback_file_upload_id}/unprocessed`;
		}
		//return <Redirect to="/test/" />;
	}

	function download_errors(_event: React.MouseEvent, chargeback_file_upload_record: ChargebackFileUploadRecord): void {
		if(!disable_errors_download(chargeback_file_upload_record)) {
			//Create the objects used to create CSV file
			let rowArr: Object[] = [];
			let parseErrors: ChargebackParseError[];
			getChargebackFileErrors(chargeback_file_upload_record).then((data) => {
				data.forEach(error => {
					const rawPdeCsvValues: string[] = error.rawPde.split("|");
					let rowObj: Record<string, string> = {};
					CSV_FILE_HEADERS.forEach((header, index) => {
						rowObj[header] = rawPdeCsvValues[index];
					});
					rowArr.push(rowObj);
				});
				//Create and download the csv file
				const rawPdeArrays = rowArr.map(row => Object.values(row));
				rawPdeArrays.unshift(CSV_FILE_HEADERS);
				const csvContent = "data:text/csv;charset=utf-8," +
					rawPdeArrays.map(row => row.join(",")).join("\n");
				const encodedUri = encodeURI(csvContent);
				const link = document.createElement("a");
				link.setAttribute("href", encodedUri);
				link.setAttribute("download", chargeback_file_upload_record.filename + "- errors.csv");
				document.body.appendChild(link);
				link.click();
				link.remove();
			});
		}
	}


	function disable_processed_download(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean {
		if (chargeback_file_upload_record.processed_records_count > 0 || chargeback_file_upload_record.failed_refunds_records_count > 0) {
			return false;
		} else {
			return true;
		}
	}

	function show_processed_download(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean {
		if (
			(
				chargeback_file_upload_record.processed_records_count > 0 ||
					chargeback_file_upload_record.failed_refunds_records_count > 0
			) && chargeback_file_upload_record.processed_report_available
		) {
			return true;
		} else {
			return false;
		}
	}

	function download_processed(_event: React.MouseEvent, chargeback_file_upload_record: ChargebackFileUploadRecord): void {
		if (!disable_processed_download(chargeback_file_upload_record)) {
			window.location.href = `${BASE_URI}/api/chargebacks/files/processed?chargebackFileId=${encodeURIComponent(chargeback_file_upload_record.chargeback_file_upload_id)}&chargebackFilename=${encodeURIComponent(chargeback_file_upload_record.filename)}`;
		}
		//return <Redirect to="/test/" />;
	}

	function show_generate_processed(chargeback_file_upload_record: ChargebackFileUploadRecord): boolean {
		if (
			(
				chargeback_file_upload_record.processed_records_count > 0 ||
					chargeback_file_upload_record.failed_refunds_records_count > 0
			) && !chargeback_file_upload_record.processed_report_available
		) {
			return true;
		} else {
			return false;
		}
	}

	function generate_processed(event: React.MouseEvent, chargeback_file_upload_record: ChargebackFileUploadRecord): void {
		console.log("STARTING PROCESSED GENERATION")

		const target: HTMLElement = event.target as HTMLElement;

		if (target instanceof HTMLButtonElement) {
			target.classList.add("in-progress");
		}

		function resolve(): void {
			target.classList.remove("in-progress");
		}

		// start report generation
		fetch(`${BASE_URI}/api/chargebacks/files/processed/generate?chargebackFileId=${encodeURIComponent(chargeback_file_upload_record.chargeback_file_upload_id)}&chargebackFilename=${encodeURIComponent(chargeback_file_upload_record.filename)}`)
			.then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (response.ok) {
					return response.json();
				} else {
					throw new Error("Non-200 Response Code");
				}
			})
			.then((data: boolean) => {
				if (!data) {
					alert("Failed to begin report generation. Please report this.");
					resolve();
					return;
				}
			})
			.catch((error: Error) => {
				console.error("Unable to start chargebacks processed report generation:", error);

				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to start chargebacks processed report generation.</div>
					</div>
					, {
						autoClose: 5000
					}
				);

				resolve();
				return;
			});

		// poll for report generation
		const pollingInterval = setInterval(() => {
			fetch(`${BASE_URI}/api/chargebacks/files/processed/generate/status?chargebackFileId=${encodeURIComponent(chargeback_file_upload_record.chargeback_file_upload_id)}&chargebackFilename=${encodeURIComponent(chargeback_file_upload_record.filename)}`)
				.then((response: AbortableResponse) => {
					if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((data: ReportGenerationStatus) => {
					console.log("Polling result", data);
					if (data == ReportGenerationStatus.COMPLETED) {

						const index = state.results.records.findIndex(s => s.chargeback_file_upload_id == chargeback_file_upload_record.chargeback_file_upload_id);

						const modified_state = { ...state };
						modified_state.results.records[index] = { ...modified_state.results.records[index] };
						modified_state.results.records[index].processed_report_available = true;

						set_state(modified_state);

						//chargeback_file_upload_record.processed_report_available = true;
						clearInterval(pollingInterval);
						resolve();
					}
				})
				.catch((error: Error) => {
					console.error("Unable to poll chargebacks processed report generation:", error);
				});
		}, 500);
	}

	const chargeback_file_upload_history_table_actions: ChargebackFileUploadHistoryTableAction[] = [];

	/*
	chargeback_file_upload_history_table_actions.push({
		name: "View-Errors",
		text: "View Errors",
		colour: "warning",
		action: show_errors
	});
	*/

	chargeback_file_upload_history_table_actions.push({
		name: "Download-Unprocessed",
		text: "Download Unprocessed Records",
		colour: "info",
		action: download_unprocessed,
		disabled: disable_unprocessed_download,
		show: show_unprocessed_download
	});

	chargeback_file_upload_history_table_actions.push({
		name: "Download Errors",
		text: "Download Error Records",
		colour: "warning",
		action: download_errors,
		disabled: disable_errors_download,
		show: show_errors_download
	});

	chargeback_file_upload_history_table_actions.push({
		name: "Download-processed",
		text: "Download Processed Records",
		colour: "primary",
		action: download_processed,
		disabled: disable_processed_download,
		show: show_processed_download
	});

	chargeback_file_upload_history_table_actions.push({
		name: "Generate-processed",
		text: "Generate Processed Records",
		colour: "dark",
		action: generate_processed,
		show: show_generate_processed
	});

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Chargeback File Upload History</h2>
					<hr />

					<Row className="justify-content-center">
						<Col className="mt-3">
							{
								state.display_results == true ?
									(state.results.records && state.results.records.length > 0 ?
										<BaseChargebackUploadHistoryTable
											chargebackFileUploadRecords={state.results.records}
											actions={chargeback_file_upload_history_table_actions}
											id="search-results-table"
										/>
										: <em>No results found.</em>)
									: <div className="loader">Loading...</div>
							}
						</Col>
					</Row>

				</Container>
			</div>

		</ContentContainer>
	);
}
export default Chargebacks_UploadHistory;