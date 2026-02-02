import {createColumnHelper, Row} from "@tanstack/react-table";
import {mapResearchChargebackToData, ResearchChargebackTableData} from "./ResearchChargebacksToTableMapping";
import {Badge, Button, Dropdown, DropdownButton, Form} from "react-bootstrap";
import * as React from "react";
import {Allocation, CreditCardChargeback, Transaction} from "research";
import {BillingAccountNumberCell} from "../../Cells/BillingAccountNumberCell";
import {resolveBillerInstanceId} from "../../../Utilities/AllocationHelper";
import {BillerAndNotificationStatusCell} from "../../Cells/BillerAndNotificationStatusCell";
import {SPSTransactionIDCell} from "../../Cells/SPSTransactionIDCell";
import {BaseTable} from "../../BaseTable";
import {CopyableText} from "../../../Utilities/CopyableText";
import {ChargebackClass} from "../../../../classes/Chargeback";
import Icon from "../../../Shared_Page_Parts/Icon";
import {ChargebackRepresentmentStatus, ChargebackResult, ChargebackStatus} from "../../../../enums/research";
import {ChargebackStatusColours, ChargebackStatusIcons} from "../../../../enums/research-enum-helper";
import {Dispatch} from "react";
import {SiteConfig} from "../../../SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../../SiteConfig/SiteConfigProvider";
import inline_spinner from "../../../Shared_Page_Parts/Assets/Images/rings.svg";
import {AbortableResponse} from "../../../Components/Interceptor";
import {toast} from "react-toastify";
import {ConvertTransaction} from "../../../Utilities/TransactionExpandedInfo";
import {ColumnDataCopyable} from "../../Cells/ColumnDataCopyable";
import {JoinBr} from "../../../Utilities/ArrayUtilities/JoinBr";

export interface ChargebackTableAction {
    name: string;
    text: string;
    colour: string;
    action(event: React.MouseEvent, chargeback_transaction: ChargebackTransaction, ...argument_list: unknown[]): void;
    preaction?(transaction: Transaction, chargeback: CreditCardChargeback): boolean;
    component?(transaction: Transaction, chargeback: CreditCardChargeback, site_config: SiteConfig, resultsDispatch: Dispatch<unknown>, processing?: boolean, onActionCompleteCallback?: (data: unknown) => void, ...argument_list: unknown[]): React.ReactElement;
    disabled?(transaction: Transaction, chargeback: CreditCardChargeback): boolean;
}

export interface ChargebackTransaction {
    chargeback: CreditCardChargeback;
    transaction: Transaction;
}


export type BaseResearchChargebacksTableProps = {
    chargebackTransactions: ChargebackTransaction[],
    actions: ChargebackTableAction[],
    resultsDispatch: Dispatch<unknown>,
    dispatchAction: string,
    canRepresent: boolean,
    showMassAdjustButton: boolean,
    processing: boolean
}

function getDateFromString(dateStr: string): Date {

    let date : Date;
    if (dateStr === null || dateStr === undefined || dateStr === '') {
    console.log('datestr is null, undefined, or empty.');
    } 
    else { 
        let dateStrArr = dateStr.toString().split("-");
                const year = Number(dateStrArr[0]);
                const month = Number(dateStrArr[1]) - 1; // Subtracting here as month index starts from 0
                const day = Number(dateStrArr[2]);
                date = new Date(year,month, day);
    }
    return date;
}

function calculateDaysUntilDue(responseDueDate : Date) : number {
    const currentDate = new Date();
    if(responseDueDate === null || responseDueDate === undefined){
        console.log('responseDueDate is null, skipping response Due in Days calculation');
        return ;
    }

    if((responseDueDate.getFullYear() === currentDate.getFullYear()) && 
        (responseDueDate.getMonth() === currentDate.getMonth()) && 
        (responseDueDate.getDate() === currentDate.getDate())){ // It means it is the same date
        return 0;    
    }
    else{
        //Ignoring the time components for appropriate calculation
        const utcResponseDate = Date.UTC(responseDueDate.getFullYear(),responseDueDate.getMonth(),responseDueDate.getDate());
        const utcCurrentDate = Date.UTC(currentDate.getFullYear(),currentDate.getMonth(),currentDate.getDate());
        return Math.round((utcResponseDate - utcCurrentDate)/1000/60/60/24);
    }
}

