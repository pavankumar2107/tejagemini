import { DebouncedInput } from "./DebouncedInput";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faTrashCan } from "@fortawesome/free-regular-svg-icons";
import * as React from "react";
import { Column } from "@tanstack/react-table";

type BasicFilterProps<T> = {
	column: Column<T, unknown>;
	sortedUniqueValues: string[];
	forceFocus?: boolean;
	onFilterSubmission?: () => void;
};

export function BasicFilter<T>({
	column,
	sortedUniqueValues,
	forceFocus,
	onFilterSubmission,
}: BasicFilterProps<T>): JSX.Element {
	return (
		<>
			<datalist id={column.id + "list"}>
				{sortedUniqueValues.map((value: string | number) => (
					<option value={value} key={value} />
				))}
			</datalist>
			<DebouncedInput
				type="text"
				defaultValue={(column.getFilterValue() ?? "") as string}
				onChange={(value): void => column.setFilterValue(value)}
				placeholder={`Search... (${column.getFacetedUniqueValues().size})`}
				className="w-36 border shadow rounded"
				list={column.id + "list"}
				debounce={200}
				onEnterPressed={onFilterSubmission}
				forceFocus={forceFocus}
			/>

			<span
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
				/>
			</span>
		</>
	);
}
