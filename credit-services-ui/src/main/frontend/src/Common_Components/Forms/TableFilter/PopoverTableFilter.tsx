import Icon from "../../Shared_Page_Parts/Icon";
import * as React from "react";
import { TableFilter } from "./TableFilter";
import { Popover } from "../../Utilities/Popover/Popover";
import { Column } from "@tanstack/react-table";

type PopoverTableFilterProps<T> = {
	column: Column<T>;
};

export function PopoverTableFilter<T>({
	column,
}: PopoverTableFilterProps<T>): JSX.Element {
	const [filterSubmitted, setFilterSubmitted] = React.useState(false);
	const [focusOnInput, setFocusOnInput] = React.useState(false);

	function filterSubmissionHandler(): void {
		setFilterSubmitted(true);
	}

	function popoverCloseHandler(): void {
		setFilterSubmitted(false);
	}

	function onOpen(): void {
		setFocusOnInput((prev) => !prev);
	}

	return (
		<Popover
			parentSelector="th"
			forceClose={filterSubmitted}
			onClose={popoverCloseHandler}
			onOpen={onOpen}
		>
			<div style={{ cursor: "pointer" }}>
				<Icon
					className="ml-3"
					name={column.getIsFiltered() ? "ki-filter-f" : "ki-filter"}
				/>
			</div>
			<TableFilter
				onFilterSubmission={filterSubmissionHandler}
				column={column}
				focus={focusOnInput}
			/>
		</Popover>
	);
}
