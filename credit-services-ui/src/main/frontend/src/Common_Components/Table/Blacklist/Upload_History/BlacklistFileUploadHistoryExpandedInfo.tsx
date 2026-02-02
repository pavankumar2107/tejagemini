import * as React from "react";
import "./BlacklistFileUploadHistoryTable.scss";
import {
    BlacklistFileUploadRecord,
    BlacklistParseError
} from "../../../../Blacklist_Portal/UploadHistory/Blacklist_UploadHistory";
import {toast} from "react-toastify";
import Icon from "../../../Shared_Page_Parts/Icon";

export function BlacklistFileUploadHistoryExpandedInfo({
    fileRecord,
}: { fileRecord: BlacklistFileUploadRecord }): JSX.Element {
    const [parseErrors, setParseErrors] = React.useState<BlacklistParseError[]>([]);
    const [isLoading, setIsLoading] = React.useState(true);
    const [failedToRetrieve, setFailedToRetrieve] = React.useState(false);

    async function getBlacklistFailedRecords(uploadRecord: BlacklistFileUploadRecord){
        let fileErrors: BlacklistParseError[];
        try {
            let response = await fetch(
                `${BASE_URI}/api/blacklist/files/${uploadRecord.id}/errors`
            );
            if(!response.ok){
                throw new Error("Failed to retrieve Blacklist failed records");
            }
            fileErrors = await response.json();
            setParseErrors(fileErrors);
        }
        catch (e) {
            console.error("Error", e);
            toast.error(
                <div className="toast-format">
                    <Icon name="ki-caution-circle"/> <span>Error!</span>
                    <div>Unable to get Blacklist file error records.</div>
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
        getBlacklistFailedRecords(fileRecord);
    }, []);

    if(isLoading){
        return <em>Loading Failed Records...</em>
    }
    else if(failedToRetrieve){
        return (
            <div
                className="blacklists-upload-history-errors-table"
                style={{
                    backgroundColor: "#ffdcdc"
                }}
            >
                <em>Failed to retrieve parse errors for blacklist file with ID = {fileRecord.id}</em>
            </div>
        );
    }
    else {
        if (fileRecord.failedBlacklistCount > 0) {
            const error_rows: React.ReactElement[] = [];

            for (const error_index in parseErrors) {

                const error_line = parseInt(error_index) + 1;

                error_rows.push(
                    <tr key={`parse-errors-${parseErrors}-${error_index}`}>
                        <td>{error_line}</td>
                        <td>Line #{parseErrors[error_index].lineNumber}</td>
                        <td>{parseErrors[error_index].spsTransId}</td>
                        <td>{parseErrors[error_index].message}</td>
                    </tr>
                );
            }

            return (
                <table className="blacklists-upload-history-errors-table">
                    <thead>
                    <th>Error #</th>
                    <th>Line #</th>
                    <th>SPS TransId</th>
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
