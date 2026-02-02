import {ReturnFileUploadRecord, ReturnParseError} from "../../../Returns_Portal/UploadHistory/Returns_UploadHistory";
import * as React from "react";
import {toast} from "react-toastify";
import Icon from "../../Shared_Page_Parts/Icon";



export function ReturnsUploadHistoryExpandedInfo({row}: {row: ReturnFileUploadRecord}): JSX.Element {
	const [parseErrors, setParseErrors] = React.useState<ReturnParseError[]>([]);
	const [isLoading, setIsLoading] = React.useState(true);
	const [failedToRetrieve, setFailedToRetrieve] = React.useState(false);

	async function getReturnFailedRecords(uploadRecord: ReturnFileUploadRecord){
		let fileErrors: ReturnParseError[];
		try {
			let response = await fetch(
				`${BASE_URI}/api/returns/files/${uploadRecord.id}/errors`
			);
			if(!response.ok){
				throw new Error("Failed to retrieve Return failed records");
			}
			fileErrors = await response.json();
			setParseErrors(fileErrors);
		}
		catch (e) {
			console.error("Error", e);
			toast.error(
				<div className="toast-format">
					<Icon name="ki-caution-circle"/> <span>Error!</span>
					<div>Unable to get Return file error records.</div>
				</div>
				, {
					autoClose: 5000
				}
			);
			setFailedToRetrieve(true);
		}
		finally {
			setIsLoading(false);
		}
	}

	React.useEffect(() => {
		getReturnFailedRecords(row);
	}, []);

	if(isLoading){
		return <em>Loading Failed Records...</em>
	}
	else if(failedToRetrieve){
		return (
			<div
				className="return-upload-history-errors-table"
				style={{
					backgroundColor: "#ffdcdc"
				}}
			>
				<em>Failed to retrieve parse errors for return file with ID = {row.id}</em>
			</div>
		);
	}
	else {
		if (row.failed_records_count > 0) {
			const error_rows: React.ReactElement[] = [];

			for (const error_index in parseErrors) {

				const error_line = parseInt(error_index) + 1;

				error_rows.push(
					<tr key={`parse-errors-${row.return_file_upload_id}-${error_index}`}>
						<td>{error_line}</td>
						<td>Line #{parseErrors[error_index].line}</td>
						<td>{parseErrors[error_index].message}</td>
					</tr>
				);
			}

			return (
				<table className="return-upload-history-errors-table">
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
}