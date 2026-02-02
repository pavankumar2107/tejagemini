import * as React from "react";
import { BaseTable } from "../BaseTable";
import { ColumnDataCopyable } from "../Cells/ColumnDataCopyable";
import { BillingAccountNumberCell } from "../Cells/BillingAccountNumberCell";
import { createColumnHelper, Row } from "@tanstack/react-table";
import { JoinBr } from "../../Utilities/ArrayUtilities/JoinBr";
import { basicMultiSelectFilter } from "../../Forms/TableFilter/MultiSelectFilterFunctions";
import { mapReturnsTransactionToData, ReturnsTransactionTableData } from "./ReturnsTransactionToTableMapping";
import { BillerNotificationStatus } from "../../../enums/research";
import { BillerNotificationStatusIcon } from "../../Utilities/BillerNotificationStatusIcon";
import { dateFilter } from "../../Utilities/DateUtils";
import { Badge, Button, Form } from "react-bootstrap";
import { ReturnStatusColours, ReturnStatusIcons } from "../../../enums/research-enum-helper";
import Icon from "../../Shared_Page_Parts/Icon";
import { DateDisplay } from "../Cells/DateDisplay";
import { Transaction } from "research";
import { SPSTransactionIDCell } from "../Cells/SPSTransactionIDCell";
import { ReturnsExceptionsExpandedInfo } from "./ReturnsExceptionsExpandedInfo";

export type ReturnsExceptionsTableProps = {
	transactions: Transaction[];
	launchReturnsModal: (transaction: Transaction) => void;
	isSupervisor: boolean;
	massSelectChangeHandler: (val: string) => void;
	transIdsForMassApproval: string[];
};

export function ReturnsExceptionsTable({
	transactions,
	launchReturnsModal,
	isSupervisor,
	massSelectChangeHandler,
	transIdsForMassApproval,
}: ReturnsExceptionsTableProps): JSX.Element {
	const columnHelper = createColumnHelper<ReturnsTransactionTableData>();

	const returnsExceptionsColumns = [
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
		}),
		columnHelper.accessor("returnAmount.transaction", {
			header: "Returned",
			cell: (info) => "$" + info.getValue().format_money(),
			meta: {
				filterVariant: "range",
				simpleHeaderName: "Returned Amount",
			},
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
		columnHelper.accessor("transaction", {
			header: "Actions",
			cell: (info) => (<>
				<Button
					size="sm"
					variant="info"
					onClick={(e): void => {
						launchReturnsModal(info.getValue());
						e.stopPropagation();
					}}>
					View Info
				</Button>
				{
					isSupervisor && !info.row.original.return?.exception.handled
						? <Form.Group className="m-1 better-checkbox-with-label-g">
							<input
								checked={transIdsForMassApproval.includes(info.getValue().paymentTransaction.cpsTransId)}
								type="checkbox"
								data-return-sps-trans-id={info.getValue().paymentTransaction.cpsTransId}
								className="form-check-input mass-adjust-checkbox mass-return-checkbox"
							/>

							<Form.Label className="mb-0 checkbox-container-label">
								<span className="muxed-check" onClick={
									(e): void => {
										e.preventDefault();
										e.stopPropagation();
										massSelectChangeHandler(info.getValue().paymentTransaction.cpsTransId);
									}
								}>
									<Icon name="ki-checkmark" />
								</span>
							</Form.Label>
						</Form.Group>
						: <></>
				}
			</>),
			enableSorting: false,
			enableColumnFilter: false,
			meta: {
				simpleHeaderName: "Actions",
			},
			size: 175,
		}),
	];

	const tableData = transactions.map((transaction) =>
		mapReturnsTransactionToData(transaction)
	);

	return (
		<BaseTable
			columns={returnsExceptionsColumns}
			data={tableData}
			getRowId={(row: ReturnsTransactionTableData): string => row.transactionId}
			getRowCanExpand={(): boolean => true}
			id="search-results-table"
			renderSubComponent={({
				row,
			}: {
				row: Row<ReturnsTransactionTableData>;
			}): JSX.Element => (
				<ReturnsExceptionsExpandedInfo transaction={row.original.transaction} />
			)}
		/>
	);
}
