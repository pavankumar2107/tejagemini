import * as React from "react";

import { Attachment } from "./Attachments/Attachments";
import { Log } from "./Logs/Logs";


export interface LogsAttachments {
    logs: Log[];
    attachments: Attachment[];
}

export interface LogsAttachmentsContextType {
    value: LogsAttachments;
    set_value: React.Dispatch<React.SetStateAction<LogsAttachments>>;
}

export const LogsAttachmentsContext = React.createContext<LogsAttachmentsContextType>(null);
export const useLogsAttachmentsContext = (): LogsAttachmentsContextType => React.useContext(LogsAttachmentsContext);

export function addLogToContext(logsAttachmentsSharedContext: LogsAttachmentsContextType, log: Log[] | Log): void {
	logsAttachmentsSharedContext.set_value({
		logs: logsAttachmentsSharedContext.value.logs.concat(log),
		attachments: logsAttachmentsSharedContext.value.attachments
	});
}

export function addAttachmentsToContext(logsAttachmentsSharedContext: LogsAttachmentsContextType, attachments: Attachment[] | Attachment): void {
	logsAttachmentsSharedContext.set_value({
		logs: logsAttachmentsSharedContext.value.logs,
		attachments: logsAttachmentsSharedContext.value.attachments.concat(attachments)
	});
}

export function updateAttachmentCommentOnContext(logsAttachmentsSharedContext: LogsAttachmentsContextType, index: number, comment: string): void {
	const modifiedAttachments = [ ...logsAttachmentsSharedContext.value.attachments ];
	modifiedAttachments[index].attachment.comments = comment;

	logsAttachmentsSharedContext.set_value({ 
		logs: logsAttachmentsSharedContext.value.logs,
		attachments: modifiedAttachments
	});
}

function LogsAttachmentsProvider(props: {
	children: React.ReactElement;
	onChangeCallback?: (value: LogsAttachments) => void;
}): JSX.Element {
	const logs_attachments: LogsAttachments = {
		logs: [],
		attachments: []
	};

	const [state, set_state] = React.useState<LogsAttachments>(logs_attachments);

	React.useEffect(() => {
		props.onChangeCallback && props.onChangeCallback(state);
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [state]);
    

	console.debug("Current logs/attachments:", state);

	return (
		<LogsAttachmentsContext.Provider value={{ value: state, set_value: set_state}}>
			{props.children}
		</LogsAttachmentsContext.Provider>
	);
}

export default LogsAttachmentsProvider;