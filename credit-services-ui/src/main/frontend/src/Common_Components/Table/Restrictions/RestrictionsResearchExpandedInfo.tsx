import * as React from "react";
import {
	APIResponseContainer,
	PaymentRestriction,
	PaymentRestrictionEvent,
	Transaction,
} from "research";
import { ChargebackTransaction } from "../../../Chargeback_Portal/Shared_Components/ChargebackInquiriesTable/ChargebackInquiriesTable";
import { PaymentMethod } from "../../../enums/research";
import { AbortableResponse } from "../../Components/Interceptor";
import Spinner from "../../Shared_Page_Parts/Spinner";
import { ConvertTransaction } from "../../Utilities/TransactionExpandedInfo";
import { useEffect } from "react";

export function RestrictionsResearchExpandedInfo({
	row,
}: {
	row: PaymentRestriction;
}): JSX.Element {
	const [chargebackTransactions, setChargebackTransactions] = React.useState<ChargebackTransaction[]>([]);
	const [returnedTransactions, setReturnedTransactions] = React.useState<Transaction[]>([]);
	const [isSearching, setIsSearching] = React.useState(false);

	const containerId = row.restrictionId + "-related-pes";

	useEffect(() => {
		const search_query =
			"?page=1" +
			"&div_id=" +
			row.customerIdentity.spectrumCoreDivisionId +
			"&ban=" +
			row.customerIdentity.billingAccountNumber;

		if (row.type == PaymentMethod.CC) {
			setIsSearching(true);

			let URL = `${BASE_URI}/api/chargebacks${search_query}`;

			if( IS_DEV_MODE === "true" ){
				URL = `${BASE_URI}/public/restrictions-chargebacks.json`;
			}
			// fetch chargebacks
			fetch(URL)
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((data: APIResponseContainer<ChargebackTransaction[]>) => {
					if (data) {
						setChargebackTransactions(data.body);
					}
				})
				.catch((error) => {
					console.error(
						"Unable to get related (chargebacks) payment exceptions: ",
						row,
						error
					);
					setChargebackTransactions([]);
					setReturnedTransactions([]);
				})
				.finally(() => setIsSearching(false));
		} else if (row.type == PaymentMethod.EFT) {
			setIsSearching(true);

			// fetch returns
			fetch(`${BASE_URI}/api/returns${search_query}`)
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((data: APIResponseContainer<Transaction[]>) => {
					if (data) {
						setReturnedTransactions(data.body);
					}
				})
				.catch((error) => {
					console.error(
						"Unable to get related (returns) payment exceptions: ",
						row,
						error
					);
					setChargebackTransactions([]);
					setReturnedTransactions([]);
				})
				.finally(() =>setIsSearching(false));
		}
	}, []);

	return (
		<div>
			<div className="restriction-expanded">
				<span>
					<h4>Event Log</h4>
					<div>
						{row.events ? (
							row.events.map(function (
								event: PaymentRestrictionEvent,
								index: number
							) {
								return (
									<div
										className="restriction-event-container"
										key={`${row.soloAccountId}-${index}`}
									>
										<div className="restriction-event">
											<span>
												<pre>
													{new Date(event.timestamp).toLocaleString(undefined, {
														year: "numeric",
														month: "2-digit",
														day: "2-digit",
														hour: "2-digit",
														minute: "2-digit",
														second: "2-digit",
													})}
												</pre>
											</span>
											<span>{event.action.remove_underscores()}</span>
											<span>
												{event.user?.name?.combined_name ? (
													event.user?.name?.combined_name + "/" + event.user?.ID
												) : (
													<em>Automated.</em>
												)}
											</span>
											<div>{event.note}</div>
										</div>
									</div>
								);
							})
						) : (
							<em>No restriction events.</em>
						)}
					</div>
				</span>
				<span>
					<h4>Related Payment Exceptions</h4>
					<div id={containerId}>
						{ isSearching
							? <Spinner />
							: chargebackTransactions.length > 0
								? chargebackTransactions.map((chargebackTransaction, idx) => (
										<ConvertTransaction
											row={chargebackTransaction.transaction}
											spsTransId={row.spsTransId}
											key={idx}
										/>
									))
								: returnedTransactions.length > 0
									? returnedTransactions.map((returnedTransaction, idx) => (
										<ConvertTransaction
											row={returnedTransaction}
											spsTransId={row.spsTransId}
											key={idx}
										/>
									))
									: <>No related payment exceptions found.</>
						}
					</div>
				</span>
			</div>
		</div>
	);
}
