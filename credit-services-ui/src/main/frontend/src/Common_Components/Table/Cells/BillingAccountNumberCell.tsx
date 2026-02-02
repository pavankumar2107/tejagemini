import * as React from "react";
import { PaymentDepositType, PaymentMethod } from "../../../enums/research";
import { Allocation, CreditCard, Payment } from "research";
import { CopyableText } from "../../Utilities/CopyableText";
import { useEffect, useState } from "react";

export type BillingAccountNumberCellProps = {
	allocations?: Allocation[];
	billingAccountNumbers?: string[];
};

export function BillingAccountNumberCell( props: BillingAccountNumberCellProps ): JSX.Element {
	const billingAccountNumbers = props.allocations ?
		props.allocations.map(allocation => allocation.ban)
		: props.billingAccountNumbers;

	return (
		<span className="mb-0">
			{
				billingAccountNumbers.map((billingAccountNumber: string, idx: number) => {
					return (
						<span key={idx}>
							<CopyableText key={idx} text={billingAccountNumber} />
							{idx < billingAccountNumbers.length - 1 ? <br /> : <></> }
						</span>
					);
				})
			}
		</span>
	);
}