import * as React from "react";
import { FetchInterceptorResponse, register } from "fetch-intercept";
import { toast } from "react-toastify";
import Icon from "../Shared_Page_Parts/Icon";
import CreditServicesGlobals from "global";

interface RestError {
	message: string;
	errorCode: CreditServicesGlobals.InternalErrorCode;
	isDefault: boolean;
}
export class RestErrorHandler {
	private error: Error;
	private message: string;
	private data: RestError;

	constructor(message: string, data: RestError) {
		this.error = new Error(message);
		this.message = message;
		this.data = data;
	}

	public getError(): Error {
		return this.error;
	}

	public getPublicErrorMessage(): string {
		return this.message;
	}

	public getExceptionMessage(): string {
		return this.data?.message;
	}

	public getErrorCode(): CreditServicesGlobals.InternalErrorCode {
		return this.data?.errorCode;
	}

	public isDefault(): boolean {
		return this.data?.isDefault;
	}
}
export interface AbortableResponse extends FetchInterceptorResponse {
	abort: boolean;
}

export interface InterceptorHandlers {
    show_unauthorized_modal: boolean;
}

interface AppState {
    interceptor: () => void;
    handlers: InterceptorHandlers;
}

function interceptor(get_parent_state: AppState, set_parent_state: React.Dispatch<React.SetStateAction<AppState>>): () => void {

	const unregister = register({
		request: function (url: string, config: unknown) {
			// Modify the url or config here
			return [url, config];
		},
    
		requestError: function (error: unknown) {
			// Called when an error occurred during another 'request' interceptor call
			return Promise.reject(error);
		},
    
		response: function (response: AbortableResponse) {
			// Modify the reponse object

			if (response.status === 401) {

				console.debug("Caught a 401");

				set_parent_state({
					interceptor: get_parent_state.interceptor,
					handlers: {
						show_unauthorized_modal: true
					}
				});
                
				response.abort = true;
                
			} else if (response.status === 504) {
				toast.warn(
					<div className="toast-format">
						<Icon name="ki-caution-circle"/> <span>Warning!</span>
						<div>The search request timed out, please try refining to search to be more specific.</div>
					</div>
					, {
						autoClose: 4000
					}
				);

				response.abort = true;
			}

			return response;
		},
    
		responseError: function (error: unknown) {
			// Handle an fetch error
			return Promise.reject(error);
		}
	});
    
	return unregister;
}

export default interceptor;