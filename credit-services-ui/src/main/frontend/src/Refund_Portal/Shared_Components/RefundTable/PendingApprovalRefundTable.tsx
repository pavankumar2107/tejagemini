import * as React from "react";
import {Dispatch} from "react";

import "react-bootstrap-table-next/dist/react-bootstrap-table2.min.css";


import { Refund, Reversal, Transaction} from "research";




export interface RefundTransaction {
	refund: Refund;
	transaction: Transaction;
}

export interface ApprovalWrapper {
	key: string;
	transaction: RefundTransaction;
	approval: Refund | Reversal;
	approvalType: ApprovalType;
}

export enum ApprovalType {
	REFUND = "REFUND",
	REVERSAL = "REVERSAL"
}

export enum ApprovalTypeColour {
	REFUND = "primary",
	REVERSAL = "danger"
}

export function getType(approval: Refund | Reversal): ApprovalType {
	if ((approval as Refund).refundRequestId) {
		return ApprovalType.REFUND;
	} else if ((approval as Reversal).reversalId) {
		return ApprovalType.REVERSAL;
	}
	return null;
}