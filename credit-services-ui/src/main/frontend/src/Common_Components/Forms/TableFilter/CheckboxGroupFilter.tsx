import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faTrashCan } from "@fortawesome/free-regular-svg-icons";
import * as React from "react";
import { Column } from "@tanstack/react-table";

type CheckboxGroupFilterProps<T> = {
	column: Column<T, unknown>;
	sortedUniqueValues: string[];
};

export function CheckboxGroupFilter<T>({
	column,
	sortedUniqueValues,
}: CheckboxGroupFilterProps<T>): JSX.Element {
	return (
		<>
			<div
				style={{
					display: "inline-block",
					cursor: "pointer",
				}}
				className="mt-2"
				onClick={(): void => {
					column.setFilterValue(undefined);
				}}
			>
				<FontAwesomeIcon
					style={{
						color: "darkred",
						marginLeft: "10px",
						cursor: "pointer",
					}}
					icon={faTrashCan}
					title="Clear filter"
				/>{" "}
				Reset Filter
			</div>

			<hr />

			<span>
				{sortedUniqueValues.map((value, idx) => (
					<div key={idx}>
						<label>
							<input
								type="checkbox"
								name={column.id}
								id={`${column.id}-${idx}`}
								value={value}
								checked={(column.getFilterValue() as string[])?.includes(value)}
								onChange={(e): void => {
									const isChecked = e.target.checked;
									const value = e.target.value;
									column.setFilterValue((old: string[]) => {
										let newFilter = old ?? [];

										if (isChecked) {
											newFilter.push(value);
										} else {
											newFilter = newFilter.filter(
												(filter) => filter !== value
											);
										}

										return newFilter.length > 0 ? newFilter : undefined;
									});
								}}
							/>
							{value}
						</label>
					</div>
				))}
			</span>
		</>
	);
}
