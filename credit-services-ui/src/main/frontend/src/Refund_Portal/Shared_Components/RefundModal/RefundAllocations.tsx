import * as React from "react";
import "../../../Refund_Portal/Research/Refunds_Research.scss"
import { useSelector } from "react-redux";
import { SiteState } from "../../../Store/Store";
import { FormControl } from "react-bootstrap";
import { resolveBillerInstanceId } from "../../../Common_Components/Utilities/AllocationHelper";
import { useEffect, useRef, useState } from "react";
import { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../../Common_Components/SiteConfig/SiteConfigProvider";
import {
	approvalRequiredMessageClassTrigger,
	RefundAllocationOnChangeFn,
	RefundAllocationState,
} from "../../Research/Refund.types";
import { Allocation } from "research";
import {
	allocationTotalRefundableAmount,
	allocationTotalReversibleAmount,
} from "./RefundModalSubComponents/RefundModalUtilities";
import  {useAuthDataContext} from "../../../Common_Components/Authentication/AuthDataProvider";
import CreditServicesGlobals from "global";

type RefundAllocationsProps = {
	onChange: RefundAllocationOnChangeFn;
	readOnly: boolean;
};

function generateBillingId(allocation: Allocation): string{
	return `${allocation.scDivId}-${allocation.ban}-${resolveBillerInstanceId(allocation.billerInstanceId, allocation)}`;
}

export function RefundAllocations({onChange, readOnly}: RefundAllocationsProps): JSX.Element {
	const refundModalData = useSelector((state: SiteState) => state.refundModalData);
	const allocations = refundModalData.reversal ? refundModalData.refund.allocations : refundModalData.transaction.paymentTransaction.allocations;
	const totalRefundSelectedAmountDiv = useRef<HTMLDivElement>();
	const {auth_data} = useAuthDataContext();
	const user: CreditServicesGlobals.User = auth_data.get_user;
	const verbiage = refundModalData.reversal ? "Reversal" : "Refund";

	const [refundAllocations, setRefundAllocations] = useState<RefundAllocationState[]>(
		allocations.map((allocation): RefundAllocationState => ({
			billingId: generateBillingId(allocation),
			amountRefundable: refundModalData.reversal ? allocationTotalReversibleAmount(allocation, refundModalData.transaction, refundModalData.refund) : allocationTotalRefundableAmount(allocation, refundModalData.transaction),
			amountToRefund: null,
			isValid: true
		}))
	);
	const [lastUpdatedIndex, setLastUpdatedIndex] = useState(-1);

	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	function isApprovalRequired(): boolean{
		let approvalRequired = false;

		const totalAmount = refundAllocations.reduce( (acc, cur) => cur.amountToRefund ?? 0, 0);

		if( totalRefundSelectedAmountDiv && totalRefundSelectedAmountDiv.current ){
			if( totalAmount >= siteConfig.refunds.approvalThreshold ){
				totalRefundSelectedAmountDiv.current.classList.add(approvalRequiredMessageClassTrigger);
				approvalRequired = true;
			}else{
				totalRefundSelectedAmountDiv.current.classList.remove(approvalRequiredMessageClassTrigger);
			}
		}

		return approvalRequired;
	}

	useEffect(() => {
		if(refundModalData.refund){
			if(refundModalData.readOnly){
				if(!refundModalData.reversalId){
					refundModalData.refund.allocations.forEach(allocation => {
						const refundAllocation = refundAllocations.find(
							rAllocation => rAllocation.billingId === generateBillingId(allocation)
						);

						if( refundAllocation ){
							refundAllocation.amountToRefund = allocation.amount;
						}
					});
				}else{
					refundModalData.refund.allocations.forEach(allocation => {
						const refundAllocation = refundAllocations.find(
							rAllocation => rAllocation.billingId === generateBillingId(allocation)
						);

						if( refundAllocation ){
							refundAllocation.amountToRefund = allocation.reversals[0].amount;
						}
					});
				}
			}
		}
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [refundModalData.readOnly, refundModalData.refund, refundModalData.reversalId]);

	useEffect(() => {
		if( lastUpdatedIndex > -1 ){
			const allocationsValid = !refundAllocations.some(
				(refundAllocation) =>
					refundAllocation.isValid === false
			);

			onChange(refundAllocations[lastUpdatedIndex].billingId, refundAllocations[lastUpdatedIndex].amountToRefund ?? 0, allocationsValid, isApprovalRequired());
		}
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [refundAllocations]);

	function validateAmountToRefund(index: number, amount: number): boolean {
		const listElementId = `refund-allocation-${index}`;
		const errorsToAdd: string[] = [];
		const errorsToRemove: string[] = [];
		
		if( amount > refundAllocations[index].amountRefundable ){
			errorsToAdd.push("refund-amount-limit-error");
		}else{
			errorsToRemove.push("refund-amount-limit-error");
		}

		if( amount < 0 ){
			errorsToAdd.push("negative-refund-amount-error");
		}else{
			errorsToRemove.push("negative-refund-amount-error");
		}

		if( !/^\d*(\.\d{0,2})?$/.test(amount.toString()) ){
			errorsToAdd.push("invalid-format-error");
		}else{
			errorsToRemove.push("invalid-format-error");
		}

		if(verbiage === "Reversal"){
			if(!user.permissions.includes("credit-services.refunds.full-reversal") &&
				(amount == refundAllocations[index].amountRefundable)){
				errorsToAdd.push("no-full-reversal-perms-error");
			}
			else {
				errorsToRemove.push("no-full-reversal-perms-error");
			}
		}

		if(verbiage === "Reversal"){
			if(!user.permissions.includes("credit-services.refunds.partial-reversal") &&
				(amount < refundAllocations[index].amountRefundable)){
				errorsToAdd.push("no-partial-reversal-perms-error");
			}
			else {
				errorsToRemove.push("no-partial-reversal-perms-error");
			}
		}


		if( errorsToAdd.length > 0 ){
			document.getElementById(listElementId)
				.classList.add("has_error", ...errorsToAdd);

			document.getElementById(listElementId)
				.classList.remove(...errorsToRemove);
		}else{
			document.getElementById(listElementId)
				.classList.remove("has_error", ...errorsToRemove);
		}

		return errorsToAdd.length === 0;
	}


	return (
		<>
			<h4 className="mt-2">Allocations</h4>

			<div className="well side-by-side-with-bg">
				<ol>
					{allocations.map((allocation, index) => {
						return (
							<li
								key={index}
								id={`refund-allocation-${index}`}
								className="mb-0 input-refund-amount-area"
							>
								<strong>DIV-BAN#</strong>
								<pre>
									{allocation.scDivId}-{allocation.ban}:
								</pre>
								<br />
								{readOnly && !refundModalData.refund?.refundRequestId ? (
									""
								) : (
									<FormControl
										className="refund-amount"
										type="number"
										min="0"
										max={refundAllocations[index].amountRefundable}
										step="0.01"
										value={refundAllocations[index].amountToRefund ?? ""}
										onChange={(event): void => {
											const newValue = event.currentTarget.value;
											let amount: number | null = null;

											if (newValue !== "") {
												amount = parseFloat(event.currentTarget.value);
											}

											const isValid = validateAmountToRefund(
												index,
												amount ?? 0
											);

											setRefundAllocations((prevState) => {
												const newState = JSON.parse(
													JSON.stringify(prevState)
												) as RefundAllocationState[];
												newState[index].amountToRefund = amount;
												newState[index].isValid = isValid;

												return newState;
											});

											setLastUpdatedIndex(index);
										}}
										data-billing-id={refundAllocations[index].billingId}
										disabled={readOnly}
									/>
								)}
								&nbsp;
								<strong>${allocation.amount.format_money()}</strong>
								&nbsp;
								{refundModalData.reversal ? (
									<>
										($
										{allocationTotalReversibleAmount(
											allocation,
											refundModalData.transaction,
											refundModalData.refund
										).format_money()}{" "}
										reversible)
									</>
								) : (
									<>
										(${refundAllocations[index].amountRefundable.format_money()}{" "}
										refundable)
									</>
								)}
								<span
									id="refund-modal-allocations-errors"
									className="error-messages"
								>
									<small className="error-message no-full-reversal-perms-error">
										User does not have permission to create full reversal
									</small>
									<small className="error-message no-partial-reversal-perms-error">
										User does not have permission to create partial reversal
									</small>
									<small className="error-message refund-amount-limit-error">
										{verbiage} amount cannot be greater than the available funds.
									</small>
									<small className="error-message invalid-format-error">
										{verbiage} amount entered is not a valid dollar amount.
									</small>
									<small className="error-message negative-refund-amount-error">
										{verbiage} amount cannot be negative.
									</small>
								</span>
								<br />
							</li>
						);
					}) || <em>No associated allocations.</em>}
				</ol>

				{readOnly ? (
					""
				) : (
					<div
						ref={totalRefundSelectedAmountDiv}
						className="total-refund-selected-amount"
					>
						<span>
							<strong>Total $:</strong>
						</span>
						&nbsp;
						<span>
							{refundAllocations
								.reduce((accumulator, currentValue) => {
									return accumulator + (currentValue.amountToRefund ?? 0);
								}, 0)
								.format_money()}
						</span>
						<div className="approval-alert">
							<div className="alert alert-info">
								<small>
									The {verbiage.toLowerCase()} amount is greater than{" "}
									<strong>${siteConfig.refunds.approvalThreshold}</strong>,
									therefore approval will be required to issue the {verbiage.toLowerCase()}.
								</small>
							</div>
						</div>
					</div>
				)}
			</div>
		</>
	);
}
