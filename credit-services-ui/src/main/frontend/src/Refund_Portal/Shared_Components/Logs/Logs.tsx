import * as React from "react";

import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import Spinner from "../../../Common_Components/Shared_Page_Parts/Spinner";

import { useAuthDataContext } from "../../../Common_Components/Authentication/AuthDataProvider";

import { Alert, Button } from "react-bootstrap";

import * as autosize from "autosize";
import { toast } from "react-toastify";

import CreditServicesGlobals from "../../../interfaces/global";

import "./Logs.scss";
import { Refund } from "research";

import { useLogsAttachmentsContext, LogsAttachmentsContextType, addLogToContext } from "../LogsAttachmentsProvider";
import { AbortableResponse } from "../../../Common_Components/Components/Interceptor";

enum LogTypeEnum {
    NOTE = "NOTE",
    STATUS_CHANGE = "STATUS_CHANGE",
    APPROVAL_REJECTION = "APPROVAL_REJECTION"
}
export interface LogType {
	requestLogId?: string;
	refundRequestId?: string;
	user?: CreditServicesGlobals.BasicUser;
	type: LogTypeEnum;
	notes: string;
	timestamp?: Date;
}

export class Log {
	public log: LogType;

	constructor(log: LogType) {
		this.log = log;
		this.log.timestamp = new Date(this.log.timestamp);
	}
}

