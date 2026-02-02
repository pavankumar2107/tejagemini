import { DebouncedInput } from "./DebouncedInput";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faTrashCan } from "@fortawesome/free-regular-svg-icons";
import * as React from "react";
import { Column } from "@tanstack/react-table";

type DateRangeFilterProps<T> = {
	column: Column<T, unknown>;
	sortedUniqueValues: string[];
	forceFocus?: boolean;
};

export function DateRangeFilter<T>({
	column,
	sortedUniqueValues,
	forceFocus,
}: DateRangeFilterProps<T>): JSX.Element {
	return (
		<div>
			<div className="flex space-x-2">
				<DebouncedInput
					type="date"
					min={sortedUniqueValues[0] ?? ""}
					max={sortedUniqueValues[sortedUniqueValues.length - 1] ?? ""}
					onChange={(value) => {
						let current = undefined;
						if (column.getFilterValue()) {
							current = (column.getFilterValue() as [string, string])[0];
						}

						if (!!current === false && !!value === false) {
						} else if (current !== value) {
							column.setFilterValue((old: [string, string]) => [
								value,
								old?.[1],
							]);
						}
					}}
					defaultValue={
						((column.getFilterValue() ?? ["", ""]) as [string, string])[0]
					}
					className="border shadow rounded"
					debounce={200}
					forceFocus={forceFocus}
				/>
				-
				<DebouncedInput
					type="date"
					min={sortedUniqueValues[0] ?? ""}
					max={sortedUniqueValues[sortedUniqueValues.length - 1] ?? ""}
					onChange={(value) => {
						let current = undefined;
						if (column.getFilterValue()) {
							current = (column.getFilterValue() as [string, string])[1];
						}

						if (!!current === false && !!value === false) {
						} else if (current !== value) {
							column.setFilterValue((old: [string, string]) => [
								old?.[0],
								value,
							]);
						}
					}}
					defaultValue={
						((column.getFilterValue() ?? ["", ""]) as [string, string])[1]
					}
					className="w-24 border shadow rounded"
					debounce={200}
				/>
				<span
					onClick={() => {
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
					/>
				</span>
			</div>
			<div className="h-1" />
		</div>
	);
}
