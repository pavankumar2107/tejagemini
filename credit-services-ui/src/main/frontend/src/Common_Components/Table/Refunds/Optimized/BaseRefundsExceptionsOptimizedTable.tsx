import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import {BaseTable} from "../../BaseTable";
import * as React from "react";
import {createColumnHelper} from "@tanstack/react-table";
import {Badge} from "react-bootstrap";
import {ApprovalTypeColour} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {JoinBr} from "../../../Utilities/ArrayUtilities/JoinBr";
import {ColumnDataCopyable} from "../../Cells/ColumnDataCopyable";
import {BillingAccountNumberCell} from "../../Cells/BillingAccountNumberCell";
import {SPSTransactionIDCell} from "../../Cells/SPSTransactionIDCell";
import {DateDisplay} from "../../Cells/DateDisplay";
import {dateFilter} from "../../../Utilities/DateUtils";
import {basicMultiSelectFilter} from "../../../Forms/TableFilter/MultiSelectFilterFunctions";
import { RefundExceptionsStatusBadge } from "../Exceptions/RefundExceptionsStatusBadge";
import {OptimizedRefundException} from "research";
import {
    mapOptimizedRefundExceptionToData,
    OptimizedRefundExceptionTableData
} from "./OptimizedRefundExceptionsToTableMapping";
import {OptimizedRefundExceptionsStatusBadge} from "./OptimizedRefundExceptionsStatusBadge";

export type BaseRefundExceptionsOptimizedTableProps = {
    optimizedRefunds: OptimizedRefundException[];
    showAssignedTo: boolean
};

const columnHelper = createColumnHelper<OptimizedRefundExceptionTableData>();

const baseRefundExceptionsColumns = [
    columnHelper.accessor("divisionId", {
        header: "Div ID",
        cell: (info) => <JoinBr list={info.getValue()} />,
        meta: {
            filterVariant: "select-arr",
            simpleHeaderName: "Div ID",
        },
        filterFn: (row, _columnId, filterValue): boolean => {
            return row.original.divisionId.some((division) =>
                division.startsWith(filterValue)
            );
        },
        enableSorting: false,
    }),
    columnHelper.accessor("billingAccountNumbers", {
        header: () => (
            <span>
				Acct # <ColumnDataCopyable />
			</span>
        ),
        cell: (info) => (
            <BillingAccountNumberCell billingAccountNumbers={info.getValue()} />
        ),
        meta: {
            filterVariant: "select-arr",
            simpleHeaderName: "Acct #",
        },
        filterFn: (row, columnId, filterValue): boolean => {
            return row.original.billingAccountNumbers.some((accountNumber) =>
                accountNumber.startsWith(filterValue)
            );
        },
        enableSorting: false,
    }),
    columnHelper.accessor("transactionIds", {
        header: () => (
            <span>
                SPS TX ID <ColumnDataCopyable />
            </span>
        ),
        cell: (info) => <SPSTransactionIDCell transactionIdSet={info.getValue()} />,
        size: 150,
        meta: {
            filterVariant: "select-obj",
            simpleHeaderName: "SPS TX ID",
        },
        filterFn: (row, columnId, filterValue): boolean => {
            return (
                row.original.transactionIds.spsTransactionId.startsWith(filterValue) ||
                !!row.original.transactionIds.providerRefId?.startsWith(filterValue)
            );
        },
        enableSorting: false,
    }),
    columnHelper.accessor("timestamp.originalTimestamp", {
        header: "Date",
        cell: (info) => <DateDisplay datetime={info.getValue()} />,
        meta: {
            filterVariant: "range-date",
            simpleHeaderName: "Date",
        },
        filterFn: (row, columnId, filterValue): boolean => {
            const epoch = row.original.timestamp.dateEpoch;

            return dateFilter(epoch, filterValue);
        },
        sortingFn: (
            rowA,
            rowB,
            _columnId: keyof OptimizedRefundExceptionTableData
        ): number => {
            return (
                rowA.original.timestamp.timestampEpoch -
                rowB.original.timestamp.timestampEpoch
            );
        },
    }),
];

const refundColumnsWithAssignedTo = [
    ...baseRefundExceptionsColumns,
    columnHelper.accessor("assignedTo", {
        header: "Assigned To",
        cell: (info) => info.getValue(),
        meta: {
            simpleHeaderName: "Assigned To"
        },
        enableSorting: false,
        enableColumnFilter: false,
    }),
    columnHelper.accessor("transactionAmount", {
        header: "Amount",
        cell: (info) => <span>${info.getValue()}</span>,
        meta: {
            simpleHeaderName: "Transaction Amount",
        },
        size: 150,
    }),
    columnHelper.accessor("refundAmount", {
        header: "Refund Amount",
        cell: (info) => <span>{info.getValue()}</span>,
        meta: {
            simpleHeaderName: "Refund Amount"
        },
        size: 150
    }),
    columnHelper.accessor("status", {
        header: "Refund Status",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            filterVariant: "select-multi",
            simpleHeaderName: "Refund Status",
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter,
    }),
    columnHelper.accessor("actions", {
        header: "Actions",
        cell: (info) => info.getValue(),
        meta: {
            simpleHeaderName: "Actions"
        },
        enableSorting: false,
        enableColumnFilter: false,
    }),
];

const refundExceptionsColumns = [
    ...baseRefundExceptionsColumns,
    columnHelper.accessor("transactionAmount", {
        header: "Amount",
        cell: (info) => <span>${info.getValue()}</span>,
        meta: {
            simpleHeaderName: "Transaction Amount",
        },
        size: 150,
    }),
    columnHelper.accessor("refundAmount", {
        header: "Refund Amount",
        cell: (info) => <span>{info.getValue()}</span>,
        meta: {
            simpleHeaderName: "Refund Amount"
        },
        size: 150
    }),
    columnHelper.accessor("status", {
        header: "Refund Status",
        cell: (info) => {
            return <OptimizedRefundExceptionsStatusBadge optimizedRefund={info.row.original.optimizedRefund}/>
        },
        meta: {
            filterVariant: "select-multi",
            simpleHeaderName: "Refund Status",
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter,
    }),
    columnHelper.accessor("actions", {
        header: "Actions",
        cell: (info) => info.getValue(),
        meta: {
            simpleHeaderName: "Actions"
        },
        enableSorting: false,
        enableColumnFilter: false,
    }),
];

export function BaseRefundExceptionsOptimizedTable({
                                              optimizedRefunds,
                                              showAssignedTo
                                          }: BaseRefundExceptionsOptimizedTableProps): JSX.Element {

    const tableData = optimizedRefunds.map((refund) =>
        mapOptimizedRefundExceptionToData(refund, showAssignedTo)
    );
    return (
        <BaseTable
            columns={showAssignedTo? refundColumnsWithAssignedTo : refundExceptionsColumns }
            data={tableData}
            getRowId={(row: OptimizedRefundExceptionTableData): string =>
                row.transactionIds.spsTransactionId
            }
        />
    );
}
