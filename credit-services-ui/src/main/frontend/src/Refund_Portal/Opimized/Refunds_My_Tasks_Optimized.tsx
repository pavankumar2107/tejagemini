import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";

import { Container, Nav } from "react-bootstrap";

import RefundModal from "../Shared_Components/RefundModal/RefundModal";

import {APIResponseContainer, OptimizedRefundException} from "research";

import { AbortableResponse } from "../../Common_Components/Components/Interceptor";

import { toast } from "react-toastify";

import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import CreditServicesGlobals from "global";
import { TransactionReducer } from "../../Common_Components/Utilities/TransactionReducer";
import { RefundModalHandlers, RefundTransaction } from "../Research/Refund.types";
import { FailureToast } from "../../Common_Components/Components/Toasts";
import {BaseRefundExceptionsTable} from "../../Common_Components/Table/Refunds/Exceptions/BaseRefundExceptionsTable";
import {OptimizedReducer} from "../../Common_Components/Utilities/OptimizedReducer";
import {
    BaseRefundExceptionsOptimizedTable
} from "../../Common_Components/Table/Refunds/Optimized/BaseRefundsExceptionsOptimizedTable";

enum TaskStatus {
    TODO = "todo",
    COMPLETED = "completed",
    ALL = "all"
}

interface RefundsMyTasksState {
    display_results: boolean;
    data_refund_modal: RefundTransaction;
    handler_refund_modal: RefundModalHandlers;
    handler_refund_id_modal: string;
}

function Refunds_My_Tasks_Optimized(_props: CreditServicesGlobals.PageProps<void>): JSX.Element {


    const [selected, setSelected] = React.useState(TaskStatus.ALL);

    const [results, resultsDespatch] = TransactionReducer<OptimizedRefundException>();

    const initial_state: RefundsMyTasksState = {
        display_results: false,

        data_refund_modal: null as RefundTransaction,
        handler_refund_modal: null as RefundModalHandlers,
        handler_refund_id_modal: ""
    };

    const [state, set_state] = React.useState(initial_state);

    function get_results(status = TaskStatus.ALL, page = 1): Promise<OptimizedRefundException[]> {
        let URI: string;

        if( IS_DEV_MODE === "true" ){
            URI = `${BASE_URI}/public/my-tasks-optimized.json`;
        }else{
            URI = `${BASE_URI}/api/refunds/archived/refund-mytasks?status=${status.toLocaleUpperCase()}`;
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



    React.useEffect(() => {
        get_results()
            .then((results) => {
                if (results) {

                    resultsDespatch({
                        type: "updateAll",
                        payload: results,
                    });

                    const modified_state = { ...state };
                    modified_state.display_results = true;
                    set_state(modified_state);
                }
            })
            .catch((error) => {
                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);

                console.error("Unable to get tasks:", error);
                FailureToast("Unable to get tasks.");
            });
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    function nav_select_handler(selected: TaskStatus): void {
        const modified_state = { ... state };
        modified_state.display_results = false;
        set_state(modified_state);
        setSelected(selected);

        switch (selected) {
            case "todo":
                set_state(modified_state);

                get_results(selected)
                    .then((results) => {

                        resultsDespatch({
                            type: "updateAll",
                            payload: results,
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

                        const modified_state = { ... state };
                        modified_state.display_results = true;
                        set_state(modified_state);

                        console.error("Unable to get tasks:", error);
                        toast.error(
                            <div className="toast-format">
                                <Icon name="ki-caution-circle"/> <span>Error!</span>
                                <div>Unable to get tasks.</div>
                            </div>
                            , {
                                autoClose: 5000
                            }
                        );
                    });
                break;
            case "completed":
                get_results(selected)
                    .then((results) => {

                        resultsDespatch({
                            type: "updateAll",
                            payload: results,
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

                        const modified_state = { ... state };
                        modified_state.display_results = true;
                        set_state(modified_state);

                        console.error("Unable to get tasks:", error);
                        FailureToast("Unable to get tasks.");
                    });

                break;
            case "all":
                get_results(selected)
                    .then((results) => {

                        resultsDespatch({
                            type: "updateAll",
                            payload: results,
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

                        const modified_state = { ... state };
                        modified_state.display_results = true;
                        set_state(modified_state);

                        console.error("Unable to get tasks:", error);
                        FailureToast("Unable to get tasks.");
                    });

                break;
        }
    }

    return (
        <>
            <ContentContainer>
                <Container fluid={true}>
                    <h2>My Tasks</h2>
                    {
                        state.display_results ?
                            <BaseRefundExceptionsOptimizedTable
                                optimizedRefunds={results.transactions}
                                showAssignedTo={false}
                            />
                            :
                            <div className="loader">Loading...</div>
                    }
                </Container>
            </ContentContainer>

            <RefundModal />
        </>
    );
}
export default Refunds_My_Tasks_Optimized;