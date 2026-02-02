import * as React from "react";
import { Transaction } from "research";
import { Button } from "react-bootstrap";
import { ActionProp } from "./TableActionProp.types";
import { useEffect } from "react";
import { SiteConfig } from "../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../SiteConfig/SiteConfigProvider";
import { PaymentExceptionsStatus } from "../../enums/research";
import { useDispatch } from "react-redux";
import { setDisplayMisappliedPaymentModal } from "../../Store/MainResearchReducer";

function countIncompleteMisappliedPayments(
	transaction: Transaction
): number {
	return (
		transaction.paymentExceptions.misappliedPayments?.filter(
			(s) =>
				s.status != PaymentExceptionsStatus.COMPLETE &&
				s.status != PaymentExceptionsStatus.REJECTED
		).length || 0
	);
}

export function shouldShowMisappliedPaymentsActionButton(misappliedPaymentsEnabled: boolean, transaction: Transaction): boolean {
	return misappliedPaymentsEnabled && (
		countIncompleteMisappliedPayments(transaction) + transaction.paymentExceptions.totalNonMisappliedPaymentExceptions === 0
	) && !transaction.paymentTransaction.priorReturn;
}

export function MisappliedPaymentModalLauncher({data}: ActionProp<Transaction>): JSX.Element {
	const dispatch = useDispatch();

	function openModal(): void{
		dispatch(setDisplayMisappliedPaymentModal({display: true, transaction: data}));
	}

	return <Button
		size="sm"
		variant="primary-dark"
		onClick={openModal}
		className="w-100"
	>
		Misapplied
	</Button>;
}
