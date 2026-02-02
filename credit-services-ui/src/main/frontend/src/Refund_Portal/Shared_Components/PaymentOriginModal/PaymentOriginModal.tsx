import {Transaction} from "research";
import * as React from "react";
import { Modal} from "react-bootstrap";



interface PaymentOriginModalProps {
    onClose: () => void,
    transaction: Transaction,
    display: boolean
}
export const PaymentOriginModal: React.FC<PaymentOriginModalProps> = ({ onClose, transaction, display}) => {
    const paymentOriginInfo = transaction.paymentTransaction.paymentOrigin;
    console.debug(`PAYMENT ORIGIN INFO: ${transaction.paymentTransaction.cpsTransId}`, paymentOriginInfo);

    return (
        <Modal show={display} onHide={onClose}>
            <Modal.Header closeButton>
                <Modal.Title>
					<h3>
						Payment Origin Info
					</h3>
                </Modal.Title>
            </Modal.Header>

            <Modal.Body className="refund-modal-body-container">
                <div className="refund-modal-body">
                    <h5>SPS TX ID: {transaction.paymentTransaction.cpsTransId}</h5>
                    <ul>
                        {Object.entries(paymentOriginInfo??{}).map(([key, value]) => (
                            <li key={key}>
                                <strong>{key}:</strong> {value}
                            </li>
                        ))}
                    </ul>
                </div>
            </Modal.Body>
        </Modal>
    );
}