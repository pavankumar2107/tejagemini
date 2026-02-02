import * as React from "react";
import { BaseTable } from "../BaseTable";
import {
	PaymentRestriction,
} from "research";
import { ColumnDataCopyable } from "../Cells/ColumnDataCopyable";
import { BillingAccountNumberCell } from "../Cells/BillingAccountNumberCell";
import { createColumnHelper, Row } from "@tanstack/react-table";
import { dateFilter } from "../../Utilities/DateUtils";
import { DateDisplay } from "../Cells/DateDisplay";
import { mapRestrictionToData, RestrictionToTableData } from "./RestrictionToTableMapping";
import { Badge, Button } from "react-bootstrap";
import "./RestrictionTable.scss";
import { RestrictionsResearchExpandedInfo } from "./RestrictionsResearchExpandedInfo";
import { useAuthDataContext } from "../../Authentication/AuthDataProvider";
import AuthenticationHandler from "../../Authentication/AuthenticationHandler";


export type RestrictionsResearchTableProps = {
	restrictions: PaymentRestriction[];
	editExpiryLauncher: (restriction: PaymentRestriction) => void;
	addNoteLauncher: (restriction: PaymentRestriction) => void;
};

export function RestrictionsResearchTable({
	restrictions,
	editExpiryLauncher,
	addNoteLauncher,
}: RestrictionsResearchTableProps): JSX.Element {
	const {auth_data} = useAuthDataContext();

	const columnHelper = createColumnHelper<RestrictionToTableData>();

	const returnsTransactionColumns = [
		columnHelper.accessor("divisionId", {
			header: "Div ID",
			cell: (info) => info.getValue(),
			meta: {
				simpleHeaderName: "Div ID",
			},
			enableSorting: false,
		}),
		columnHelper.accessor("billingAccountNumber", {
			header: () => (
				<span>
				Acct # <ColumnDataCopyable />
			</span>
			),
			cell: (info) => (
				<BillingAccountNumberCell billingAccountNumbers={[info.getValue()]} />
			),
			meta: {
				simpleHeaderName: "Acct #",
			},
			enableSorting: false,
		}),
		columnHelper.accessor("startDate.originalTimestamp", {
			header: "Start Date",
			cell: (info) => <DateDisplay dateString={info.getValue()} />,
			meta: {
				filterVariant: "range-date",
				simpleHeaderName: "Start Date",
			},
			filterFn: (row, columnId, filterValue): boolean => {
				const epoch = row.original.startDate.dateEpoch;

				return dateFilter(epoch, filterValue);
			},
			sortingFn: (
				rowA,
				rowB,
				_columnId: keyof RestrictionToTableData
			): number => {
				return (
					rowA.original.startDate.timestampEpoch -
					rowB.original.startDate.timestampEpoch
				);
			},
			size: 125,
		}),
		columnHelper.accessor("endDate.originalTimestamp", {
			header: "End Date",
			cell: (info) => {
				const today = new Date();
				today.setHours(0, 0, 0, 0);

				return <div className={info.row.original.endDate.dateEpoch > today.getTime() ? "restriction-active" : ""}><DateDisplay dateString={info.getValue()} /></div>;
			},
			meta: {
				filterVariant: "range-date",
				simpleHeaderName: "End Date",
			},
			filterFn: (row, columnId, filterValue): boolean => {
				const epoch = row.original.endDate.dateEpoch;

				return dateFilter(epoch, filterValue);
			},
			sortingFn: (
				rowA,
				rowB,
				_columnId: keyof RestrictionToTableData
			): number => {
				return (
					rowA.original.endDate.timestampEpoch -
					rowB.original.endDate.timestampEpoch
				);
			},
			size: 125,
		}),
		columnHelper.accessor("type", {
			header: "Payment Method",
			cell: (info) => info.getValue(),
			meta: {
				simpleHeaderName: "Payment Method",
			},
			enableSorting: false,
		}),
		columnHelper.accessor("reason", {
			header: "Reason",
			cell: (info) => <Badge variant="secondary">{info.getValue().remove_underscores()}</Badge>,
			meta: {
				simpleHeaderName: "Reason",
			},
			enableSorting: false,
		}),
		columnHelper.accessor("addedBy", {
			header: "Added By",
			cell: (info) => {
				return <span>{
					info.getValue() === "Automated" ? <em>{info.getValue()}</em> : info.getValue()
				}</span>;
			},
			meta: {
				simpleHeaderName: "Added By",
			},
			enableColumnFilter: false,
			enableSorting: false,
		}),
		columnHelper.accessor("endDate.dateEpoch", {
			header: "Actions",
			cell: (info) => !auth_data.get_user.permissions.includes("credit-services.restrictions.update")
				? <></>
				: (
				<>
					{
						info.getValue() > new Date().getTime() ?
						<Button
							className="mr-3"
							size="sm"
							variant="primary"
							onClick={
								((e): void => {
									e.stopPropagation();
									editExpiryLauncher(info.row.original.row);
								})
							}>
							Edit Expiry
						</Button> : <></>
					}
					<Button
						size="sm"
						variant="info"
						onClick={
							((e): void => {
								e.stopPropagation();
								addNoteLauncher(info.row.original.row);
							})
						}>
						Add Note
					</Button>
				</>
			),
			meta: {
				simpleHeaderName: "Actions",
			},
			enableColumnFilter: false,
			enableSorting: false,
		}),
	];

	const tableData = restrictions.map((restriction) =>
		mapRestrictionToData(restriction)
	);

	return (
		<BaseTable
			columns={returnsTransactionColumns}
			data={tableData}
			getRowId={(row: RestrictionToTableData): string => "" + row.restrictionId}
			getRowCanExpand={(): boolean => true}
			id="restrictions-research-table"
			renderSubComponent={({
				row,
			}: {
				row: Row<RestrictionToTableData>;
			}): JSX.Element => (
				<RestrictionsResearchExpandedInfo
					row={row.original.row}
				/>
			)}
		/>
	);
}
