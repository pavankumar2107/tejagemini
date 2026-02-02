import * as React from "react";
import { Col, Row } from "react-bootstrap";
import { Allocation } from "research";
import AllocationUtil from "../../../../../classes/AllocationUtil";

export interface AllocationsProps {
    misappliedPaymentAllocations: Allocation[];
	originalPaymentAllocations: Allocation[];
}

export function Allocations(props: AllocationsProps): JSX.Element {
	const {misappliedPaymentAllocations, originalPaymentAllocations} = props;

	return (
		<Row className="mt-2">
			<Col className="hide-overflow">
				<h5>Allocations</h5>
				<table className="misapplied-payments-reallocation-table">
					<tr>
						<th>Div ID</th>
						<th>BAN</th>
						<th>SubAcct</th>
						<th>Previous<br />Amount</th>
						<th>Desired<br />Amount</th>
					</tr>
					{
						misappliedPaymentAllocations.map(allocation => 
							<tr key={"misapplied-table-row-" + allocation.ban + allocation.scDivId}>
								<td>{allocation.scDivId}</td>
								<td>{allocation.ban}</td>
								<td>{allocation.subAccountNumber}</td>
								<td>
									${(allocation.originalAmount??0).format_money()}
								</td>
								<td>
                                    ${allocation.amount.format_money()} 
								</td>
							</tr>
						)
					}
				</table>
			</Col>
		</Row>
	)
}