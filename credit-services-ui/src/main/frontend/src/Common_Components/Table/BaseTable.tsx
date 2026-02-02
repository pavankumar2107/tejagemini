import * as React from "react";
import {
	ColumnDef,
	ColumnFiltersState,
	flexRender,
	getCoreRowModel,
	getFacetedMinMaxValues,
	getFacetedRowModel,
	getFacetedUniqueValues,
	getFilteredRowModel,
	getPaginationRowModel,
	getSortedRowModel,
	Row,
	SortingState,
	useReactTable,
} from "@tanstack/react-table";
import "./BaseTable.css";
import { PopoverTableFilter } from "../Forms/TableFilter/PopoverTableFilter";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import {
	faCaretDown,
	faCaretUp,
	faUnsorted,
} from "@fortawesome/free-solid-svg-icons";
import { ColumnHidingModal } from "./ColumnHidingModal";

export type TableProps<T> = {
	columns: ColumnDef<T, never>[];
	data: T[];
	renderSubComponent?: (props: { row: Row<T> }) => React.ReactElement;
	headerStyle?: React.CSSProperties;
	bodyStyle?: React.CSSProperties;
	getRowId?: (row: T) => string;
	getRowCanExpand?: (row: Row<T>) => boolean;
	initialHiddenColumns?: string[];
	id?: string;
};

