import * as React from "react";
import { useDropzone } from "react-dropzone";
import { Link } from "react-router-dom";

import { Alert, Button, ProgressBar, Badge, NavItem } from "react-bootstrap";
import * as autosize from "autosize";

import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import Spinner from "../../../Common_Components/Shared_Page_Parts/Spinner";

//import { useAuthDataContext } from "../../../Common_Components/Authentication/AuthDataProvider";

import FormatBytes from "../../../Common_Components/Utilities/FormatBytes";

import CreditServicesGlobals from "../../../interfaces/global";

import "./Attachments.scss";
import { Refund } from "research";
import { toast } from "react-toastify";
import Properties from "../../../properties/properties";
import { Log, LogType } from "../Logs/Logs";

import { useLogsAttachmentsContext, updateAttachmentCommentOnContext, LogsAttachmentsContextType, addAttachmentsToContext } from "../LogsAttachmentsProvider";
import { useAuthDataContext } from "../../../Common_Components/Authentication/AuthDataProvider";

export const toBase64 = (file: File): Promise<string> => new Promise((resolve, reject) => {
	const reader = new FileReader();
	reader.readAsDataURL(file);
	reader.onload = (): void => resolve(reader.result as string);
	reader.onerror = (error): void => reject(error);
});

export interface AttachmentType {
	refund_request_id?: string;
	attachment_id?: string;
	filename: string;
	download_URL?: string;
	file_size: number;
	upload_timestamp: Date;
	uploader: CreditServicesGlobals.BasicUser;
	comments?: string;
}

export class Attachment {
	public attachment: AttachmentType;
	private file: File;

	constructor(attachment: AttachmentType) {
		this.attachment = attachment;
		this.attachment.upload_timestamp = new Date(this.attachment.upload_timestamp);
		this.attachment.download_URL = BASE_URI + "/api/refunds/" + attachment.refund_request_id + "/attachments/" + attachment.attachment_id;
	}

	public setFile(file: File): void {
		this.file = file;
	}

	public getFile(): File {
		return this.file;
	}
}

interface Progress {
			percentage: number;
			loaded: number;
			total: number;
}

interface AttachmentsState {
	processing_progress: Progress[];
	upload_progress: Progress[];
	upload_file: File[];
	processing_file_completed: boolean[];
	upload_file_completed: boolean[];
	attachment_upload_process_failed: boolean[];

	attachments_loaded: boolean;
	attachments_have_error: boolean;
}

