import * as React from "react";
import {Dispatch} from "react";
import {BaseTable} from "../../BaseTable";
import {APIResponseContainer, Refund, Reversal,} from "research";
import {ColumnDataCopyable} from "../../Cells/ColumnDataCopyable";
import {BillingAccountNumberCell} from "../../Cells/BillingAccountNumberCell";
import {SPSTransactionIDCell,} from "../../Cells/SPSTransactionIDCell";
import {createColumnHelper} from "@tanstack/react-table";
import {JoinBr} from "../../../Utilities/ArrayUtilities/JoinBr";
import {mapRefundApprovalToData, RefundApprovalTableData,} from "./RefundApprovalsToTableMapping";
import {dateFilter} from "../../../Utilities/DateUtils";
import {DateDisplay} from "../../Cells/DateDisplay";
import {RefundTransaction} from "../../../../Refund_Portal/Research/Refund.types";
import {PendingApprovalsStatus} from "../../../../Refund_Portal/Refunds_Pending_Approvals";
import {
    ApprovalType,
    ApprovalTypeColour,
    ApprovalWrapper,
    getType
} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {PaymentExceptionsStatus, ReversalStatus} from "../../../../enums/research";
import {Badge, Container, Dropdown, DropdownButton} from "react-bootstrap";
import inline_spinner from "../../../Shared_Page_Parts/Assets/Images/rings.svg";
import {toast} from "react-toastify";
import Icon from "../../../Shared_Page_Parts/Icon";
import {useAuthDataContext} from "../../../Authentication/AuthDataProvider";
import CreditServicesGlobals from "global";
import {RefundApprovalActions} from "./RefundApprovalActions";
import {basicMultiSelectFilter} from "../../../Forms/TableFilter/MultiSelectFilterFunctions";
import {RefundApprovalStatusBadge} from "./RefundApprovalStatusBadge";

export type BaseRefundApprovalTableProps = {
    refundTransactions: RefundTransaction[];
    approvalStatus: PendingApprovalsStatus;
    showMassAdjustButton: boolean;
    resultsDispatch: Dispatch<unknown>;
    dispatchAction: string;
};

const columnHelper = createColumnHelper<RefundApprovalTableData>();

