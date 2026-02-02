import * as React from "react";
import { Modal, Button } from "react-bootstrap";
import { useSelector } from "react-redux";
import { SiteState } from "../../../Store/Store";

function ValidationErrorModal(): React.ReactElement {
	const mainResearchState = useSelector((state: SiteState) => state.mainResearch);

	function refresh(): void {
		window.location.reload();
	}

	return (
		<Modal show={mainResearchState.refund.hasValidationErrors}>
			<Modal.Header>
				<Modal.Title>
					<span>Data Validation Error</span>
				</Modal.Title>
			</Modal.Header>

			<Modal.Body className="return-modal-body-container">
				<div className="return-modal-body">
                    We have detected bad data relating to this refund request in the database. As a result, the pending request has been automatically purged. Please now refresh the page and try again.
				</div>
			</Modal.Body>

			<Modal.Footer>
				<Button variant="primary" onClick={refresh}>Refresh</Button>
			</Modal.Footer>

		</Modal>
	);
}
export default ValidationErrorModal;