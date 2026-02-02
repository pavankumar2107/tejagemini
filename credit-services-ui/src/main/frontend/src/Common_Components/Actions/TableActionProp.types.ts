export type ActionProp<T> = {
	data: T;
	readOnly?: boolean;
	refund_request_id?: string;
	reversal_request_id?: string;
	onTrigger?: (data: T) => void;
};