import { Form } from "react-bootstrap";
import * as React from "react";
import { ReversalReasonCode } from "../../../../enums/research";
import { useSelector } from "react-redux";
import { SiteState } from "../../../../Store/Store";
import { useEffect, useState } from "react";
import { Reversal } from "research";

type RefundNotesProps = {
	onReasonCodeChange: (reasonCode: ReversalReasonCode) => void;
	onNotesChange: (notes: string) => void;
}

export function ReversalReasonCodeAndNotes(props: RefundNotesProps): JSX.Element {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);
	const [reasonCode, setReasonCode] = useState(ReversalReasonCode[Object.keys(ReversalReasonCode)[0] as ReversalReasonCode]);
	const [notes, setNotes] = useState("");
	const isArchive = refundModalData.isArchive;
	const refund = refundModalData.refund;
	let reversal: Reversal;

	const reversals: Reversal[] = Array.from(refund.allocations, allocation =>
		allocation.reversals.find(reversal => reversal.reversalId === refundModalData.reversalId)
	);

	if (reversals.length > 0) {
		reversal = reversals[0];
	}

	useEffect( () => {
		if( refundModalData.transaction ){
			if( refundModalData.readOnly ){
				if (reversal) {
					setNotes(reversal.notes);
					setReasonCode(reversal.reason);
				}
			}else{
				setNotes("");
				props.onNotesChange("");
				props.onReasonCodeChange(reasonCode);
			}
		}
		// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [refundModalData.transaction]);


	return <>
		<hr />
		<h4 className="mt-2">Reversal Reason &amp; Notes</h4>
		<div className="well reason-code-area">
			<Form.Group controlId="reason-code">
				<div className="split split-left">
					<Form.Label>
						<strong>Reversal Reason Code</strong>
					</Form.Label>
				</div>
				<div className="split split-right">
					<Form.Control
						as="select"
						value={reasonCode}
						onChange={(e: React.FormEvent<HTMLElement>): void => {
							const newReasonCode = ReversalReasonCode[
								(e.target as HTMLSelectElement)
									.value as ReversalReasonCode
								];

							setReasonCode(newReasonCode);
							props.onReasonCodeChange(newReasonCode);
						}}
						disabled={refundModalData.readOnly}
					>
						{((): JSX.Element[] => {
							const reason_codes: JSX.Element[] = [];
							for (const reason_code in ReversalReasonCode) {
								reason_codes.push(
									<option key={reason_code} value={reason_code}>
										{reason_code.replace(/_/g, " ")}
									</option>
								);
							}
							return reason_codes;
						})()}
					</Form.Control>
				</div>
			</Form.Group>
			<Form.Group controlId="refund-notes">
				<Form.Label>
					<strong>Notes</strong>
				</Form.Label>
				<Form.Control
					as="textarea"
					rows={2}
					value={notes}
					onChange={(e: React.FormEvent<HTMLElement>): void => {
						const noteData = (e.target as HTMLTextAreaElement).value;
						setNotes(noteData);
						props.onNotesChange(noteData);
					}}
					disabled={refundModalData.readOnly}
				/>
			</Form.Group>
			{((): JSX.Element => {
				if (refund && !isArchive) {
					if (reversal && reversal.submittedBy) {
						return (
							<div>
								<strong>Submitted By</strong>
								<div>
									<span>
										{refund.submittedBy && refund.submittedBy.name.combined_name || <em>Unknown</em>} {refund.submittedBy && `(${refund.submittedBy.ID})`}
									</span>
								</div>
							</div>
						);
					} else {
						return <></>;
					}
				}
			})()}
		</div>
	</>;
}