function Logs(props: {
	returnData?: boolean;

	readOnly: boolean;
	transaction_id: string;
	refund_request_id?: string;
}): JSX.Element {
	const initial_state = {
		logs_loaded: false,
		logs_have_error: false,
		logs_writing_to_server: false,
		logs_write_error: "",
		adding_log_entry: false
	};
	const [state, set_state] = React.useState(initial_state);

	const logsAttachmentsSharedContext: LogsAttachmentsContextType = useLogsAttachmentsContext();

	const {auth_data} = useAuthDataContext();
	const user: CreditServicesGlobals.User = auth_data.get_user;

	function addLog(log: Log): void {
		const modified_state = { ...state };
		modified_state.adding_log_entry = false;
		modified_state.logs_writing_to_server = false;

		set_state(modified_state);

		addLogToContext(logsAttachmentsSharedContext, log);
	}

	React.useEffect(() => {

		console.debug("First load of logs", props);

		if (!props.refund_request_id || props.refund_request_id.is_empty()) {
			const modified_state = {...state};
			modified_state.logs_loaded = true;
			set_state(modified_state);
			return;
		}

		let URL: string;

		if( IS_DEV_MODE === "true" ){
			URL = `${BASE_URI}/public/logs.json`;
		}else{
			URL = `${BASE_URI}/api/refunds/${props.refund_request_id}/logs`;
		}

		fetch(
			URL
		).then((response: AbortableResponse) => {
			if (response.abort) {
				// abort (we don't have to do anything because it will resolve a promise with value undefined)
			} else if (response.ok) {
				return response.json();
			} else {
				throw new Error("Non-200 Response Code");
			}
		}).then(
			// handle success response
			(data: LogType[]) => {
				const modified_state = {...state};
				modified_state.logs_loaded = true;

				if (data.length > 0) {
					addLogToContext(logsAttachmentsSharedContext, data.map(l => new Log(l)));
				}

				set_state(modified_state);
			}
		).catch(function(error) {
			// handle error response
			console.error("⚠ Failed to GET log entries:", error);

			const modified_state = {...state};
			modified_state.logs_loaded = true;
			modified_state.logs_have_error = true;
			set_state(modified_state);
		});

	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	function do_log(log: LogType): void {

		// if a refund_request_id is defined, there is an existing PE that we can add the log entry directly to
		if (props.refund_request_id) {
			fetch(`${BASE_URI}/api/refunds/${props.refund_request_id}/logs`, {
				method: "POST",
				headers: {"content-type": "application/json"},
				body: JSON.stringify(log)
			}).then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (response.ok) {
					return response.json();
				} else {
					throw new Error("Non-200 Response Code");
				}
			}).then(function(response: LogType) {
				addLog(new Log(response));
			}).catch(function(error) {
				// handle error response
				console.error("Failed to POST log entry:", error);

				const modified_state = { ...state };
				modified_state.logs_writing_to_server = false;
				modified_state.logs_write_error = "An error occurred when trying to add your log entry. Please try again later.";
				set_state(modified_state);
			});
		} else {
			// if no refund_request_id is present, the refund is not yet created/submitted, so we can simply store the info on the context
			addLog(new Log(log));
		}
	}

	function get_logs(): JSX.Element[] {
		const logs: JSX.Element[] = [];

		if (state.logs_loaded == false) {
			logs.push(<div key={1}><Spinner /></div>);
			return logs;
		}
		
		if (state.logs_have_error == true) {
			logs.push(
				<div key={1}>
					<Alert variant="danger">
						An error occurred when trying to load logs.
					</Alert>
				</div>
			);
			return logs;
		}

		logsAttachmentsSharedContext.value.logs.forEach(function (element, index) {
			logs.push(
				<div key={index+1} className="well mb-1 log-item">
					<div className="split-container">
						<span className="split split-left">{element.log.timestamp.toUTCDateTimeString()}</span>
						<span className="split split-right">{
							element.log.user && element.log.user.name.combined_name || <em>System Action</em>
						}</span>
					</div>
					<hr className="log-hr" />
					<div>
						<pre className="pre-wrap">{element.log.notes}</pre>
					</div>
				</div>
			);
		});

		if (logs.length == 0) {
			logs.push(<div key={1}><em>No logs to display.</em></div>);
			return logs;
		}

		return logs.reverse();
	}

	function add_new_log_entry(): void {
		const input: HTMLTextAreaElement = document.getElementById("add-log-entry") as HTMLTextAreaElement;
		input.value = "";

		const modified_state = {...state};
		modified_state.adding_log_entry = true;
		set_state(modified_state);

		autosize(document.getElementById("add-log-entry"));
		document.getElementById("add-log-entry").focus();
	}

	function save_new_log_entry(): void {
		const input: HTMLTextAreaElement = document.getElementById("add-log-entry") as HTMLTextAreaElement;
		
		const modified_state = {...state};
		
		if (input.value.length > 0) {

			const log: LogType = {
				notes: input.value,
				type: LogTypeEnum.NOTE
			};

			modified_state.logs_writing_to_server = true;
			set_state(modified_state);

			do_log(log);
		} else {
			modified_state.adding_log_entry = false;
			set_state(modified_state);
		}
	}

	function cancel_new_log_entry(): void {
		const input: HTMLTextAreaElement = document.getElementById("add-log-entry") as HTMLTextAreaElement;

		const modified_state = {...state};
		modified_state.adding_log_entry = false;
		set_state(modified_state);

		input.value = "";
	}

	function get_action_buttons(): JSX.Element {
		if (state.logs_writing_to_server) {
			return <Spinner />;
		} else {
			return (
				<>
					{state.logs_write_error.length > 0 ? <Alert variant="danger" className="mb-1 mt-1">{state.logs_write_error}</Alert> : ""}
					<Button onClick={save_new_log_entry}>Save</Button>
					<Button onClick={cancel_new_log_entry} variant="secondary" className="ml-2">Cancel</Button>
				</>
			);
		}
	}

	function new_log_entry(): JSX.Element {
		return (
			<div key={0} className={"well mb-1 log-item " + (state.adding_log_entry ? "show" : "hide")}>
				<div className="split-container">
					<span className="split split-left">{new Date().toUTCDateTimeString()}</span>
					<span className="split split-right">{user.name.combined_name}</span>
				</div>
				<hr className="log-hr" />
				<div>
					<textarea id="add-log-entry"></textarea>
					<div id="add-log-entry-action-buttons">
						{get_action_buttons()}
					</div>
				</div>
			</div>
		);
	}

	return (
		<div className={"logs"}>
			{
				!props.readOnly && !props.returnData ?
					<>
						<Button className="mb-2 mt-4" onClick={add_new_log_entry}><Icon name="ki-plus" /> Add custom log entry</Button>
						<>{new_log_entry()}</>
					</>
					:
					""
			}

			{get_logs()}
		</div>
	);
}
export default Logs;