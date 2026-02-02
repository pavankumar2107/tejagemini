import * as React from "react";
import { RestrictedAction } from "../../Actions/RestrictedAction";
import { PaymentMethod } from "../../../enums/research";
import { CreditCard, Transaction } from "research";
import {
	MisappliedPaymentModalLauncher,
	shouldShowMisappliedPaymentsActionButton,
} from "../../Actions/MisappliedPaymentModalLauncher";
import { SiteConfig } from "../../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../SiteConfig/SiteConfigProvider";
import { RefundModalLauncher } from "../../Actions/RefundModalLauncher";
import { Dropdown } from "react-bootstrap";
import { DropdownButton } from "react-bootstrap";
import AuthenticationHandler from "../../Authentication/AuthenticationHandler";
import { useAuthDataContext } from "../../Authentication/AuthDataProvider";

export const preventPropagationOnSingleActions = (e: React.MouseEvent): void => e.stopPropagation();

export function TransactionActions(row: Transaction, misappliedPaymentsEnabled: boolean): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const {auth_data} = useAuthDataContext();
	const canMisapply = auth_data.get_user.permissions.includes("credit-services.misapplied-payments.create");
	const canRefund = auth_data.get_user.permissions.includes("credit-services.refunds.create");

	const restrictedDivisionToolTipId = "restricted-division-tooltip";
	const restrictedDivisionToolTipMessage = "Actions on this transaction are restricted. This is typically due to the account being migrated out of ICOMS.";

	const actions: JSX.Element[] = [];

	if( row.paymentTransaction.allocations.some(allocation => siteConfig.general.restrictedDivisionIds?.includes(allocation.scDivId)) ){
		actions.push((<RestrictedAction
			id={restrictedDivisionToolTipId}
			message={restrictedDivisionToolTipMessage}
			onClick={preventPropagationOnSingleActions}
		/>));
	}else if(row.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC
		&& (row.paymentTransaction.payment.paymentMethodInfo as CreditCard).cardAuth?.providerIndicatedPrepaid == true
		&& !(row.paymentTransaction.payment.paymentMethodInfo as CreditCard).cardAuth?.reloadableCard
	){
		if(canMisapply){
			if( shouldShowMisappliedPaymentsActionButton(misappliedPaymentsEnabled, row) ){
				actions.push(<MisappliedPaymentModalLauncher data={row} />);
				actions.push(<RestrictedAction
					id={restrictedDivisionToolTipId}
					message={restrictedDivisionToolTipMessage}
					classes="w-100"
				/>);
			}else{
				actions.push(<RestrictedAction
					id={restrictedDivisionToolTipId}
					message={restrictedDivisionToolTipMessage}
					onClick={preventPropagationOnSingleActions}
				/>);
			}
		}
	}else if(row.paymentTransaction.refundable){
		if( shouldShowMisappliedPaymentsActionButton(misappliedPaymentsEnabled, row) ){
			if( canMisapply && canRefund ){
				actions.push(<RefundModalLauncher classes="w-100" transaction={row} readOnly={false} />);
				actions.push(<MisappliedPaymentModalLauncher data={row} />);
			}else if( canMisapply ){
				actions.push(<MisappliedPaymentModalLauncher data={row} />);
			}else if( canRefund ){
				actions.push(<RefundModalLauncher transaction={row} readOnly={false} onClick={preventPropagationOnSingleActions} />);
			}
		}else{
			if( canRefund ){
				actions.push(<RefundModalLauncher transaction={row} readOnly={false} onClick={preventPropagationOnSingleActions} />);
			}
		}
	}else{
		actions.push(<RefundModalLauncher transaction={row} readOnly={true} onClick={preventPropagationOnSingleActions} />);
	}

	return <div>
		{
			actions.length === 0 ? <></>
			: actions.length === 1
				? actions[0]
				: (
					<DropdownButton id="dropdown-item-button" title="Choose an Action" onClick={(e): void => e.stopPropagation()}>
						{actions.map((action, idx) => <Dropdown.Item onClick={(e): void => {e.stopPropagation();}} key={idx}>{action}</Dropdown.Item>)}
					</DropdownButton>
				)
		}
	</div>;
}
