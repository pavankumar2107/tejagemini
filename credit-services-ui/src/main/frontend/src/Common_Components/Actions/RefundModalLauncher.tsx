import * as React from "react";
import {Refund, Refunds, Reversal, Transaction} from "research";
import { Button } from "react-bootstrap";
import { PaymentExceptionsStatus } from "../../enums/research";
import { useDispatch } from "react-redux";
import { setDisplayRefundModal } from "../../Store/RefundModalReducer";
import { RefundModalHandlers } from "../../Refund_Portal/Research/Refund.types";
import CreditServicesGlobals from "global";

function isPendingRefund(refunds: Refunds): boolean {
	let isPending = false;

	if (Object.keys(refunds).length > 0) {
		for (const key in Object.keys(refunds)) {
			const index = Object.keys(refunds)[key];

			const current_refund: Refund = refunds[index];

			if (current_refund.status === PaymentExceptionsStatus.PENDING) {
				isPending = true;
				break;
			}
		}
	}

	return isPending;
}

type RefundModalLauncherProps = {
	isArchive?: boolean,
	transaction: Transaction;
	readOnly: boolean;
	refund?: Refund;
	variant?: string;
	reversal?: boolean;
	reversalId?: string;
	handlerRefundModal?: RefundModalHandlers;
	onClick?: (e: React.MouseEvent) => void;
	classes?: string;
	reversalObj?: Reversal;
	user?: CreditServicesGlobals.User
};

export function RefundModalLauncher({isArchive, transaction, readOnly, refund, variant, reversal, handlerRefundModal, reversalId, onClick, classes, reversalObj, user}: RefundModalLauncherProps): JSX.Element {
	const dispatch = useDispatch();

	const message = readOnly
		? "View Info"
		: isPendingRefund(transaction.refunds)
			? "Edit Refund"
			: reversal
				? "Reverse"
				:"Refund"
	;

	if( !variant ){
		if( readOnly ){
			variant = "info";
		}else if( message === "Reverse" ){
			variant = "danger";
		}
	}

	return <>
		<Button className={classes} size="sm" variant={variant ?? "primary"} onClick={(e): void => {
			dispatch(setDisplayRefundModal({
				display: true,
				isArchive:!!isArchive,
				transaction,
				refund,
				readOnly,
				handlerRefundModal,
				reversal: !!reversal,
				reversalId,
				reversalObj,
				user
			}));

			if( onClick ){
				onClick(e);
			}
		}}>
			{message}
		</Button>
	</>;
}
