import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Blacklist_UploadHistory.scss";

import { Container, Row, Col } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { toast } from "react-toastify";
import { APIResponseContainer, APIResponsePagination } from "research";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { ReportGenerationStatus } from "../../enums/research";
import { BlacklistFileUploadHistoryTable } from "../../Common_Components/Table/Blacklist/Upload_History/BlacklistFileUploadHistoryTable";

export interface BlacklistParseError {
	lineNumber: number;
	message: string;
	spsTransId: string;
}

export enum BlacklistFileUploadStatus {
	SUCCESS = "SUCCESS",
	PARTIAL_SUCCESS = "PARTIAL_SUCCESS",
	FAILED = "FAILED",
	PROCESSING = "PROCESSING"
}

export enum BlacklistFileUploadStatusIcons {
	SUCCESS = "ki-checkmark",
	PARTIAL_SUCCESS = "ki-asterisk",
	FAILED = "ki-x-alt",
	PROCESSING = "ki-more-horz"
}

export interface BlacklistFileUploadRecord {
	id: number;
	filename: string;
	uploadedAt: Date;
	uploadedBy: string;
	fileStatus: BlacklistFileUploadStatus;
	failedRecords: BlacklistParseError[];

	totalBlacklistCount: number;
	successfulBlacklistCount: number;
	failedBlacklistCount: number;
}

function Blacklists_UploadHistory(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const [state, set_state] = React.useState({
		display_results: false,
		results: {
			records: [] as BlacklistFileUploadRecord[],
			pagination: null as APIResponsePagination
		},
		blacklist_file_errors_modal_errors: [] as BlacklistParseError[],
		blacklist_file_errors_modal_show: false,
		sort_field: "",
		sort_order: ""
	});

	function get_results(page  = 1): Promise<APIResponseContainer<BlacklistFileUploadRecord[]>> {
		return new Promise<APIResponseContainer<BlacklistFileUploadRecord[]>>((resolve, reject) => {
			fetch(
				IS_DEV_MODE === "true" ?
					"/public/blacklist-upload-records.json"
					:
					`${BASE_URI}/api/blacklist/files?page=${page}`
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

				console.error("Unable to get blacklists file upload records:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get blacklists file upload records.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Blacklist File Upload History</h2>
					<hr />

					<Row className="justify-content-center">
						<Col className="mt-3">
							{
								state.display_results == true ?
									(state.results.records && state.results.records.length > 0 ?
										<BlacklistFileUploadHistoryTable
											fileRecords={state.results.records}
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
export default Blacklists_UploadHistory;