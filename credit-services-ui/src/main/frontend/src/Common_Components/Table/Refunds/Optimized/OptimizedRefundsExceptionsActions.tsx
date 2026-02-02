import * as React from "react";
import {Button} from "react-bootstrap";
import {ArchivedTransaction, OptimizedRefundException} from "research";
import {AbortableResponse} from "../../../Components/Interceptor";
import {toast} from "react-toastify";
import Icon from "../../../Shared_Page_Parts/Icon";
import {useDispatch} from "react-redux";
import {setDisplayRefundModal} from "../../../../Store/RefundModalReducer";
import {PaymentExceptionsStatus} from "../../../../enums/research";
import {optimizedTransactionColumns} from "../../Optimized/ResearchOptimizedTable";

export function OptimizedRefundsExceptionsActions(readOnly: boolean, transId?: string, optimizedRefund?: OptimizedRefundException, transactionOnly?: boolean, numActions?: number, variant?: string, classes?: string, onClick?: (e: React.MouseEvent) => void) {
    const [isLoading, setIsLoading] = React.useState<boolean>(false);
    const dispatch = useDispatch();
    const transactionId = transId ? transId : optimizedRefund.originalDepositTransId;
    let message: string = "";
    if(numActions){
        if(readOnly){
            message = "View Info";
        }
        else {
            if(numActions > 1) {
                message = "Refund/Reverse";
            }
            else {
                message = "Edit Refund";
            }
        }
    }
    else {
        message = readOnly
            ? "View Info"
            : optimizedRefund.status === PaymentExceptionsStatus.PENDING
                ? "Edit Refund"
                : "Refund/Reverse"
        ;
    }


    if( !variant ){
        if( readOnly ){
            variant = "info";
        }else if( message === "Reverse" ){
            variant = "danger";
        }
    }

    function do_search(transId: string): void {
        setIsLoading(true);
        const path =
            BASE_URI +
            (IS_DEV_MODE === "true"
                ? "/public/archived-transaction-by-trans-id.json"
                : `/api/transactions/v2/${transId}?status=COMPLETE&invert_status=false`);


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
            .then((data) => {
                if (data) {
                    const transaction: ArchivedTransaction = data;
                    if(transactionOnly) {
                        if(transaction){
                            dispatch(setDisplayRefundModal({
                                display: true,
                                transaction: transaction,
                                readOnly: false
                            }));
                        }
                        else {
                            throw new Error(`Unable to get Transaction Details: ${transactionId}`)
                        }
                    }
                    else {
                        const refundMap = transaction.refundsByRefundRequestId;
                        const refund = refundMap[optimizedRefund.refundRequestId];
                        if(refund){
                            dispatch(setDisplayRefundModal({
                                display: true,
                                transaction: transaction,
                                refund: refund,
                                readOnly: true
                            }));
                        }
                        else {
                            throw new Error(`Unable to find Refund: ${optimizedRefund.refundRequestId}`)
                        }
                    }
                }
            })
            .catch((error) => {
                console.error("Unable to open Refund Modal", error);

                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle" /> <span>Error!</span>
                        <div>Unable to open Refund Modal due to a server error.</div>
                    </div>,
                    {
                        autoClose: 4000,
                    }
                );
            })
            .finally(() => setIsLoading(false));
    }

    return (
        <div>
            <Button className={classes} size="sm" variant={variant ?? "primary"} onClick={(e): void => {
                do_search(transactionId)
                if(onClick) {
                    onClick(e)
                }
                }}>{message}</Button>
        </div>
    );
}