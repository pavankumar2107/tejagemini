import * as React from "react";
import { useEffect, useState } from "react";
import {ArchivedPaymentExceptions, CreditCard, CreditCardChargeback, OptimizedTransaction, Transaction} from "research";
import { ChargebackStatus, PaymentExceptionsStatus, PaymentMethod } from "../../../enums/research";
import { Badge } from "react-bootstrap";
import { TransactionStatusColours, TransactionStatusIcons } from "../../../enums/research-enum-helper";
import Icon from "../../Shared_Page_Parts/Icon";

export type OptimizedTransactionStatusCellProps = {
    transaction: OptimizedTransaction;
};

export function OptimizedTransactionStatusCell({ transaction }: OptimizedTransactionStatusCellProps): JSX.Element {
    const [hasChargeback, setHasChargeback] = React.useState(false);
    const [chargebackInProgress, setChargebackInProgress] = React.useState(false);
    const [paymentMethod, setPaymentMethod] = React.useState<PaymentMethod>(PaymentMethod[transaction.paymentType as keyof typeof PaymentMethod]);
    const [hasRefundException, setHasRefundException] = useState(transaction.hasRefundException);
    const [hasActiveRefundException, setHasActiveRefundException] = useState(transaction.hasActiveRefundException);

    const [statusPrefix, setStatusPrefix] = useState<JSX.Element|undefined>();

    useEffect(() => {
        setPaymentMethod(PaymentMethod[transaction.paymentType as keyof typeof PaymentMethod]);
    }, [transaction.paymentType]);

    useEffect(() => {
        if( paymentMethod === PaymentMethod.CC ){

            //Code block to set chargeback status in Archvied tab
            if(transaction.purgeFlag && transaction.chargebacks){
                let archived_chargeback_in_progress = false;
                if (transaction.chargebackInProgress) {
                    archived_chargeback_in_progress = true;
                }
                setHasChargeback(transaction.purgeFlag && transaction.chargebacks);
                setChargebackInProgress( archived_chargeback_in_progress );
            }
            else{//Code block to set chargeback status in Recent tab
                setHasChargeback(transaction.chargebacks );
                setChargebackInProgress( transaction.chargebackInProgress);
            }
        }else{
            setHasChargeback(false);
            setChargebackInProgress(false);
        }
    }, [paymentMethod, transaction.paymentType]);

    useEffect(() => {
        if( hasActiveRefundException === false ){
            if( hasRefundException ){
                setStatusPrefix(<Badge className="stacked-status" variant="dark">REFUND EXCEPTION<br />RESOLVED</Badge>);
            }else if(hasChargeback){
                if(chargebackInProgress){
                    setStatusPrefix(<Badge className="stacked-status" variant="danger">CHARGEBACK IN PROGRESS</Badge>);
                }else{
                    setStatusPrefix(<Badge className="stacked-status" variant="dark">CHARGEBACK RESOLVED</Badge>);
                }
            }
        }else{
            setStatusPrefix(undefined);
        }
    }, [hasChargeback, chargebackInProgress, hasActiveRefundException, hasRefundException]);

    return <>
        {
            hasActiveRefundException
                ? (
                    <div className="transaction-status-td">
                        <Badge className="stacked-status" variant="danger">UNHANDLED REFUND<br />EXCEPTION</Badge>
                    </div>
                )
                : <div className="transaction-status-td">
                    {
                        statusPrefix
                    }
                    <Badge variant={Object(TransactionStatusColours)[transaction.status]}><Icon
                        name={`ki-${Object(TransactionStatusIcons)[transaction.status]}`} colour="inherit" />
                        <span>{transaction.status.remove_underscores()}</span></Badge>
                </div>
        }
    </>;
}
