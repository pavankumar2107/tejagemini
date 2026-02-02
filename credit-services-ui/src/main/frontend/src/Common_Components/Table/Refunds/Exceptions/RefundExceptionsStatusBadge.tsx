import {Badge} from "react-bootstrap";
import {
    RefundStatusColours,
    RefundStatusIcons,
} from "../../../../enums/research-enum-helper";
import Icon from "../../../Shared_Page_Parts/Icon";
import * as React from "react";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";

export function RefundExceptionsStatusBadge({transaction} : {transaction: RefundTransaction}): JSX.Element{
    return (
        <div className="transaction-status-td">
            <Badge variant={Object(RefundStatusColours)[transaction.refund.status]}>
                <Icon name={`ki-${Object(RefundStatusIcons)[transaction.refund.status]}`} colour="inherit" />
                <span> { transaction.refund.status.remove_underscores() }</span>
            </Badge>
        </div>
    );
}