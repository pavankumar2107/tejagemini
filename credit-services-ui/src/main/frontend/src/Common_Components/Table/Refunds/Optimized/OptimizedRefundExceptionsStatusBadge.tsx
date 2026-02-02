import {Badge} from "react-bootstrap";
import {
    RefundStatusColours,
    RefundStatusIcons,
} from "../../../../enums/research-enum-helper";
import Icon from "../../../Shared_Page_Parts/Icon";
import * as React from "react";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import {OptimizedRefundException} from "research";

export function OptimizedRefundExceptionsStatusBadge({optimizedRefund} : {optimizedRefund: OptimizedRefundException}): JSX.Element{
    return (
        <div className="transaction-status-td">
            <Badge variant={Object(RefundStatusColours)[optimizedRefund.status]}>
                <Icon name={`ki-${Object(RefundStatusIcons)[optimizedRefund.status]}`} colour="inherit" />
                <span> { optimizedRefund.status.remove_underscores() }</span>
            </Badge>
        </div>
    );
}