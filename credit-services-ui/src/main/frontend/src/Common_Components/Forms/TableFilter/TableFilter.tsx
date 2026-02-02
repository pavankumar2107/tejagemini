import "./styles.css";
import * as React from "react";
import { Column } from "@tanstack/react-table";
import {
	datetimeToDate,
	flatten,
	sortDates,
	unique,
} from "../../Utilities/ArrayUtilities/BasicArrayUtils";
import { CheckboxGroupFilter } from "./CheckboxGroupFilter";
import { NumberRangeFilter } from "./NumberRangeFilter";
import { DateRangeFilter } from "./DateRangeFilter";
import { SelectFilter } from "./SelectFilter";
import { BasicFilter } from "./BasicFilter";

export type TableFilterProps<T> = {
	column: Column<T, unknown>;
	onFilterSubmission: () => void;
	focus: boolean;
};

export function TableFilter<T>({
	column,
	onFilterSubmission,
	focus,
}: TableFilterProps<T>): JSX.Element {
	// @ts-expect-error
	const { filterVariant } = column.columnDef.meta ?? {};

	const sortedUniqueValues = React.useMemo(
		() =>
			filterVariant === "range"
				? []
				: filterVariant === "range-date"
					? sortDates(
							datetimeToDate(Array.from(column.getFacetedUniqueValues().keys()).filter((_: unknown) => !!_))
						).filter(unique)
					: filterVariant === "select-arr"
						? flatten(Array.from(column.getFacetedUniqueValues().keys()))
								.filter(unique)
								.sort()
								.slice(0, 5000)
						: filterVariant === "select-obj"
							? flatten(
									Array.from(column.getFacetedUniqueValues().keys()).map((a) =>
										Object.values(a)
									)
								)
									.filter((a) => a !== undefined)
									.filter(unique)
									.sort()
									.slice(0, 5000)
							: Array.from(column.getFacetedUniqueValues().keys())
									.sort()
									.slice(0, 5000),
		// eslint-disable-next-line react-hooks/exhaustive-deps
		[column.getFacetedUniqueValues(), filterVariant]
	);

	return filterVariant === "range" ? (
		<NumberRangeFilter column={column} forceFocus={focus} />
	) : filterVariant === "range-date" ? (
		<DateRangeFilter
			column={column}
			sortedUniqueValues={sortedUniqueValues}
			forceFocus={focus}
		/>
	) : filterVariant === "select" ? (
		<SelectFilter column={column} sortedUniqueValues={sortedUniqueValues} />
	) : filterVariant === "select-multi" ? (
		<CheckboxGroupFilter
			column={column}
			sortedUniqueValues={sortedUniqueValues}
		/>
	) : (
		<BasicFilter
			column={column}
			sortedUniqueValues={sortedUniqueValues}
			forceFocus={focus}
			onFilterSubmission={onFilterSubmission}
		/>
	);
}
