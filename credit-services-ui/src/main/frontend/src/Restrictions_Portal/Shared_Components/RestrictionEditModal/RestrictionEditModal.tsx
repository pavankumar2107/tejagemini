import * as React from "react";
import { Modal, Badge, Button, Form } from "react-bootstrap";

import { Allocation, APIResponseStatus, PaymentRestriction } from "../../../interfaces/research";
import { ChargebackRepresentmentStatus, PaymentRestrictionAction } from "../../../enums/research";
import { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../../Common_Components/SiteConfig/SiteConfigProvider";
import { useEffect } from "react";

export interface RestrictionEditModalAction {
	name: string;
	text: string;
	colour: string;
	show?(approval_required: () => boolean): boolean;
	preaction?(
		action: RestrictionEditModalAction,
		state: RestrictionEditModalState,
		restriction: PaymentRestriction,
		props: RestrictionEditModalProps,
		...argument_list: unknown[]
	): boolean;
	action(...argument_list: unknown[]): void;
	onSuccess?(...argument_list: unknown[]): void;
	onError?(...argument_list: unknown[]): void;
}

export interface RestrictionEditModalProps {
	restriction: PaymentRestriction;
	show: boolean;
	readOnly?: boolean;
	onHide(): void;
	actions: RestrictionEditModalAction[];
}

export interface RestrictionEditModalState {
}

function RestrictionEditModal(
	props: RestrictionEditModalProps
): React.ReactElement {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const [notes, setNotes] = React.useState("");
	const restriction = props.restriction;

	const initial_state = {
		
	};

	useEffect(() => {
		setNotes("");
	}, [props.show]);

	const [state, set_state] = React.useState(initial_state);

	if (restriction == undefined) {
		return (
			<></>
		);
	}

	function modal_hide_handler(): void {
		set_state(initial_state);
		props.onHide();
	}

	const createdEvent = restriction.events.find(s => s.action == PaymentRestrictionAction.CREATED);

	return (
		<Modal show={props.show} onHide={modal_hide_handler}>
			<Modal.Header closeButton>
				<Modal.Title>Add Note to Payment Restriction</Modal.Title>
			</Modal.Header>

			<Modal.Body className="restriction-expire-modal">
				<div className="restriction-modal-split">
					<span>
						<table className="restriction-modal-info-table">
							<tr>
								<td>Div ID</td>
								<td>{restriction.customerIdentity.spectrumCoreDivisionId}</td>
							</tr>
							<tr>
								<td>BAN</td>
								<td>{restriction.customerIdentity.billingAccountNumber}</td>
							</tr>
							<tr>
								<td>Start Date</td>
								<td>{new Date(restriction.startDate).toUTCDateTimeString()}</td>
							</tr>
							<tr>
								<td>End Date</td>
								<td>{new Date(restriction.endDate).toUTCDateTimeString()}</td>
							</tr>
							<tr>
								<td>Payment Method</td>
								<td>{restriction.type}</td>
							</tr>
							<tr>
								<td>Reason</td>
								<td>
									<Badge variant="secondary">
										{restriction.reason.remove_underscores()}
									</Badge>
								</td>
							</tr>
							<tr>
								<td>Added By</td>
								<td>
									{createdEvent ? (
										createdEvent.user?.name?.combined_name
									) : (
										<em>Automated</em>
									)}
								</td>
							</tr>
						</table>
					</span>
					<span>
						<h5>Events</h5>
						<table className="restriction-modal-event-table">
							<tr>
								<th>Type</th>
								<th>Timestamp</th>
								<th>Added By</th>
							</tr>
							{restriction.events.map((event) => {
								return (
									<>
										<tr>
											<td>
												<small>
													<Badge variant="secondary">{event.action}</Badge>
												</small>
											</td>
											<td className="small-date-td">
												<small>
													{new Date(event.timestamp).toUTCDateTimeString()}
												</small>
											</td>
											<td>
												{event.user?.name?.combined_name ? (
													event.user?.name?.combined_name
												) : (
													<em>Automated.</em>
												)}
											</td>
										</tr>
										<tr className="note-row">
											<td colSpan={3}>{event.note}</td>
										</tr>
									</>
								);
							})}
						</table>
					</span>
				</div>
				<div className="mt-3">
					<h4>Add Note</h4>
					<Form.Control id="restriction-add-note" onChange={(e) => setNotes(e.target.value)} maxLength={siteConfig.restrictions.maxNoteSize} as="textarea" rows={2} />{" "}
					<span>
						{notes.length}/{siteConfig.restrictions.maxNoteSize}
					</span>
				</div>
			</Modal.Body>

			<Modal.Footer>
				{props.actions.map(function (
					action: RestrictionEditModalAction,
					index: number
				) {
					return (
						<Button
							id={action.name}
							key={index}
							size="sm"
							variant={(action.colour as "info") || "info"}
							onClick={(e: React.MouseEvent): void => {
								if (action.preaction) {
									if (action.preaction(action, state, restriction, props)) {
										set_state(initial_state);
									}
								} else {
									const note = (
										document.getElementById(
											"restriction-add-note"
										) as HTMLTextAreaElement
									).value;
									action.action(state, restriction, props, note);
								}
							}}
						>
							{action.text}
						</Button>
					);
				})}
			</Modal.Footer>
		</Modal>
	);
}
export default RestrictionEditModal;