import * as React from "react";
import { Badge, Form } from "react-bootstrap";

import Icon from "../../../../Common_Components/Shared_Page_Parts/Icon";

import { RefundException } from "../../../../interfaces/research";

import "./HandleException.scss";

function HandleException(
	props: {
		exception: RefundException;
	}
): JSX.Element {
	// display exception and message
	// add a button for mark as handled
	// add a button for add notes

	return (
		<div className="handle-exception">
			<div className="refund-exception-info">
				<div className="refund-exception-header">
					<span className="refund-exception-header-title">Refund Exception</span>
					<span><Badge variant="warning">{String(props.exception.refundExceptionCode).remove_underscores()}</Badge></span>
					<span><Badge variant="secondary">{new Date(props.exception.refundExceptionTimestamp).toUTCDateTimeString()}</Badge></span>
				</div>
				<div className="refund-exception-body">
					<span>{props.exception.refundExceptionMessage}</span>
				</div>
			</div>

			<div className="refund-exception-handler mt-2">
				
				<span>
					<Form.Group className="mb-1 mark-as-handled better-checkbox-with-label" controlId="refund-exception-mark-as-handled">

						<input type="checkbox" id="refund-exception-mark-as-handled" className="form-check-input" />

						<Form.Label className="mb-0">
							<span className="muxed-check">
								<Icon name="ki-checkmark" />
							</span>
							<span><strong>Mark as handled</strong></span>
						</Form.Label>
					</Form.Group>
					
					&nbsp;
					&nbsp;
					&nbsp;
					
					<Form.Group className="mb-1 mark-as-undeliverable better-checkbox-with-label" controlId="refund-exception-mark-as-undeliverable">

						<input type="checkbox" id="refund-exception-mark-as-undeliverable" className="form-check-input" />

						<Form.Label className="mb-0">
							<span className="muxed-check">
								<Icon name="ki-checkmark" />
							</span>
							<span><strong>Mark as undeliverable</strong></span>
						</Form.Label>
					</Form.Group>
				</span>

				<Form.Group className="mb-0" controlId="refund-exception-add-notes">
					<Form.Control as="textarea" rows={3} placeholder="Add notes on how the exception was handled..." />
				</Form.Group>
			</div>
		</div>
	);
}

export default HandleException;