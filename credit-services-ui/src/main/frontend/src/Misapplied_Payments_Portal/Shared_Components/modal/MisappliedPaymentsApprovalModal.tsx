import CreditServicesGlobals from "../../../interfaces/global";
import * as React from "react";
import { Modal, Button } from "react-bootstrap";
import { CreditCard, ElectronicFundsTransfer, MisappliedPaymentRequest, MisappliedPaymentUpdate, MisappliedPaymentWithOriginalTransaction } from "research";
import { useAuthDataContext } from "../../../Common_Components/Authentication/AuthDataProvider";
import { PaymentExceptionsStatus, PaymentMethod } from "../../../enums/research";
import { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../../Common_Components/SiteConfig/SiteConfigProvider";
import { Allocations } from "./components/Allocations";
import { MisappliedDetails } from "./components/MisappliedDetails";
import { PaymentDetails } from "./components/PaymentDetails";
import { Approval } from "./components/Approval";
import { FailureToast, SuccessToast } from "../../../Common_Components/Components/Toasts";

export interface MisappliedPaymentsApprovalModalProps {
    transaction: MisappliedPaymentWithOriginalTransaction;
    onSubmission(transaction: MisappliedPaymentWithOriginalTransaction, approvalSelection: ApprovalSelection): void;
    shouldDisplayModal: boolean;
    setShouldDisplayModal(v: React.SetStateAction<boolean>): void;
    enableApprovals: boolean;
}

export enum ApprovalSelection {
    NONE = "NONE",
    APPROVED = "APPROVED",
    REJECTED = "REJECTED"
}

export function MisappliedPaymentsApprovalModal(props: MisappliedPaymentsApprovalModalProps): JSX.Element {
    
	console.info(props);
    
	const {transaction, onSubmission, shouldDisplayModal, setShouldDisplayModal, enableApprovals} = props;
	const [approvalSelection, setApprovalSelection] = React.useState(ApprovalSelection.NONE);

	const user: CreditServicesGlobals.User = useAuthDataContext().auth_data.get_user;
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
    
	// determining if an approval is needed
	if (!shouldDisplayModal) return null;

	const {misappliedPayment, transaction: originalTransaction} = transaction;
	const {cpsTransId, amount, timestamp, payment, allocations: originalPaymentAllocations} = originalTransaction.paymentTransaction;
	const {paymentMethodIdentifier, paymentMethodInfo} = payment;
	const cc = paymentMethodIdentifier == PaymentMethod.CC ? paymentMethodInfo as CreditCard : null;
	const eft = paymentMethodIdentifier == PaymentMethod.EFT ? paymentMethodInfo as ElectronicFundsTransfer : null;
	const { exceptionId, allocations: misappliedPaymentAllocations, tmsTicketNumber, notes, createdBy, status } = misappliedPayment;

	const userHasApprovalPermission: boolean = user.permissions.includes("credit-services.misapplied-payments.handle-approval");
	const userIsCreatedBy = user.ID == createdBy.ID;
	const isPendingApproval = status == PaymentExceptionsStatus.PENDING_APPROVAL;
	const isAmountRequiringApproval = amount > siteConfig.misapplied.approvalThreshold;
	const shouldShowApprovalSection = isAmountRequiringApproval && enableApprovals && userHasApprovalPermission && !userIsCreatedBy && isPendingApproval;

	function doApproval(): void {
		const confirmation = window.confirm("Are you sure you want to proceed?");

		if (approvalSelection == ApprovalSelection.NONE) {
			FailureToast("No approval option selected");
			return;
		}

		if (confirmation) {
			onSubmission(transaction, approvalSelection);
		}
	}

	return (
		<Modal show={shouldDisplayModal} onHide={(): void => setShouldDisplayModal(false)}>

			<Modal.Header closeButton>
				<Modal.Title>
					<span>Misapplied Payment</span>
				</Modal.Title>
			</Modal.Header>

			<Modal.Body className="misapplied-payments-modal-body">
				<div>
					<PaymentDetails cpsTransId={cpsTransId} amount={amount} timestamp={timestamp} card={cc} eft={eft}/>
					<Allocations misappliedPaymentAllocations={misappliedPaymentAllocations} originalPaymentAllocations={originalPaymentAllocations} />
					<MisappliedDetails tmsTicketNumber={tmsTicketNumber} comments={notes}/>
					{
						shouldShowApprovalSection ?
							<Approval misappliedPayment={misappliedPayment} setApprovalSelection={setApprovalSelection}></Approval>
							: ""
					}
				</div>
			</Modal.Body>

			<Modal.Footer>
				<Button key="close" size="sm" variant="secondary" onClick={(): void => setShouldDisplayModal(false)}>Close</Button>
				{ 
					shouldShowApprovalSection ? 
						<Button key="Save" size="sm" variant="primary" onClick={doApproval}>Approve</Button>
						: ""
				}
			</Modal.Footer>

		</Modal>
	);
}