import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Returns_UploadHistory.scss";

import { Container, Row, Col } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { toast } from "react-toastify";
import { APIResponseContainer, APIResponsePagination } from "research";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { ReturnsUploadHistoryTable } from "../../Common_Components/Table/Returns/ReturnsUploadHistoryTable";

export interface ReturnParseError {
	line: number;
	message: string;
}

export enum ReturnFileUploadStatus {
	SUCCESS = "SUCCESS",
	FAIL = "FAIL",
	PROCESSING = "PROCESSING",
	PARTIAL_SUCCESS = "PARTIAL_SUCCESS",
	UNKNOWN = "UNKNOWN"
}

export enum ReturnFileUploadStatusIcons {
	SUCCESS = "ki-checkmark",
	FAIL = "ki-x-alt",
	PROCESSING = "ki-more-horz",
	PARTIAL_SUCCESS = "ki-asterisk",
	UNKNOWN = ""
}

export interface ReturnFileUploadRecord {
	id: number;
	return_file_upload_id: number;
	failed_records_count: number;
	total_records_count: number;
	processed_records_count: number;
	unprocessed_records_count: number;
	unprocessed_file_download_url: string;
	filename: string;
	upload_timestamp: Date;
	uploader: CreditServicesGlobals.BasicUser;
	status: ReturnFileUploadStatus;
	source: string;
	error_details?: string;
	parse_errors: ReturnParseError[];
}

function Returns_UploadHistory(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const [state, set_state] = React.useState({
		display_results: false,
		results: {
			records: []  as ReturnFileUploadRecord[],
			pagination: null as APIResponsePagination
		},
		return_file_errors_modal_errors: [] as ReturnParseError[],
		return_file_errors_modal_show: false,
		sort_field: "",
		sort_order: ""
	});

	function get_results(page  = 1): Promise<APIResponseContainer<ReturnFileUploadRecord[]>> {
		return new Promise<APIResponseContainer<ReturnFileUploadRecord[]>>((resolve, reject) => {
			fetch(
				IS_DEV_MODE === "true" ?
					"/public/returns-upload-records.json"
					:
					`${BASE_URI}/api/returns/files?page=${page}`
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
					modified_state.results.records.forEach( (record) => {
						if( !record.status ){
							record.status = ReturnFileUploadStatus.UNKNOWN;
						}
					});

					modified_state.results.pagination = pagination;
					modified_state.display_results = true;
					set_state(modified_state);
				}
			})
			.catch((error) => {
				const modified_state = { ...state };
				modified_state.display_results = true;
				set_state(modified_state);

				console.error("Unable to get returns file upload records:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get return file upload records.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	function download_unprocessed(return_file_upload_record: ReturnFileUploadRecord): void {
		window.location.href = `${BASE_URI}/api/returns/files/${encodeURIComponent(return_file_upload_record.id)}/unprocessed`;
	}

	return (
		<>
			<ContentContainer>

				<div className="well">
					<Container fluid={true}>
						<h2>Return File Upload History</h2>
						<hr />

						<Row className="justify-content-center">
							<Col className="mt-3">
								{
									state.display_results == true ?
										(state.results && state.results.records && state.results.records.length > 0 ?
											<ReturnsUploadHistoryTable
												fileHistory={state.results.records}
												downloadPendingRecordsHandler={download_unprocessed}
											/>
											: <em>No results found.</em>)
										: <div className="loader">Loading...</div>
								}
							</Col>
						</Row>

					</Container>
				</div>

			</ContentContainer>
		</>
	);
}
export default Returns_UploadHistory;