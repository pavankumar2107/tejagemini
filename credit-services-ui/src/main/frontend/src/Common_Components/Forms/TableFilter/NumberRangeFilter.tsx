import { DebouncedInput } from "./DebouncedInput";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faTrashCan } from "@fortawesome/free-regular-svg-icons";
import * as React from "react";
import { Column } from "@tanstack/react-table";

type NumberRangeFilterProps<T> = {
	column: Column<T, unknown>;
	forceFocus: boolean;
};

export function NumberRangeFilter<T>({
	column,
	forceFocus,
}: NumberRangeFilterProps<T>) {
	return (
		<div>
			<div className="flex space-x-2">
				<DebouncedInput
					type="number"
					min={Number(column.getFacetedMinMaxValues()?.[0] ?? "")}
					max={Number(column.getFacetedMinMaxValues()?.[1] ?? "")}
					defaultValue={
						(column.getFilterValue() as [number, number])?.[0] ?? ""
					}
					onChange={(value) =>
						column.setFilterValue((old: [number, number]) => [value, old?.[1]])
					}
					placeholder={`Min ${
						column.getFacetedMinMaxValues()?.[0] !== undefined
							? `(${column.getFacetedMinMaxValues()?.[0]})`
							: ""
					}`}
					className="border shadow rounded"
					style={{ width: "8rem" }}
					debounce={200}
					forceFocus={forceFocus}
				/>
				-
				<DebouncedInput
					type="number"
					min={Number(column.getFacetedMinMaxValues()?.[0] ?? "")}
					max={Number(column.getFacetedMinMaxValues()?.[1] ?? "")}
					defaultValue={
						(column.getFilterValue() as [number, number])?.[1] ?? ""
					}
					onChange={(value) =>
						column.setFilterValue((old: [number, number]) => [old?.[0], value])
					}
					placeholder={`Max ${
						column.getFacetedMinMaxValues()?.[1]
							? `(${column.getFacetedMinMaxValues()?.[1]})`
							: ""
					}`}
					className="w-24 border shadow rounded"
					style={{ width: "8rem" }}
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
