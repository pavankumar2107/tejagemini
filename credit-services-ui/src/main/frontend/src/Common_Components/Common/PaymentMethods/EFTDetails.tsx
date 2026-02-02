import Icon from "../../Shared_Page_Parts/Icon";
import * as React from "react";
import { ElectronicFundsTransfer } from "research";

export function EFTDetails({ eft }: { eft: ElectronicFundsTransfer }): JSX.Element {
	return <p className="mb-0"><span><Icon name="ki-bank" colour="#353131" /></span>
		<span>EFT <span>{eft.maskedAccountNumber.toString().substring(eft.maskedAccountNumber.toString().length - 4)}</span></span>
	</p>;
}