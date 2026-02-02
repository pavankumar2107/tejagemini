import * as React from "react";
import { BaseTable } from "../BaseTable";
import { mapTransactionToData, TransactionTableData } from "./TransactionToTableMapping";
import { Row } from "@tanstack/react-table";
import { baseTransactionColumns } from "./BaseTransactionTable";
import { SiteConfig } from "../../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../SiteConfig/SiteConfigProvider";
import { ArchivedTransaction } from "research";
import { ArchiveRelatedPaymentsExpandedInfo } from "./ArchiveRelatedPaymentsExpandedInfo";

type ArchivedTransactionTableProps = {
	transactions: ArchivedTransaction[];
}

export type ArchivedRelatedPaymentsTableData = TransactionTableData & {
	hasArchivedPaymentExceptions: {
		hasChargebacks: boolean;
		hasRefunds: boolean;
		hasReturn: boolean;
		hasMisapplied: boolean;
	};
};

export function ArchivedRelatedPaymentsTable({
	transactions
}: ArchivedTransactionTableProps): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	const tableData = transactions.map((transaction) => {
		const data = mapTransactionToData(transaction, true, siteConfig.misapplied.enabled) as ArchivedRelatedPaymentsTableData;
		data.hasArchivedPaymentExceptions = transaction.hasArchivedPaymentExceptions;
		return data;
	});

	return (
		<BaseTable
			columns={baseTransactionColumns}
			data={tableData}
			getRowId={(row: ArchivedRelatedPaymentsTableData): string =>
				row.transactionIds.spsTransactionId
			}
			getRowCanExpand={(): boolean => true}
			renderSubComponent={({row}: {
				row: Row<ArchivedRelatedPaymentsTableData>;
			}): JSX.Element => <ArchiveRelatedPaymentsExpandedInfo archivedTableData={row.original} />
			}
		/>
	);;
}