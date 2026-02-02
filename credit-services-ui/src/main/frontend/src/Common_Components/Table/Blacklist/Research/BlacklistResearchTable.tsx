import * as React from "react";
import { createColumnHelper, Row } from "@tanstack/react-table";
import { BlacklistedPaymentMethod } from "research";
import { basicMultiSelectFilter } from "../../../Forms/TableFilter/MultiSelectFilterFunctions";
import { info } from "console";
import { DateDisplay } from "../../Cells/DateDisplay";
import { dateFilter } from "../../../Utilities/DateUtils";
import { ColumnDataCopyable } from "../../Cells/ColumnDataCopyable";
import { CopyableText } from "../../../Utilities/CopyableText";
import { BlacklistPaymentMethodTableData, mapPaymentMethodToData } from "./BlacklistPaymentMethodToTableMapping";
import { BaseTable } from "../../BaseTable";
import { BlacklistedPaymentMethodType } from "../../../../enums/research";
import { BlacklistResearchExpandedInfo } from "./BlacklistResearchExpandedInfo";


export type BlacklistedPaymentMethodTableProps = {
    blacklistPaymentMethods: BlacklistedPaymentMethod[];
    blacklist_type: BlacklistedPaymentMethodType;
}

const columnHelper = createColumnHelper<BlacklistPaymentMethodTableData>();

export const blacklistPaymentMethodColumn = [
    columnHelper.accessor("blacklistStatus", {
        header: "Status",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            filterVariant: "Select-multi",
            simpleHeaderName: "Status"
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter,
    }),
    columnHelper.accessor("creationEventType", {
        header: "Creation Type",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            filterVariant: "Select-multi",
            simpleHeaderName: "Creation Type"
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter
    }),
    columnHelper.accessor("createdBy", {
        header: "Created By",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            filterVariant: "Select-multi",
            simpleHeaderName: "Created By"
        },
        enableSorting: false,
        filterFn: basicMultiSelectFilter
    }),
    columnHelper.accessor("createdTimestampDetails.originalTimestamp", {
        header: "Created Date",
        cell: (info) => <DateDisplay datetime={info.getValue()} />,
        meta: {
            filterVariant: "range-date",
            simpleHeaderName: "Created Date"
        },
        filterFn: (row, columnId, filterValue): boolean => {
            const epoch = row.original.createdTimestampDetails.dateEpoch
            return dateFilter(epoch, filterValue);
        }
    }),
    columnHelper.accessor("spectrumCoreDivisionId", {
        header: "Spectrum Div Id",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            simpleHeaderName: "Spectrum Div Id"
        },
        enableSorting: false,
    }),
    columnHelper.accessor("billingAccountNumber", {
        header: () => {
            return <span> Billing Account Number <ColumnDataCopyable /> </span>
        },
        cell: (info) => {
            return <CopyableText text={info.getValue()} />
        },
        meta: {
            simpleHeaderName: "Billing Account Number"
        },
        enableSorting: false,
    }),
    columnHelper.accessor("spsTransId", {
        header: () => {
            return <span> SPS-trans-id <ColumnDataCopyable /> </span>
        },
        cell: (info) => {
            return <CopyableText text={info.getValue()} />
        },
        meta: {
            simpleHeaderName: "SPS-trans-id"
        },
        enableSorting: false,
    }),
    columnHelper.accessor("note", {
        header: "Notes",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            simpleHeaderName: "Notes"
        },
        enableSorting: false,
        enableColumnFilter: false,
    }),
    columnHelper.accessor("disabledBy", {
        header: "Disabled By",
        cell: (info) => {
            return info.getValue();
        },
        meta: {
            simpleHeaderName: "Disabled By"
        },
        enableSorting: false

    }),
    columnHelper.accessor("disabledTimestampDetails.originalTimestamp", {
        header: "Disabled Date",
        cell: (info) => { return info.getValue()? <DateDisplay datetime={info.getValue()} /> : "" },
        meta: {
            filterVariant: "range-date",
            simpleHeaderName: "Created Date"
        },
        filterFn: (row, columnId, filterValue): boolean => {
            const epoch = row.original.disabledTimestampDetails.dateEpoch
            return dateFilter(epoch, filterValue);
        }
    })
];

export function BlacklistPaymentMethodTable({
    blacklistPaymentMethods,
    blacklist_type
}: BlacklistedPaymentMethodTableProps): JSX.Element {

    const tableData = blacklistPaymentMethods.map((paymentMethod) =>
        mapPaymentMethodToData(paymentMethod, blacklist_type));

    return (
        <BaseTable
            columns={blacklistPaymentMethodColumn}
            data={tableData}
            getRowId={(row: BlacklistPaymentMethodTableData): string => JSON.stringify(row)}
            getRowCanExpand={(): boolean => true}
            id="search-results-table"
            renderSubComponent={({
                row,
            }: {
                row: Row<BlacklistPaymentMethodTableData>;
            }): JSX.Element => (
                <BlacklistResearchExpandedInfo
                    blacklist_payment_method={row.original}
                    blacklist_type={blacklist_type}
                />
            )}
        />
    );
}