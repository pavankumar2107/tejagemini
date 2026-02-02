import {
    ApprovalType,
    ApprovalWrapper
} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {Refund, Reversal} from "research";
import {Badge} from "react-bootstrap";
import {
    RefundStatusColours,
    RefundStatusIcons,
    ReversalStatusColours,
    ReversalStatusIcons
} from "../../../../enums/research-enum-helper";
import Icon from "../../../Shared_Page_Parts/Icon";
import * as React from "react";

export function RefundApprovalStatusBadge(approval: ApprovalWrapper): JSX.Element{
    const approvalType = approval.approvalType;
    if(approvalType == ApprovalType.REFUND){
        const status = (approval.approval as Refund).status;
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
        const reversalStatus = (approval.approval as Reversal).status;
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