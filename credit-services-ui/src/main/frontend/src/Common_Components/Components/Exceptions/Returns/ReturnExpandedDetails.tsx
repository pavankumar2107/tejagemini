import * as React from "react";
import {ElectronicFundsTransferReturn, ElectronicFundsTransferReturnEvent} from "research";
import {EFTReturnReasonCode, EFTReturnSource} from "../../../../enums/research";
import {Badge} from "react-bootstrap";

export type ReturnExpandedDetailsProps = {
	eftReturn: ElectronicFundsTransferReturn;
	expanded: JSX.Element[];
}

export function ReturnExpandedDetails(props: ReturnExpandedDetailsProps): JSX.Element {
	return <div className="return-expanded">
		<span>
			<h4>Return Event Log</h4>

			<div className={props.eftReturn.events ? "has-border" : ""}>
				<table className="expanded-table">
					<thead>
						<tr>
							<td>Timestamp</td>
							<td>Status</td>
							<td>Source</td>
							<td>Reason Code</td>
							<td>Amount Collected</td>
							<td>Fee Collected</td>
						</tr>
					</thead>
					<tbody>
						{
							props.eftReturn.events ?
								props.eftReturn.events.map(function (return_event: ElectronicFundsTransferReturnEvent, index: number) {

									const reasonCode: EFTReturnReasonCode = new EFTReturnReasonCode(return_event.returnReason.toString());

									return (
										<tr className="return-event-row" key={index}>
											<td>
												<small>
													<span>
														{new Date(return_event.returnEventTimestamp).toUTCDateString()}
													</span>
													<br/>
													<span>
														{new Date(return_event.returnEventTimestamp).toUTCTimeString()}
													</span>
												</small>
											</td>
											<td>
												<span><Badge
													variant="secondary">{return_event.returnStatus && return_event.returnStatus.remove_underscores() || "UNKNOWN"}</Badge></span>
											</td>
											<td>
												<span><Badge
													variant="secondary">{new EFTReturnSource(return_event.returnSource.toString()).getName().remove_underscores()}</Badge></span>
											</td>
											<td>
												<span><Badge
													variant="secondary">{reasonCode.getName()} - <span
														className="badge-thin">{reasonCode.getValue()}</span></Badge></span>
											</td>
											<td>
												<span>${return_event.returnAmountCollected && return_event.returnAmountCollected.format_number() || 0}</span>
											</td>
											<td>
												<span>${return_event.feeAmountCollected && return_event.feeAmountCollected.format_number() || 0}</span>
											</td>
										</tr>
									);
								})
								:
								<em>No return events.</em>
						}
					</tbody>
				</table>
			</div>
		</span>
		<span>
			<h4>Payment Allocations</h4>

			<div>
				<table className="expanded-table">
					<thead>
						<tr>
							<td>Type</td>
							<td>Div ID-BAN-Biller</td>
							<td>Date</td>
							<td>Amount</td>
						</tr>
					</thead>
					<tbody>
						{props.expanded}
					</tbody>
				</table>
			</div>
		</span>
	</div>;
}