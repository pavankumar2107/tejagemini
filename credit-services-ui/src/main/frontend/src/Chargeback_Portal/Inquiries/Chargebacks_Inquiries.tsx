import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Chargebacks_Inquiries.scss";

import { Container, Row, Col } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";

import { ChargebackTransaction, ChargebackInquiriesTableAction } from "../Shared_Components/ChargebackInquiriesTable/ChargebackInquiriesTable";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { APIResponseContainer } from "research";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import {
	BaseChargebackInquiriesTable
} from "../../Common_Components/Table/Chargebacks/Inquiries/BaseChargebackInquiriesTable";
import { ResearchResponse } from "../../Refund_Portal/Research/Refund.types";

function Chargebacks_Inquiries(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const [state, set_state] = React.useState({
		display_results: false,
		results: null as APIResponseContainer<ResearchResponse<ChargebackTransaction>>
	});

	function get_results(): Promise<APIResponseContainer<ResearchResponse<ChargebackTransaction>>> {
		return new Promise<APIResponseContainer<ResearchResponse<ChargebackTransaction>>>((resolve, reject) => {
			fetch(
				IS_DEV_MODE === "true" ?
					"/public/chargebacks-inquiries.json"
					:
					`${BASE_URI}/api/chargebacks?is_inquiry=true`
			)
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((data: APIResponseContainer<ResearchResponse<ChargebackTransaction>>) => {
					resolve(data);
				})
				.catch((error) => {
					reject(error);
				});
		});
	}

	React.useEffect(() => {
		get_results()
			.then((results) => {
				if (results) {
					const modified_state = { ...state };
					modified_state.results = results;
					modified_state.display_results = true;
					set_state(modified_state);
				}
			})
			.catch((error) => {
				const modified_state = { ...state };
				modified_state.display_results = true;
				set_state(modified_state);

				console.error("Unable to get chargebacks inquiries:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to get chargebacks inquiries.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	function responded_to_inquiry(event: React.MouseEvent<Element, MouseEvent>, chargeback_transaction: ChargebackTransaction): void {

		fetch(`${BASE_URI}/api/chargebacks/${chargeback_transaction.chargeback.chargebackId}/responded`,
			{
				method: "DELETE",
				headers: {
					"Content-Type": "application/json"
				},
				body: JSON.stringify({
					responded: true
				})
			})
			.then((response: AbortableResponse) => {
				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (response.ok) {
					return response.json();
				} else {
					throw new Error("Non-200 Response Code");
				}
			})
			.then((data) => {
				if (data?.success) {
					const modified_state = { ...state };
					
					const index = modified_state.results.body.records.findIndex((result) => {
						return result.chargeback.chargebackId === chargeback_transaction.chargeback.chargebackId;
					});

					modified_state.results.body.records.splice(index, 1);

					set_state(modified_state);
				} else {
					toast.error(
						<div className="toast-format">
							<Icon name="ki-caution-circle"/> <span>Error!</span>
							<div>Unable to respond to chargeback inquiry.</div>
						</div>
						, {
							autoClose: 5000
						}
					);
				}
			})
			.catch((error) => {
				console.error("Unable to respond to chargeback inquiry:", error);
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Error!</span>
						<div>Unable to respond to chargeback inquiry.</div>
					</div>
					, {
						autoClose: 5000
					}
				);
			});

	}

	const chargeback_inquiries_table_actions: ChargebackInquiriesTableAction[] = [];
	chargeback_inquiries_table_actions.push({
		name: "Responded",
		text: "Responded",
		colour: "primary",
		action: responded_to_inquiry
	});

	return (
		<ContentContainer>

			<Container fluid={true}>
				<h2>Chargeback Inquiries</h2>
				<hr />

				<Row className="justify-content-center">
					<Col className="mt-3">

						{
							state.display_results ?
								<BaseChargebackInquiriesTable transactions={state.results.body.records} actions={chargeback_inquiries_table_actions} id={"search-results-table"}/>
								:
								<div className="loader">Loading...</div>
						}

					</Col>
				</Row>

			</Container>

		</ContentContainer>
	);
}
export default Chargebacks_Inquiries;