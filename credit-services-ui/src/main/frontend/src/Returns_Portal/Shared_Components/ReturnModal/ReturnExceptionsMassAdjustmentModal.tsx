import * as React from "react";
import {Button, Form, Modal} from "react-bootstrap";
import {useState} from "react";

type ReturnExceptionsMassAdjustmentModalProps = {
	show: boolean;
	cancellationHandler: () => void;
	confirmationHandler: (comments: string) => void;
	maxCommentLength: number;
};

export function ReturnExceptionsMassAdjustmentModal(props: ReturnExceptionsMassAdjustmentModalProps): JSX.Element {
	const [comment, setComment] = useState("");

	function onCancel() {
		setComment("");
		props.cancellationHandler();
	}

	return (
		<Modal show={props.show} onHide={onCancel}>
			<Modal.Header closeButton>
				<Modal.Title>
					<span>Comments for mass Return:</span>
				</Modal.Title>
			</Modal.Header>

			<Modal.Body className="return-modal-body-container">
				<div className="return-modal-body">
					<Form.Group controlId="returns-mass-adjustment-comments">
						<Form.Label><strong>Comments:</strong></Form.Label>
						<Form.Control
							as="textarea"
							rows={2}
							maxLength={props.maxCommentLength}
							name="returns-mass-adjustment-comment"
							onChange={(e): void => setComment(e.target.value)}
						/>
						<p>{comment.length}/{props.maxCommentLength}</p>
					</Form.Group>
				</div>
			</Modal.Body>

			<Modal.Footer>
				<Button
					className="return-mass-adjustment-cancel-btn"
					size="sm"
					variant="danger"
					onClick={onCancel}
				>Cancel</Button>
				<Button
					className="return-mass-adjustment-confirm-btn"
					size="sm"
					variant="info"
					onClick={(): void => {
						props.confirmationHandler(comment);
						setComment("");
					}}
				>Confirm</Button>
			</Modal.Footer>

		</Modal>
	);
}