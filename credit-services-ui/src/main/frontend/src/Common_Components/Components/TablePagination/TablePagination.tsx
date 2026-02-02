import * as React from "react";
import { Pagination } from "react-bootstrap";
import { APIResponsePagination } from "research";

import "./TablePagination.scss";

export interface TablePaginationProps {
    pagination: APIResponsePagination;
    onPageChange: (page: number) => void;
}

function TablePagination(props: TablePaginationProps): React.ReactElement {

	function page_changed(e: React.MouseEvent): void {
		const target: HTMLAnchorElement = e.target as HTMLAnchorElement;

		e.persist();
		console.log("page_changed", e);

		let numerical_page: number;
		const page = target.innerText; 

		if(page.includes('Next') || page.includes('›')) {	
			numerical_page = props.pagination.page + 1;
		}
		else if (page.includes('Previous') || page.includes('‹')) {
			numerical_page = props.pagination.page - 1;
		}
		else if (page.includes('Last') || page.includes('»') ) {
			numerical_page = Math.ceil(props.pagination.totalResults / props.pagination.pageSize);
		}
		else if (page.includes('First') || page.includes('«')) { 
			numerical_page = 1;
		}
		else {
			numerical_page = parseInt(page);
		}
		
		if (!isNaN(numerical_page)) {
			console.debug("Switching to page", page);

			//window.location.hash = "#!page=" + page;

			props.onPageChange(numerical_page);
		} else {
			console.debug("NOT Switching to page", page, numerical_page);
		}
	}

	const viewable_range_min = ((props.pagination.page - 1) * props.pagination.pageSize) + 1;
	let viewable_range_max = props.pagination.page * props.pagination.pageSize;
	
	if (viewable_range_max > props.pagination.totalResults) {
		viewable_range_max = props.pagination.totalResults;
	}

	return (
		<>
			<Pagination onClick={page_changed}>
				{
					props.pagination.page > 1 ?
						<>
							<Pagination.First />
							<Pagination.Prev />
						</>
						:
						""
				}

				{
					props.pagination.page > 3 ?
						<Pagination.Ellipsis disabled />
						:
						""
				}
				{
					props.pagination.page > 2 ?
						<Pagination.Item>{props.pagination.page - 2}</Pagination.Item>
						:
						""
				}
				{
					props.pagination.page > 1 ?
						<Pagination.Item>{props.pagination.page - 1}</Pagination.Item>
						:
						""
				}
				<Pagination.Item active>{props.pagination.page}</Pagination.Item>
				{
					props.pagination.page < props.pagination.maxPage ?
						<Pagination.Item>{props.pagination.page + 1}</Pagination.Item>
						:
						""
				}
				{
					props.pagination.page < props.pagination.maxPage - 1 ?
						<Pagination.Item>{props.pagination.page + 2}</Pagination.Item>
						:
						""
				}

				{
					props.pagination.page < props.pagination.maxPage - 2 ?
						<Pagination.Ellipsis disabled />
						:
						""
				}

				{
					props.pagination.page < props.pagination.maxPage - 2 ?
						<Pagination.Item>{props.pagination.maxPage.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",")}</Pagination.Item>
						:
						""
				}

				{
					props.pagination.page < props.pagination.maxPage ?
						<>
							<Pagination.Next />
							<Pagination.Last />
						</>
						:
						""
				}
			</Pagination>
			<div className="pagination-range">
				(Showing {viewable_range_min}-{viewable_range_max} of {props.pagination.totalResults.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",")})
			</div>
		</>
	);
}

export default TablePagination;