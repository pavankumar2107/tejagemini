import { Modal } from "react-bootstrap";
import * as React from "react";
import { Column } from "@tanstack/react-table";
import "./BaseTable.css";

type ColumnHidingModalProps<T> = {
	open: boolean;
	onClose: () => void;
	columns: Column<T, unknown>[];
	onToggle: (id: string) => void;
};

export function ColumnHidingModal<T>({
	open,
	onClose,
	columns,
	onToggle,
}: ColumnHidingModalProps<T>): JSX.Element {
	return (
		<Modal
			show={open}
			onHide={onClose}
			centered
			className="modal"
			contentClassName="modal-width-500"
		>
			<Modal.Header closeButton>
				<Modal.Title>Show/Hide Columns</Modal.Title>
			</Modal.Header>
			<Modal.Body>
				<table className="text-center ml-auto mr-auto">
					<thead>
						<tr>
							<th>Visibility</th>
							<th>Column Name</th>
							<th>Is Filtered</th>
						</tr>
					</thead>
					<tbody>
						{columns.map((column, idx): JSX.Element => {
							return (
								<tr key={idx}>
									<td>
										<input
											type="checkbox"
											id={`visibility-toggle-${column.id}`}
											onClick={(): void => onToggle(column.id)}
											checked={column.getIsVisible()}
										/>
									</td>
									<td className="text-left">
										<label htmlFor={`visibility-toggle-${column.id}`}>
											{/* @ts-ignore */}
											{column.columnDef.meta.simpleHeaderName}
										</label>
									</td>
									<td>
										<input
											type="checkbox"
											id={`filtered-toggle-${column.id}`}
											onClick={(): void => column.setFilterValue(undefined)}
											checked={column.getIsFiltered()}
										/>
									</td>
								</tr>
							);
						})}
					</tbody>
				</table>
			</Modal.Body>
		</Modal>
	);
}
