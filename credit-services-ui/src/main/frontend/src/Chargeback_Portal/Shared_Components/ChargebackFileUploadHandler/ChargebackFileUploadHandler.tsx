import * as React from "react";
import { useDropzone } from "react-dropzone";

import { Button, ProgressBar } from "react-bootstrap";

import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";

import FormatBytes from "../../../Common_Components/Utilities/FormatBytes";

import "./ChargebackFileUploadHandler.scss";
import { Link } from "react-router-dom";
import { ChargebacksUploadState } from "../../Upload/Chargebacks_Upload";
import { toast } from "react-toastify";
import { APIResponseStatus } from "research";

interface Progress {
			percentage: number;
			loaded: number;
			total: number;
}

interface ChargebackFileUploadHandlerProps {
	uploader_state: ChargebacksUploadState;
	uploader_set_state: React.Dispatch<React.SetStateAction<{}>>;
}

function ChargebackFileUploadHandler(props: ChargebackFileUploadHandlerProps): JSX.Element {
	const [state, set_state] = React.useState({
		processing_progress: [] as Progress[],
		upload_progress: [] as Progress[],
		upload_file: [] as File[],
		processing_file_completed: [] as boolean[],
		upload_file_completed: [] as boolean[],
		chargeback_file_upload_process_failed: [] as boolean[],
		
		attachments_loaded: false,
		attachments_have_error: false
	});

	function get_upload_file_list(): JSX.Element[] {
		const elements: JSX.Element[] = [];

		state.upload_file.forEach(function (element, index) {
			elements.push(
				<div key={`file-list-${index}`} className="upload-file-progress">
					<div className="upload-file-progress-description">
						<div>
							{
								state.chargeback_file_upload_process_failed[index] == true ?
									state.processing_file_completed[index] == false ?
										<em>Processing failed.</em>
										:
										<em>Uploading failed.</em>
									:
									state.processing_file_completed[index] == false ?
										state.processing_progress[index].percentage < 100 ? <em>Processing...</em> : <em>Processing Complete</em>
										:
										state.upload_progress[index].percentage < 100 ? <em>Uploading...</em> : <><em>Upload Complete</em> — <span><span><Link to="upload-history"><Button variant="dark" size="sm">View Results</Button></Link></span></span></>
							}
						</div>
						<span><strong>{element.name}</strong></span>
					</div>
					{
						state.chargeback_file_upload_process_failed[index] == true ?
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
								<div className="uploading-progress">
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

			const file_extension = file.name.split(".").pop();
			if (file_extension != "csv") {
				alert("Please ensure the file is a .csv file! It looks like this file was a ." + file_extension + " file.");
				return;
			}

			const reader = new FileReader();
			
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
			const chargeback_file_upload_process_failed_index = modified_state.chargeback_file_upload_process_failed.push(false) - 1;
			set_state(modified_state);
			
			console.debug("LOADED", file, " at ", upload_progress_index);
			
			reader.onloadstart = (): void => {
				console.debug("LOAD STARTED", file);
			};

			reader.onabort = (): void => console.log("file reading was aborted");
			reader.onerror = (): void => console.log("file reading has failed");

			reader.onload = (data): void => {
			// Do whatever you want with the file contents
				const binary: string | ArrayBuffer = reader.result;
				console.log("FILE BINARY", binary);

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
				xhr.onload = (e): void => {
					if (xhr.status == 200) {
						const modified_state = {...state};

						modified_state.processing_file_completed[processing_progress_index] = true;
						
						modified_state.upload_progress[upload_progress_index] = {
							percentage: 100,
							loaded: state.upload_progress[upload_progress_index].total,
							total: state.upload_progress[upload_progress_index].total
						};

						// TODO: properly populate the attachment
						// TODO: this isn't really an attachment, we're talking chargebacks here

						set_state(modified_state);
					}
				};

				xhr.onreadystatechange = function (e: Event): void {  
					if (xhr.readyState === XMLHttpRequest.DONE) {  
						if (xhr.status === 200) {

							const response: APIResponseStatus = JSON.parse(xhr.responseText);

							if (response.success == true) {
								toast.success(
									<div className="toast-format">
										<Icon name="ki-checkmark"/> <span>Success!</span>
										<div>Chargeback File uploaded.</div>
									</div>
									, {
										autoClose: 2000
									}
								);
							} else {
								const modified_state = { ...state };
								modified_state.chargeback_file_upload_process_failed[chargeback_file_upload_process_failed_index] = true;
								set_state(modified_state);

								toast.error(
									<div className="toast-format">
										<Icon name="ki-caution-circle"/> <span>Error!</span>
										<div>Unable to upload Chargeback File: {response.errorMessage || "due to an unknown reason."}</div>
									</div>
									, {
										autoClose: 10000
									}
								);
							}

						} else {

							toast.error(
								<div className="toast-format">
									<Icon name="ki-caution-circle"/> <span>Error!</span>
									<div>Unable to upload Chargeback File: {xhr.statusText ? xhr.statusText : "Unknown error."}</div>
								</div>
								, {
									autoClose: 2000
								}
							);

							const modified_state = { ...state };
							modified_state.chargeback_file_upload_process_failed[chargeback_file_upload_process_failed_index] = true;
							set_state(modified_state);

						}
					}
				}; 

				xhr.open("POST", BASE_URI + "/api/chargebacks/ingest", true);
				xhr.setRequestHeader("Content-Type", "text/csv; charset=utf-8");
				xhr.setRequestHeader("filename", file.name);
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

					//console.log("PROGRESS", progress, file.name, modified_state);
				}
			};

			// commence reading the actual file
			reader.readAsArrayBuffer(file);
		});
		
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [state]);

	const {getRootProps, getInputProps, open, isDragActive} = useDropzone({
		onDrop: onDrop,
		noClick: true
	});

	return (
		<div className={(isDragActive ? "drag-active " : "") +"attachments chargebacks"} {...getRootProps()}>
			<div className="drag-active-overlay">
				<span>Drop files here to upload...</span>
			</div>
			<input {...getInputProps()} />

			<h6 className="centred returns-upload-section">Upload <strong>Chargeback</strong> File</h6>

			<div className="d-flex justify-content-center align-items-center mt-3 chargeback-upload-buttons">
				<Button onClick={open} className="mr-3"><Icon name="ki-plus" /> Upload Chargeback File</Button> 
				<span className="d-flex justify-content-center align-items-center">&nbsp;&nbsp;<hr />&nbsp;&nbsp;or&nbsp;&nbsp;<hr />&nbsp;&nbsp;</span> 
				<Button className="not-a-button ml-3" variant="light"><Icon name="ki-upload" colour="#212529" /> Drag-and-drop files</Button>
			</div>

			<div className="chargeback upload-in-progress">
				{get_upload_file_list()}
			</div>

		</div>
	);
}
export default ChargebackFileUploadHandler;