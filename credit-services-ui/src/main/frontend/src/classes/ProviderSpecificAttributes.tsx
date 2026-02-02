import { ChaseChargebackAttributesCategory } from "../enums/research";

export class ChaseChargebackAttributes {
	bundle: string = null;
	ticketNumber: string = null;
	tokenMethod: string = null;
	authorizationDate: string = null;
	category: ChaseChargebackAttributesCategory = null; // enum
	statusFlag: string = null;
    [key: string]: string;
}

export class DiscoverChargebackAttributes {
	recordType: string = null;
	caseStatus: string = null;
	store: string = null;
	merchantName: string = null;
    [key: string]: string;
}

export class AmexChargebackAttributes {
	disputeType: string = null;
	reasonText: string = null;
	inquiryInitials?: string = null;
	division: string = null;
	cardmemberName: string;
	adjustmentDate: string = null;
	caseType: string = null;
	settlementDate: string = null;
    [key: string]: string;
}