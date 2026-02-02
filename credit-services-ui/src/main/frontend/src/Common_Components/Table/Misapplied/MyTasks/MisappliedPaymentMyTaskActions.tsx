import {MisappliedPaymentModalLauncher} from "../../../Actions/MisappliedPaymentModalLauncher";
import * as React from "react";
import { MisappliedPaymentWithOriginalTransaction } from "research";

export function MisappliedPaymentMyTaskActions(transaction: MisappliedPaymentWithOriginalTransaction) {
    return (
        <div>
            <MisappliedPaymentModalLauncher data={transaction.transaction} readOnly={true}/>
        </div>
    );
}