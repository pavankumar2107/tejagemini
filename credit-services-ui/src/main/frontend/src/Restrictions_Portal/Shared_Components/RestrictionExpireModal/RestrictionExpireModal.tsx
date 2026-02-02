import * as React from "react";
import * as moment from "moment";

import { Modal, Badge, Button, Form } from "react-bootstrap";

import { PaymentRestriction } from "../../../interfaces/research";
import { PaymentRestrictionAction } from "../../../enums/research";

import { useSiteConfigContext } from "../../../Common_Components/SiteConfig/SiteConfigProvider";

import DayPickerInput from "react-day-picker/DayPickerInput";
import "react-day-picker/lib/style.css";
import SiteConfigHandler, { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";

export interface RestrictionExpireModalAction {
	name: string;
	text: string;
	colour: string;
	show?(approval_required: () => boolean): boolean;
	preaction?(
		action: RestrictionExpireModalAction,
		state: RestrictionExpireModalState,
		restriction: PaymentRestriction,
		props: RestrictionExpireModalProps,
		...argument_list: unknown[]
	): boolean;
	action(...argument_list: unknown[]): void;
	onSuccess?(...argument_list: unknown[]): void;
	onError?(...argument_list: unknown[]): void;
}

export interface RestrictionExpireModalProps {
	restriction: PaymentRestriction;
	show: boolean;
	readOnly?: boolean;
	onHide(): void;
	actions: RestrictionExpireModalAction[];
}

export interface RestrictionExpireModalState {
	day?: Date;
}

function RestrictionExpireModal(
	props: RestrictionExpireModalProps
): React.ReactElement {
	const restriction = props.restriction;

	const initial_state: RestrictionExpireModalState = {
		day: null
	};

	const [state, set_state] = React.useState(initial_state);

	const site_config_data: SiteConfigHandler = useSiteConfigContext();
	const site_config: SiteConfig = site_config_data.get_site_config;

	if (restriction == undefined) {
		return (
			<></>
		);
	}


	function modal_hide_handler(): void {
		set_state({
			day: null
		});
		props.onHide();
	}

	function onDayChange(selectedDay: Date): void {
		console.debug("Selected", selectedDay);
		const modified_state = { ... state };
		modified_state.day = selectedDay;
		set_state(modified_state);
	}

	const createdEvent = restriction.events.find(s => s.action == PaymentRestrictionAction.CREATED);

	return (
		<Modal show={props.show} onHide={modal_hide_handler}>

			<Modal.Header closeButton>
				<Modal.Title>
					Update Expiry for Payment Restriction
				</Modal.Title>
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
								<td><Badge variant="secondary">{restriction.reason.remove_underscores()}</Badge></td>
							</tr>
							<tr>
								<td>Added By</td>
								<td>{createdEvent ? createdEvent.user?.name?.combined_name : <em>Automated</em>}</td>
							</tr>
						</table>
					</span>
					<span>
						<h4>Expiry Date</h4>
						<div className="expiry-date-picker">
							<DayPickerInput
								onDayChange={(day: Date): void => onDayChange(day)}
								placeholder="&#xe900; Choose new Expiry Date"
							/>
						</div>

						<div className="mt-3"><small>Please choose a reason for the update</small></div>
						<Form.Control as="select" id="restriction-expire-note">
							{
								site_config.restrictions.restrictionExpiryUpdateReasons.map((value, index) => {
									return (
										<option key={index} value={value}>
											{
												state.day != null ?
													value.remove_underscores().replace("mm/dd/yy", moment(state.day).format("MM/DD/YY")) :
													value.remove_underscores()
											}
										</option>
									);
								})
							}
						</Form.Control>
					</span>
				</div>
			</Modal.Body>

			<Modal.Footer>
				{
					props.actions.map(function (action: RestrictionExpireModalAction, index: number) {
						return (
							<Button
								id={action.name}
								key={index}
								size="sm"
								variant={action.colour as "info" || "info"}
								onClick={(
									(e: React.MouseEvent): void => {
										if (action.preaction) {
											const preactionResult = action.preaction(action, state, restriction, props);
											if (preactionResult === false) {
												return;
											} else if (preactionResult === true) {
												set_state(initial_state);
											}
										}
										
										const endDate = (document.querySelector(".expiry-date-picker input") as HTMLInputElement).value;
										const note = (document.getElementById("restriction-expire-note") as HTMLSelectElement).value;
										action.action(state, restriction, props, note, endDate);
									}
								)}
							>{action.text}</Button>
						);
					})
				}
			</Modal.Footer>

		</Modal>
	);
}
export default RestrictionExpireModal;