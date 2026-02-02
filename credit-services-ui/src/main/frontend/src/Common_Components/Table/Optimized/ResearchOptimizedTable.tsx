import * as React from "react";
import {BaseTable} from "../BaseTable";
import {OptimizedTransaction,} from "research";
import {ColumnDataCopyable} from "../Cells/ColumnDataCopyable";
import {BillingAccountNumberCell} from "../Cells/BillingAccountNumberCell";
import {SPSTransactionIDCell,} from "../Cells/SPSTransactionIDCell";
import {createColumnHelper, Row} from "@tanstack/react-table";
import {JoinBr} from "../../Utilities/ArrayUtilities/JoinBr";
import {basicMultiSelectFilter} from "../../Forms/TableFilter/MultiSelectFilterFunctions";
import {SiteConfig} from "../../SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../SiteConfig/SiteConfigProvider";
import {dateFilter} from "../../Utilities/DateUtils";
import {DateDisplay} from "../Cells/DateDisplay";
import {mapOptimizedTransactionToData, OptimizedTransactionTableData} from "./OptimizedTransactionToTableMaping";
import {OptimizedConvertTransaction} from "./OptimizedConvertTransaction";
import {TransactionStatus} from "../../../enums/research";

export type OptimizedTransactionTableProps = {
    transactions: OptimizedTransaction[];
    readonly: boolean;
    failedPending: boolean;
};

const columnHelper = createColumnHelper<OptimizedTransactionTableData>();

export const optimizedTransactionColumns = [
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
        cell: (info) => {
            if(info.row.original.timestamp){
                return <DateDisplay datetime={info.getValue()} />
            }
            else {
                return <span>N/A</span>
            }
        },
        meta: {
            filterVariant: "range-date",
            simpleHeaderName: "Date",
        },
        filterFn: (row, columnId, filterValue): boolean => {
            const epoch = row.original.timestamp ? row.original.timestamp.dateEpoch : 0;

            return dateFilter(epoch, filterValue);
        },
        sortingFn: (
            rowA,
            rowB,
            _columnId: keyof OptimizedTransactionTableData
        ): number => {
            if(rowA.original.timestamp && rowB.original.timestamp){
                return (
                    rowA.original.timestamp.timestampEpoch -
                    rowB.original.timestamp.timestampEpoch
                );
            }
            else if (!rowA.original.timestamp) {
                return 1;
            }
            else if (!rowB.original.timestamp){
                return -1;
            }
            else if (!rowA.original.timestamp && !rowB.original.timestamp){
                return 0;
            }
        },
    }),
    columnHelper.accessor("amount", {
        header: "Amount",
        cell: (info) => <span>${info.getValue().format_money()}</span>,
        meta: {
            filterVariant: "range",
            simpleHeaderName: "Amount",
        },
        size: 150,
    }),
    columnHelper.accessor("paymentDetails.name", {
        header: "Name",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            simpleHeaderName: "Name",
        },
        enableColumnFilter: false,
        enableSorting: false,
    }),
    columnHelper.accessor("paymentDetails.paymentType", {
        header: "Payment Type",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            filterVariant: "select-multi",
            simpleHeaderName: "Payment Type",
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter,
        size: 125,
    }),
    columnHelper.accessor("paymentDetails.last4", {
        header: "Last 4",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            simpleHeaderName: "Last 4",
        },
        enableColumnFilter: false,
        enableSorting: false,
    }),
    columnHelper.accessor("paymentDetails.paymentFrequency", {
        header: "Frequency",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            filterVariant: "select-multi",
            simpleHeaderName: "Frequency",
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter,
    }),
    columnHelper.accessor("status", {
        //Need to figure out how to get Status without getting payment exception information first (Regular Base Table uses TransactionStatusCell Component)
        header: "Status",
        cell: (info) => {
            return info.getValue();
        },
        enableColumnFilter: false,
        enableSorting: false,
        meta: {
            simpleHeaderName: "Status",
        },
    }),
    columnHelper.accessor("channel", {
        header: "Channel",
        cell: (info) => info.getValue(),
        meta: {
            filterVariant: "select-multi",
            simpleHeaderName: "Channel",
        },
        filterFn: basicMultiSelectFilter,
        size: 150,
        enableSorting: false,
    }),
];

const transactionColumnsWithActions = [
    ...optimizedTransactionColumns,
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

export function ResearchOptimizedTable({
                                         transactions,
                                         readonly,
                                     failedPending
                                     }: OptimizedTransactionTableProps): JSX.Element {
    const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

    const tableData = transactions.map((transaction) =>
        mapOptimizedTransactionToData(transaction, siteConfig.misapplied.enabled),
    );

    console.debug("Optimized Table Data", tableData)

    return (
        <BaseTable
            columns={ failedPending ? optimizedTransactionColumns : transactionColumnsWithActions }
            data={tableData}
            getRowId={(row: OptimizedTransactionTableData): string =>
                        row.transactionIds.spsTransactionId
                        }
            getRowCanExpand={(): boolean => true}
            renderSubComponent={({row}: {
                row: Row<OptimizedTransactionTableData>;
            }): JSX.Element => <OptimizedConvertTransaction
                transactionStatus={row.original.transaction?.status ?? TransactionStatus.COMPLETE}
                canReverseRefund={!readonly}
                spsTransId={row.original.transactionIds.spsTransactionId}
                siteConfig={siteConfig}
            />
            }
        />
    );
}

