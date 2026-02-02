import * as React from "react";
import { Column } from "@tanstack/react-table";

type SelectFilterProps<T> = {
	column: Column<T, unknown>;
	sortedUniqueValues: string[];
};

export function SelectFilter<T>({
	column,
	sortedUniqueValues,
}: SelectFilterProps<T>): JSX.Element {
	return (
		<select
			onChange={(e): void => column.setFilterValue(e.target.value)}
			value={column.getFilterValue()?.toString()}
		>
			<option value="">All</option>
			{sortedUniqueValues.map((value) => (
				//dynamically generated select options from faceted values feature
				<option value={value} key={value}>
					{value}
				</option>
			))}
		</select>
	);
}
