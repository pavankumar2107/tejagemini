import {RefundModalLauncher} from "../../../Actions/RefundModalLauncher";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import * as React from "react";

export function RefundExceptionsActions(transaction: RefundTransaction) {
    return (
        <div>
            <RefundModalLauncher transaction={transaction.transaction} refund={transaction.refund} variant="info" readOnly={true} />
        </div>
    );
}