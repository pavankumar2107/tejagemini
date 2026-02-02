
import * as React from "react";

import "react-bootstrap-table-next/dist/react-bootstrap-table2.min.css";
import BootstrapTable, { Column } from "react-bootstrap-table-next";

import { Container, Badge, Button } from "react-bootstrap";

import { Transaction, Allocation, CreditCardChargeback, CreditCard, ProviderAttributes } from "../../../interfaces/research";
import { ChaseChargebackAttributes, DiscoverChargebackAttributes, AmexChargebackAttributes } from "../../../classes/ProviderSpecificAttributes";

import "./ChargebackInquiriesTable.scss";
//import { ChargebackStatusColours, ChargebackStatusIcons } from "../../../enums/research-enum-helper";
//import { ChargebackStatus, ChargebackResult } from "../../../enums/research";

import * as CSS from "csstype";
import { PaymentDepositType, CreditCardChargebackSource, ChargebackVendorReasonCodes } from "../../../enums/research";
import { CreditCardExpiry } from "../../../classes/common";
import { resolveBillerInstanceId } from "../../../Common_Components/Utilities/AllocationHelper";

export interface ChargebackInquiriesTableAction {
	name: string;
	text: string;
	colour: string;
	action(event: React.MouseEvent, chargeback_transaction: ChargebackTransaction, ...argument_list: unknown[]): void;
	preaction?(transaction: Transaction, chargeback: CreditCardChargeback): boolean;
	component?(transaction: Transaction, chargeback: CreditCardChargeback): React.ReactElement;
	disabled?(transaction: Transaction, chargeback: CreditCardChargeback): boolean;
}

export interface ChargebackTransaction {
	chargeback: CreditCardChargeback;
	transaction: Transaction;
}

