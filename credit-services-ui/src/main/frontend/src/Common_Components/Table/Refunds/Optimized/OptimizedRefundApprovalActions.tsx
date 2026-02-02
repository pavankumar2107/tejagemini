import {PaymentExceptionsStatus, ReversalStatus} from "../../../../enums/research";
import {Button, Form} from "react-bootstrap";
import Icon from "../../../Shared_Page_Parts/Icon";
import * as React from "react";
import {ApprovalType} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {PendingApprovalsStatus} from "../../../../Refund_Portal/Refunds_Pending_Approvals";
import {useAuthDataContext} from "../../../Authentication/AuthDataProvider";
import CreditServicesGlobals from "global";
import {ArchivedTransaction, OptimizedRefundException, Reversal} from "research";
import {RefundModalHandlers} from "../../../../Refund_Portal/Research/Refund.types";
import {AbortableResponse} from "../../../Components/Interceptor";
import {setDisplayRefundModal} from "../../../../Store/RefundModalReducer";
import {toast} from "react-toastify";
import {useDispatch} from "react-redux";

export function OptimizedRefundApprovalActions({row, status, isReversal, readOnly, classes, variant}: {row: OptimizedRefundException; status: PendingApprovalsStatus, isReversal: boolean, readOnly: boolean, classes?: string, variant?: string}) {
    const [isLoading, setIsLoading] = React.useState<boolean>(false);
    const dispatch = useDispatch();
    const {auth_data} = useAuthDataContext();
    const currentUser: CreditServicesGlobals.User = auth_data.get_user;
    const reversalId = row.reversalId ? row.reversalId : null;
    const approvalType = row.reversalId ? "REVERSAL" : "REFUND";
    const reversalStatus = isReversal ? row.reversalStatus : null;
    const message = readOnly ? "View Info"
            : row.status === PaymentExceptionsStatus.PENDING
                ? "Edit Refund"
                : "Refund/Reverse"

    let reversal: Reversal;
    if(isReversal) {
        reversal =  {
            paymentAllocations: row.allocations,
            needsApproval: true,
            approvedBy: currentUser,
            submittedBy: currentUser,
            timestamp: row.createdAt,
            reversalId: row.reversalId,
            notes: ""
        }
    }

    function do_search(transId: string): void {
        console.log("DOING SEARCH")
        setIsLoading(true);
        const path =
            BASE_URI +
            (IS_DEV_MODE === "true"
                ? "/public/archived-transaction-by-trans-id.json"
                : `/api/transactions/v2/${transId}`);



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
                    const refundMap = transaction.refundsByRefundRequestId;
                    const refund = refundMap[row.refundRequestId];
                    if(refund){
                        dispatch(setDisplayRefundModal({
                            display: true,
                            transaction: transaction,
                            refund: refund,
                            readOnly: true,
                            reversal: isReversal,
                            reversalId: row.reversalId,
                            handlerRefundModal: (row.status === PaymentExceptionsStatus.PENDING_APPROVAL || row.reversalStatus === ReversalStatus.PENDING_APPROVAL) ? RefundModalHandlers.PENDING_APPROVAL : undefined,
                            reversalObj: reversal,
                            user: currentUser,
                        }))
                    }
                    else {
                        throw new Error(`Unable to find Refund: ${row.refundRequestId}`)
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
                do_search(row.originalDepositTransId)
            }}>{message}</Button>
            {((status == "pending" || status == "all") && ((row.status == PaymentExceptionsStatus.PENDING_APPROVAL)) || row.reversalStatus === ReversalStatus.PENDING_APPROVAL)&&
                ((row.userId != currentUser.ID) || (currentUser.canApproveOwnRefund)) &&
                <Form.Group className="mb-1 mt-1 better-checkbox-with-label-g">
                    <input type="checkbox" data-refund-id={row.refundRequestId} data-approval-type={approvalType}
                           className="form-check-input mass-adjust-checkbox" />

                    <Form.Label className="mb-0 checkbox-container-label">
									<span className="muxed-check" onClick={
                                        (e): void => {
                                            const target = e.target as HTMLLabelElement;
                                            const label = target.closest(".checkbox-container-label");
                                            const input = label.previousSibling as HTMLInputElement;
                                            input.checked = !input.checked;
                                        }
                                    }>
										<Icon name="ki-checkmark"/>
									</span>
                    </Form.Label>
                </Form.Group>
            }
        </div>
    );
}