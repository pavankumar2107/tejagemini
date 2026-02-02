import {ChargebackTransaction} from "../Research/BaseResearchChargebacksTable";
import {
    ChargebackInquiriesTableAction
} from "../../../../Chargeback_Portal/Shared_Components/ChargebackInquiriesTable/ChargebackInquiriesTable";
import {createColumnHelper, Row} from "@tanstack/react-table";
import {Allocation, CreditCard, ProviderAttributes} from "research";
import * as React from "react";
import {resolveBillerInstanceId} from "../../../Utilities/AllocationHelper";
import {ChargebackVendorReasonCodes, CreditCardChargebackSource, PaymentDepositType} from "../../../../enums/research";
import {Badge, Button, Container} from "react-bootstrap";
import {ChargebackInquiryTableData, mapChargebackInquiryToData} from "./ChargebackInquiriesToTableMapping";;
import {BaseTable} from "../../BaseTable";
import {CreditCardExpiry} from "../../../../classes/common";
import {
    AmexChargebackAttributes,
    ChaseChargebackAttributes,
    DiscoverChargebackAttributes
} from "../../../../classes/ProviderSpecificAttributes";


export type BaseChargebackInquiriesTableProps = {
    transactions: ChargebackTransaction[],
    actions: ChargebackInquiriesTableAction[],
    showAssignedTo?: boolean,
    id: string
}

