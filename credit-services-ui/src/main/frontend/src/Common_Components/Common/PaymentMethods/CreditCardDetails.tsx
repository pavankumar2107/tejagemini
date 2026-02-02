import Icon from "../../Shared_Page_Parts/Icon";
import * as React from "react";
import { CreditCard, CreditCardAuth } from "research";

export function CreditCardDetails({ cc }: { cc: CreditCard }): JSX.Element {
	function showPrepaidCardDetailsIfAny(cardAuth: CreditCardAuth): JSX.Element {
		if( cardAuth?.providerIndicatedPrepaid ){
			const details: string[] = ["pre-paid"];

			if( cardAuth.reloadableCard ) {
				details.push( "reloadable" );
			}

			return <em> <small>({details.join(", " )})</small></em>;
		}else {
			return <></>;
		}
	}

	return (
		<p className="mb-0">
			<span>
				<Icon name="ki-credit-card" colour="#353131" />
			</span>
			<span>
				CC{" "}
				<span>
					{cc.cardLastFour}
					{showPrepaidCardDetailsIfAny(cc.cardAuth)}
				</span>
			</span>
		</p>
	);
}