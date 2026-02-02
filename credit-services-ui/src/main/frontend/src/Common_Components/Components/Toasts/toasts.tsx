import React = require("react");
import { toast } from "react-toastify";
import Icon from "../../Shared_Page_Parts/Icon";

export function FailureToast (message: string, autoClose = 5000) {
	return (
		toast.error(
			<div className="toast-format">
				<Icon name="ki-caution-circle"/> <span>Error!</span>
				<div>{message}</div>
			</div>, {autoClose}
		)
	);
}

export function SuccessToast(message: string, autoClose = 2000) {
	return (
		toast.success(
			<div className="toast-format">
				<Icon name="ki-checkmark"/> <span>Success!</span>
				<div>{message}</div>
			</div>, {autoClose}
		)
	);
}