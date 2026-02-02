import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";

import {Container, Nav} from "react-bootstrap";

import RefundModal, {SubmitHandlerFn,} from "../Shared_Components/RefundModal/RefundModal";

import {APIResponseContainer, OptimizedRefundException} from "research";
import {Link} from "react-router-dom";

import CreditServicesGlobals from "../../interfaces/global";

import {AbortableResponse} from "../../Common_Components/Components/Interceptor";

import {TransactionReducer} from "../../Common_Components/Utilities/TransactionReducer";
import {RefundModalHandlers, RefundTransaction,} from "../Research/Refund.types";
import inline_spinner from "../../Common_Components/Shared_Page_Parts/Assets/Images/rings.svg";
import {useDispatch, useSelector} from "react-redux";
import {SiteState} from "../../Store/Store";
import {FailureToast} from "../../Common_Components/Components/Toasts";
import {
    BaseRefundExceptionsOptimizedTable
} from "../../Common_Components/Table/Refunds/Optimized/BaseRefundsExceptionsOptimizedTable";

export enum ExceptionStatus {
    UNHANDLED = "UNHANDLED",
    HANDLED = "HANDLED",
    ALL = "ALL"
}

interface RefundExceptionsState {
    display_results: boolean;
    data_refund_modal: RefundTransaction;
    handler_refund_modal: RefundModalHandlers;
    handler_refund_id_modal: string;
}

