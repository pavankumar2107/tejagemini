import {Transaction} from "research";
import {AbortableResponse} from "../../Common_Components/Components/Interceptor";
import { ReturnModalProps, ReturnModalState } from "../Shared_Components/ReturnModal/ReturnModal";
import { FailureToast } from "../../Common_Components/Components/Toasts";

export function HandleReturnExceptionsSave(transaction: Transaction, notes: string): Promise<any> {
	console.debug("HandleReturnExceptionsTableModalSave", transaction);

	return new Promise<any>((resolve, reject) => {
		const transactionId = transaction.paymentTransaction.cpsTransId;

		console.debug("Submitting approval", transactionId, notes);

		fetch(`${BASE_URI}/api/returns/exceptions/${transactionId}`,
			{
				method: "PUT",
				headers: {
					"Content-Type": "application/json"
				},
				body: JSON.stringify({
					markAsHandled: true,
					notes: notes
				})
			}
		)
			.then((response: AbortableResponse) => {
				let results: any;

				if (response.abort) {
					// abort (we don't have to do anything because it will resolve a promise with value undefined)
				} else if (!response.ok) {
					reject("Non-200 Response Code");
				} else {
					results = response.json();
				}

				resolve(results);
			});
	});
}

export function HandleReturnExceptionsTableModalSave(state: any, modal_state: ReturnModalState, transaction: Transaction, modal_props: ReturnModalProps, maxCommentLength: number): Promise<any> {
	console.debug("HandleReturnExceptionsTableModalSave", state, modal_state, transaction, modal_props);

	const modified_state = { ... state };
	const notes_element: HTMLTextAreaElement = document.getElementById("return-notes") as HTMLTextAreaElement;
	const notes = notes_element.value;

	if (notes.length == 0) {
		alert("You must enter some notes about how this exception was handled.");
		return Promise.reject(false);
	}else if( notes.length > maxCommentLength ){
		alert("Your notes must be no more than 255 characters.");
		return Promise.reject(false);
	}

	return new Promise<any>((resolve, reject) => {
		HandleReturnExceptionsSave(transaction, notes)
			.then(() => {
				modified_state.display_return_modal = false;
				resolve(modified_state);
			})
			.catch(error => {
				console.error("Unable to post exception update.");

				FailureToast(
					"Unable to approve exception.",
					5000
				);

				reject(error);
			});
	});
}