export function BaseResearchChargebacksTable({chargebackTransactions,
                                             actions,
                                             resultsDispatch,
                                             dispatchAction,
                                             canRepresent,
                                             showMassAdjustButton,
                                             processing}: BaseResearchChargebacksTableProps): JSX.Element {

    const initial_state = {
        results: {
            transactions: chargebackTransactions
        }
    };


    const [state, set_state] = React.useState(initial_state);

    React.useEffect(() => {
        set_state({
            results: {
                transactions: chargebackTransactions
            }
        });
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [chargebackTransactions]);
    const counterReducer = (state: number, action: string): number => {
        switch (action) {
            case "+":
                return state+1;
            case "-":
                return state-1;
            default:
                return state + parseInt(action);
        }
    };

    const [counter, counterDispatch] = React.useReducer(counterReducer, 0);

    const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

    const massAdjustChargebackStatus = (newStatus: string, chargebackIds: string[], resultsDispatch: Dispatch<unknown>): void => {
        const element: HTMLButtonElement = document.getElementById("mass-adjust-chargebacks-button") as HTMLButtonElement;
        const original_html = element.innerHTML;
        element.innerHTML = inline_spinner;

        Promise.all(
            chargebackIds.map(id =>
                fetch(`${BASE_URI}/api/chargebacks/${id}/representment?representmentStatus=${newStatus}`,
                    {
                        method: "PATCH"
                    })
                    .then((response: AbortableResponse) => {
                        if (response.abort) {
                            // abort (we don't have to do anything because it will resolve a promise with value undefined)
                        } else if (response.ok) {
                            return response.json();
                        } else {
                            return false;
                        }
                    })
            )
        ).then(results => {
            console.debug("All results:", results);
            element.innerHTML = original_html;

            let failedCount = 0;
            let successCount = 0;

            const indicesToRemove: number[] = [];

            results.reverse().forEach((result, i) => {
                const chargebackId = chargebackIds[i];
                console.debug(`Result for ${chargebackId}: ${result}`);

                if (result) {
                    const transaction_index = chargebackTransactions.findIndex(s => s.chargeback.chargebackId === chargebackId);
                    console.debug(`Chargeback transaction index: ${transaction_index} for ${chargebackId}`);
                    const chargebackTransasction: ChargebackTransaction = { ... chargebackTransactions[transaction_index] };
                    console.debug("Chargeback transaction:", chargebackTransasction);

                    chargebackTransasction.chargeback.chargebackRepresentment = Object(ChargebackRepresentmentStatus)[newStatus];
                    if (chargebackTransasction.chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.CHALLENGED) {
                        chargebackTransasction.chargeback.chargebackStatus = ChargebackStatus.REPRESENTMENT;
                    } else if (chargebackTransasction.chargeback.chargebackRepresentment == ChargebackRepresentmentStatus.ACCEPTED) {
                        chargebackTransasction.chargeback.chargebackResult = ChargebackResult.LOST;
                        chargebackTransasction.chargeback.chargebackStatus = ChargebackStatus.FINALIZED;
                    }

                    indicesToRemove.push(transaction_index);

                    if (dispatchAction == "update") {
                        resultsDispatch({
                            type: "update",
                            index: transaction_index,
                            payload: chargebackTransasction
                        });
                    }

                    successCount++;
                } else {
                    // promise failed to resolve
                    failedCount++;
                }
            });

            if (dispatchAction == "removeAll") {
                resultsDispatch({
                    type: "removeAll",
                    indices: indicesToRemove.sort(function(a,b){ return b - a; })
                });
            }

            counterDispatch("-" + successCount);

            if (successCount > 0 && failedCount == 0) {
                toast.success(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle"/> <span>Success!</span>
                        <div>{successCount} chargeback(s) were successfully updated.</div>
                    </div>
                    , {
                        autoClose: 5000
                    }
                );
            } else if (failedCount > 0) {
                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle"/> <span>Error!</span>
                        <div>{failedCount} chargeback(s) were not able to be updated.</div>
                    </div>
                    , {
                        autoClose: 5000
                    }
                );
            }
        });
    };

    const onRepresentmentUpdate = (checked: boolean): void => {
        if (checked) {
            counterDispatch("-");
        }
    };

    const tableData = state.results.transactions.map((transaction) =>
        mapResearchChargebackToData(transaction)
    );

    const columnHelper = createColumnHelper<ResearchChargebackTableData>();

    const researchChargebacksColumns = [
        columnHelper.accessor("source", {
            header: "Source",
            cell: (info) => <span><Badge variant="dark">{info.getValue()}</Badge></span>,
            meta: {
                simpleHeaderName: "Source"
            },
            enableSorting: false
        }),
        columnHelper.accessor("divisionIds", {
            header: "Div ID",
            cell: (info) => {
                return (
                    <pre className="mb-0">
						{
                            info.row.original.allocations == null || info.row.original.allocations.length == 0 ?
                                <em>UNALLOCATED</em>
                                :
                                <JoinBr list={info.getValue()}/>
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
            header: () => (
                <span>
                    Acct # <ColumnDataCopyable/>
                </span>
            ),
            cell: (info) => {
                return (
                    info.row.original.allocations == null || info.row.original.allocations.length == 0 ?
                        <pre className="mb-0">
							<em>UNALLOCATED</em>
						</pre>
                        :
                        <small><BillingAccountNumberCell billingAccountNumbers={info.getValue()} /></small>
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
        columnHelper.accessor("transactionIds", {
            header: () => (
                <span>
				    SPS TX ID (Auth ID) <ColumnDataCopyable />
			    </span>
            ),
            cell: (info) => {
                return (
                    <SPSTransactionIDCell transactionIdSet={info.getValue()} />
                );
            },
            meta: {
                filterVariant: "select-obj",
                simpleHeaderName: "SPS TX ID (Auth ID)"
            },
            filterFn: (row, columnId, filterValue): boolean => {
                return (
                    row.original.transactionIds.spsTransactionId.startsWith(filterValue) ||
                    !!row.original.transactionIds.providerRefId?.startsWith(filterValue)
                );
            },
            enableSorting: false
        }),
        columnHelper.accessor("sequenceNumber", {
            header: () => (
                <span>
                    Seq # <ColumnDataCopyable/>
                </span>
            ),
            cell: (info) => {
                return (
                    <CopyableText text={info.getValue()} />
                );
            },
            meta: {
                simpleHeaderName: "Seq #"
            }
        }),
        columnHelper.accessor("chargebackTransaction", {
            header: "Date Initiated - Response Due",
            cell: (info) => {
                const initiated_date = getDateFromString(info.getValue().chargeback.chargebackInitiatedDate?.toString());
                const response_due_date = getDateFromString(info.getValue().chargeback.responseDueDate?.toString());
                const days_until_due = calculateDaysUntilDue(response_due_date);
                return (
                    <>
                        <small className="date-field">{initiated_date?.toLocaleDateString()}</small> -
                        <small className="date-field">{response_due_date?.toLocaleDateString()}</small>
                        {
                            info.getValue().chargeback.chargebackResult ? "" :
                                <>
                                    <br />
                                    <small>
                                        {
                                            days_until_due <= 5 ?
                                                <strong>(Response due in {days_until_due} days)</strong>
                                                :
                                                <span>(Response due in {days_until_due} days)</span>
                                        }
                                    </small>
                                </>
                        }
                    </>
                );
            },
            meta: {
                simpleHeaderName: "Date Initiated - Response Due"
            },
            enableSorting: false,
            enableColumnFilter: false
        }),
        columnHelper.accessor("chargebackAmount", {
            header: "Chargeback Amount",
            cell: (info) => {
                return (
                    <div>
                        <div>${(info.getValue()).format_money()}</div>
                        <div>
                            {
                                ChargebackClass.requiresManualAllocation(info.row.original.chargebackTransaction.chargeback) ?
                                    <span><Icon name="ki-caution-circle" colour="#c19005" /> <small>Requires Allocation</small></span>
                                    :
                                    <small>
                                        <span><Icon name="ki-checkmark" colour="green" />Allocated</span>
                                    </small>
                            }
                        </div>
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
                filterVariant: "range",
                simpleHeaderName: "Transaction Amount",
            }
        }),
        columnHelper.accessor("chargebackStatus", {
            header: "Chargeback Status",
            cell: (info) => {
                return (
                    <div className="transaction-status-td">
                        {
                            ((): JSX.Element => {
                                if (info.getValue() == ChargebackStatus.FINALIZED) {
                                    switch (info.row.original.chargebackTransaction.chargeback.chargebackResult) {
                                        case ChargebackResult.WON:
                                            return <Badge className="stacked-status chargeback-won" variant="dark">CHARGEBACK WON</Badge>;
                                        case ChargebackResult.LOST:
                                            return <Badge className="stacked-status chargeback-lost" variant="dark">CHARGEBACK LOST</Badge>;
                                        case ChargebackResult.COMPLIANCE:
                                            return <Badge className="stacked-status chargeback-lost" variant="dark">COMPLIANCE CHARGEBACK</Badge>;
                                        default:
                                            return <Badge className="stacked-status" variant="dark">CHARGEBACK RESULT UNKNOWN</Badge>;
                                    }
                                }
                            })()
                        }
                        <Badge variant={Object(ChargebackStatusColours)[info.getValue()]}>
                            <Icon name={`ki-${Object(ChargebackStatusIcons)[info.getValue()]}`} colour="inherit" />
                            <span> { info.getValue().replace("REPRESENTMENT", "CHALLENGED").remove_underscores() }</span>
                        </Badge>
                    </div>
                );
            },
            meta: {
                simpleHeaderName: "Chargeback Status"
            },
            enableSorting: false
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
                            actions.map(function (action: ChargebackTableAction, index: number) {
                                if (action.preaction) {
                                    if (!action.preaction(info.getValue().transaction, info.getValue().chargeback)) {
                                        return;
                                    }
                                }
                                return (
                                    <div className="centred" key={index}>
                                        {
                                            action.component ? action.component(info.getValue().transaction, info.getValue().chargeback, siteConfig, resultsDispatch, processing, onRepresentmentUpdate, state, set_state) :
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

                                        {
                                            (info.getValue().chargeback.chargebackStatus == ChargebackStatus.RESPONSE_NEEDED
                                                && !info.getValue().chargeback.manualAllocationRequired
                                            ) &&
                                            <Form.Group className="mb-1 mt-1 better-checkbox-with-label-g">
                                                <input type="checkbox" data-chargeback-id={info.getValue().chargeback.chargebackId} className="form-check-input mass-adjust-checkbox" />

                                                <Form.Label className="mb-0 checkbox-container-label">
													<span className="muxed-check" onClick={
                                                        (e): void => {
                                                            const target = e.target as HTMLLabelElement;
                                                            const label = target.closest(".checkbox-container-label");
                                                            const input = label.previousSibling as HTMLInputElement;
                                                            input.checked = !input.checked;
                                                        }
                                                    }>
														<Icon name="ki-checkmark" />
													</span>
                                                </Form.Label>
                                            </Form.Group>
                                        }
                                    </div>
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
        <div>
            {
                canRepresent && showMassAdjustButton &&
                <DropdownButton
                    title={
                        "Challenge or accept all selected?"
                    }
                    className="mb-1"
                    size="sm"
                    id={"mass-adjust-chargebacks-button"}
                    onSelect={(newStatus: string): void => {
                        if (window.confirm("Are you sure you want to perform this mass adjustment?")) {
                            const checkboxes = Array.from(document.querySelectorAll(".mass-adjust-checkbox"));
                            const mappedCheckboxes = checkboxes.map((s: HTMLInputElement) => {
                                return {checked: s.checked, id: s.dataset.chargebackId};
                            });
                            const selectedChargebacks = mappedCheckboxes.filter(s => s.checked == true).map(s => s.id);
                            console.debug("Updating the following chargebacks:", selectedChargebacks);
                            massAdjustChargebackStatus(newStatus, selectedChargebacks, resultsDispatch);
                        }
                    }}
                    disabled={state.results.transactions.length == 0}
                >
                    <Dropdown.Item key={1} eventKey="CHALLENGED"> <span>Challenge</span></Dropdown.Item>
                    <Dropdown.Item key={2} eventKey="ACCEPTED"> <span>Accept</span></Dropdown.Item>
                </DropdownButton>
            }
            <BaseTable
                columns={researchChargebacksColumns}
                data={tableData}
                getRowCanExpand={(): boolean => true}
                renderSubComponent={({row}: {
                    row: Row<ResearchChargebackTableData>;
                }): JSX.Element => <ConvertTransaction
                    row={row.original.chargebackTransaction.transaction}
                    siteConfig={siteConfig}
                    chargebackSequenceNumber={row.original.sequenceNumber}
                />
                }
            />
        </div>
    );
}