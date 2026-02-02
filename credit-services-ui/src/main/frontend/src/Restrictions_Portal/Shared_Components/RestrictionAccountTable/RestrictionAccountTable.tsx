import * as React from "react";
import "./RestrictionAccountTable.scss";

import "react-bootstrap-table-next/dist/react-bootstrap-table2.min.css";
import BootstrapTable, { Column } from "react-bootstrap-table-next";

import { Container, Badge, Button } from "react-bootstrap";

import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import * as CSS from "csstype";
import TablePagination from "../../../Common_Components/Components/TablePagination/TablePagination";

import { APIResponsePagination, PaymentRestriction, PaymentRestrictionEvent } from "research";
import { PaymentMethod, PaymentRestrictionAction, PaymentRestrictionReason } from "../../../enums/research";

export interface RestrictionAccountTableAction {
	name: string;
	text: string;
	colour: string;
	action(event: React.MouseEvent, restriction: PaymentRestriction, ...argument_list: unknown[]): void;
	preaction?(restriction: PaymentRestriction): boolean;
	component?(restriction: PaymentRestriction, ...argument_list: unknown[]): React.ReactElement;
	disabled?(restriction: PaymentRestriction): boolean;
}

function RestrictionAccountTable(props: {
	id: string;
	results: {
		restrictions: PaymentRestriction[];
		pagination: APIResponsePagination;
	};
	show_assigned_to?: boolean;
	actions: RestrictionAccountTableAction[];
}): React.ReactElement {

	console.debug("RESTRICTION ACCOUNT TABLE RENDERED", props.results);

	const initial_state = {
		results: {
			transactions: props.results.restrictions
		}
	};
	const [state, set_state] = React.useState(initial_state);

	const columns: Column<string>[] = [
		{
			dataField: "spsTransId", // control field
			text: "SPS TX ID",
			formatter: (cell: string, row: PaymentRestriction): React.ReactElement => {
				return (
					<span><Badge variant="dark">{cell}</Badge></span>
				);
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "90px", textAlign: "center" };
			}
		},
		{
			dataField: "scDivId", // control field
			text: "Div ID",
			formatter: (cell: string, row: PaymentRestriction): React.ReactElement => {

				return (
					<pre className="mb-0">
						{cell}
					</pre>
				);
				
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "90px", textAlign: "center" };
			}
		},
		{
			dataField: "billingAccountNumber", // control field
			text: "BAN",
			formatter: (cell: string, row: PaymentRestriction): React.ReactElement => {

				return (
					<pre className="mb-0">
						{cell}
					</pre>
				);
				
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "90px", textAlign: "center" };
			}
		},
		{
			dataField: "startDate",
			text: "Start Date",
			formatter: (cell: Date, row: PaymentRestriction): React.ReactElement => {
				return (
					<small>{new Date(cell).toUTCDateTimeString()}</small>
				);
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "135px", textAlign: "center" };
			}
		},
		{
			dataField: "endDate",
			text: "End Date",
			formatter: (cell: Date, row: PaymentRestriction): React.ReactElement => {
				return (
					<small>{new Date(cell).toUTCDateTimeString()}</small>
				);
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "105px", textAlign: "center" };
			},
			classes: (cell: Date, row: PaymentRestriction, _rowIndex: number, _colIndex: number): string => {
				const expiry_date = new Date(cell);
				const expired = (new Date(expiry_date.getTime() - new Date().getTime()).getTime()) > 0;

				if (expired) {
					return "restriction-active";
				}
			},
		},
		{
			dataField: "type",
			text: "Payment Method",
			formatter: (cell: PaymentMethod, row: PaymentRestriction): JSX.Element => {
				return (<div>{cell}</div>);
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "95px", textAlign: "center" };
			}
		},
		{
			dataField: "reason",
			text: "Reason",
			formatter: (cell: PaymentRestrictionReason, row: PaymentRestriction): JSX.Element => {
				return <small><Badge variant="secondary">{cell.remove_underscores()}</Badge></small>;
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "95px", textAlign: "center" };
			}
		},
		{
			dataField: "events",
			text: "Added By",
			formatter: (cell: PaymentRestrictionEvent[], row: PaymentRestriction): React.ReactElement => {

				const createdEvent = cell.find(s => s.action == PaymentRestrictionAction.CREATED);

				return <span>{
					createdEvent ? createdEvent.user?.name?.combined_name : <em>Automated</em>
				}</span>;
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "105px", textAlign: "center" };
			}
		},
		{
			dataField: "dummyfield2",
			text: "Actions",
			formatter: (_cell: never, row: PaymentRestriction, index: number): React.ReactElement => {
				return (
					<div
						className="d-inline-block"
						onClick={(e: React.MouseEvent): void => {
							e.preventDefault();
							e.stopPropagation();
						}}>
						{
							props.actions.map(function (action: RestrictionAccountTableAction, index: number) {
								if (action.preaction) {
									if (!action.preaction(row)) {
										return;
									}
								}
								return (
									<>
										<span key={index}>
											{	
												action.component ? action.component(row, state, set_state) : 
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
									&nbsp;
									</>
								);
							})
						}
					</div>
				);
			},
			headerStyle: (column: string, colIndex: number): CSS.Properties => {
				return { width: "120px", textAlign: "center" };
			}
		}
	];

	const expand_row = {
		renderer: (row: PaymentRestriction): React.ReactElement => {

			return (
				<div>

					<div className="restriction-expanded">
						<span>
							<h4>Event Log</h4>
							<div className={row.events ? "has-border" : ""}>
								{
									row.events ?
										row.events.map(function(event: PaymentRestrictionEvent, index: number) {
											return (
												<div className="restriction-event-container" key={`${row.soloAccountId}-${index}`}>
													<div className="restriction-event">
														<span>
															<pre>
																{new Date(event.timestamp).toLocaleString(undefined,
																	{
																		year: "numeric",
																		month: "2-digit",
																		day: "2-digit",
																		hour: "2-digit",
																		minute: "2-digit",
																		second: "2-digit"
																	}
																)}
															</pre>
														</span>
														<span>{event.action.remove_underscores()}</span>
														<span>{event.note}</span>
														<span>{event.user?.name?.combined_name}</span>
													</div>
												</div>
											);
										})
										:
										<em>No restriction events.</em>
								}
							</div>
						</span>
					</div>

				</div>
			);
		}
	};

	return (
		<div id={props.id} className="mt-5">
			<Container fluid={true}>

				{
					props.results.restrictions.length > 0 ?
						<>
							<BootstrapTable
								keyField="spsTransId"
								data={ props.results.restrictions }
								columns={ columns }
								expandRow={ expand_row }
								rowClasses="transaction-row"
							/>

							<TablePagination
								pagination={props.results.pagination}
								// eslint-disable-next-line @typescript-eslint/explicit-function-return-type
								onPageChange={() => {}}
							/>
						</>
						:
						<em>No results to display.</em>

				}

			</Container>
		</div>
	);

}

export default RestrictionAccountTable;