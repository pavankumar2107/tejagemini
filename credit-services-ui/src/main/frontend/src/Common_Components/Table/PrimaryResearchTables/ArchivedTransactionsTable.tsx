import { createColumnHelper, Row } from "@tanstack/react-table";
import { Allocation, ArchivedTransaction, ElectronicFundsTransfer, MisappliedPaymentRequest, Transaction } from "research";
import { mapTransactionToData, TransactionTableData } from "./TransactionToTableMapping";
import * as React from "react";
import { BaseTable } from "../BaseTable";
import { SiteConfig } from "../../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../SiteConfig/SiteConfigProvider";
import { ConvertTransaction } from "../../../Common_Components/Utilities/TransactionExpandedInfo";
import { basicMultiSelectFilter } from "../../../Common_Components/Forms/TableFilter/MultiSelectFilterFunctions";
import { baseTransactionColumns } from "./BaseTransactionTable";
import { arrayToMap } from "../../../Common_Components/Utilities/ArrayUtilities/BasicArrayUtils";
import { PaymentMethod } from "../../../enums/research";

export type ArchivedTransactionTableProps = {
    transactions: ArchivedTransaction[];
}

export function ArchivedTransactionTable({
    transactions
}: ArchivedTransactionTableProps): JSX.Element {
    const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
    const hasErrorOccurred = false;
    const errors: Error[] = null;
    const tableData = transactions.map((transaction) =>
        mapTransactionToData(transaction, false, false,transaction.hasArchivedPaymentExceptions),
    );

    function formatReturns(row: TransactionTableData): void{
		if(row.hasArchivedPaymentExceptions.hasReturn && row.transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.EFT){
			const pmInfo: ElectronicFundsTransfer = row.transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;
			pmInfo.return = row.transaction.paymentExceptions.returns[0];
		}
	}

	function formatChargebacks(row: TransactionTableData): void{
		if(row.hasArchivedPaymentExceptions.hasChargebacks && row.transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC){
			if(row.transaction.paymentExceptions.chargebacks.length > 0){
				if ("cardChargebacks" in row.transaction.paymentTransaction.payment.paymentMethodInfo) {
					row.transaction.paymentTransaction.payment.paymentMethodInfo.cardChargebacks = row.transaction.paymentExceptions.chargebacks;
				}
			}
		}
	}

	function formatMisappliedPayments(row: TransactionTableData, misappliedPaymentArray: MisappliedPaymentRequest[]): void{
		if(row.hasArchivedPaymentExceptions.hasMisapplied) {
			const mapsByExceptionId = arrayToMap(misappliedPaymentArray, i => i.exceptionId);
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
			mostRecentMap.allocations.forEach(allocation => {
				if (allocation.amount > 0) transactionAllocations.push(allocation);
			});
			row.transaction.paymentExceptions.misappliedPayments = misappliedPayments;
			row.transaction.paymentTransaction.allocations = transactionAllocations;
		}
	}

    function getMapRequestFromExceptionId(mapGroup: MisappliedPaymentRequest[]): MisappliedPaymentRequest {
		const baseMisappliedPayment = mapGroup[0];
		baseMisappliedPayment.amount = 0;
		const mapsByBan = arrayToMap(mapGroup, i => i.allocations[0].ban);
		baseMisappliedPayment.allocations = getMapAllocations(mapsByBan);
		baseMisappliedPayment.allocations.forEach(allocation => {
			baseMisappliedPayment.amount += allocation.amount;
		});
		return baseMisappliedPayment;
	}

    function getMapAllocations(mapsByBan: Record<string, MisappliedPaymentRequest[]>): Allocation[]{
        const validAllocations: Allocation[] = [];
        for(const key in mapsByBan){
            const mapRequests = mapsByBan[key];
            if(mapRequests.length == 1){
				const mapRequest = mapRequests[0];
				const allocation = mapRequest.allocations[0];
                if(allocation.amount < 0){
                    const zeroAlloc = mapRequests[0].allocations[0];
                    zeroAlloc.amount = 0;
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
                        currentAllocation.amount = 0;
                        chosenAllocation = currentAllocation;
                    }
                    else {
                        chosenAllocation = currentAllocation;
                        break;
                    }
                }
                validAllocations.push(chosenAllocation);
            }
        }
        return validAllocations;
    }

    function formatExceptions(row: TransactionTableData): void {
		formatChargebacks(row);
		formatMisappliedPayments(row, row.transaction.paymentExceptions.misappliedPayments);
		formatReturns(row);
		//No need to format refunds as they are already displaying correctly in archived tab
	}
    
    return (
        <BaseTable
            columns={baseTransactionColumns}
            data={tableData}
            getRowId={(row: TransactionTableData): string =>
                row.transactionIds.spsTransactionId
            }
            getRowCanExpand={(): boolean => true}
            renderSubComponent={({ row }: {
                row: Row<TransactionTableData>;
            }): JSX.Element => {
                formatExceptions(row.original);

                return <ConvertTransaction
                    row={row.original.transaction}
                    siteConfig={siteConfig}
                    isArchive={true}
                    hasPaymentExceptionRetrievalErrors={hasErrorOccurred}
                    retrievalErrors={errors}
                />}
            }
        />
    )
}