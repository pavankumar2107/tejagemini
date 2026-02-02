import {
	PaymentRestriction,
} from "research";
import { TimestampDetails } from "../TableColumnHelper.types";
import {
	PaymentMethod,
	PaymentRestrictionAction,
	PaymentRestrictionReason,
} from "../../../enums/research";

export type RestrictionToTableData = {
	restrictionId: number;
	divisionId: string;
	billingAccountNumber: string;
	startDate: TimestampDetails;
	endDate: TimestampDetails;
	type: PaymentMethod;
	reason: PaymentRestrictionReason;
	addedBy: string;
	actions?: JSX.Element;
	row: PaymentRestriction;
};

export function mapRestrictionToData(
	restriction: PaymentRestriction,
): RestrictionToTableData {
	const restrictionId = restriction.restrictionId;

	const divisionId = restriction.customerIdentity.spectrumCoreDivisionId;
	const billingAccountNumber = restriction.customerIdentity.billingAccountNumber;

	const startDate = restriction.startDate as unknown as string;
	const startTimestamp: TimestampDetails = {
		originalTimestamp: startDate,
		dateEpoch: Date.parse(startDate.substring(0, 10)),
		timestampEpoch: Date.parse(startDate),
	};

	const endDate = restriction.endDate as unknown as string;
	const endTimestamp: TimestampDetails = {
		originalTimestamp: endDate,
		dateEpoch: Date.parse(endDate.substring(0, 10)),
		timestampEpoch: Date.parse(endDate),
	};

	const type = restriction.type;

	const reason = restriction.reason;

	const createdEvent = restriction.events.find(event => event.action == PaymentRestrictionAction.CREATED);
	const addedBy = createdEvent.user?.name?.combined_name ? createdEvent.user?.name?.combined_name + "/" + createdEvent.user?.ID : "Automated";

	const data: RestrictionToTableData = {
		restrictionId,
		divisionId,
		billingAccountNumber,
		startDate: startTimestamp,
		endDate: endTimestamp,
		type,
		reason,
		addedBy,
		row: restriction
	};

	return data;
}