function Attachments(props: {
	returnData?: boolean;
	returnDataUpdater?: (attachment: File) => void;
	
	readOnly: boolean;
	transaction_id: string;
	associated_entity_id?: string;
	refund_request_id: string;
}): JSX.Element {
	const initialState: AttachmentsState = {
		processing_progress: [] as Progress[],
		upload_progress: [] as Progress[],
		upload_file: [] as File[],
		processing_file_completed: [] as boolean[],
		upload_file_completed: [] as boolean[],
		attachment_upload_process_failed: [] as boolean[],

		attachments_loaded: false,
		attachments_have_error: false
	};
	const [state, set_state] = React.useState(initialState);

	const logsAttachmentsSharedContext: LogsAttachmentsContextType = useLogsAttachmentsContext();

	const {auth_data} = useAuthDataContext();
	const user: CreditServicesGlobals.User = auth_data.get_user;

	function addAttachment(attachment: Attachment[] | Attachment): void {
		addAttachmentsToContext(logsAttachmentsSharedContext, attachment);
	}

	React.useEffect(() => {

		if (props.returnData != true || props.associated_entity_id) {

			if (!props.refund_request_id || props.refund_request_id.is_empty()) {
				const modified_state = {...state};
				modified_state.attachments_loaded = true;
				set_state(modified_state);
				return;
			}
			
			let URL = "";
			if( IS_DEV_MODE === "true" ){
				URL = `${BASE_URI}/public/attachments.json`;
			} else {
				if (props.associated_entity_id) {
					URL = `${BASE_URI}/api/refunds/attachments/${props.associated_entity_id}`;
				} else {
					URL = `${BASE_URI}/api/refunds/${props.refund_request_id}/attachments`;
				}
			}

			fetch(
				URL
			).then(function(response) {
				if (!response.ok) {
					throw Error(response.statusText);
				}
				return response;
			}).then(function (response) {
				return response.json();
			}).then(function(data: AttachmentType[]) {
				const modified_state = {...state};

				if (data.length > 0) {
					addAttachment(data.map(el => new Attachment(el)));
				}
		
				modified_state.attachments_loaded = true;
				set_state(modified_state);

			}).catch(function(error) {
			// handle error response
				console.error("⚠ Failed to GET attachments:", error);

				const modified_state = {...state};
				modified_state.attachments_loaded = true;
				modified_state.attachments_have_error = true;
				set_state(modified_state);
			});
			
		}

	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	function expand_comments(e: React.MouseEvent<HTMLButtonElement>, index: number): void {
		//console.debug("EXPAND COMMENTS EVENT", e);
		//console.log("ECT", e.currentTarget);

		const edit_button: HTMLButtonElement = e.currentTarget;
		const save_button: HTMLButtonElement = e.currentTarget.nextSibling as HTMLButtonElement;
		const cancel_button: HTMLButtonElement = save_button.nextSibling as HTMLButtonElement;
		edit_button.classList.add("editing");
		save_button.classList.add("editing");
		cancel_button.classList.add("editing");

		const comments_element: HTMLDivElement = edit_button.parentElement.nextSibling as HTMLDivElement;
		comments_element.innerHTML = `<textarea class="edit-comments">${comments_element.innerText}</textarea>`;

		const textarea_element: HTMLTextAreaElement = comments_element.firstChild as HTMLTextAreaElement;
		textarea_element.focus();
		autosize(textarea_element);
	}

	function cancel_comments(e: React.MouseEvent<HTMLButtonElement>, index: number): void {
		const cancel_button: HTMLButtonElement = e.currentTarget;
		const edit_button: HTMLButtonElement = e.currentTarget.previousSibling as HTMLButtonElement;
		const save_button: HTMLButtonElement = edit_button.previousSibling as HTMLButtonElement;

		const comments_element: HTMLDivElement = edit_button.parentElement.nextSibling as HTMLDivElement;

		edit_button.classList.remove("editing");
		save_button.classList.remove("editing");
		cancel_button.classList.remove("editing");

		comments_element.innerHTML = logsAttachmentsSharedContext.value.attachments[index].attachment.comments;
	}

	function save_comments(e: React.MouseEvent<HTMLButtonElement>, index: number): void {
		const save_button: HTMLButtonElement = e.currentTarget;
		const edit_button: HTMLButtonElement = e.currentTarget.previousSibling as HTMLButtonElement;
		const cancel_button: HTMLButtonElement = save_button.nextSibling as HTMLButtonElement;

		const comments_element: HTMLDivElement = edit_button.parentElement.nextSibling as HTMLDivElement;
		const textarea_element: HTMLTextAreaElement = comments_element.firstChild as HTMLTextAreaElement;

		const comments = textarea_element.value.trim();

		if (props.refund_request_id) {
			fetch(BASE_URI + `/api/refunds/${props.refund_request_id}/attachments/${logsAttachmentsSharedContext.value.attachments[index].attachment.attachment_id}/comments`, {
				method: "PUT",
				headers: {"content-type": "text/plain"},
				body: comments
			}).then((response: Response) => {
				if (response.ok) {
					return response.json();
				}
				throw new Error("Non-200 Response Code");
			}).then((data: LogType) => {

				const modified_logs = [ ...logsAttachmentsSharedContext.value.logs ];
				modified_logs.push(new Log(data));

				logsAttachmentsSharedContext.set_value({
					logs: modified_logs,
					attachments: logsAttachmentsSharedContext.value.attachments
				});

				edit_button.classList.remove("editing");
				save_button.classList.remove("editing");
				cancel_button.classList.remove("editing");

				updateAttachmentCommentOnContext(logsAttachmentsSharedContext, index, comments);

				comments_element.innerHTML = comments;

			}).catch((error) => {
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to add attachment comment.</div>
					</div>
					, {
						autoClose: 2000
					}
				);
			});
		} else {
			updateAttachmentCommentOnContext(logsAttachmentsSharedContext, index, comments);

			comments_element.innerHTML = comments;

			edit_button.classList.remove("editing");
			save_button.classList.remove("editing");
			cancel_button.classList.remove("editing");
		}

	}

	function get_attachments(): JSX.Element[] {
		const attachments: JSX.Element[] = [];

		if (state.attachments_loaded == false) {
			attachments.push(<div key={1}><Spinner /></div>);
			console.debug("Attachments not yet loaded", state);
			return attachments;
		}
		
		if (state.attachments_have_error == true) {
			attachments.push(
				<div key={1}>
					<Alert variant="danger">
						An error occurred when trying to load attachments.
					</Alert>
				</div>
			);
			return attachments;
		}

		logsAttachmentsSharedContext.value.attachments.forEach(function(element, index) {
			attachments.push(
				<div key={`attachment-list-${index}`} className="attachment-listing">
					<div className="split split-left">
						<div><Link to={element.attachment.download_URL} target="_blank" download><Icon name="ki-download" colour="#007bff" /> <strong>{element.attachment.filename}</strong></Link></div>
						<div><small>{FormatBytes(element.attachment.file_size)}</small></div>
					</div>
					<div className="split split-right">
						<div className="uploaded-info uploaded-by">
							<div><Badge variant="dark">Uploaded by</Badge></div>
							<div><small>{element.attachment.uploader.name.combined_name}</small></div>
						</div>
						<div className="uploaded-info uploaded-date">
							<div><Badge variant="dark">Uploaded date</Badge></div>
							<div><small>{element.attachment.upload_timestamp.toUTCDateTimeString()}</small></div>
						</div>
					</div>
					<div>
						{
							!props.readOnly ?
								<>
									{element.attachment.comments == null || element.attachment.comments == "" ? "" : <hr />}
									<span>
										<button onClick={(e: React.MouseEvent<HTMLButtonElement>): void => { expand_comments(e, index); }} className={(element.attachment.comments == null || element.attachment.comments == "" ? "add " : "") + "comment-actions add-stroke-edit"}>{element.attachment.comments == null || element.attachment.comments == "" ? <Icon name="ki-plus" colour="#007bff" /> : <Icon name="ki-edit" colour="#007bff" />}<span className="comments-expand">&nbsp;Comments</span></button>
										<button onClick={(e: React.MouseEvent<HTMLButtonElement>): void => { save_comments(e, index); }} className={"comment-actions save"}><span className="comments-expand">Save</span></button>
										<button onClick={(e: React.MouseEvent<HTMLButtonElement>): void => { cancel_comments(e, index); }} className={"comment-actions cancel"}><span className="comments-expand">Cancel</span></button>
									</span>
								</>
								:
								""
						}
						<div className="comments">{element.attachment.comments}</div>
					</div>
				</div>
			);
		});

		if (attachments.length == 0) {
			attachments.push(
				<div key="attachment-list--1">
					<em>No attachments.</em>
				</div>
			);
		}

		return attachments;
	}

	function get_upload_file_list(): JSX.Element[] {
		const elements: JSX.Element[] = [];

		state.upload_file.forEach(function (element, index) {
			elements.push(
				<div key={`file-list-${index}`} className={(state.upload_file_completed[index] ? "completed " : "") + "upload-file-progress"}>
					<div className="upload-file-progress-description">
						<div>
							{
								state.attachment_upload_process_failed[index] == true ?
									state.processing_file_completed[index] == false ?
										<em>Processing failed.</em>
										:
										<em>Uploading failed.</em>
									:
									state.processing_file_completed[index] == false ?
										props.returnData ?
											<em>Ready...</em> :
											<em>Processing...</em>
										:
										state.upload_file_completed[index] == true ?
											<em>Upload Complete</em> :
											props.returnData ?
												<em>Pending...</em> :
												<em>Uploading...</em>

							}
						</div>
						<span><strong>{element.name}</strong></span>
					</div>
					{
						state.attachment_upload_process_failed[index] == true ?
							state.processing_file_completed[index] == true ?
								<div className="attachment-progress-failed">
									<ProgressBar
										now={100}
										label={`${state.upload_progress[index].percentage.toFixed(2)}% - ${FormatBytes(state.upload_progress[index].loaded)} of ${FormatBytes(state.upload_progress[index].total)}`}
									/>
								</div>
								:
								<div className="attachment-progress-failed">
									<ProgressBar
										now={100}
										label={`${state.processing_progress[index].percentage.toFixed(2)}% - ${FormatBytes(state.processing_progress[index].loaded)} of ${FormatBytes(state.processing_progress[index].total)}`}
									/>
								</div>
							:
							state.processing_file_completed[index] == true ?
								<div className={"uploading-progress" + (state.upload_file_completed[index] == true ? " complete" : "")}>
									<ProgressBar
										now={state.upload_progress[index].percentage}
										label={`${state.upload_progress[index].percentage.toFixed(2)}% - ${FormatBytes(state.upload_progress[index].loaded)} of ${FormatBytes(state.upload_progress[index].total)}`}
									/>
								</div>
								:
								<div className="processing-progress">
									<ProgressBar
										now={state.processing_progress[index].percentage}
										label={`${state.processing_progress[index].percentage.toFixed(2)}% - ${FormatBytes(state.processing_progress[index].loaded)} of ${FormatBytes(state.processing_progress[index].total)}`}
									/>
								</div>

					}
				</div>
			);
		});

		return elements;
	}

	// drag and drop upload start
	const onDrop = React.useCallback((acceptedFiles) => {
		acceptedFiles.forEach((file: File) => {

			// if a refund_request_id is defined, there is an existing PE that we can add the attachment directly to
			if (props.refund_request_id) {
				const modified_state = {...state};
				const file_index = modified_state.upload_file.push(file) - 1;
				const upload_progress_index = modified_state.upload_progress.push({
					percentage: 0,
					loaded: 0,
					total: 0
				}) - 1;

				const processing_progress_index = modified_state.processing_progress.push({
					percentage: 0,
					loaded: 0,
					total: 0
				}) - 1;

				const upload_completed_index = modified_state.upload_file_completed.push(false) - 1;
				const processing_completed_index = modified_state.processing_file_completed.push(false) - 1;
				const attachment_upload_process_failed_index = modified_state.attachment_upload_process_failed.push(false) - 1;
				set_state(modified_state);

				if (!props.returnData) {

					const reader = new FileReader();
			
			
					console.debug("LOADED", file, " at ", upload_progress_index);
			
					reader.onloadstart = (): void => {
						console.debug("LOAD STARTED", file);
					};

					reader.onabort = (): void => console.log("file reading was aborted");
					reader.onerror = (): void => console.log("file reading has failed");

					reader.onload = (data): void => {
					// Do whatever you want with the file contents
						const binary: string | ArrayBuffer = reader.result;

						//console.debug("FILE BINARY", binary);

						const modified_state = {...state};
						modified_state.processing_file_completed[processing_completed_index] = true;

						// this fix is because Firefox doesn't call onprogress when the file has finished, so we never get a progress = 100
						modified_state.processing_progress[processing_progress_index] = {
							percentage: 100,
							loaded: data.loaded,
							total: data.total
						};
				
						set_state(modified_state);

						const xhr = new XMLHttpRequest();

						xhr.upload.onprogress = (e): void => {
							const progress = (e.loaded / e.total) * 100;

							const modified_state = {...state};
							modified_state.upload_progress[upload_progress_index] = {
								percentage: progress,
								loaded: e.loaded,
								total: e.total
							};
							set_state(modified_state);

							//console.log("UPLOAD PROGRESS", progress);
						};

						xhr.onload = (e: never): void => {
							const modified_state = {...state};
						
							modified_state.upload_progress[upload_progress_index] = {
								percentage: 100,
								loaded: state.upload_progress[upload_progress_index].total,
								total: state.upload_progress[upload_progress_index].total
							};
					
							console.debug("ATTACHMENT RESPONSE:", e);

							if (xhr.status == 200) {

								modified_state.processing_file_completed[processing_progress_index] = true;

								delete modified_state.upload_file[file_index];
								delete modified_state.upload_progress[upload_progress_index];
								delete modified_state.upload_file_completed[upload_completed_index];
								delete modified_state.processing_progress[processing_progress_index];
								delete modified_state.processing_file_completed[processing_completed_index];
								const created_attachment: AttachmentType = JSON.parse(xhr.responseText);

								const attachment: Attachment = new Attachment({
									refund_request_id: created_attachment.refund_request_id,
									attachment_id: created_attachment.attachment_id,
									filename: created_attachment.filename,
									download_URL: Properties.base_uri + `/api/refunds/${created_attachment.refund_request_id}/attachments/${created_attachment.attachment_id}`,
									file_size: created_attachment.file_size,
									upload_timestamp: created_attachment.upload_timestamp,
									uploader: created_attachment.uploader,
									comments: ""
								});
								
								addAttachment(attachment);
								
								modified_state.attachments_have_error = false; // if there was an error when loading the files, remove it
								set_state(modified_state);

							}
						};

						xhr.onreadystatechange = function (e: Event): void {  
							if (xhr.readyState === XMLHttpRequest.DONE) {  
								if (xhr.status === 200) {

									toast.success(
										<div className="toast-format">
											<Icon name="ki-checkmark"/> <span>Success!</span>
											<div>Attachment uploaded.</div>
										</div>
										, {
											autoClose: 2000
										}
									);

								} else {

									toast.error(
										<div className="toast-format">
											<Icon name="ki-caution-circle"/> <span>Error!</span>
											<div>Unable to upload attachment: {xhr.statusText ? xhr.statusText : "Unknown error."}</div>
										</div>
										, {
											autoClose: 2000
										}
									);

									const modified_state = { ...state };
									modified_state.attachment_upload_process_failed[attachment_upload_process_failed_index] = true;
									set_state(modified_state);

								}
							}
						}; 

						xhr.open("POST", `${BASE_URI}/api/refunds/${props.refund_request_id}/attachments`, true);
						xhr.setRequestHeader("Content-Type", "application/octet-stream");
						xhr.setRequestHeader("filename", file.name);
						xhr.setRequestHeader("associatedEntityId", props.associated_entity_id);
						xhr.send(new Blob([binary]));				
					};

					reader.onprogress = function(data): void {
						if (data.lengthComputable) {                                            
							const progress = (data.loaded / data.total) * 100;

							const modified_state = {...state};
							modified_state.processing_progress[processing_progress_index] = {
								percentage: progress,
								loaded: data.loaded,
								total: data.total
							};
							set_state(modified_state);

							//console.log("PROGRESS", progress, file.name);
						}
					};

					// commence reading the actual file
					reader.readAsArrayBuffer(file);
				} else {
					props.returnDataUpdater(file);
				}
			} else {
				// if no refund_request_id is present, the refund is not yet created/submitted, so we can simply store the info on the context

				console.debug("No refund request ID is set, assuming this is the initial creation of a refund. Attachments will be stored in state");

				const attachment: Attachment = new Attachment({
					refund_request_id: null,
					attachment_id: null,
					filename: file.name,
					download_URL: null,
					file_size: file.size,
					upload_timestamp: new Date(),
					uploader: user,
					comments: ""
				});
				attachment.setFile(file);

				console.debug("Queueing attachment: ", attachment);

				addAttachment(attachment);
			}

		});

		
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [state, props, logsAttachmentsSharedContext.value]);

	const {getRootProps, getInputProps, open, isDragActive} = useDropzone({
		onDrop: onDrop,
		noDrag: props.readOnly == true,
		noClick: true,
	});

	return (
		<div className={(isDragActive ? "drag-active " : "") +"attachments"} {...getRootProps()}>
			<div className="drag-active-overlay">
				<span>Drop files here to upload...</span>
			</div>
			{
				!props.readOnly ?
					<input {...getInputProps()} />
					:
					""
			}
			<h4 className="mt-4">Attachments</h4>
			<hr />

			{
				!props.readOnly ?
					<div className="add-attachment">
						<Button onClick={open}><Icon name="ki-plus" /> Upload attachment</Button> <span><hr /> or <hr /></span> <Button className="not-a-button" variant="light"><Icon name="ki-upload" colour="#212529" /> Drag-and-drop files</Button>
					</div>
					:
					""
			}

			<div className="upload-in-progress">
				{get_upload_file_list()}
			</div>

			{
				props.returnData && !props.associated_entity_id ? // do not display attachments
					""
					:
					<>
						<br />
						<h6>Attached Files</h6>
						<div>{get_attachments()}</div>
					</>
			}
		</div>
	);
}
export default Attachments;