function Refunds_Exceptions_Optimized(_props: CreditServicesGlobals.PageProps<void>): JSX.Element {
    const refundModalData = useSelector((state: SiteState) => state.refundModalData);

    const [selected, setSelected] = React.useState(ExceptionStatus.UNHANDLED);

    const [results, resultsDespatch] = TransactionReducer<OptimizedRefundException>();

    const dispatch = useDispatch();

    const initial_state: RefundExceptionsState = {
        display_results: false,

        data_refund_modal: null as RefundTransaction,
        handler_refund_modal: null as RefundModalHandlers,
        handler_refund_id_modal: ""
    };

    const [state, set_state] = React.useState(initial_state);

    function beforeReturningRestoreButton(original_target_inner_html: string, target: HTMLButtonElement): void {
        target.innerHTML = original_target_inner_html;
        target.classList.remove("submitting");
    }

    const onSubmissionHandler: SubmitHandlerFn = async (
        e: React.MouseEvent<HTMLButtonElement>,
        ..._args
    ): Promise<boolean> => {
        let hide = false;

        if( window.confirm("Are you sure you want to save?") ){
            if (!(e.target instanceof HTMLButtonElement)) {
                const element: HTMLElement = e.target as HTMLElement;
                if (typeof element.classList != "undefined" && element.parentElement.classList.contains("submitting")) {
                    throw new CreditServicesGlobals.InternalError("submission already in progress", CreditServicesGlobals.InternalErrorCode.ACTION_ALREADY_IN_PROGRESS);
                } else {
                    throw new Error("unrecognized target element");
                }
            }

            const target: HTMLButtonElement = e.target as HTMLButtonElement;

            if (target.children.length > 0) {
                if (target.children[0] instanceof SVGSVGElement) {
                    if (target.children[0].outerHTML === inline_spinner) {
                        // submission already in progress
                        throw new CreditServicesGlobals.InternalError("submission already in progress", CreditServicesGlobals.InternalErrorCode.ACTION_ALREADY_IN_PROGRESS);
                    }
                }
            }

            // make the button show a spinner
            const original_target_inner_html = target.innerHTML;
            target.innerHTML = inline_spinner; // this is inline so that the CSS can change the stroke colour
            target.classList.add("submitting");

            const refund = refundModalData.refund;

            try{
                const handledCheckbox: HTMLInputElement = document.querySelector(".mark-as-handled > input[type='checkbox']") as HTMLInputElement;
                const undeliverableCheckbox: HTMLInputElement = document.querySelector(".mark-as-undeliverable > input[type='checkbox']") as HTMLInputElement;
                const notes: HTMLTextAreaElement = document.getElementById("refund-exception-add-notes") as HTMLTextAreaElement;

                const response = await fetch(`${BASE_URI}/api/refunds/${refund.refundRequestId}/exceptions`,
                    {
                        method: "PUT",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            markAsHandled: handledCheckbox.checked,
                            markAsUndeliverable: undeliverableCheckbox.checked,
                            notes: notes.value
                        })
                    }
                );

                if (!response.ok) {
                    throw new Error("Non-200 Response Code");
                }

                if (handledCheckbox.checked || undeliverableCheckbox.checked) {
                    resultsDespatch({
                        type: "remove",
                        index: results.transactions.findIndex((transaction) => transaction.refundRequestId === refund.refundRequestId)
                    });
                }
                beforeReturningRestoreButton(original_target_inner_html, target);

                hide = true;
            } catch(error) {
                beforeReturningRestoreButton(original_target_inner_html, target);
                console.error("Unable to post exception update.");

                FailureToast("Unable to update exception.");
            }
        }

        return hide;
    };

    function get_results(status = "UNHANDLED", page = 1): Promise<OptimizedRefundException[]> {
        let URI: string;

        if( IS_DEV_MODE === "true" ){
            URI = `${BASE_URI}/public/my-tasks-optimized.json`;
        }else{
            URI = `${BASE_URI}/api/refunds/archived/refund-exceptions?status=${status.toLocaleUpperCase()}`;
        }

        return new Promise<OptimizedRefundException[]>((resolve, reject) => {
            fetch(
                URI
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
                .then((data) => {
                    resolve(data);
                })
                .catch((error) => {
                    reject(error);
                });
        });
    }

    function do_get(_e: never = null as never, selected = "UNHANDLED", page = 1): void {
        get_results(selected, page)
            .then((results) => {
                const body = results
                console.debug("Refunds:", body);
                resultsDespatch({
                    type: "updateAll",
                    payload: body,
                });

                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);
            })
            .catch((error) => {
                resultsDespatch({
                    type: "empty",
                    payload: null
                });

                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);

                console.error("Unable to get Optimized Refunds:", error);
                FailureToast("Unable to get Optimized Refunds.");
            });
    }

    React.useEffect(() => {
        do_get(null as never, selected);
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    function nav_select_handler(selected: ExceptionStatus): void {
        const modified_state = { ... state };
        modified_state.display_results = false;
        setSelected(selected);

        set_state(modified_state);

        get_results(selected)
            .then((results) => {
                const body = results;
                console.debug("Refunds:", body);
                resultsDespatch({
                    type: "updateAll",
                    payload: body,
                });

                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);
            })
            .catch((error) => {
                resultsDespatch({
                    type: "empty",
                    payload: null
                });

                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);

                console.error("Unable to get exceptions:", error);
                FailureToast("Unable to get approvals.");
            });
    }

    return (
        <>
            <ContentContainer>

                <Container fluid={true}>
                    <h2 className="d-inline-flex exceptions-title mr-5">Exceptions</h2>

                    <Link
                        className="btn btn-primary mb-2"
                        to={`${BASE_URI}/api/refunds/exceptions/export`}
                        target="_blank"
                        download>
                        Export
                    </Link>

                    <hr />

                    <Nav variant="tabs" defaultActiveKey="UNHANDLED" onSelect={nav_select_handler}>
                        <Nav.Item>
                            <Nav.Link eventKey="UNHANDLED">Unhandled</Nav.Link>
                        </Nav.Item>
                        <Nav.Item>
                            <Nav.Link eventKey="HANDLED">Handled</Nav.Link>
                        </Nav.Item>
                        <Nav.Item>
                            <Nav.Link eventKey="ALL">All</Nav.Link>
                        </Nav.Item>
                    </Nav>

                    {
                        state.display_results ?
                            <BaseRefundExceptionsOptimizedTable
                                showAssignedTo={true}
                                optimizedRefunds={results.transactions}/>
                            :
                            <div className="loader">Loading...</div>
                    }

                </Container>

            </ContentContainer>

            <RefundModal
                submitHandler={onSubmissionHandler}
            />
        </>
    );
}
export default Refunds_Exceptions_Optimized;