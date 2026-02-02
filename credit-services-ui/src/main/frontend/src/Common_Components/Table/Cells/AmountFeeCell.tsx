import * as React from "react";

type AmountFeeCellProps = {
	transaction: number;
	fee: number;
	feeReversed: boolean;
};

export function AmountFeeCell(props: AmountFeeCellProps): JSX.Element {
	return <div>
		<p>
			<b>TX:</b><br />${props.transaction.format_money()}
		</p>
		<p>
			<b>Fee:</b><br />
			<span
				className={
					props.feeReversed ? "strike" : ""
				}
			>
				${props.fee.format_money()}
			</span>
		</p>
	</div>;
}