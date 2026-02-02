import { Form } from "react-bootstrap";
import * as React from "react";
import { PaymentMethod, RefundReasonCode } from "../../../../enums/research";
import { useSelector } from "react-redux";
import { SiteState } from "../../../../Store/Store";
import { useEffect, useState } from "react";
import { SiteConfig } from "../../../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../../../Common_Components/SiteConfig/SiteConfigProvider";
import refundModal from "../RefundModal";

type RefundNotesProps = {
	onReasonCodeChange: (reasonCode: string) => void;
	onNotesChange: (notes: string) => void;
}

export function RefundReasonCodeAndNotes(props: RefundNotesProps): JSX.Element {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);
	const [reasonCode, setReasonCode] = useState(Object.keys(RefundReasonCode)[0] as string);
	const [notes, setNotes] = useState("");

	const refund = refundModalData.refund;
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;


	useEffect( () => {
		if( refundModalData.transaction ){
			if( refundModalData.readOnly || refundModalData.isArchive ){
				setNotes(refund.notes);
				setReasonCode(refund.reasonCode);
			}else{
				let defaultNotes = "";

				switch (refundModalData.transaction.paymentTransaction.payment.paymentMethodIdentifier) {
					case PaymentMethod.CC:
						defaultNotes = "**Payment Services- Electronic refund initiated to subs card/bank account. Please allow 2-3 business days for processing.**";
						break;
					case PaymentMethod.EFT:
						defaultNotes = "**Payment Services- Electronic refund initiated to customers bank account - please allow 3-5 business days for processing.**";
						break;
				}

				setNotes(defaultNotes);
				props.onNotesChange(defaultNotes);
				props.onReasonCodeChange(reasonCode);
			}
		}
		// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [refundModalData.transaction]);

	const maxAllowedNoteSize = siteConfig.refunds.maxNoteSize;

	return <>
		<hr />
		<h4 className="mt-2">Refund Reason &amp; Notes</h4>
		<div className="well reason-code-area">
			<Form.Group controlId="reason-code">
				<div className="split split-left">
					<Form.Label>
						<strong>Refund Reason Code</strong>
					</Form.Label>
				</div>
				<div className="split split-right">
					<Form.Control
						as="select"
						value={reasonCode}
						onChange={(e: React.FormEvent<HTMLElement>) => {
							const newReasonCode = RefundReasonCode[
								(e.target as HTMLSelectElement)
									.value as RefundReasonCode
								];

							setReasonCode(newReasonCode);
							props.onReasonCodeChange(newReasonCode);
						}}
						disabled={refundModalData.readOnly}
					>
						{((): JSX.Element[] => {
							const reason_codes: JSX.Element[] = [];
							for (const reason_code in RefundReasonCode) {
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
					maxLength={maxAllowedNoteSize}
					onChange={(e: React.FormEvent<HTMLElement>): void => {
						const noteData = (e.target as HTMLTextAreaElement).value;
						setNotes(noteData);
						props.onNotesChange(noteData);
					}}
					disabled={refundModalData.readOnly}
				/>
				<p>{(notes ?? "").length}/{maxAllowedNoteSize}</p>
			</Form.Group>
			{((): JSX.Element => {
				if (
					((refund && refund.submittedBy) ||
					(refund && refund.createdBy)) &&
					!refundModalData.isArchive
				) {
					return (
						<div>
							<strong>Created By / Submitted By</strong>
							<div>
								<span>
									{(refund.createdBy &&
										refund.createdBy.name.combined_name) || (
										<em>Unknown</em>
									)}{" "}
									{refund.createdBy &&
										`(${refund.createdBy.ID})`}
									<strong> / </strong>
									{(refund.submittedBy &&
										refund.submittedBy.name.combined_name) || (
										<em>Unknown</em>
									)}{" "}
									{refund.submittedBy &&
										`(${refund.submittedBy.ID})`}
								</span>
							</div>
						</div>
					);
				} else {
					return <></>;
				}
			})()}
		</div>
	</>;
}