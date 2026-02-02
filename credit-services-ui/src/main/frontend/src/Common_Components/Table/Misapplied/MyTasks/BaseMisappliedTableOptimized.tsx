import * as React from "react";
import { mapMisappliedOptimizedToData, MisappliedOptimizedTableData, MisappliedTableData } from "./MisappliedPaymentToTableMapping";
import {BaseTable} from "../../BaseTable";
import {createColumnHelper} from "@tanstack/react-table";
import { Button} from "react-bootstrap";
import {DateDisplay} from "../../Cells/DateDisplay";
import {dateFilter} from "../../../Utilities/DateUtils";
import {MisappliedPaymentRequestOptimized} from "research";

export type BaseMisappliedTableProps = {
    misappliedTransactions: MisappliedPaymentRequestOptimized[];
    viewInfoLauncher : (transactionId: string, purged: boolean, exceptionId: string) => void;
};

const columnHelper = createColumnHelper<MisappliedOptimizedTableData>();



export function BaseMisappliedTableOptimized({misappliedTransactions,
                                    viewInfoLauncher
                                    }: BaseMisappliedTableProps): JSX.Element {

    const baseMisappliedColumns = [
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
                _columnId: keyof MisappliedTableData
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
        columnHelper.accessor("approvedBy", {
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
                        viewInfoLauncher(
                            info.row.original.transactionId,
                            info.row.original.purged,
                            info.row.original.exceptionId
                        );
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

    const tableData = misappliedTransactions.map((transaction) =>
        mapMisappliedOptimizedToData(transaction)
    );
    return (
        <BaseTable
            columns={baseMisappliedColumns}
            data={tableData}
            getRowId={(row: MisappliedOptimizedTableData): string =>
                row.transactionId
            }
        />
    );
}