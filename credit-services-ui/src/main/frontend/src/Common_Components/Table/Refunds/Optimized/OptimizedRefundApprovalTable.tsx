import * as React from "react";
import {Dispatch} from "react";
import {BaseTable} from "../../BaseTable";
import {APIResponseContainer, OptimizedRefundException, Refund, Reversal,} from "research";
import {ColumnDataCopyable} from "../../Cells/ColumnDataCopyable";
import {BillingAccountNumberCell} from "../../Cells/BillingAccountNumberCell";
import {SPSTransactionIDCell,} from "../../Cells/SPSTransactionIDCell";
import {createColumnHelper} from "@tanstack/react-table";
import {JoinBr} from "../../../Utilities/ArrayUtilities/JoinBr";
import {dateFilter} from "../../../Utilities/DateUtils";
import {DateDisplay} from "../../Cells/DateDisplay";
import {PendingApprovalsStatus} from "../../../../Refund_Portal/Refunds_Pending_Approvals";
import {
    ApprovalType,
    ApprovalTypeColour,
    ApprovalWrapper
} from "../../../../Refund_Portal/Shared_Components/RefundTable/PendingApprovalRefundTable";
import {PaymentExceptionsStatus, ReversalReasonCode, ReversalStatus} from "../../../../enums/research";
import {Badge, Container, Dropdown, DropdownButton} from "react-bootstrap";
import inline_spinner from "../../../Shared_Page_Parts/Assets/Images/rings.svg";
import {toast} from "react-toastify";
import Icon from "../../../Shared_Page_Parts/Icon";
import {useAuthDataContext} from "../../../Authentication/AuthDataProvider";
import CreditServicesGlobals from "global";
import {basicMultiSelectFilter} from "../../../Forms/TableFilter/MultiSelectFilterFunctions";
import {
    mapOptimizedRefundApprovalToData,
    OptimizedRefundApprovalTableData
} from "./OptimizedRefundApprovalsToTableMapping";
import {OptimizedRefundApprovalStatusBadge} from "./OptimizedRefundApprovalStatusBadge";
import {OptimizedRefundApprovalActions} from "./OptimizedRefundApprovalActions";

export type OptimizedRefundApprovalTableProps = {
    refunds: OptimizedRefundException[];
    approvalStatus: PendingApprovalsStatus;
    showMassAdjustButton: boolean;
    resultsDispatch: Dispatch<unknown>;
    dispatchAction: string;
};

const columnHelper = createColumnHelper<OptimizedRefundApprovalTableData>();