export function BaseRefundApprovalTable({
                                         refundTransactions,
                                         approvalStatus, showMassAdjustButton, resultsDispatch, dispatchAction
                                     }: BaseRefundApprovalTableProps): JSX.Element {
    const shouldShowMassAdjustButton = showMassAdjustButton == undefined ? true : showMassAdjustButton;

    const {auth_data} = useAuthDataContext();
    const currentUser: CreditServicesGlobals.User = auth_data.get_user;

    type ApprovalData = {
        refundRequestId: string;
        accepted: boolean;
        approval: ApprovalWrapper;
    }

    function getApprovals(refundTransactions: RefundTransaction[], requestedStatus: PendingApprovalsStatus): ApprovalWrapper[] {
        const approvals: ApprovalWrapper[] = [];

        refundTransactions.forEach((transaction, transaction_index) => {
            // find all refund approvals
            const refund = transaction.refund;

            let combinedApprovals: (Reversal | Refund)[] = [];

            // "pending" | "approved" | "rejected" | "completed" | "all"
            switch (requestedStatus) {
            case "pending":
                combinedApprovals = combinedApprovals.concat.apply([], refund.allocations.map(s => s.reversals?.filter(x => x.status == ReversalStatus.PENDING_APPROVAL)));
                refund.status == PaymentExceptionsStatus.PENDING_APPROVAL && combinedApprovals.push(refund);
                break;
            case "rejected":
                combinedApprovals = combinedApprovals.concat.apply([], (refund.allocations.map(s => s.reversals?.filter(x => x.status == ReversalStatus.REJECTED))));
                refund.status == PaymentExceptionsStatus.REJECTED && combinedApprovals.push(refund);
                break;
            case "completed":
                combinedApprovals = combinedApprovals.concat.apply([], (refund.allocations.map(s => s.reversals?.filter(x => x.status == ReversalStatus.COMPLETE))));
                refund.status == PaymentExceptionsStatus.COMPLETE && combinedApprovals.push(refund);
                break;
            case "all":
                combinedApprovals = combinedApprovals.concat.apply([], refund.allocations.map(s => s.reversals?.filter(x =>
                    x.approvedBy || x.status == ReversalStatus.PENDING_APPROVAL || x.status == ReversalStatus.REJECTED || x.status == ReversalStatus.APPROVED
                )));
                combinedApprovals.push(refund);
                break;
            }

            combinedApprovals.filter(s => s != undefined).forEach((appr, approval_index) =>
                approvals.push({
                    key: "refund-pending-approval-page-table-row-" + transaction_index + "-" + approval_index, // fix react unique key props error since we are expanding a single refund into multiple rows
                    transaction: transaction,
                    approval: appr,
                    approvalType: getType(appr)
                })
            );
        });

        return approvals;
    }

    const approvals = getApprovals(refundTransactions, approvalStatus);
    const tableData = approvals.map((approval) =>
        mapRefundApprovalToData(approval, approvalStatus)
    );

    const baseRefundApprovalColumns = [
        columnHelper.accessor("approvalType", {
            header: "Type",
            cell: (info) => <Badge variant={Object(ApprovalTypeColour)[info.getValue()]}>{info.getValue()}</Badge>,
            meta: {
                simpleHeaderName: "Type"
            }
        }),
        columnHelper.accessor("divisionId", {
            header: "Div ID",
            cell: (info) => <JoinBr list={info.getValue()} />,
            meta: {
                filterVariant: "select-arr",
                simpleHeaderName: "Div ID",
            },
            filterFn: (row, _columnId, filterValue): boolean => {
                return row.original.divisionId.some((division) =>
                    division.startsWith(filterValue)
                );
            },
            enableSorting: false,
        }),
        columnHelper.accessor("billingAccountNumbers", {
            header: () => (
                <span>
				Acct # <ColumnDataCopyable />
			</span>
            ),
            cell: (info) => (
                <BillingAccountNumberCell billingAccountNumbers={info.getValue()} />
            ),
            meta: {
                filterVariant: "select-arr",
                simpleHeaderName: "Acct #",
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
				SPS TX ID <ColumnDataCopyable />
			</span>
            ),
            cell: (info) => <SPSTransactionIDCell transactionIdSet={info.getValue()} />,
            size: 150,
            meta: {
                filterVariant: "select-obj",
                simpleHeaderName: "SPS TX ID",
            },
            filterFn: (row, columnId, filterValue): boolean => {
                return (
                    row.original.transactionIds.spsTransactionId.startsWith(filterValue) ||
                    !!row.original.transactionIds.providerRefId?.startsWith(filterValue)
                );
            },
            enableSorting: false,
        }),
        columnHelper.accessor("timestamp.originalTimestamp", {
            header: "Date",
            cell: (info) => <DateDisplay datetime={info.getValue()} />,
            meta: {
                filterVariant: "range-date",
                simpleHeaderName: "Date",
            },
            filterFn: (row, columnId, filterValue): boolean => {
                const epoch = row.original.timestamp.dateEpoch;

                return dateFilter(epoch, filterValue);
            },
            sortingFn: (
                rowA,
                rowB,
                _columnId: keyof RefundApprovalTableData
            ): number => {
                return (
                    rowA.original.timestamp.timestampEpoch -
                    rowB.original.timestamp.timestampEpoch
                );
            },
        }),
        columnHelper.accessor("assignedTo", {
            header: "Assigned To",
            cell: (info) => {
                return info.getValue();
            },
            meta: {
                simpleHeaderName: "Assigned To"
            },
            enableSorting: false,
            enableColumnFilter: false
        }),
        columnHelper.accessor("transactionAmount", {
            header: "Amount",
            cell: (info) => <span>${info.getValue()}</span>,
            meta: {
                simpleHeaderName: "Transaction Amount",
            },
            size: 150,
        }),
        columnHelper.accessor("refundAmount", {
            header: "Refund Amount",
            cell: (info) => <span>{info.getValue()}</span>,
            meta: {
                simpleHeaderName: "Refund Amount"
            },
            size: 150
        }),
        columnHelper.accessor("reversalAmount", {
            header: "ReversalAmount",
            cell: (info) => <span>{info.getValue()}</span>,
            meta: {
                simpleHeaderName: "Reversal Amount",
            },
            size: 125,
        }),
        columnHelper.accessor("approvedRejectedBy", {
            header: "Approved/Rejected By",
            cell: (info) => {
                return info.getValue();
            },
            meta: {
                simpleHeaderName: "Approved/Rejected By"
            },
            enableColumnFilter: false,
            enableSorting: false,
        }),
        columnHelper.accessor("status", {
                header: "Refund Status",
                cell: (info) => {

                    return <RefundApprovalStatusBadge approval={info.row.original.approval.approval}
                                                    approvalType={info.row.original.approval.approvalType}
                                                    transaction={info.row.original.refundTransaction}
                                                    key={info.row.original.approval.key}/>
                },
                meta: {
                    filterVariant: "select-multi",
                    simpleHeaderName: "Refund Status",
                },
                enableSorting: false,
                filterFn: basicMultiSelectFilter,
            }),
        columnHelper.accessor("approval", {
            header: "Actions",
            cell: (info) => (<RefundApprovalActions row={info.row.original.approval} status={info.row.original.requestedStatus} isReversal={info.row.original.approvalType==ApprovalType.REVERSAL}/>),
            meta: {
                simpleHeaderName: "Actions"
            },
            enableSorting: false,
            enableColumnFilter: false,
        }),
    ];

    const massAdjustRefundStatus = (accepted: boolean, refundIds: string[], resultsDispatch: Dispatch<unknown>): void => {
        const element: HTMLButtonElement = document.getElementById("mass-adjust-refunds-button") as HTMLButtonElement;
        const original_html = element.innerHTML;
        element.innerHTML = inline_spinner;

        const adjustData: ApprovalData[] = refundIds.map((id) => ({
            refundRequestId: id,
            accepted: accepted,
            approval: approvals.find(approval => {return approval.transaction.refund.refundRequestId == id}),
        }));
        const approvalResults = adjustData.map((data) =>
            data.approval.approvalType === ApprovalType.REFUND ? adjustRefundStatus(data.refundRequestId, data.accepted)
                : adjustReversalStatus(data.refundRequestId, data.accepted, data.approval)
        )
        Promise.all(
            approvalResults
        ).then(results => {
            element.innerHTML = original_html;

            let failedCount = 0;
            let successCount = 0;

            const indicesToRemove: number[] = [];

            results.forEach((result, i) => {
                const refundRequestId = refundIds[i];
                console.debug(`Result for ${refundRequestId}: ${result}`);

                if(result != null){
                    const transaction_index = refundTransactions.findIndex(s => s.refund.refundRequestId === refundRequestId);
                    console.debug(`Refund transaction index: ${transaction_index} for ${refundRequestId}`);
                    const refundTransaction: RefundTransaction = {... refundTransactions[transaction_index]};
                    console.debug("Refund transaction:", refundTransaction);

                    const newRefundTransaction = JSON.parse(JSON.stringify(refundTransaction));
                    if(accepted){
                        newRefundTransaction.refund.status = PaymentExceptionsStatus.SUBMITTED;
                    }
                    else {
                        newRefundTransaction.refund.status = PaymentExceptionsStatus.REJECTED;
                    }

                    indicesToRemove.push(transaction_index);

                    if(dispatchAction == "update"){
                        resultsDispatch({
                            type:  "update",
                            index: transaction_index,
                            payload: newRefundTransaction
                        });
                    }
                    successCount++;
                }
                else {
                    failedCount++;
                }
            });

            if(dispatchAction == "removeAll"){
                resultsDispatch({
                    type: "removeAll",
                    indices: indicesToRemove.sort(function(a, b){return b - a;})
                });
            }

            if (successCount > 0 && failedCount == 0) {
                toast.success(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle"/> <span>Success!</span>
                        <div>{successCount} refund(s) were successfully updated.</div>
                    </div>
                    , {
                        autoClose: 5000
                    }
                );
            } else if (failedCount > 0) {
                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle"/> <span>Error!</span>
                        <div>{failedCount} refund(s) were not able to be updated.</div>
                    </div>
                    , {
                        autoClose: 5000
                    }
                );
            }
        });
    };
    const adjustReversalStatus = async(refundRequestId: string, accepted: boolean, reversal: ApprovalWrapper): Promise<Reversal>=> {
        const reversal_submission: Reversal = {
            paymentAllocations: reversal.transaction.transaction.paymentTransaction.allocations,
            reason: (reversal.approval as Reversal).reason,
            notes: (reversal.approval as Reversal).notes,
            needsApproval: true,
            approvedBy: currentUser,
            submittedBy: (reversal.approval as Reversal).submittedBy,
            timestamp: (reversal.approval as Reversal).timestamp,
            reversalId: (reversal.approval as Reversal).reversalId
        };
        const response = await fetch(`${BASE_URI}/api/refunds/${refundRequestId}/approveReversal`,
            {
                method: "POST",
                headers: {
                    "Content-Type": `application/json`,
                    "approved": accepted.toString()
                },
                body: JSON.stringify(reversal_submission)
            });
             if (!response.ok) {
                throw new Error("Failed to update reversal status");
            }
             return response.json();
    }

    const adjustRefundStatus = async(refundRequestId: string, accepted: boolean): Promise<APIResponseContainer<Refund>> => {
        const response = await fetch(`${BASE_URI}/api/refunds/${refundRequestId}/approvals`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    approved: accepted,
                    notes: ""
                })
            })
            if (!response.ok) {
                throw new Error("Failed to update refund status");
            }
            return response.json();
    }


    return (
        <div>
                <Container fluid={true}>

                    {
                        (shouldShowMassAdjustButton == true && (approvalStatus == "pending" || approvalStatus == "all") && approvals.length > 0)
                        &&
                        <DropdownButton
                            title={
                                "Accept or reject all selected?"
                            }
                            className="mb-1"
                            size="sm"
                            id={"mass-adjust-refunds-button"}
                            onSelect={(newStatus: string): void => {
                                if (window.confirm("Are you sure you want to perform this mass adjustment?")) {
                                    const checkboxes = Array.from(document.querySelectorAll(".mass-adjust-checkbox"));
                                    const mappedCheckboxes = checkboxes.map((s: HTMLInputElement) => {
                                        return {checked: s.checked, id: s.dataset.refundId};
                                    });
                                    const selectedRefunds = mappedCheckboxes.filter(s => s.checked == true).map(s => s.id);
                                    console.debug("Updating the following refunds:", selectedRefunds);
                                    massAdjustRefundStatus((newStatus == 'ACCEPTED'), selectedRefunds, resultsDispatch);
                                }
                            }}
                            disabled={false}
                        >
                            <Dropdown.Item key={1} eventKey="ACCEPTED"> <span>Accept</span></Dropdown.Item>
                            <Dropdown.Item key={2} eventKey="REJECTED"> <span>Reject</span></Dropdown.Item>
                        </DropdownButton>
                    }
                </Container>
            <BaseTable
                columns={baseRefundApprovalColumns }
                data={tableData}
                getRowId={(row: RefundApprovalTableData): string =>
                    row.transactionIds.spsTransactionId
                }
            />
        </div>
    );
}
