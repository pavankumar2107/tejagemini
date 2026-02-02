import {
    ApprovalType, ApprovalTypeColour,
    ApprovalWrapper
} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {OptimizedRefundException, Refund, Reversal} from "research";
import {Badge} from "react-bootstrap";
import {
    RefundStatusColours,
    RefundStatusIcons,
    ReversalStatusColours,
    ReversalStatusIcons
} from "../../../../enums/research-enum-helper";
import Icon from "../../../Shared_Page_Parts/Icon";
import * as React from "react";

export function OptimizedRefundApprovalStatusBadge(refund: OptimizedRefundException): JSX.Element{
    const approvalType = refund.reversalId ? ApprovalType.REVERSAL : ApprovalType.REFUND;
    if(approvalType == ApprovalType.REFUND){
        const status = refund.status
        return (
            <div className="transaction-status-td">
                <Badge variant={Object(RefundStatusColours)[status]}>
                    <Icon name={`ki-${Object(RefundStatusIcons)[status]}`} colour="inherit" />
                    <span> { status.remove_underscores() }</span>
                </Badge>
            </div>
        );
    }
    else {
        const reversalStatus = refund.reversalStatus;
        if (!reversalStatus) {
            return <>UNKNOWN</>;
        }
        return (
            <div className="transaction-status-td">
                <Badge variant={Object(ReversalStatusColours)[reversalStatus]}>
                    <Icon name={`ki-${Object(ReversalStatusIcons)[reversalStatus]}`} colour="inherit" />
                    <span> { reversalStatus.remove_underscores() }</span>
                </Badge>
            </div>
        );
    }
}