function ChargebackInquiriesTable(props: {
	id: string;
	results: ChargebackTransaction[];
	show_assigned_to?: boolean;
	actions: ChargebackInquiriesTableAction[];
}): React.ReactElement {

	//console.debug("CHARGEBACK TABLE RENDERED", props.results);

	const columns: Column<string>[] = [
		{
			dataField: "chargeback.allocations[0].scDivId", // control field
			text: "Div ID",
			formatter: (_cell: never, row: ChargebackTransaction): React.ReactElement => {

				return (
					<pre className="mb-0">
						{
							(!row.chargeback.allocations || row.chargeback.allocations.length == 0) ?
								row.transaction.paymentTransaction.allocations.map(function (allocation: Allocation) {
									return allocation.scDivId;
								}).join("\n")
								:
								row.chargeback.allocations.map(function (allocation: Allocation) {
									return allocation.scDivId;
								}).join("\n")
						}
					</pre>
				);
			}
		},
		{
			dataField: "chargeback.allocations[0].ban",
			text: "Acct #",
			formatter: (_cell: never, row: ChargebackTransaction): React.ReactElement => {

				const printAllocations = (allocation: Allocation): JSX.Element => {
					const style = {
						overflow: "visible",
						height: "20px"
					};

					const len = allocation.ban.length;

					const maxx = 120;
					const miny = 15;

					const multiplierx = 7.5;
					const multipliery = 1.25;

					const x = multiplierx * len;
					let y = multipliery * len;

					if (y < miny) {
						y = miny;
					}

					const offset = 15 - (120-x)/20;

					return (
						<svg style={style} key={allocation.ban} viewBox={"0 0 "+x+" "+y}>
							{/*<rect fill="#ffd0d0" x="0" y="0" width="100%" height="100%"></rect>*/}
							<text x="0" y={offset} fontFamily="monospace">{allocation.ban}</text>
						</svg>
					);
				};

				return (
					<div className="mb-0">
						{
							(!row.chargeback.allocations || row.chargeback.allocations.length == 0) ?
								row.transaction.paymentTransaction.allocations.map(printAllocations)
								:
								row.chargeback.allocations.map(printAllocations)
						}
					</div>
				);
			}
		},
		{
			dataField: "chargeback.allocations[0].billerInstanceId",
			text: "Biller",
			formatter: (_cell: never, row: ChargebackTransaction): React.ReactElement => {
				return (
					<pre className="mb-0">
						{
							(!row.chargeback.allocations || row.chargeback.allocations.length == 0) ?
								row.transaction.paymentTransaction.allocations.map(function (allocation: Allocation) {
									return resolveBillerInstanceId(allocation.billerInstanceId, allocation);
								}).join("\n")
								:
								row.chargeback.allocations.map(function (allocation: Allocation) {
									return resolveBillerInstanceId(allocation.billerInstanceId, allocation);
								}).join("\n")
						}
					</pre>
				);
			}
		},
		{
			dataField: "chargeback.sequenceNumber",
			text: "Seq. Number & Reason Code",
			formatter: (cell: number, row: ChargebackTransaction): React.ReactElement => {

				const standard_reason_code = row.chargeback.vendorReasonCode?.replace(/^0*(.+?)-.*$/, "$1");
				const reason_codes = ChargebackVendorReasonCodes[row.chargeback.source[0] + "_" + standard_reason_code];

				return (
					<pre className="mb-0 seq-reason-inq">
						<Badge variant="dark">{cell}</Badge>
						<br />
						<Badge variant="secondary">{row.chargeback.reasonCode} ({reason_codes?.vendor} {reason_codes?.reasonCode})</Badge>
					</pre>
				);
			}
		},
		{
			dataField: "chargeback.chargebackInitiatedDate",
			text: "Inquiry Received",
			formatter: (cell: never, row: ChargebackTransaction): React.ReactElement => {
				const date = new Date(cell).toLocaleDateString();

				return (
					<>
						<small className="date-field">{date}</small>
					</>
				);
			},
			sort: true
		},
		{
			dataField: "transaction.paymentTransaction.timestamp",
			text: "Payment Date",
			formatter: (cell: never, row: ChargebackTransaction): React.ReactElement => {
				const dateTimeArray: string[] = new Date(cell).toUTCDateTimeString().split(",");
				const date = dateTimeArray[0];
				const time = dateTimeArray[1];

				return (
					<>
						<small className="date-field">{date},</small>
						<br/>
						<small className="date-field">{time}</small>
					</>
				);
			},
			sort: true
		},
		{
			dataField: "chargeback.allocations",
			text: "Chargeback Amount",
			formatter: (_cell: Allocation[], row: ChargebackTransaction): React.ReactElement => {
				return (
					<div>
						<div>{
							row.chargeback.chargebackAmount == 0 ?
								"N/A"
								:
								"$" + (row.chargeback.chargebackAmount).format_money()
						}</div>
					</div>
				);
			},
			sort: true
		},
		{
			dataField: "transaction.paymentTransaction.amount",
			text: "Transaction Amount",
			formatter: (cell: number, _row: ChargebackTransaction): React.ReactElement => {
				return (
					<span>
						${(cell).format_money()}
					</span>
				);
			},
			sort: true
		},
		{
			dataField: "chargeback.chargebackRepresentment",
			text: "Actions",
			formatter: (_cell: never, row: ChargebackTransaction, index: number): React.ReactElement => {
				return (
					<div
						className="d-inline-block"
						onClick={(e: React.MouseEvent): void => {
							e.preventDefault();
							e.stopPropagation();
						}}>
						{
							props.actions.map(function (action: ChargebackInquiriesTableAction, index: number) {
								if (action.preaction) {
									if (!action.preaction(row.transaction, row.chargeback)) {
										return;
									}
								}
								return (
									<span key={index}>
										{	
											action.component ? action.component(row.transaction, row.chargeback) : 
												<Button
													size="sm"
													variant={action.colour as "info" || "info"}
													onClick={
														((e: React.MouseEvent): void => {
															action.action(e, row);
														})
													}>
													{action.text}
												</Button>
										}
									</span>
								);
							})
						}
					</div>
				);
			},
			headerStyle: (_column: string, _colIndex: number): CSS.Properties => {
				return { width: "160px" };
			}
		}
	];

	const expand_row = {
		renderer: (row: ChargebackTransaction): JSX.Element => {

			const transaction_info: JSX.Element[] = [];

			const payment_info: CreditCard = row.transaction.paymentTransaction.payment.paymentMethodInfo as CreditCard;

			if (row.transaction.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT) {
				transaction_info.push(
					<tr key={`cc-auth-${row.transaction.paymentTransaction.cpsTransId}`} className="cc-auth-row">
						<td>CC Auth</td>
						<td><small className="date">{new Date(row.transaction.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
						<td>${row.transaction.paymentTransaction.amount}</td>
						<td colSpan={4}>

							<div className="cc-auth-flex-container">
								<div className="mr-2">
									<div>
										<div className="payment-method-info cc-auth">
											<strong>{payment_info.cardType}</strong> ending in <strong>{payment_info.cardLastFour}</strong>, expires <strong>{new CreditCardExpiry(payment_info.cardExpDate).format_expiry()}</strong>
										</div>
									</div>

									<div className="cc-auth-info mt-1">
										<div>
											<span>Auth code:</span> <pre className="mb-0">{payment_info.cardAuth.authCode}</pre>
										</div>
										<div>
											<span>Auth token:</span> <pre className="mb-0">{payment_info.cardAuth.authToken}</pre>
										</div>
									</div>
								</div>

								<div className="cc-auth-info mt-0">
									<div>
										<span>TX:</span> <pre className="mb-0">{payment_info.cardAuth.responseCode}</pre>
									</div>
									<div>
										<span>AVS:</span> <pre className="mb-0">{payment_info.cardAuth.AVSResponseCode.remove_underscores()}</pre>
									</div>
									<div>
										<span>CVV:</span> <pre className="mb-0">{payment_info.cardAuth.CVVResponseCode.remove_underscores()}</pre>
									</div>
								</div>
							</div>

						</td>
					</tr>
				);
			}

			const provider_attributes_header: JSX.Element[] = [];
			const provider_attributes_body: JSX.Element[] = [];

			let provider_attributes: ProviderAttributes;

			switch(row.chargeback.source) {
			case CreditCardChargebackSource.CHASE:
				provider_attributes = row.chargeback.providerSpecificAttributes as ChaseChargebackAttributes;
				break;
			case CreditCardChargebackSource.DISCOVER:
				provider_attributes = row.chargeback.providerSpecificAttributes as DiscoverChargebackAttributes;
				break;
			case CreditCardChargebackSource.AMEX:
				provider_attributes = row.chargeback.providerSpecificAttributes as AmexChargebackAttributes;
				break;
			default:
				throw new Error("Unknown Chargeback Provider!");
			}

			Object.keys(provider_attributes).forEach((attribute_name, index) => {
				const attribute_value = provider_attributes[attribute_name];

				const attribute_name_normalised = attribute_name.charAt(0).toUpperCase() + attribute_name.slice(1).replace(/([A-Z])/g, " $1");

				provider_attributes_header.push(<th key={`prov-attr-name-${index}`}>{attribute_name_normalised}</th>);
				provider_attributes_body.push(<td key={`prov-attr-val-${index}`}>{attribute_value}</td>);
			});

			return (
				<div>
					<table className="expanded-table">
						<thead>
							<tr>
								<td>Type</td>
								<td>Date</td>
								<td>Amount</td>

								<td colSpan={4}>Info</td>
							</tr>
						</thead>
						<tbody>
							{transaction_info}
						</tbody>
					</table>
					
					<p></p>
					
					<table className="expanded-table">
						<thead>
							<tr>
								{provider_attributes_header}
							</tr>
						</thead>
						<tbody>
							<tr>
								{provider_attributes_body}
							</tr>
						</tbody>
					</table>
				</div>
			);
		}
	};

	return (
		<div id={props.id} className="mt-2">
			<Container fluid={true}>

				{
					props.results && props.results.length > 0 ?
						<BootstrapTable
							keyField="chargeback.chargebackId"
							data={ props.results }
							columns={ columns }
							expandRow={ expand_row }
							rowClasses="transaction-row"
						/>
						:
						<em>No results to display.</em>

				}

			</Container>
			
		</div>
	);

}

export default ChargebackInquiriesTable;