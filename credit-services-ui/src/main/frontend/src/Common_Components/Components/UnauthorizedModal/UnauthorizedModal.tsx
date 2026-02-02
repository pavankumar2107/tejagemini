import * as React from "react";
import { Modal, Button } from "react-bootstrap";

function UnauthorizedModal(props: { show: boolean }): React.ReactElement {

	function refresh(): void {
		window.location.reload();
	}
    
	return (
		<Modal
			show={props.show}
			backdrop="static"
			keyboard={false}
		>
			<Modal.Header>
				<Modal.Title>Login Expired</Modal.Title>
			</Modal.Header>
			<Modal.Body>
                You have been logged out. Please refresh this page to log in again.
			</Modal.Body>
			<Modal.Footer>
				<Button variant="primary" onClick={refresh}>I understand</Button>
			</Modal.Footer>
		</Modal>
	);
}

export default UnauthorizedModal;