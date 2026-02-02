import { BlacklistedCreditCard, BlacklistedEFT, BlacklistedPaymentMethod } from "research";
import { TimestampDetails } from "../../TableColumnHelper.types";
import { BlacklistedPaymentMethodType } from "../../../../enums/research";

export type BlacklistPaymentMethodTableData = {
    billingAccountNumber?: string;
    spectrumCoreDivisionId?: string;
    soloAccountNumber?: string;
    spsTransId?: string;
    id?: number;
    creationEventType?: string;
    note?: string;
    createdBy?: string;
    disabledBy?: string;
    createdTimestampDetails?: TimestampDetails;
    disabledTimestampDetails?: TimestampDetails;
    blacklistStatus?: string;
    token?: string;
    accountNumber?: string;
    routingNumber?: string;
    reasonCode?: string;
}

export function mapPaymentMethodToData(
    blackListPaymentMethod: BlacklistedPaymentMethod,
    blacklist_type: BlacklistedPaymentMethodType
): BlacklistPaymentMethodTableData {
    const billingAccountNumber = blackListPaymentMethod.billingAccountNumber;
    const spectrumCoreDivisionId = blackListPaymentMethod.spectrumCoreDivisionId;
    const soloAccountNumber = blackListPaymentMethod.soloAccountNumber;
    const spsTransId = blackListPaymentMethod.spsTransId;
    const id = blackListPaymentMethod.id;
    const creationEventType = blackListPaymentMethod.creationEventType;
    const note = blackListPaymentMethod.note;
    const createdBy = blackListPaymentMethod.createdBy;
    const disabledBy = blackListPaymentMethod.disabledBy;
    const createdDate = blackListPaymentMethod.createdTimestamp as unknown as string;
    const createdTimestampDetails: TimestampDetails = {
        originalTimestamp: createdDate,
        dateEpoch: createdDate ? Date.parse(createdDate.substring(0, 10)) : 0,
        timestampEpoch: createdDate ? Date.parse(createdDate) : 0
    };
    const disabledDate = blackListPaymentMethod.disabledTimestamp as unknown as string;
    const disabledTimestampDetails: TimestampDetails = {
        originalTimestamp: disabledDate,
        dateEpoch: disabledDate ? Date.parse(disabledDate.substring(0, 10)) : 0,
        timestampEpoch: disabledDate ? Date.parse(disabledDate) : 0
    };
    const blacklistStatus = blackListPaymentMethod.blacklistStatus;
    let data: BlacklistPaymentMethodTableData;
    if (blacklist_type == BlacklistedPaymentMethodType.CC) {
        const token = (blackListPaymentMethod as BlacklistedCreditCard).token
        data = {
            billingAccountNumber,
            spectrumCoreDivisionId,
            soloAccountNumber,
            spsTransId,
            id,
            creationEventType,
            note,
            createdBy,
            disabledBy,
            createdTimestampDetails,
            disabledTimestampDetails,
            blacklistStatus,
            token
        }
    } else {
        const eftPaymentMethod = blackListPaymentMethod as BlacklistedEFT
        const accountNumber = eftPaymentMethod.accountNumber
        const routingNumber = eftPaymentMethod.routingNumber
        const reasonCode = eftPaymentMethod.returnReasonCode
        data = {
            billingAccountNumber,
            spectrumCoreDivisionId,
            soloAccountNumber,
            spsTransId,
            id,
            creationEventType,
            note,
            createdBy,
            disabledBy,
            createdTimestampDetails,
            disabledTimestampDetails,
            blacklistStatus,
            accountNumber,
            routingNumber,
            reasonCode
        }
    }
    return data;
}
