import * as React from "react";
import { Col, Row, Form } from "react-bootstrap";

export interface MisappliedDetailsProps {
    tmsTicketNumber?: string;
    comments?: string;
}

export function MisappliedDetails(props: MisappliedDetailsProps): JSX.Element {
    return (
        <Row className="mt-5">
            <Col className="hide-overflow">
                <div>
                    <Form.Group controlId="tms-ticket-number">
                        <Form.Label><strong>TMS Ticket #</strong><em><small>{props.tmsTicketNumber}</small></em></Form.Label>
                        <Form.Control name="tmsTicketNumber" disabled={true}/>
                    </Form.Group>
                </div>
                <div>
                    <Form.Group controlId="misapplied-payment-comments">
                        <Form.Label><strong>Comments</strong> <em><small>{props.comments}</small></em></Form.Label>
                        <Form.Control as="textarea" rows={2} name="comment" disabled={true}/>
                    </Form.Group>
                </div>
            </Col>
        </Row>
    )
}