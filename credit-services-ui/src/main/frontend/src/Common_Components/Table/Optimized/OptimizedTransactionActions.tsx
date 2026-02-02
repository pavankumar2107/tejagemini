import * as React from "react";
import { RestrictedAction } from "../../Actions/RestrictedAction";
import { PaymentMethod } from "../../../enums/research";
import {CreditCard, OptimizedTransaction, Transaction} from "research";
import {
    MisappliedPaymentModalLauncher,
    shouldShowMisappliedPaymentsActionButton,
} from "../../Actions/MisappliedPaymentModalLauncher";
import { SiteConfig } from "../../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../SiteConfig/SiteConfigProvider";
import { RefundModalLauncher } from "../../Actions/RefundModalLauncher";
import {Button, Dropdown} from "react-bootstrap";
import { DropdownButton } from "react-bootstrap";
import AuthenticationHandler from "../../Authentication/AuthenticationHandler";
import { useAuthDataContext } from "../../Authentication/AuthDataProvider";
import {
    OptimizedMisappliedPaymentModalLauncher,
    shouldShowOptimizedMisappliedPaymentsActionButton
} from "../../Actions/OptimizedMisappliedPaymentModalLauncher";
import {OptimizedRefundsExceptionsActions} from "../Refunds/Optimized/OptimizedRefundsExceptionsActions";

export const preventPropagationOnSingleActions = (e: React.MouseEvent): void => e.stopPropagation();

export function OptimizedTransactionActions(row: OptimizedTransaction, misappliedPaymentsEnabled: boolean): JSX.Element {
    const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
    const {auth_data} = useAuthDataContext();
    const canMisapply = auth_data.get_user.permissions.includes("credit-services.misapplied-payments.create");
    const canRefund = auth_data.get_user.permissions.includes("credit-services.refunds.create");
    const refundable = row.refundableFlag === null ? true : row.refundableFlag;

    const restrictedDivisionToolTipId = "restricted-division-tooltip";
    const restrictedDivisionToolTipMessage = "Actions on this transaction are restricted. This is typically due to the account being migrated out of ICOMS.";

    const actions: JSX.Element[] = [];

    if( row.allocations.some(allocation => siteConfig.general.restrictedDivisionIds?.includes(allocation.spectrumCoreDivisionId)) ){
        actions.push((<RestrictedAction
            id={restrictedDivisionToolTipId}
            message={restrictedDivisionToolTipMessage}
            onClick={preventPropagationOnSingleActions}
        />));
    }else if((row.paymentType === "CARD")
        && (row.prepaid)
        && (!row.reloadableCard)){
        if(canMisapply){
            if( shouldShowOptimizedMisappliedPaymentsActionButton(misappliedPaymentsEnabled, row) ){
                actions.push(<OptimizedMisappliedPaymentModalLauncher data={row} />);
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
    }else if(refundable){
        if( shouldShowOptimizedMisappliedPaymentsActionButton(misappliedPaymentsEnabled, row) ){
            if( canMisapply && canRefund ){
                actions.push(OptimizedRefundsExceptionsActions(false, row.transId, null, true, 2, null, "w-100"));
                actions.push(<OptimizedMisappliedPaymentModalLauncher data={row} />);
            }else if( canMisapply ){
                actions.push(<OptimizedMisappliedPaymentModalLauncher data={row} />);
            }else if( canRefund ){
                actions.push(OptimizedRefundsExceptionsActions(false, row.transId, null, true,1, null, null, preventPropagationOnSingleActions));
            }
        }else{
            if( canRefund ){
                actions.push(OptimizedRefundsExceptionsActions(false, row.transId, null, true,1, null, null, preventPropagationOnSingleActions));
            }
        }
    }else{
        actions.push(OptimizedRefundsExceptionsActions(true, row.transId, null, true, 1, null, null, preventPropagationOnSingleActions));
    }

    return <div>
        {
            !row.purgeFlag ? (
                actions.length === 0 ? <></>
                    : actions.length === 1
                        ? actions[0]
                        : (
                            <DropdownButton id="dropdown-item-button" title="Choose an Action" onClick={(e): void => e.stopPropagation()}>
                                {actions.map((action, idx) => <Dropdown.Item onClick={(e): void => {e.stopPropagation();}} key={idx}>{action}</Dropdown.Item>)}
                            </DropdownButton>
                        )
            ) : <Button variant={"Danger"} disabled={true}>Archived</Button>

        }

    </div>;
}