export function BaseChargebackInquiriesTable({
    transactions,
    actions,
    showAssignedTo,
    id
                                             }: BaseChargebackInquiriesTableProps): JSX.Element {

    const tableData = transactions.map((transaction) =>
        mapChargebackInquiryToData(transaction)
    );

    function expand_row(row: ChargebackTransaction): JSX.Element {

            const transaction_info: JSX.Element[] = [];

            const payment_info: CreditCard = row.transaction.paymentTransaction.payment.paymentMethodInfo as CreditCard;

            if (row.transaction.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT) {
                transaction_info.push(
                    <tr key={`cc-auth-${row.transaction.paymentTransaction.cpsTransId}`} className="cc-auth-row">
                        <td>CC Auth</td>
                        <td><small className="date">{new Date(row.transaction.paymentTransaction.timestamp).toUTCDateTimeString()}</small></td>
                        <td>${row.transaction.paymentTransaction.amount}</td>
                        <td colSpan={4}>

                            <div className="cc-auth-flex-container">
                                <div className="mr-2">
                                    <div>
                                        <div className="payment-method-info cc-auth">
                                            <strong>{payment_info.cardType}</strong> ending in <strong>{payment_info.cardLastFour}</strong>, expires <strong>{new CreditCardExpiry(payment_info.cardExpDate).format_expiry()}</strong>
                                        </div>
                                    </div>

                                    <div className="cc-auth-info mt-1">
                                        <div>
                                            <span>Auth code:</span> <pre className="mb-0">{payment_info.cardAuth.authCode}</pre>
                                        </div>
                                        <div>
                                            <span>Auth token:</span> <pre className="mb-0">{payment_info.cardAuth.authToken}</pre>
                                        </div>
                                    </div>
                                </div>

                                <div className="cc-auth-info mt-0">
                                    <div>
                                        <span>TX:</span> <pre className="mb-0">{payment_info.cardAuth.responseCode}</pre>
                                    </div>
                                    <div>
                                        <span>AVS:</span> <pre className="mb-0">{payment_info.cardAuth.AVSResponseCode.remove_underscores()}</pre>
                                    </div>
                                    <div>
                                        <span>CVV:</span> <pre className="mb-0">{payment_info.cardAuth.CVVResponseCode.remove_underscores()}</pre>
                                    </div>
                                </div>
                            </div>

                        </td>
                    </tr>
                );
            }

            const provider_attributes_header: JSX.Element[] = [];
            const provider_attributes_body: JSX.Element[] = [];

            let provider_attributes: ProviderAttributes;

            switch(row.chargeback.source) {
                case CreditCardChargebackSource.CHASE:
                    provider_attributes = row.chargeback.providerSpecificAttributes as ChaseChargebackAttributes;
                    break;
                case CreditCardChargebackSource.DISCOVER:
                    provider_attributes = row.chargeback.providerSpecificAttributes as DiscoverChargebackAttributes;
                    break;
                case CreditCardChargebackSource.AMEX:
                    provider_attributes = row.chargeback.providerSpecificAttributes as AmexChargebackAttributes;
                    break;
                default:
                    throw new Error("Unknown Chargeback Provider!");
            }

            Object.keys(provider_attributes).forEach((attribute_name, index) => {
                const attribute_value = provider_attributes[attribute_name];

                const attribute_name_normalised = attribute_name.charAt(0).toUpperCase() + attribute_name.slice(1).replace(/([A-Z])/g, " $1");

                provider_attributes_header.push(<th key={`prov-attr-name-${index}`}>{attribute_name_normalised}</th>);
                provider_attributes_body.push(<td key={`prov-attr-val-${index}`}>{attribute_value}</td>);
            });

            return (
                <div>
                    <table className="expanded-table">
                        <thead>
                        <tr>
                            <td>Type</td>
                            <td>Date</td>
                            <td>Amount</td>

                            <td colSpan={4}>Info</td>
                        </tr>
                        </thead>
                        <tbody>
                        {transaction_info}
                        </tbody>
                    </table>

                    <p></p>

                    <table className="expanded-table">
                        <thead>
                        <tr>
                            {provider_attributes_header}
                        </tr>
                        </thead>
                        <tbody>
                        <tr>
                            {provider_attributes_body}
                        </tr>
                        </tbody>
                    </table>
                </div>
            );
    };

    const columnHelper = createColumnHelper<ChargebackInquiryTableData>();
    
    const chargebackInquiriesColumns = [
        columnHelper.accessor("divisionIds", {
            header: "Div ID",
            cell: (info) => {
                return (
                    <pre className="mb-0">
						{
                            (!info.row.original.chargebackTransaction.chargeback.allocations || info.row.original.chargebackTransaction.chargeback.allocations.length == 0) ?
                                info.row.original.chargebackTransaction.transaction.paymentTransaction.allocations.map(function (allocation: Allocation) {
                                    return allocation.scDivId;
                                }).join("\n")
                                :
                                info.row.original.chargebackTransaction.chargeback.allocations.map(function (allocation: Allocation) {
                                    return allocation.scDivId;
                                }).join("\n")
                        }
					</pre>
                );
            },
            meta: {
                filterVariant: "select-arr",
                simpleHeaderName: "Div ID"
            },
            filterFn: (row, _columnId, filterValue): boolean => {
                return row.original.divisionIds.some((division) =>
                    division.startsWith(filterValue)
                );
            },
            enableSorting: false,
        }),
        columnHelper.accessor("billingAccountNumbers", {
            header: "Acct #",
            cell: (info) => {
                const printAllocations = (allocation: Allocation): JSX.Element => {
                    const style = {
                        overflow: "visible",
                        height: "20px"
                    };

                    const len = allocation.ban.length;

                    const maxx = 120;
                    const miny = 15;

                    const multiplierx = 7.5;
                    const multipliery = 1.25;

                    const x = multiplierx * len;
                    let y = multipliery * len;

                    if (y < miny) {
                        y = miny;
                    }

                    const offset = 15 - (120-x)/20;

                    return (
                        <svg style={style} key={allocation.ban} viewBox={"0 0 "+x+" "+y}>
                            {/*<rect fill="#ffd0d0" x="0" y="0" width="100%" height="100%"></rect>*/}
                            <text x="0" y={offset} fontFamily="monospace">{allocation.ban}</text>
                        </svg>
                    );
                };
                
                return (
                    <div className="mb-0">
                        {
                            (!info.row.original.chargebackTransaction.chargeback.allocations || info.row.original.chargebackTransaction.chargeback.allocations.length == 0) ?
                                info.row.original.chargebackTransaction.transaction.paymentTransaction.allocations.map(printAllocations)
                                :
                                info.row.original.chargebackTransaction.chargeback.allocations.map(printAllocations)
                        }
                    </div>
                );
            },
            meta: {
                filterVariant: "select-arr",
                simpleHeaderName: "Acct #"
            },
            filterFn: (row, columnId, filterValue): boolean => {
                return row.original.billingAccountNumbers.some((accountNumber) =>
                    accountNumber.startsWith(filterValue)
                );
            },
            enableSorting: false,
        }),
        columnHelper.accessor("sequenceNumber", {
            header: "Seq. Number & Reason Code",
            cell: (info) => {
                const standard_reason_code = info.row.original.chargebackTransaction.chargeback.vendorReasonCode?.replace(/^0*(.+?)-.*$/, "$1");
                const reason_codes = ChargebackVendorReasonCodes[info.row.original.chargebackTransaction.chargeback.source[0] + "_" + standard_reason_code];

                return (
                    <pre className="mb-0 seq-reason-inq">
						<Badge variant="dark">{info.getValue()}</Badge>
						<br />
						<Badge variant="secondary">{info.row.original.chargebackTransaction.chargeback.reasonCode} ({reason_codes?.vendor} {reason_codes?.reasonCode})</Badge>
					</pre>
                );
            },
            meta: {
                simpleHeaderName: "Seq. Number & Reason Code"
            }
        }),
        columnHelper.accessor("chargebackInitiatedDate", {
            header: "Inquiry Received",
            cell: (info) => {
                const date = new Date(info.getValue()).toLocaleDateString();

                return (
                    <>
                        <small className="date-field">{date}</small>
                    </>
                );
            },
            meta: {
                filterVariant: "range-date",
                simpleHeaderName: "Inquiry Received"
            },
        }),
        columnHelper.accessor("paymentTransactionTimestamp", {
            header: "Payment Date",
            cell: (info) => {
                const dateTimeArray: string[] = new Date(info.getValue()).toUTCDateTimeString().split(",");
                const date = dateTimeArray[0];
                const time = dateTimeArray[1];

                return (
                    <>
                        <small className="date-field">{date},</small>
                        <br/>
                        <small className="date-field">{time}</small>
                    </>
                );
            },
            meta: {
                filterVariant: "range-date",
                simpleHeaderName: "Payment Date"
            }
        }),
        columnHelper.accessor("chargebackAmount", {
            header: "Chargeback Amount", 
            cell: (info) => {
                return (
                    <div>
                        <div>{
                            info.getValue() == 0 ?
                                "N/A"
                                :
                                "$" + (info.getValue()).format_money()
                        }</div>
                    </div>
                );
            },
            meta: {
                simpleHeaderName: "Chargeback Amount",
                filterVariant: "range"
            }
        }),
        columnHelper.accessor("transactionAmount", {
            header: "Transaction Amount",
            cell: (info) => {
                return (
                    <span>
						${(info.getValue()).format_money()}
					</span>
                );
            },
            meta: {
                simpleHeaderName: "Transaction Amount",
                filterVariant: "range"
            }
        }),
        columnHelper.accessor("chargebackTransaction", {
            header: "Actions",
            cell: (info) => {
                return (
                    <div
                        className="d-inline-block"
                        onClick={(e: React.MouseEvent): void => {
                            e.preventDefault();
                            e.stopPropagation();
                        }}>
                        {
                            actions.map(function (action: ChargebackInquiriesTableAction, index: number) {
                                if (action.preaction) {
                                    if (!action.preaction(info.getValue().transaction, info.getValue().chargeback)) {
                                        return;
                                    }
                                }
                                return (
                                    <span key={index}>
										{
                                            action.component ? action.component(info.getValue().transaction, info.getValue().chargeback) :
                                                <Button
                                                    size="sm"
                                                    variant={action.colour as "info" || "info"}
                                                    onClick={
                                                        ((e: React.MouseEvent): void => {
                                                            action.action(e, info.getValue());
                                                        })
                                                    }>
                                                    {action.text}
                                                </Button>
                                        }
									</span>
                                );
                            })
                        }
                    </div>
                );
            },
            meta: {
                simpleHeaderName: "Actions"
            },
            enableSorting: false,
            enableColumnFilter: false
        })
    ]
    
    return (
        <div id={id} className="mt-2">
            <Container fluid={true}>

                <BaseTable
                    columns={chargebackInquiriesColumns}
                    data={tableData}
                    getRowCanExpand={(): boolean => true}
                    renderSubComponent={({row}: {
                        row: Row<ChargebackInquiryTableData>;
                    }): JSX.Element =>
                        expand_row(row.original.chargebackTransaction)
                    }
                />

            </Container>

        </div>
    );
    
}