export function BaseTable<T>(props: TableProps<T>): JSX.Element {
	const [columnFilters, setColumnFilters] = React.useState<ColumnFiltersState>(
		[]
	);

	const [columnVisibility, setColumnVisibility] = React.useState<{
		[key: string]: boolean;
	}>(
		props.initialHiddenColumns
			? props.initialHiddenColumns.reduce( (result, column) => {
				return {...result, [column]: false };
			}, {})
			: {}
	);

	const [showColumnHidingModal, setShowColumnHidingModal] =
		React.useState(false);

	const [sorting, setSorting] = React.useState<SortingState>([]);

	const table = useReactTable({
		data: props.data,
		columns: props.columns,
		getCoreRowModel: getCoreRowModel(),
		getRowCanExpand: props.getRowCanExpand,
		getFilteredRowModel: getFilteredRowModel(),
		state: {
			columnFilters,
			sorting,
			columnVisibility,
		},
		onColumnFiltersChange: setColumnFilters,
		getSortedRowModel: getSortedRowModel(),
		onSortingChange: setSorting,
		sortDescFirst: true,
		getPaginationRowModel: getPaginationRowModel(),
		...(props.getRowId ? { getRowId: props.getRowId } : {}),
		getFacetedRowModel: getFacetedRowModel(),
		getFacetedUniqueValues: getFacetedUniqueValues(),
		getFacetedMinMaxValues: getFacetedMinMaxValues(),
		defaultColumn: {
			size: 100,
		},
		onColumnVisibilityChange: setColumnVisibility,
	});


	const[pageNumber,setPageNumber] = React.useState(null);
	return (
		<div>
			<div className="table-actions">
				<button
					className="rounded btn-info"
					type="button"
					onClick={(): void => table.resetColumnFilters()}
				>
					Clear all filters
				</button>
				<button
					className="rounded btn-secondary"
					type="button"
					onClick={(): void => setShowColumnHidingModal(true)}
				>
					Show/Hide Columns
				</button>
			</div>
			<div>
				<table
					className="base-table table-bordered w-100"
					style={{ tableLayout: "auto" }}
					id={props.id ?? ""}
				>
					<thead style={props.headerStyle}>
						{table.getHeaderGroups().map((headerGroup, idx) => (
							<tr key={`${headerGroup.id}-${idx}`}>
								{headerGroup.headers.map((header, idx) => (
									<th
										key={`${header.id}-${idx}`}
										style={{ minWidth: `${header.column.getSize()}` }}
									>
										<div>
											{flexRender(
												header.column.columnDef.header,
												header.getContext()
											)}

											{header.column.getCanSort() ? (
												<span
													className="cursor-pointer select-none"
													onClick={header.column.getToggleSortingHandler()}
												>
													{{
														asc: (
															<FontAwesomeIcon
																style={{
																	marginLeft: "10px",
																	cursor: "pointer",
																}}
																icon={faCaretUp}
																title="Click to clear sort"
															/>
														),
														desc: (
															<FontAwesomeIcon
																style={{
																	marginLeft: "10px",
																	cursor: "pointer",
																}}
																icon={faCaretDown}
																title="Click to sort ascending"
															/>
														),
													}[header.column.getIsSorted() as string] ?? (
														<FontAwesomeIcon
															style={{
																color: "white",
																marginLeft: "10px",
																cursor: "pointer",
															}}
															icon={faUnsorted}
															title="Click to sort in descending order"
														/>
													)}
												</span>
											) : (
												<></>
											)}
											{header.column.getCanFilter() ? (
												<PopoverTableFilter column={header.column} />
											) : null}
										</div>
									</th>
								))}
							</tr>
						))}
					</thead>
					<tbody style={props.bodyStyle}>
						{table.getRowModel().rows.map((row, idx) => (
							<React.Fragment key={`${row.id}-${idx}`}>
								<tr
									onClick={(): void => {
										if (row.getCanExpand()) {
											row.toggleExpanded();
										}
									}}
									className={row.getCanExpand() ? "expandable" : ""}
								>
									{row.getVisibleCells().map((cell, idx) => (
										<td key={`${cell.id}-${idx}`}>
											{flexRender(
												cell.column.columnDef.cell,
												cell.getContext()
											)}
										</td>
									))}
								</tr>
								{row.getIsExpanded() ? (
									<tr>
										<td colSpan={row.getVisibleCells().length}>
											{props.renderSubComponent({ row })}
										</td>
									</tr>
								) : (
									<></>
								)}
							</React.Fragment>
						))}
					</tbody>
				</table>
			</div>
			<div className="table-pagination mt-2">
				<button
					className="btn btn-link p-1"
					onClick={(): void => table.firstPage()}
					disabled={!table.getCanPreviousPage()}
				>
					{"<<"}
				</button>
				<button
					className="btn btn-link p-1"
					onClick={(): void => table.previousPage()}
					disabled={!table.getCanPreviousPage()}
				>
					{"<"}
				</button>

				<span className="align-middle">
					{table.getState().pagination.pageIndex + 1} of{" "}
					{table.getPageCount().toLocaleString()}
				</span>

				<button
					className="btn btn-link p-1"
					onClick={(): void => table.nextPage()}
					disabled={!table.getCanNextPage()}
				>
					{">"}
				</button>
				<button
					className="btn btn-link p-1"
					onClick={(): void => table.lastPage()}
					disabled={!table.getCanNextPage()}
				>
					{">>"}
				</button>

				<span>| Go to page:</span>

				<span>
					<input
						type="number"
						value={pageNumber}
						onChange={(e): void => {
							const inputValue = e.target.value;
							const page = inputValue ? (table.getPageCount() >= Number(inputValue) ? Number(inputValue) - 1 : table.getState().pagination.pageIndex ): -1;
							if(page >= 0){
							setPageNumber(page+1);
							table.setPageIndex(page);}
							else{
								setPageNumber(null);
								table.setPageIndex(page+1);
							}
							
						}}
						className="border p-1 rounded"
						style={{ width: "4rem" }}
					/>
				</span>

				<select
					className="custom-select w-auto"
					value={table.getState().pagination.pageSize}
					onChange={(e): void => {
						table.setPageSize(Number(e.target.value));
						table.setPageIndex(0);
						setPageNumber(1);
					}}
				>
					{[10, 20, 30, 40, 50].map((pageSize) => (
						<option key={pageSize} value={pageSize}>
							Show {pageSize}
						</option>
					))}
				</select>
			</div>
			<div>
				Showing {table.getRowModel().rows.length.toLocaleString()} of{" "}
				{table.getRowCount().toLocaleString()} Rows
			</div>
			<ColumnHidingModal
				open={showColumnHidingModal}
				onClose={(): void => setShowColumnHidingModal(false)}
				columns={table.getAllColumns()}
				onToggle={(id: string): void => {
					setColumnVisibility((prev) => {
						const newState = prev[id] === undefined || prev[id];
						return { ...prev, [id]: !newState };
					});
				}}
			/>
		</div>
	);
}
