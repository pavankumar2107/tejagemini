import * as React from "react";

import {Button, Container, Nav} from "react-bootstrap";

import  {
    ApprovalWrapper,
    RefundTransaction
} from "../Shared_Components/RefundTable/PendingApprovalRefundTable";

import {Allocation, APIResponseContainer, OptimizedRefundException, Refund, Reversal, Transaction} from "research";
import {toast} from "react-toastify";

import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import CreditServicesGlobals from "../../interfaces/global";
import {TransactionReducer} from "../../Common_Components/Utilities/TransactionReducer";
import {RefundModalHandlers} from "../Research/Refund.types";
import {RefundModalFormState} from "../Shared_Components/RefundModal/RefundModalFormReducer";
import {
    handlePendingApprovalResponse,
} from "../Shared_Components/RefundModal/RefundModalSubComponents/RefundModalUtilities";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import RefundModal from "../Shared_Components/RefundModal/RefundModal";
import {PaymentExceptionsStatus, ReversalStatus} from "../../enums/research";
import REFUND_CSV_FILE_HEADERS = CreditServicesGlobals.REFUND_CSV_FILE_HEADERS;
import {BaseRefundApprovalTable} from "../../Common_Components/Table/Refunds/PendingApproval/BaseRefundApprovalTable";
import { useState } from "react";
import {
    OptimizedRefundApprovalTable
} from "../../Common_Components/Table/Refunds/Optimized/OptimizedRefundApprovalTable";

export enum PendingApprovalsStatus {
    PENDING = "pending",
    REJECTED = "rejected",
    COMPLETED = "completed",
    ALL = "all"
}

interface RefundsPendingApprovalsState {
    display_reversal_modal: boolean;
    display_results: boolean;
    data_refund_modal: ApprovalWrapper;
    handler_refund_modal: RefundModalHandlers;
    handler_refund_id_modal: string;
}

