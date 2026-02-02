import * as React from "react"
import { BlacklistFileUploadRecord, BlacklistFileUploadStatusIcons } from "../../../../Blacklist_Portal/UploadHistory/Blacklist_UploadHistory";
import { createColumnHelper, Row } from "@tanstack/react-table";
import { blacklistFileUploadRecordTableData, mapFileUploadRecordToTableData } from "./BlacklistFileUploadRecordToTableMapping";
import { Badge } from "react-bootstrap";
import "./BlacklistFileUploadHistoryTable.scss";
import Icon from "../../../Shared_Page_Parts/Icon";
import { BaseTable } from "../../BaseTable";
import { BlacklistFileUploadHistoryExpandedInfo } from "./BlacklistFileUploadHistoryExpandedInfo";
import { basicMultiSelectFilter } from "../../../../Common_Components/Forms/TableFilter/MultiSelectFilterFunctions";


export type BlacklistFileUploadHistoryTableProps = {
    records: BlacklistFileUploadRecord[];
}

const columnHelper = createColumnHelper<blacklistFileUploadRecordTableData>();

export const blacklistUploadHistoryColumn = [
    columnHelper.accessor("filename", {
        header: "File",
        cell: (info) => {
            return (
                <pre className="mb-0 pre-wrap force-word-break">
                    {info.getValue()}
                </pre>
            );
        },
        meta: {
            simpleHeaderName: "File"
        },
        enableSorting: false,
        enableColumnFilter: false
    }),
    columnHelper.accessor("fileStatus", {
        header: "Status",
        cell: (info) => {
            return (
                <div className="blacklist-file-success-failure-record">
                    <Badge className={`w-100 record-${info.getValue() && info.getValue().toLowerCase()}`} variant="secondary">
                        {
                            info.getValue() ?
                                <>
                                    <Icon
                                        name={BlacklistFileUploadStatusIcons[info.getValue()]}
                                    />
                                    &nbsp;
                                </>
                                :
                                ""
                        }
                        <span>{info.getValue() ? info.getValue() : "UNKNOWN"}</span>
                    </Badge>
                </div>
            );
        },
        meta: {
            filterVariant: "select-multi",
            simpleHeaderName: "Status"
        },
        filterFn: basicMultiSelectFilter,
        enableSorting: false

    }),
    columnHelper.accessor("recordProcessedCount", {
        header: "Blacklist Records",
        cell: (info) => {
            return (
                <pre className="mb-0">
                    TOTAL:		{info.getValue().totalProcessed}<br />
                    PROCESSED:	{info.getValue().success}<br />
                    FAILED:		{info.getValue().failed}
                </pre>
            )
        },
        meta: {
            simpleHeaderName: "Blacklist Records"
        },
        enableSorting: false,
        enableColumnFilter: false
    }),
    columnHelper.accessor("uploadDetails", {
        header: "Uploader & Timestamp",
        cell: (info) => {
            return (
                <div className="blacklists-records-uploader">
                    <Badge className="w-100" variant="secondary">{info.getValue().uploadedBy}</Badge>
                    <Badge className="w-100" variant="dark">{new Date(info.getValue().uploadedTime).toUTCDateTimeString()}</Badge>
                </div>
            )
        },
        meta: {
            simpleHeaderName: "Uploader & Timestamp"
        },
        sortingFn: (
            rowA,
            rowB,
            _columnId: keyof blacklistFileUploadRecordTableData,
        ): number => {
            return new Date(rowA.original.uploadDetails.uploadedTime).getTime() - new Date(rowB.original.uploadDetails.uploadedTime).getTime();
        },
        enableColumnFilter: false,

    }),
    columnHelper.accessor("uploadRecord", {
        header: "Actions",
        cell: (info) =>{
            return null;
        },
        meta: {
            simpleHeaderName: "Actions"
        },
        enableSorting: false,
        enableColumnFilter: false
    }),

];

export function BlacklistFileUploadHistoryTable({
    fileRecords
}: { fileRecords: BlacklistFileUploadRecord[] }): JSX.Element {

    const tableData = fileRecords.map((uploadedFileRecord) => mapFileUploadRecordToTableData(uploadedFileRecord));
    return (
        <BaseTable
            columns={blacklistUploadHistoryColumn}
            data={tableData}
            getRowId={(row: blacklistFileUploadRecordTableData): string => row.filename}
            getRowCanExpand={(): boolean => true}
            id="search-results-table"
            renderSubComponent={({
                row
            }: {
                row: Row<blacklistFileUploadRecordTableData>;
            }): JSX.Element => (
                row.original.uploadRecord.failedBlacklistCount > 0 ?
                <BlacklistFileUploadHistoryExpandedInfo
                    fileRecord={row.original.uploadRecord}
                /> :
                <em>No errors.</em>
            )}
        />
    );
}