export function OptimizedRefundApprovalTable({
                                            refunds,
                                            approvalStatus, showMassAdjustButton, resultsDispatch, dispatchAction
                                        }: OptimizedRefundApprovalTableProps): JSX.Element {
    const shouldShowMassAdjustButton = showMassAdjustButton == undefined ? true : showMassAdjustButton;

    const {auth_data} = useAuthDataContext();
    const currentUser: CreditServicesGlobals.User = auth_data.get_user;

    type ApprovalData = {
        refundRequestId: string;
        accepted: boolean;
        approval: ApprovalWrapper;
    }
    const filteredRefunds = refunds.filter(refund => refund != null);
    const tableData = filteredRefunds.map((refund) =>
        mapOptimizedRefundApprovalToData(refund, approvalStatus)
    );

    const optimizedRefundApprovalColumns = [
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
                _columnId: keyof OptimizedRefundApprovalTableData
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

                return OptimizedRefundApprovalStatusBadge(info.row.original.refund);
            },
            meta: {
                filterVariant: "select-multi",
                simpleHeaderName: "Refund Status",
            },
            enableSorting: false,
            filterFn: basicMultiSelectFilter,
        }),
        columnHelper.accessor("refund", {
            header: "Actions",
            cell: (info) => (<OptimizedRefundApprovalActions row={info.row.original.refund} status={info.row.original.requestedStatus} isReversal={info.row.original.approvalType==ApprovalType.REVERSAL} readOnly={true}/>),
            meta: {
                simpleHeaderName: "Actions"
            },
            enableSorting: false,
            enableColumnFilter: false,
        }),
    ];

    const massAdjustRefundStatus = (accepted: boolean, refundIds: {
        approvalType: string;
        refundRequestId: string
    }[], resultsDispatch: React.Dispatch<unknown>): void => {
        const element: HTMLButtonElement = document.getElementById("mass-adjust-refunds-button") as HTMLButtonElement;
        const original_html = element.innerHTML;
        element.innerHTML = inline_spinner;

        const approvalResults = refundIds.map((refundData) =>
            refundData.approvalType === "REFUND" ? adjustRefundStatus(refundData.refundRequestId, accepted)
                : adjustReversalStatus(refundData.refundRequestId, accepted, refunds.find(refund => refund.refundRequestId === refundData.refundRequestId))
        )
        /*const approvalResults = adjustData.map((data) =>
            data.approval.approvalType === ApprovalType.REFUND ? adjustRefundStatus(data.refundRequestId, data.accepted)
                : adjustReversalStatus(data.refundRequestId, data.accepted, data.approval)
        )*/
        Promise.all(
            approvalResults
        ).then(results => {
            element.innerHTML = original_html;

            let failedCount = 0;
            let successCount = 0;

            const indicesToRemove: number[] = [];

            results.forEach((result, i) => {
                const refundRequestId = refundIds[i].refundRequestId;
                console.debug(`Result for ${refundRequestId}: ${result}`);

                if(result != null){
                    const refund_index = refunds.findIndex(s => s.refundRequestId === refundRequestId);
                    console.debug(`Refund transaction index: ${refund_index} for ${refundRequestId}`);
                    const optimizedRefund: OptimizedRefundException = {... refunds[refund_index]};
                    console.debug("Optimized refund transaction:", optimizedRefund);

                    const newOptimizedRefund = JSON.parse(JSON.stringify(optimizedRefund));
                    if(accepted){
                        if(newOptimizedRefund.reversalType === null){
                            newOptimizedRefund.status = PaymentExceptionsStatus.APPROVED
                        }
                        else {
                            newOptimizedRefund.reversalStatus = ReversalStatus.APPROVED
                        }
                    }
                    else {
                        if(newOptimizedRefund.reversalType === null){
                            newOptimizedRefund.status = PaymentExceptionsStatus.REJECTED
                        }
                        else {
                            newOptimizedRefund.reversalStatus = ReversalStatus.REJECTED
                        }
                    }

                    indicesToRemove.push(refund_index);

                    if(dispatchAction == "update"){
                        resultsDispatch({
                            type:  "update",
                            index: refund_index,
                            payload: newOptimizedRefund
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
    const adjustReversalStatus = async(refundRequestId: string, accepted: boolean, reversal: OptimizedRefundException): Promise<Reversal>=> {
        const reversal_submission: Reversal = {
            paymentAllocations: reversal.allocations,
            reason: ReversalReasonCode.REJECTED_BY_PROCESSOR,
            notes: reversal.reversalNotes,
            needsApproval: true,
            approvedBy: currentUser,
            submittedBy: currentUser,
            timestamp: reversal.createdAt,
            reversalId: reversal.reversalId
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
                    (shouldShowMassAdjustButton == true && (approvalStatus == "pending" || approvalStatus == "all") && refunds.length > 0)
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
                                console.debug("CHECKBOXES", checkboxes)
                                const mappedCheckboxes = checkboxes.map((s: HTMLInputElement) => {
                                    return {checked: s.checked, id: s.dataset.refundId, approvalType: s.dataset.approvalType};
                                });
                                console.debug("MAPPED CHECKBOXES", mappedCheckboxes)
                                const selectedRefunds = mappedCheckboxes.filter(s => s.checked == true).map((s) => { return {refundRequestId: s.id, approvalType: s.approvalType}});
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
                columns={optimizedRefundApprovalColumns }
                data={tableData}
                getRowId={(row: OptimizedRefundApprovalTableData): string =>
                    row.transactionIds.spsTransactionId
                }
            />
        </div>
    );
}
