import CreditServicesGlobals from "../../interfaces/global";
import { MisappliedPaymentWithOriginalTransaction, MisappliedPaymentUpdate, APIResponseStatus, APIResponseBody, APIResponseContainer, Transaction, Allocation, MisappliedPaymentRequest } from "research";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";
import { SuccessToast, FailureToast } from "../../Common_Components/Components/Toasts";
import { ApprovalSelection } from "./modal";
import { MisappliedOptimizedTableData } from "../../Common_Components/Table/Misapplied/MyTasks/MisappliedPaymentToTableMapping";
import { arrayToMap } from "../../Common_Components/Utilities/ArrayUtilities/BasicArrayUtils";

export function onSubmission(transaction: MisappliedPaymentWithOriginalTransaction, approvalSelection: ApprovalSelection): Promise<boolean> {
	const request: MisappliedPaymentUpdate = {
		approved: approvalSelection == ApprovalSelection.APPROVED
	};

	return new Promise<boolean>((resolve, reject) => {
		fetch(`${BASE_URI}/api/misapplied-payments/${transaction.misappliedPayment.exceptionId}`, {
			method: "PUT",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(request)
		})
			.then((response: AbortableResponse) => {
				if (response.abort) {
				// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (response.ok) {
					return response.json();
				} else {
					throw new Error("Non-200 Response Code");
				}
			})
			.then((result: APIResponseStatus) => {
				if (result && result.success) {
					SuccessToast("Approval decision recorded!");
					resolve(true);
				} else {
					FailureToast("Unable to update approval!");
					reject(new Error("Failed to update approval"));
				}
			})
			.catch((error) => {
				const errorMsg = "Unable to update approval: " + error;
				FailureToast(errorMsg);
				reject(error);
			});
	});
}

export function launchMisappliedModal(transactionId: string, purged: boolean, exceptionId: string): Promise<MisappliedPaymentWithOriginalTransaction> {
	let url: string;

		url = `${BASE_URI}/api/transactions/archived/transactionId/${transactionId}`;
		console.info("Fetching from URL: " + url);
	
		return new Promise<MisappliedPaymentWithOriginalTransaction>((resolve, reject) => {
			fetch(url)
				.then((response: AbortableResponse) => {
					if (response.abort) {
						// abort (we don't have to do anything because it will resolve a promise with value undefined)
					} else if (response.ok) {
						return response.json();
					} else {
						throw new Error("Non-200 Response Code");
					}
				})
				.then((result: Transaction) => {
					if (result) {
						resolve(formatMisappliedPayments(exceptionId, result, purged));
					} else {
						reject(new Error("Failed to fetch transaction"));
					}
				})
				.catch((error) => {
					const errorMsg = "Unable to fetch transaction: " + error;
					FailureToast(errorMsg);
					reject(error);
				});
		});
	
}


function formatMisappliedPayments(exceptionId: string, originalTransaction: Transaction, purged: boolean): MisappliedPaymentWithOriginalTransaction{
			let mapsByExceptionId :Record<string, MisappliedPaymentRequest[]> = {};
			const misappliedPayments: MisappliedPaymentRequest[] = [];
			const transactionAllocations: Allocation[] = [];
			// get only the exception related to exception id
			let mapGroup ;
			let misappliedPaymentRequest;
			// TODO: can remove map , once verified after testing that the exceptionId is unique in both purged and non-purged scenarios.
			if (purged){
				mapsByExceptionId = arrayToMap(originalTransaction.misappliedPayments, i => i.exceptionId);
				misappliedPaymentRequest = getMapRequestFromExceptionId(mapsByExceptionId[exceptionId]);
			}else {
				mapsByExceptionId = arrayToMap(originalTransaction.paymentExceptions.misappliedPayments, i => i.exceptionId);
				mapGroup = mapsByExceptionId[exceptionId];
				misappliedPaymentRequest = mapGroup[0];
				}
			
			misappliedPayments.push(misappliedPaymentRequest);
			
			misappliedPaymentRequest.allocations.forEach(allocation => {
				if (allocation.amount > 0) transactionAllocations.push(allocation);
			});
			const misappliedPaymentWithOriginalTransaction: MisappliedPaymentWithOriginalTransaction = {
				misappliedPayment: { ...misappliedPaymentRequest },
				transaction: originalTransaction
			};
			misappliedPaymentWithOriginalTransaction.transaction.paymentExceptions.misappliedPayments = misappliedPayments;
			misappliedPaymentWithOriginalTransaction.transaction.paymentTransaction.allocations = transactionAllocations;
			return misappliedPaymentWithOriginalTransaction;

	}

	
	function getMapRequestFromExceptionId(mapGroup: MisappliedPaymentRequest[]): MisappliedPaymentRequest {
		const baseMisappliedPayment = mapGroup?.[0];
		const mapsByBan = arrayToMap(mapGroup, i => i.allocations[0].ban);
		baseMisappliedPayment.allocations = getMapAllocations(mapsByBan);
		
		baseMisappliedPayment.amount = 0;
		baseMisappliedPayment.allocations.forEach(allocation => {
			baseMisappliedPayment.amount += allocation.amount;
		});
		return baseMisappliedPayment;
	}

	function getMapAllocations(mapsByBan: Record<string, MisappliedPaymentRequest[]>): Allocation[]{
		const validAllocations: Allocation[] = [];
		for(const key in mapsByBan){
			const mapRequests = mapsByBan[key];
			let originalAmount = 0;
			if(mapRequests.length === 1){
				const mapRequest = mapRequests[0];
				const allocation = mapRequest.allocations[0];
				if(allocation.amount < 0){
					const zeroAlloc = mapRequests[0].allocations[0];
					zeroAlloc.amount = 0;
					originalAmount += -(allocation.amount);
					validAllocations.push(zeroAlloc);
				}
				else {
					validAllocations.push(allocation);
				}
			}
			else {
				let chosenAllocation: Allocation;
				for(let i = 0; i < mapRequests.length; i++){
					const currentAllocation= mapRequests[i].allocations[0];
					if(currentAllocation.amount < 0){
						originalAmount += -(currentAllocation.amount);
						currentAllocation.amount = 0;
						chosenAllocation = currentAllocation;
					}
					else {
						chosenAllocation = currentAllocation;
						break;
					}
				}
				chosenAllocation.originalAmount = originalAmount;
				validAllocations.push(chosenAllocation);
			}
		}
		return validAllocations;
	}
