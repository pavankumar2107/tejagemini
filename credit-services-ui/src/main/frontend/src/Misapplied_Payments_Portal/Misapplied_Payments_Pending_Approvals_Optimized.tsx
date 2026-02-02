import * as React from "react";
import ContentContainer from "../Common_Components/Shared_Page_Parts/ContentContainer";

import { Container, Nav } from "react-bootstrap";

import CreditServicesGlobals from "global";

import { AbortableResponse } from "../Common_Components/Components/Interceptor";
import { APIResponsePagination, MisappliedPaymentRequestOptimized, MisappliedPaymentWithOriginalTransaction } from "research";
import { ApprovalSelection, MisappliedPaymentsApprovalModal } from "./Shared_Components/modal";
import { FailureToast } from "../Common_Components/Components/Toasts";

import { onSubmission, launchMisappliedModal } from "./Shared_Components/MisappliedPaymentsApprovalUtilities";
import { BaseMisappliedTableOptimized } from "../Common_Components/Table/Misapplied/MyTasks/BaseMisappliedTableOptimized";

export enum ApprovalStatus {
    PENDING = "PENDING",
    APPROVED = "APPROVED",
    REJECTED = "REJECTED",
    COMPLETED = "COMPLETED",
    ALL = "ALL",
}

function Misapplied_Payments_Pending_Approvals_Optimized(_props: CreditServicesGlobals.PageProps<void>): JSX.Element {

    // navigation
    const [selectedApprovalStatus, setSelectedApprovalStatus] = React.useState(ApprovalStatus.PENDING);

    // table
    const [shouldDisplayResults, setShouldDisplayResults] = React.useState(false);
    const [searchResults, setSearchResults] = React.useState<MisappliedPaymentRequestOptimized[]>([]);
    
    // modal
    const [shouldDisplayModal, setShouldDisplayModal] = React.useState(false);
    const [modalData, setModalData] = React.useState<MisappliedPaymentWithOriginalTransaction | undefined>(undefined);

    function handleSubmission(transaction: MisappliedPaymentWithOriginalTransaction, approvalSelection: ApprovalSelection): void {
        onSubmission(transaction, approvalSelection).then(s => {
            const index = searchResults.findIndex(s => s.exceptionId === transaction.misappliedPayment.exceptionId);
            searchResults.splice(index, 1);
            
            setShouldDisplayModal(false);
        });
    }

    function getAndHandleResults(status = ApprovalStatus.PENDING, page = 1): void {
        setShouldDisplayResults(false);
        fetch(
            `${BASE_URI}/api/misapplied-payments/archived/misapplied-approvals?status=${status}&page=${page}`
        )
            .then((response: AbortableResponse) => {
                if (response.abort) {
                // abort (we don't have to do anything because it will resolve a promise with value undefined)
                } else if (response.ok) {
                    return response.json();
                } else {
                    throw new Error("Non-200 Response Code");
                }
            })
            .then((results) => {
                if (results) {
                    setSearchResults(results);
                    setShouldDisplayResults(true);
                }
            })
            .catch((error) => {
                const errorMsg = "Unable to get tasks:";
                console.error(errorMsg, error);
                setShouldDisplayResults(false);
                FailureToast(errorMsg);
            });
    }

    React.useEffect(() => {
        setShouldDisplayResults(false);
        getAndHandleResults(selectedApprovalStatus);
    }, [selectedApprovalStatus]);

    function launchModalOptimized(transactionId: string, purged: false, exceptionId: string): void {
        //TODO: fetch transaction based on the originalTransactionId
        setShouldDisplayModal(false);
        launchMisappliedModal(transactionId, purged, exceptionId).then(mpTransaction => {
            setModalData(mpTransaction);
            setShouldDisplayModal(true);
        });
    }

    return (
        <>
            <ContentContainer>
                <Container fluid={true}>
                    <h2>Pending Approvals</h2>
                    <hr />
                    <Nav variant="tabs" defaultActiveKey={ApprovalStatus.PENDING} onSelect={(t: ApprovalStatus): void => setSelectedApprovalStatus(t)}>
                        <Nav.Item><Nav.Link eventKey={ApprovalStatus.PENDING}>Pending</Nav.Link></Nav.Item>
                        <Nav.Item><Nav.Link eventKey={ApprovalStatus.APPROVED}>Approved</Nav.Link></Nav.Item>
                        <Nav.Item><Nav.Link eventKey={ApprovalStatus.REJECTED}>Rejected</Nav.Link></Nav.Item>
                        <Nav.Item><Nav.Link eventKey={ApprovalStatus.COMPLETED}>Completed</Nav.Link></Nav.Item>
                        <Nav.Item><Nav.Link eventKey={ApprovalStatus.ALL}>All</Nav.Link></Nav.Item>
                    </Nav>
                    {
                        shouldDisplayResults ?
                            <BaseMisappliedTableOptimized viewInfoLauncher={launchModalOptimized} misappliedTransactions={searchResults} />
                            :
                            <div className="loader">Loading...</div>
                    }
                </Container>
            </ContentContainer>
            <MisappliedPaymentsApprovalModal
                transaction={shouldDisplayModal && modalData || undefined}
                onSubmission={handleSubmission}
                shouldDisplayModal={shouldDisplayModal}
                setShouldDisplayModal={setShouldDisplayModal}
                enableApprovals
            />
        </>
    );
}
export default Misapplied_Payments_Pending_Approvals_Optimized;