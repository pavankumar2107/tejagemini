import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Refunds_UploadHistory.scss";

import { Container, Row, Col } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { toast } from "react-toastify";
import {APIResponseContainer, APIResponsePagination, Refund} from "research";
import  { RefundFileUploadHistoryTableAction } from "../Shared_Components/RefundFileUploadHistoryTable/RefundFileUploadHistoryTable";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import {
	BaseRefundUploadHistoryTable
} from "../../Common_Components/Table/Refunds/UploadHistory/BaseRefundUploadHistoryTable";

export interface RefundParseError {
	line: number;
	message: string;
}

export enum RefundFileUploadStatus {
	SUCCESS = "SUCCESS",
	PARTIAL_SUCCESS = "PARTIAL_SUCCESS",
	FAIL = "FAIL",
	PROCESSING = "PROCESSING"
}

export enum RefundFileUploadStatusIcons {
	SUCCESS = "ki-checkmark",
	PARTIAL_SUCCESS = "ki-asterisk",
	FAIL = "ki-x-alt",
	PROCESSING = "ki-more-horz"
}

export interface RefundFileUploadRecord {
	id: number;
	refund_file_upload_id: number;
	total_records_count: number;
	processed_records_count: number;
	unprocessed_records_count: number;
	unprocessed_file_download_url: string;
	failed_refunds_records_count: number;
	filename: string;
	upload_timestamp: Date;
	uploader: CreditServicesGlobals.BasicUser;
	status: RefundFileUploadStatus;
	error_details?: string;
	parse_errors: RefundParseError[];
	processed_report_available: boolean;
}

export async function getRefundFileErrors(uploadRecord: RefundFileUploadRecord): Promise<RefundParseError[]> {
	let fileErrors: RefundParseError[];
	console.debug("REFUND FILE ID: ", uploadRecord.id);
	try {
		const response = await fetch(
			`${BASE_URI}/api/refunds/files/${uploadRecord.id}/errors`
		);
		if(!response.ok){
			throw new Error("Error retrieving failed refund file records");
		}
		fileErrors = await response.json();
		return fileErrors;
	}
	catch (e) {
		console.error("Error", e);
		toast.error(
			<div className="toast-format">
				<Icon name="ki-caution-circle"/> <span>Error!</span>
				<div>Unable to get refunds file error records.</div>
			</div>
			, {
				autoClose: 5000
			}
		);
		throw e;
	}
}

function Refunds_UploadHistory(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const [state, set_state] = React.useState({
		display_results: false,
		results: {
			records: [] as RefundFileUploadRecord[],
			pagination: null as APIResponsePagination
		},
		refund_file_errors_modal_errors: [] as RefundParseError[],
		refund_file_errors_modal_show: false,
		sort_field: "",
		sort_order: ""
	});

	function get_results(page  = 1): Promise<APIResponseContainer<RefundFileUploadRecord[]>> {
		return new Promise<APIResponseContainer<RefundFileUploadRecord[]>>((resolve, reject) => {
			fetch(
				IS_DEV_MODE === "true" ?
					"/public/refunds-upload-records.json"
					:
					`${BASE_URI}/api/refunds/files?page=${page}`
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

				console.error("Unable to get refunds file upload records:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get refunds file upload records.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	function disable_unprocessed_download(refund_file_upload_record: RefundFileUploadRecord): boolean {
		if (refund_file_upload_record.unprocessed_records_count > 0) {
			return false;
		} else {
			return true;
		}
	}

	function show_unprocessed_download(refund_file_upload_record: RefundFileUploadRecord): boolean {
		if (refund_file_upload_record.unprocessed_records_count > 0) {
			return true;
		} else {
			return false;
		}
	}

	function download_unprocessed(_event: React.MouseEvent, refund_file_upload_record: RefundFileUploadRecord): void {
		if (!disable_unprocessed_download(refund_file_upload_record)) {
			window.location.href = `${BASE_URI}/api/refunds/files/${refund_file_upload_record.refund_file_upload_id}/unprocessed`;
		}
		//return <Redirect to="/test/" />;
	}

	const refund_file_upload_history_table_actions: RefundFileUploadHistoryTableAction[] = [];

	/*
	refund_file_upload_history_table_actions.push({
		name: "View-Errors",
		text: "View Errors",
		colour: "warning",
		action: show_errors
	});
	*/

	refund_file_upload_history_table_actions.push({
		name: "Download-Unprocessed",
		text: "Download Unprocessed Records",
		colour: "info",
		action: download_unprocessed,
		disabled: disable_unprocessed_download,
		show: show_unprocessed_download
	});

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Refund File Upload History</h2>
					<hr />

					<Row className="justify-content-center">
						<Col className="mt-3">
							{
								state.display_results == true ?
									(state.results.records && state.results.records.length > 0 ?
										<div id="search-results-table">
											<BaseRefundUploadHistoryTable
												refundUploads={state.results.records}
												actions={refund_file_upload_history_table_actions}
											/>
										</div>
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
export default Refunds_UploadHistory;