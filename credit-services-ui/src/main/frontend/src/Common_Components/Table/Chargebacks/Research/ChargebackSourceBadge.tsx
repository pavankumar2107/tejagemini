import {ChargebackTransaction} from "../Research/BaseResearchChargebacksTable";
import {Badge} from "react-bootstrap";
import * as React from "react";

export function ChargebackSourceBadge(chargebackTransaction: ChargebackTransaction): JSX.Element {
    return (
        <span><Badge variant="dark">{chargebackTransaction.chargeback.source}</Badge></span>
    );
}