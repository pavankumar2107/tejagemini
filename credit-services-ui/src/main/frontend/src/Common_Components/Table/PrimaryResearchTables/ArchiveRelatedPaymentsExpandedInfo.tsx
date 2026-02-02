import * as React from "react";
import { ConvertTransaction } from "../../Utilities/TransactionExpandedInfo";
import { SiteConfig } from "../../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../SiteConfig/SiteConfigProvider";
import { ArchivedRelatedPaymentsTableData } from "./ArchivedRelatedPaymentsTable";
import { toast } from "react-toastify";
import Icon from "../../Shared_Page_Parts/Icon";
import {
	Allocation,
	CreditCard,
	CreditCardChargeback,
	ElectronicFundsTransfer,
	ElectronicFundsTransferReturn,
	MisappliedPaymentRequest,
	Refund,
	Refunds,
	Transaction,
} from "research";
import { AbortableResponse } from "../../Components/Interceptor";
import { PaymentMethod } from "../../../enums/research";
import { arrayToMap } from "../../Utilities/ArrayUtilities/BasicArrayUtils";
import { useEffect, useState } from "react";
import { basicClone } from "../../../classes/common";

export function ArchiveRelatedPaymentsExpandedInfo({
	archivedTableData,
}: {
	archivedTableData: ArchivedRelatedPaymentsTableData;
}): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	const [transaction, setTransaction] = React.useState<Transaction>(
		basicClone(archivedTableData.transaction)
	);

	let paymentExceptionError = false;
	const [hasError, setHasError] = useState(false);
	const [errors, setErrors] = useState<Error[]>([]);

	function getMapAllocations(
		mapsByBan: Record<string, MisappliedPaymentRequest[]>
	): Allocation[] {
		const validAllocations: Allocation[] = [];

		for (const key in mapsByBan) {
			const mapRequests = mapsByBan[key];

			if (mapRequests.length == 1) {
				const mapRequest = mapRequests[0];
				const allocation = mapRequest.allocations[0];

				if (allocation.amount < 0) {
					const zeroAlloc = mapRequests[0].allocations[0];
					zeroAlloc.amount = 0;
					validAllocations.push(zeroAlloc);
				} else {
					validAllocations.push(allocation);
				}
			} else {
				let chosenAllocation: Allocation;

				for (let i = 0; i < mapRequests.length; i++) {
					const currentAllocation = mapRequests[i].allocations[0];

					if (currentAllocation.amount < 0) {
						currentAllocation.amount = 0;
						chosenAllocation = currentAllocation;
					} else {
						chosenAllocation = currentAllocation;
						break;
					}
				}

				validAllocations.push(chosenAllocation);
			}
		}

		return validAllocations;
	}

	function getMapRequestFromExceptionId(
		mapGroup: MisappliedPaymentRequest[]
	): MisappliedPaymentRequest {
		const baseMisappliedPayment = mapGroup[0];
		baseMisappliedPayment.amount = 0;

		const mapsByBan = arrayToMap(mapGroup, (i) => i.allocations[0].ban);
		baseMisappliedPayment.allocations = getMapAllocations(mapsByBan);
		baseMisappliedPayment.allocations.forEach((allocation) => {
			baseMisappliedPayment.amount += allocation.amount;
		});

		return baseMisappliedPayment;
	}

	function formatMisappliedPayments(
		misappliedPaymentArray: MisappliedPaymentRequest[]
	): void {
		if (archivedTableData.hasArchivedPaymentExceptions.hasMisapplied) {
			const mapsByExceptionId = arrayToMap(
				misappliedPaymentArray,
				(i) => i.exceptionId
			);
			const misappliedPayments: MisappliedPaymentRequest[] = [];
			const transactionAllocations: Allocation[] = [];

			for (const key in mapsByExceptionId) {
				const mapGroup = mapsByExceptionId[key];
				const misappliedPaymentRequest = getMapRequestFromExceptionId(mapGroup);
				misappliedPayments.push(misappliedPaymentRequest);
			}

			//Setting payment allocations for transaction row (green section)
			misappliedPayments.sort(function (a, b) {
				return a.createdAt.valueOf() - b.createdAt.valueOf();
			});

			const mostRecentMap = misappliedPayments[misappliedPayments.length - 1];
			mostRecentMap.allocations.forEach((allocation) => {
				if (allocation.amount > 0) transactionAllocations.push(allocation);
			});

			setTransaction((prev) => {
				const newTransaction = basicClone(prev);
				newTransaction.paymentExceptions.misappliedPayments =
					misappliedPayments;
				newTransaction.paymentTransaction.allocations = transactionAllocations;

				return newTransaction;
			});
		}
	}

	function retrieveChargebacks(): Promise<boolean | Error> {
		return new Promise<boolean | Error>((resolve, _) => {
			if (!archivedTableData.hasArchivedPaymentExceptions.hasChargebacks) {
				resolve(true);
			} else {
				fetch(
					`${BASE_URI}/api/chargebacks/archived/${encodeURIComponent(archivedTableData.transaction.paymentTransaction.cpsTransId)}`
				)
					.then((response: AbortableResponse) => {
						if (response.abort) {
							// abort (we don't have to do anything because it will resolve a promise with value undefined)
						} else if (response.ok) {
							return response.json();
						} else {
							throw new Error("Non-200 Response Code");
						}
					})
					.then((data: CreditCardChargeback[]) => {
						if (data) {
							if (
								transaction.paymentTransaction.payment
									.paymentMethodIdentifier == PaymentMethod.CC
							) {
								data.forEach((chargeback) => {
									chargeback.allocations =
										transaction.paymentTransaction.allocations;
								});

								// combine chargebacks with the same initial sequence number
								// eslint-disable-next-line @typescript-eslint/no-explicit-any
								const distinctChargebacks: any = {};
								data.forEach((creditCardChargeback) => {
									const chargeback =
										distinctChargebacks[
											creditCardChargeback.initialSequenceNumber
										];
									if (!chargeback) {
										distinctChargebacks[
											creditCardChargeback.initialSequenceNumber
										] = creditCardChargeback;
									} else {
										chargeback.events.push(creditCardChargeback.events[0]);
									}
								});

								setTransaction((prev) => {
									const newTransaction = basicClone(prev);
									(
										newTransaction.paymentTransaction.payment
											.paymentMethodInfo as CreditCard
									).cardChargebacks = Object.values(distinctChargebacks);

									return newTransaction;
								});

								resolve(true);
								return;
							}
						}
						resolve(new Error("Missing Chargeback PE entry."));
					})
					.catch((error: Error) => {
						console.error("Unable to retrieve chargebacks:", error);

						paymentExceptionError = true;

						resolve(new Error("There was an error retrieving chargebacks"));
					});
			}
		});
	}

	function retrieveRefunds(): Promise<boolean | Error> {
		return new Promise<boolean | Error>((resolve, _) => {
			if (!archivedTableData.hasArchivedPaymentExceptions.hasRefunds) {
				resolve(true);
			} else {
				fetch(
					`${BASE_URI}/api/refunds/archived/${encodeURIComponent(transaction.paymentTransaction.cpsTransId)}`
				)
					.then((response: AbortableResponse) => {
						if (response.abort) {
							// abort (we don't have to do anything because it will resolve a promise with value undefined)
						} else if (response.ok) {
							return response.json();
						} else {
							throw new Error("Non-200 Response Code");
						}
					})
					.then((data: Refund[]) => {
						if (data) {
							const refunds: Refunds = {};

							data.forEach((refund) => {
								refund.allocations = transaction.paymentTransaction.allocations;
								refund.allocations.forEach(
									(allocation) => (allocation.amount = refund.amount)
								);

								refunds[refund.refundRequestId] = refund;
							});

							setTransaction((prev) => {
								const newTransaction = basicClone(prev);
								newTransaction.refunds = refunds;

								return newTransaction;
							});

							resolve(true);
							return;
						}
						resolve(new Error("Missing Refunds PE entries."));
					})
					.catch((error: Error) => {
						console.error("Unable to retrieve refunds:", error);

						paymentExceptionError = true;
						resolve(new Error("There was an error retrieving refunds"));
					});
			}
		});
	}

	function retrieveMisappliedPayments(): Promise<boolean | Error> {
		return new Promise<boolean | Error>((resolve, _) => {
			if (!archivedTableData.hasArchivedPaymentExceptions.hasMisapplied) {
				resolve(true);
			} else {
				fetch(
					`${BASE_URI}/api/misapplied-payments/archived/${encodeURIComponent(transaction.paymentTransaction.cpsTransId)}`
				)
					.then((response: AbortableResponse) => {
						if (response.abort) {
							// abort (we don't have to do anything because it will resolve a promise with value undefined)
						} else if (response.ok) {
							return response.json();
						} else {
							throw new Error("Non-200 Response Code");
						}
					})
					.then((data: MisappliedPaymentRequest[]) => {
						if (data && data.length > 0) {
							formatMisappliedPayments(data);
							resolve(true);
							return;
						} else {
							resolve(true);
						}
					})
					.catch((error: Error) => {
						console.error("Unable to retrieve misapplied payments", error);

						paymentExceptionError = true;

						resolve(
							new Error(
								"There was an error retrieving misapplied payment information"
							)
						);
					});
			}
		});
	}

	function retrieveReturn(): Promise<boolean | Error> {
		return new Promise<boolean | Error>((resolve, _) => {
			if (!archivedTableData.hasArchivedPaymentExceptions.hasReturn) {
				resolve(true);
			} else {
				fetch(
					`${BASE_URI}/api/returns/archived/${encodeURIComponent(transaction.paymentTransaction.cpsTransId)}`
				)
					.then((response: AbortableResponse) => {
						if (response.abort) {
							return response.json();
							// abort (we don't have to do anything because it will resolve a promise with value undefined)
						} else if (response.ok) {
							return response.json();
						} else {
							throw new Error("Non-200 Response Code");
						}
					})
					.then((data: ElectronicFundsTransferReturn) => {
						if (data) {
							if (
								transaction.paymentTransaction.payment
									.paymentMethodIdentifier == PaymentMethod.EFT
							) {
								setTransaction((prev) => {
									const newTransaction = basicClone(prev);
									(
										newTransaction.paymentTransaction.payment
											.paymentMethodInfo as ElectronicFundsTransfer
									).return = data;

									return newTransaction;
								});

								resolve(true);
								return;
							}
						}
						resolve(new Error("Missing Returns PE entries."));
					})
					.catch((error: Error) => {
						console.error("Unable to retrieve return information:", error);

						paymentExceptionError = true;

						resolve(
							new Error("There was an error retrieving return information")
						);
					});
			}
		});
	}

	useEffect(() => {
		Promise.all([
			retrieveChargebacks(),
			retrieveRefunds(),
			retrieveReturn(),
			retrieveMisappliedPayments(),
		]).then((promises) => {
			if (paymentExceptionError) {
				toast.error(
					<div className="toast-format">
						<Icon name="ki-caution-circle" /> <span>Error!</span>
						<div>Unable to retrieve payment exception data.</div>
					</div>,
					{
						autoClose: 10000,
					}
				);
			}

			setHasError(promises.some((s) => s !== true));
			setErrors(promises.filter((s) => s !== false) as Error[]);
		});
	}, []);

	return (
		<ConvertTransaction
			canReverseRefund={false}
			row={transaction}
			siteConfig={siteConfig}
			isArchive={true}
		/>
	);
}
