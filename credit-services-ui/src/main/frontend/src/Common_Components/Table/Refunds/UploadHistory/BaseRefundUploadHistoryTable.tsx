import {RefundFileUploadRecord} from "../../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
import {
    RefundFileUploadHistoryTableAction
} from "../../../../Refund_Portal/Shared_Components/RefundFileUploadHistoryTable/RefundFileUploadHistoryTable";
import {createColumnHelper, Row} from "@tanstack/react-table";
import {mapRefundUploadToTableData, RefundUploadTableData} from "./RefundUploadToTableMapping";
import * as React from "react";
import {basicMultiSelectFilter} from "../../../Forms/TableFilter/MultiSelectFilterFunctions";
import {BaseTable} from "../../BaseTable";
import { RefundUploadStatusBadge } from "./RefundUploadStatusBadge";
import {UploadHistoryFailedRecords} from "../../Chargebacks/UploadHistoryFailedRecords";

export type BaseRefundUploadHistoryTableProps = {
    refundUploads: RefundFileUploadRecord[],
    actions: RefundFileUploadHistoryTableAction[]
}

const columnHelper = createColumnHelper<RefundUploadTableData>();

function expand_row(row:| RefundFileUploadRecord): JSX.Element {
    return <UploadHistoryFailedRecords row={row} fileType={"refund"} />
}

const columns = [
    columnHelper.accessor("fileName", {
       header: "File Name",
       cell: (info) => {
           return (
               <pre className="mb-0 pre-wrap force-word-break">
                   {info.getValue()}
               </pre>
           );
       },
       meta: {
           simpleHeaderName: "File Name"
       },
       enableSorting: false,
       enableColumnFilter: false
    }),
    columnHelper.accessor("status", {
        header: "Status",
        cell: (info) => {
            return <RefundUploadStatusBadge record={info.row.original.uploadRecord}/>
        },
        meta: {
            simpleHeaderName: "Status",
            filterVariant: "select-multi"
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter
    }),
    columnHelper.accessor("refundRecords", {
        header: "Refund Records",
        cell: (info) => info.getValue(),
        meta: {
            simpleHeaderName: "Refund Records"
        },
        enableSorting: false,
        enableColumnFilter: false
    }),
    columnHelper.accessor("uploaderAndTimestamp", {
        header: "Uploader and Timestamp",
        cell: (info) => info.getValue(),
        meta: {
            simpleHeaderName: "Uploader and Timestamp"
        },
        enableSorting: false,
        enableColumnFilter: false
    }),
    columnHelper.accessor("actions", {
        header: "Actions",
        cell: (info) => info.getValue(),
        meta: {
            simpleHeaderName: "Actions"
        },
        enableSorting: false,
        enableColumnFilter: false
    })
];

export function BaseRefundUploadHistoryTable({refundUploads,
                                             actions}: BaseRefundUploadHistoryTableProps){
    const tableData = refundUploads.map((record => mapRefundUploadToTableData(record, actions)));
    return (
        <BaseTable
            columns={columns}
            data={tableData}
            getRowId={(row): string => row.uploadRecord.refund_file_upload_id.toString()}
            getRowCanExpand={(): boolean => true}
            renderSubComponent={({row}: {
                row: Row<RefundUploadTableData>;
            }): JSX.Element =>
                row.original.uploadRecord.failed_refunds_records_count > 0 ?
                    expand_row(row.original.uploadRecord) :
                    <em>No errors.</em>
            }
        />
    );
}