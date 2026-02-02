import * as React from "react";
import {ArchivedTransaction, OptimizedTransaction, Transaction} from "research";
import { Button } from "react-bootstrap";
import { ActionProp } from "./TableActionProp.types";
import { useEffect } from "react";
import { SiteConfig } from "../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../SiteConfig/SiteConfigProvider";
import {PaymentExceptionsStatus, TransactionStatus} from "../../enums/research";
import { useDispatch } from "react-redux";
import { setDisplayMisappliedPaymentModal } from "../../Store/MainResearchReducer";
import {AbortableResponse} from "../Components/Interceptor";
import {setDisplayRefundModal} from "../../Store/RefundModalReducer";
import {toast} from "react-toastify";
import Icon from "../Shared_Page_Parts/Icon";

export function shouldShowOptimizedMisappliedPaymentsActionButton(misappliedPaymentsEnabled: boolean, transaction: OptimizedTransaction): boolean {
    const incompleteMisappliedPaymentsCount = transaction.incompleteMisappliedPaymentsCount ? transaction.incompleteMisappliedPaymentsCount : 0;
    const nonMisappliedPaymentsCount = transaction.nonMisappliedPaymentsCount ? transaction.nonMisappliedPaymentsCount : 0;
    const priorReturnFlag = transaction.priorReturnFlag ? transaction.priorReturnFlag : false;
    return misappliedPaymentsEnabled && (
        incompleteMisappliedPaymentsCount + nonMisappliedPaymentsCount === 0
    ) && !priorReturnFlag;
}
export function OptimizedMisappliedPaymentModalLauncher({data}: ActionProp<OptimizedTransaction>): JSX.Element {
    const dispatch = useDispatch();

    const [isLoading, setIsLoading] = React.useState(false);


    function openModal(): void{
        setIsLoading(true);
        let path =
            BASE_URI +
            (IS_DEV_MODE === "true"
                ? "/public/archived-transaction-by-trans-id.json"
                : `/api/transactions/v2/${data.transId}`);

        if(data.status !== undefined && data.status !== TransactionStatus.COMPLETE) {
            path += `?status=COMPLETE&invert_status=true`;
        }
        else {
            path += `?status=COMPLETE&invert_status=false`;
        }


        fetch(path)
            .then((response: AbortableResponse) => {
                if (response.abort) {
                    // abort (we don't have to do anything because it will resolve a promise with value undefined)
                } else if (response.ok) {
                    return response.json();
                } else {
                    throw new Error("Non-200 Response Code");
                }
            })
            .then((result) => {
                if (result) {
                    const transaction: ArchivedTransaction = result;
                    if(transaction){
                        dispatch(setDisplayMisappliedPaymentModal({
                            display: true,
                            transaction: transaction
                        }));
                    }
                    else {
                        throw new Error(`Unable to get Transaction Details: ${data.transId}`)
                    }
                }
            })
            .catch((error) => {
                console.error("Unable to open open Misapplied Payment Modal", error);

                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle" /> <span>Error!</span>
                        <div>Unable to open Misapplied Payment Modal due to a server error.</div>
                    </div>,
                    {
                        autoClose: 4000,
                    }
                );
            })
            .finally(() => setIsLoading(false));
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
