import * as React from "react";
import { BaseTable } from "../BaseTable";
import {
	Transaction,
} from "research";
import { ColumnDataCopyable } from "../Cells/ColumnDataCopyable";
import { BillingAccountNumberCell } from "../Cells/BillingAccountNumberCell";
import {
	SPSTransactionIDCell,
} from "../Cells/SPSTransactionIDCell";
import { createColumnHelper, Row } from "@tanstack/react-table";
import { JoinBr } from "../../Utilities/ArrayUtilities/JoinBr";
import { basicMultiSelectFilter } from "../../Forms/TableFilter/MultiSelectFilterFunctions";
import { mapReturnsTransactionToData, ReturnsTransactionTableData } from "./ReturnsTransactionToTableMapping";
import { BillerNotificationStatus } from "../../../enums/research";
import { BillerNotificationStatusIcon } from "../../Utilities/BillerNotificationStatusIcon";
import { dateFilter } from "../../Utilities/DateUtils";
import { Badge } from "react-bootstrap";
import { ReturnStatusColours, ReturnStatusIcons } from "../../../enums/research-enum-helper";
import Icon from "../../Shared_Page_Parts/Icon";
import { AmountFeeCell } from "../Cells/AmountFeeCell";
import { ReturnsExpandedInfo } from "./ReturnsExpandedInfo";
import "./ReturnTable.scss";
import { DateDisplay } from "../Cells/DateDisplay";

export type ReturnsResearchTableProps = {
	transactions: Transaction[];
	launchReversalModal: (transaction: Transaction, readOnly?: boolean) => void;
};

const columnHelper = createColumnHelper<ReturnsTransactionTableData>();

const returnsTransactionColumns = [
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
	columnHelper.accessor("transactionId", {
		header: () => (
			<span>
				SPS TX ID <ColumnDataCopyable />
			</span>
		),
		cell: (info) => (
			<SPSTransactionIDCell
				transactionIdSet={{ spsTransactionId: info.getValue() }}
			/>
		),
		size: 150,
		meta: {
			simpleHeaderName: "SPS TX ID",
		},
		enableSorting: false,
	}),
	columnHelper.accessor("returnDate.originalTimestamp", {
		header: "Return Date",
		cell: (info) => <DateDisplay datetime={info.getValue()} />,
		meta: {
			filterVariant: "range-date",
			simpleHeaderName: "Return Date",
		},
		filterFn: (row, columnId, filterValue): boolean => {
			const epoch = row.original.returnDate.dateEpoch;

			return dateFilter(epoch, filterValue);
		},
		sortingFn: (
			rowA,
			rowB,
			_columnId: keyof ReturnsTransactionTableData
		): number => {
			return (
				rowA.original.returnDate.timestampEpoch -
				rowB.original.returnDate.timestampEpoch
			);
		},
		size: 125,
	}),
	columnHelper.accessor("forteReceivedDate.originalTimestamp", {
		header: "Forte Received Date",
		cell: (info) => info.row.original.forteReceivedDate.dateEpoch ? <DateDisplay datetime={info.getValue()} /> : <></>,
		meta: {
			filterVariant: "range-date",
			simpleHeaderName: "Forte Received Date",
		},
		filterFn: (row, columnId, filterValue): boolean => {
			const epoch = row.original.forteReceivedDate.dateEpoch;

			return dateFilter(epoch, filterValue);
		},
		sortingFn: (
			rowA,
			rowB,
			_columnId: keyof ReturnsTransactionTableData
		): number => {
			return (
				rowA.original.forteReceivedDate.timestampEpoch -
				rowB.original.forteReceivedDate.timestampEpoch
			);
		},
		size: 125,
	}),
	columnHelper.accessor("forteStatus", {
		header: "Forte Status",
		cell: (info) => info.getValue(),
		meta: {
			simpleHeaderName: "Forte Status",
		},
		enableSorting: false,
		enableColumnFilter: false,
	}),
	columnHelper.accessor("returnAmount.transaction", {
		header: "Returned",
		cell: (info) => (
			<AmountFeeCell
				transaction={info.getValue()}
				fee={info.row.original.returnAmount.fee}
				feeReversed={info.row.original.returnAmount.feeReversed}
			/>
		),
		meta: {
			filterVariant: "range",
			simpleHeaderName: "Returned Amount",
		},
		size: 150,
	}),
	columnHelper.accessor("collectedAmount.transaction", {
		header: "Collected",
		cell: (info) => (
			<AmountFeeCell
				transaction={info.getValue()}
				fee={info.row.original.collectedAmount.fee}
				feeReversed={info.row.original.collectedAmount.feeReversed}
			/>
		),
		meta: {
			filterVariant: "range",
			simpleHeaderName: "Collected Amount",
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
	columnHelper.accessor("reason.reasonCode", {
		header: "Reason Code",
		cell: (info) => {
			return (
				<div className="return-reason-code-badge-container">
					<Badge variant="secondary" className="text-wrap">
						{info.row.original.reason.description}
					</Badge>
				</div>
			);
		},
		meta: {
			simpleHeaderName: "Reason Code",
		},
		enableSorting: false,
	}),
	columnHelper.accessor("status", {
		header: "Status",
		cell: (info) => (
			<div className="transaction-status-td">
				<Badge variant={Object(ReturnStatusColours)[info.getValue()]}>
					<Icon
						name={`ki-${Object(ReturnStatusIcons)[info.getValue()]}`}
						colour="inherit"
					/>
					<span>{info.getValue().remove_underscores()}</span>
				</Badge>
			</div>
		),
		enableSorting: false,
		meta: {
			simpleHeaderName: "Status",
		},
	}),
];

export function ReturnsTransactionTable({
	transactions,
	launchReversalModal
}: ReturnsResearchTableProps): JSX.Element {
	const tableData = transactions.map((transaction) =>
		mapReturnsTransactionToData(transaction)
	);

	return (
		<BaseTable
			columns={returnsTransactionColumns}
			data={tableData}
			getRowId={(row: ReturnsTransactionTableData): string => row.transactionId}
			getRowCanExpand={(): boolean => true}
			id="search-results-table"
			renderSubComponent={({
				row,
			}: {
				row: Row<ReturnsTransactionTableData>;
			}): JSX.Element => (
				<ReturnsExpandedInfo
					transaction={row.original.transaction}
					reversalModalLauncher={launchReversalModal}
				/>
			)}
		/>
	);
}
