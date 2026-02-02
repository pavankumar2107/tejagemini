import * as React from "react";
import { mapMisappliedApprovalToData, MisappliedApprovalTableData } from "../PendingApproval/MisappliedApprovalsToTableMapping";
import {BaseTable} from "../../BaseTable";
import {createColumnHelper} from "@tanstack/react-table";
import {Button} from "react-bootstrap";
import {DateDisplay} from "../../Cells/DateDisplay";
import {dateFilter} from "../../../Utilities/DateUtils";
import { MisappliedPaymentWithOriginalTransaction } from "research";

export type BaseMisappliedApprovalTableProps = {
    misappliedTransactions: MisappliedPaymentWithOriginalTransaction[];
    viewInfoLauncher : (mpTransaction: MisappliedPaymentWithOriginalTransaction) => void;
};

const columnHelper = createColumnHelper<MisappliedApprovalTableData>();

export function BaseMisappliedApprovalTable({
                                            misappliedTransactions,
                                            viewInfoLauncher
                                        }: BaseMisappliedApprovalTableProps): JSX.Element {

    const tableData = misappliedTransactions.map((transaction) =>
        mapMisappliedApprovalToData(transaction)
    );

    const baseMisappliedApprovalColumns = [
        columnHelper.accessor("transactionId", {
            header: "SPS TX ID",
            cell: (info) => <span>{info.getValue()}</span>,
            size: 150,
            meta: {
                simpleHeaderName: "SPS TX ID",
            },
            filterFn: (row, _columnId, filterValue): boolean => {
                return row.original.transactionId.startsWith((filterValue));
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
                _columnId: keyof MisappliedApprovalTableData
            ): number => {
                return (
                    rowA.original.timestamp.timestampEpoch -
                    rowB.original.timestamp.timestampEpoch
                );
            },
        }),
        columnHelper.accessor("tmsTicket", {
            header: "TMS Ticket#",
            cell: (info) => <span>{info.getValue()}</span>,
            meta: {
                simpleHeaderName: "TMS Ticket#"
            },
            filterFn: (row, _columnId, filterValue): boolean => {
                return row.original.tmsTicket.startsWith(filterValue);
            },
            enableSorting: false,
        }),
        columnHelper.accessor("totalAmount", {
            header: "Total Amount",
            cell: (info) => <span>${info.getValue().format_money()}</span>,
            meta: {
                filterVariant: "range",
                simpleHeaderName: "Total Amount"
            },
            size: 150,
        }),
        columnHelper.accessor("approvedBy.name.combined_name", {
            header: "Approved By",
            cell: (info) => <span>{info.getValue() ? info.getValue() : 'N/A'}</span>,
            meta: {
                simpleHeaderName: "Approved By"
            },
            enableSorting: false,
        }),
        columnHelper.accessor("actions", {
            header: "Actions",
            cell: (info) => {return <Button
                size="sm"
                variant="info"
                onClick={
                    ((e): void => {
                        e.stopPropagation();
                        viewInfoLauncher(info.row.original.misappliedTransaction);
                    })
                }>
                View Info
            </Button>},
            meta: {
                simpleHeaderName: "Actions"
            },
            enableSorting: false,
            enableColumnFilter: false,
        })
    ];

    return (
        <BaseTable
            columns={baseMisappliedApprovalColumns}
            data={tableData}
            getRowId={(row: MisappliedApprovalTableData): string =>
                row.transactionId
            }
        />
    );
}