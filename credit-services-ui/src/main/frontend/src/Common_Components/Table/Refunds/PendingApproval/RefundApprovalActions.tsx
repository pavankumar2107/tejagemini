import {RefundModalLauncher} from "../../../Actions/RefundModalLauncher";
import {PaymentExceptionsStatus, ReversalStatus} from "../../../../enums/research";
import {Form} from "react-bootstrap";
import Icon from "../../../Shared_Page_Parts/Icon";
import * as React from "react";
import {
    ApprovalType,
    ApprovalWrapper
} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {PendingApprovalsStatus} from "../../../../Refund_Portal/Refunds_Pending_Approvals";
import {useAuthDataContext} from "../../../Authentication/AuthDataProvider";
import CreditServicesGlobals from "global";
import {Reversal} from "research";
import {RefundModalHandlers} from "../../../../Refund_Portal/Research/Refund.types";

export function RefundApprovalActions({row, status, isReversal}: {row: ApprovalWrapper; status: PendingApprovalsStatus, isReversal: boolean}) {
    const {auth_data} = useAuthDataContext();
    const currentUser: CreditServicesGlobals.User = auth_data.get_user;
    const reversalId = row.approvalType == ApprovalType.REVERSAL ? (row.approval as Reversal).reversalId : null;
    const approvalType = row.approvalType;
    const reversalStatus = isReversal ? (row.approval as Reversal).status : null;
    const reversal = isReversal? (row.approval as Reversal) : null;
    return (
        <div>
            <RefundModalLauncher
                readOnly={true}
                variant="info"
                transaction={row.transaction.transaction}
                refund={row.transaction.refund}
                reversal={isReversal}
                reversalId={reversalId}
                handlerRefundModal={reversalStatus === ReversalStatus.PENDING_APPROVAL ? RefundModalHandlers.PENDING_APPROVAL : undefined}
                reversalObj={reversal}
                user={currentUser}
            />
            {((status == "pending" || status == "all") && ((row.transaction.refund.status == PaymentExceptionsStatus.PENDING_APPROVAL)) || (isReversal && (row.approval as Reversal).status === ReversalStatus.PENDING_APPROVAL))&&
                ((row.transaction.refund.createdBy.ID != currentUser.ID) || (currentUser.canApproveOwnRefund)) &&
                <Form.Group className="mb-1 mt-1 better-checkbox-with-label-g">
                    <input type="checkbox" data-refund-id={row.transaction.refund.refundRequestId} data-approval-type={approvalType}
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