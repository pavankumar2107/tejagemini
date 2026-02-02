// eslint-disable-next-line @typescript-eslint/no-namespace
namespace CreditServicesGlobals {
	export enum Role {
		AGENT = "AGENT",
		SPECIALIST = "SPECIALIST",
		SENIOR_SPECIALIST = "SENIOR_SPECIALIST",
		SUPERVISOR = "SUPERVISOR",
		ADMIN = "ADMIN"
	}

	export type Permission = "credit-services.blacklist.create" |
		"credit-services.blacklist.disable" |
		"credit-services.chargeback.create" |
		"credit-services.chargeback.handle-inquiry" |
		"credit-services.chargeback.handle-manual-allocation" |
		"credit-services.chargeback.set-representment-status" |
		"credit-services.global.read" |
		"credit-services.misapplied-payments.create" |
		"credit-services.misapplied-payments.handle-approval" |
		"credit-services.refunds.create" |
		"credit-services.refunds.full-reversal" |
		"credit-services.refunds.handle-approval" |
		"credit-services.refunds.handle-exception" |
		"credit-services.refunds.handle-rejected-approval" |
		"credit-services.refunds.partial-reversal" |
		"credit-services.refunds.update" |
		"credit-services.restrictions.create" |
		"credit-services.restrictions.update" |
		"credit-services.returns.create" |
		"credit-services.returns.handle-exception" |
		"credit-services.returns.reverse-fee" |
		"credit-services.testing.tester" |
		"credit-services.online.platform.viewer" |
		"credit-services.legacy.portal.viewer";


	export enum APIErrorCode {
		VALIDATION_ERROR = "VALIDATION_ERROR"
	}
	export enum InternalErrorCode {
		ACTION_ALREADY_IN_PROGRESS = "ACTION_ALREADY_IN_PROGRESS"
	}
	export const ErrorCode = {
		...APIErrorCode,
		...InternalErrorCode
	};

	export interface BasicUser {
		ID: string;
		name: NameParts;
		email_address: string;
	}

	export interface User extends BasicUser {
		roles: Role[];
		permissions: Permission[];
		availableOrganizations: string[];
		selectedOrganization: string;
		canApproveOwnRefund: boolean;
	}

	export interface NameParts {
		forename: string;
		surname: string;
		middle_name?: string;
		combined_name: string;
	}

	export interface UserRoute {
		authenticated?: boolean;
		exact?: boolean;
		path: string;
		link?: string;
		component(...args: unknown[]): JSX.Element;
		name?: string;
		portal?: string;
		requiredRole?: Role[];
		requiredPermission?: Permission[];
		icon?: string;
		visible?: boolean;
	}

	export interface PageProps<T> {
		route: UserRoute;
		defined_routes: UserRoute[];
		active_portal: string;
		exact: boolean;
		path: string;

		match?: {
			isExact: boolean;
			params: T;
		};

		computedMatch?: {
			isExact: boolean;
			params: T;
		};
	}

	export interface ActiveDirectoryDlEntry{
		dlList: string[];
	}
	export class InternalError extends Error {
		public errorCode: InternalErrorCode;
		public errorMessage: string;

		constructor(message: string, code: InternalErrorCode) {
			super(message);
			this.errorMessage = message;
			this.errorCode = code;
		}
	}

	export class APIError extends Error {
		public _response: Promise<APIErrorResponse | string>;

		constructor(message: string, response: Response) {
			super(message);
			try {
				this._response = response.json();
			} catch (error) {
				this._response = response.text();
			}
		}

		public response(): Promise<APIErrorResponse | string> {
			return this._response;
		}
		
		// eslint-disable-next-line @typescript-eslint/no-explicit-any
		public isAPIErrorResponse(object: any): object is APIErrorResponse {
			return "errorMessage" in object;
		}
	}

	export interface APIErrorResponse {
		message: string;
		errorCode: APIErrorCode;
	}

	export const CSV_FILE_HEADERS: string[] = [
		"sequenceNumber",
		"spsTransactionId",
		"isForeignCurrencyChargeback",
		"vendorReasonCode",
		"chargebackInitiatedDate",
		"chargebackAmount",
		"chargebackPresentmentCurrency",
		"chargebackPresentmentCurrencyAmount",
		"cardType",
		"chargebackDueDate",
		"tdNumber"
	];

	export  const DISPLAYED_CSV_FILE_HEADERS: Record<string, string> = {
		"sequenceNumber": "Sequence #",
		"spsTransactionId": "SPS TX ID",
		"vendorReasonCode": "Vendor Reason Code",
		"chargebackInitiatedDate": "Chargeback Initiated Date",
		"chargebackAmount": "$",
		"tdNumber": "TD Number"
	};

	export const REFUND_CSV_FILE_HEADERS: string[] = [
		"Type",
		"Div ID",
		"Account #",
		"SPS TX ID",
		"Date",
		"Assigned To",
		"Transaction Amount",
		"Refund Amount",
		"Reversal Amount",
		"Approved/Rejected By",
		"Status"
	];

	export const DFR_CHARGEBACK_STRING = 'dfrChargebacks';

	export const PERMISSION_LIST: Permission[] = [
		"credit-services.blacklist.create",
		"credit-services.blacklist.disable",
		"credit-services.chargeback.create",
		"credit-services.chargeback.handle-inquiry",
		"credit-services.chargeback.handle-manual-allocation",
		"credit-services.chargeback.set-representment-status",
		"credit-services.global.read",
		"credit-services.misapplied-payments.create",
		"credit-services.misapplied-payments.handle-approval",
		"credit-services.refunds.create",
		"credit-services.refunds.full-reversal",
		"credit-services.refunds.handle-approval",
		"credit-services.refunds.handle-exception",
		"credit-services.refunds.handle-rejected-approval",
		"credit-services.refunds.partial-reversal",
		"credit-services.refunds.update",
		"credit-services.restrictions.create",
		"credit-services.restrictions.update",
		"credit-services.returns.create",
		"credit-services.returns.handle-exception",
		"credit-services.returns.reverse-fee",
		"credit-services.testing.tester",
		"credit-services.online.platform.viewer",
		"credit-services.legacy.portal.viewer"
	];

	export const LOWER_ENV_LIST: string[] = [
		"local",
		"dev",
		"sit",
		"qa",
		"uat"
	];

	export const LOWER_ENV_SELF_REFUND_APPROVAL_LIST: string[] = [
		"local",
		"dev",
		"sit",
		"qa"
	];

	export const REFUND_FILE_TEMPLATE_HEADERS: string[] = [
		"REFUND_TYPE",
		"DIVISION_ID",
		"PYMT_TRAN_ID",
		"BILLING_ACCOUNT_NUMBER",
		"REFUND_AMOUNT",
		"REASON_CODE",
		"PAYMENT_TYPE"
	];
}

export default CreditServicesGlobals;