function Refunds_Pending_Approvals_Optimized(_props: CreditServicesGlobals.PageProps<void>): JSX.Element {
    const [selected, setSelected] = React.useState(PendingApprovalsStatus.PENDING);

    const [results, resultsDispatch] = TransactionReducer<OptimizedRefundException>();

    const initial_state: RefundsPendingApprovalsState = {
        display_results: false,

        display_reversal_modal: false,
        data_refund_modal: null as ApprovalWrapper,
        handler_refund_modal: null as RefundModalHandlers,
        handler_refund_id_modal: ""
    };

    const statusMap: Record<any, any> = {
        completed: PaymentExceptionsStatus.COMPLETE,
        pending: PaymentExceptionsStatus.PENDING_APPROVAL,
        rejected: PaymentExceptionsStatus.REJECTED,
    };

    const [state, set_state] = React.useState(initial_state);

    function get_results(status = PendingApprovalsStatus.PENDING, page = 1): Promise<OptimizedRefundException[]> {
        let uri = "";
        if (IS_DEV_MODE === "true") {
            uri = `${BASE_URI}/public/pending-approvals-optimized.json`;
        } else {
            uri = `${BASE_URI}/api/refunds/archived/refund-approvals?status=${status.toLocaleUpperCase()}`;
        }

        return new Promise<OptimizedRefundException[]>((resolve, reject) => {
            fetch(
                `${uri}`
            )
                .then(response => {
                    if(response.ok){
                        return response.json();
                    }
                    throw new Error("Error fetching data");
                })
                .then((data) => {
                    resolve(data);
                })
                .catch((error) => {
                    reject(error);
                });
        });
    }

    function do_get(_e: never | null = null as never, selected = PendingApprovalsStatus.PENDING, page = 1): void {
        get_results(selected, page)
            .then((results) => {
                const body = results;
                let separatedRefunds: OptimizedRefundException[] = [];
                body.forEach((refund) => {
                    if (refund.reversalId != null){
                        let initialRefund = {
                            originalDepositTransId: refund.originalDepositTransId,
                            providerRefTxnId: refund.providerRefTxnId,
                            refundRequestId: refund.refundRequestId,
                            createdAt: refund.createdAt,
                            amount: refund.amount,
                            status: refund.status,
                            reversalStatus: refund.reversalStatus,
                            allocations: refund.allocations,
                            assignedTo: refund.assignedTo,
                            depositAmount: refund.depositAmount,
                            reversalAmount: refund.reversalAmount,
                            approver: refund.approver,
                            approvedById: refund.approvedById,
                            refundReason: refund.refundReason,
                            notes: refund.notes,
                            reversalNotes: refund.reversalNotes,
                            userId: refund.userId,
                            reversalType: refund.reversalType
                        }
                        separatedRefunds.push(initialRefund);
                    }
                    separatedRefunds.push(refund);
                });
                resultsDispatch({
                    type: "updateAll",
                    payload: separatedRefunds,
                });
                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);
            })
            .catch((error) => {
                resultsDispatch({
                    type: "empty",
                    payload: null
                });

                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);

                console.error("Unable to get pending approvals:", error);
                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle"/> <span>Error!</span>
                        <div>Unable to get approvals.</div>
                    </div>
                    , {
                        autoClose: 5000
                    }
                );
            });
    }

    React.useEffect(() => {
        do_get(null as never, selected);
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    async function onSubmitHandler(e: React.MouseEvent<HTMLButtonElement>, refundModalState: RefundModalFormState, transaction: Transaction, refund: Refund, isReversal: boolean, reversalObj: Reversal, user: CreditServicesGlobals.User): Promise<boolean> {
        const transactionToRemove = await handlePendingApprovalResponse(e, refundModalState, transaction, refund, isReversal, reversalObj, user);
        if( transactionToRemove !== undefined ){
            const index = results.transactions.findIndex(
                refund => refund.originalDepositTransId === transactionToRemove.paymentTransaction.cpsTransId
            );

            if( index > -1 ){
                results.transactions.splice( index, 1 );
                resultsDispatch({
                    type: "updateAll",
                    payload: results.transactions,
                    pagination: {
                        ...results.pagination,
                        totalResults: results.pagination.totalResults - 1
                    }
                });
            }else{
                console.error("Could not find transaction refund to be removed from the current set of results. " + transactionToRemove);
            }
        }

        return true;
    }

    const [dispatchAction, setDispatchAction] = useState("removeAll");

    function nav_select_handler(selected: PendingApprovalsStatus): void {
        const modified_state = { ... state };
        modified_state.display_results = false;
        set_state(modified_state);
        setSelected(selected);

        if(selected === PendingApprovalsStatus.ALL){
            setDispatchAction("update");
        }else{
            setDispatchAction("removeAll");
        }

        do_get(null, selected);
    }

    function getCsvRefundObjectListFromTransactionList(refundTransactions: OptimizedRefundException[], status: PendingApprovalsStatus): any[] {
        const refundCsvObjects: any[] = [];
        const peStatus = statusMap[status];
        let exportedRefunds: OptimizedRefundException[] = [];
        if((status != PendingApprovalsStatus.ALL) && (status != PendingApprovalsStatus.PENDING)){
            exportedRefunds = refundTransactions.filter(refund => refund.status === peStatus);
        }
        else {
            exportedRefunds = refundTransactions;
        }
        exportedRefunds.forEach((refund => {
            const refundCsvArray: any[] = [];
            let isReversalBool= refund.reversalId !== null;
            const type = isReversalBool ? "REVERSAL" : "REFUND";
            refundCsvArray.push(type);
            let divIds = "";
            refund.allocations.forEach((allocation => {
                divIds += allocation.scDivId + " ";
            }));
            divIds.replace(" ", ",");
            refundCsvArray.push(divIds);
            let bans = "";
            refund.allocations.forEach((allocation => {
                bans += allocation.ban + " ";
            }));
            bans.replace(" ", ",");
            refundCsvArray.push(bans);
            refundCsvArray.push(refund.originalDepositTransId);
            const dateTimeString: string = new Date(refund.createdAt).toUTCDateTimeString().replace(",", " ");
            refundCsvArray.push(dateTimeString);
            const assignedTo = refund.assignedTo
            const assignedName = assignedTo.replace(",", " ");
            refundCsvArray.push(assignedName);
            refundCsvArray.push(refund.depositAmount);
            refundCsvArray.push(refund.amount);
            const reversalAmount = refund.reversalAmount
            refundCsvArray.push(reversalAmount);
            const approverName = refund.approver
            const approverNameNoComma = approverName.replace(",", " ");
            refundCsvArray.push(approverNameNoComma);
            const status = type == "REVERSAL" ? refund.reversalStatus : refund.status;
            refundCsvArray.push(status);
            refundCsvObjects.push(refundCsvArray);
        }));
        return refundCsvObjects;
    }

    function exportRows(status: PendingApprovalsStatus): void {
        const csvArr: any[][] = getCsvRefundObjectListFromTransactionList(results.transactions, status);
        csvArr.unshift(REFUND_CSV_FILE_HEADERS);
        const csvString = csvArr.map(row => row.join(",")).join("\n");
        const blob = new Blob([csvString], {type: "text/csv"});
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        const page = results.transactions.length % 10;
        link.href = url;
        link.setAttribute("download", "refund_reversals_approvals -" + selected + "-page" + page + ".csv");

        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
    }

    return (
        <>
            <ContentContainer>

                <Container fluid={true}>

                    <h2>Pending Approvals</h2>

                    <Button className="btn btn-primary mb-2" onClick={e => exportRows(selected)}>
                        Export
                    </Button>

                    <hr />

                    <Nav variant="tabs" defaultActiveKey="pending" onSelect={nav_select_handler}>
                        <Nav.Item>
                            <Nav.Link eventKey="pending">Pending</Nav.Link>
                        </Nav.Item>
                        <Nav.Item>
                            <Nav.Link eventKey="rejected">Rejected</Nav.Link>
                        </Nav.Item>
                        <Nav.Item>
                            <Nav.Link eventKey="completed">Completed</Nav.Link>
                        </Nav.Item>
                        <Nav.Item>
                            <Nav.Link eventKey="all">All</Nav.Link>
                        </Nav.Item>
                    </Nav>

                    {
                        //selected and results.transactions
                        state.display_results ?
                            <OptimizedRefundApprovalTable
                                refunds={results.transactions}
                                approvalStatus={selected}
                                showMassAdjustButton={true}
                                resultsDispatch={resultsDispatch}
                                dispatchAction={dispatchAction}
                            />
                            :
                            <div className="loader">Loading...</div>
                    }

                </Container>

            </ContentContainer>

            <RefundModal
                submitHandler={onSubmitHandler}
            />
        </>
    );
}
export default Refunds_Pending_Approvals_Optimized;
