/* eslint-disable @typescript-eslint/no-empty-function */
import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import "./RelatedPayments.scss";

import { Container } from "react-bootstrap";

// util
import CreditServicesGlobals from "../../interfaces/global";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../Common_Components/Components/Interceptor";

import {APIResponsePagination, OptimizedTransaction, Transaction} from "research";
import Wrapper from "../../Common_Components/Shared_Page_Parts/Wrapper";
import {ResearchOptimizedTable} from "../../Common_Components/Table/Optimized/ResearchOptimizedTable";

export interface RestrictionsResearchState {
    display_results: boolean;

    sort_field: string;
    sort_order: string;

    results: {
        transactions: OptimizedTransaction[];
        pagination: APIResponsePagination;
    };
}

interface Params {
    transId: string;
}

function RelatedPaymentsOptimized(props: CreditServicesGlobals.PageProps<Params>): React.ReactElement {
    const transId = props.computedMatch.params.transId;

    const initial_state: RestrictionsResearchState = {
        display_results: false,

        sort_field: "",
        sort_order: "",

        results: {
            transactions: [] as OptimizedTransaction[],
            pagination: null
        }
    };

    const [state, set_state] = React.useState(initial_state);

    function do_search(ban: string): void {
        const modified_state = { ...state };
        modified_state.display_results = false;
        set_state(modified_state);

        document.getElementById("search-results-area").classList.add("show");

        let search_query = "";
        let search_path = "";
        if (IS_DEV_MODE === "true") {
            search_path = BASE_URI + "/public/related-payments.json";
        } else {
            search_path = BASE_URI + "/api/transactions/v2/related-payments";
        }

        search_query = "?spsTransId=" + ban;

        fetch(
            search_path + search_query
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
                if (data) {
                    const modified_state = { ...state };
                    const {body, ...pagination} = data;
                    modified_state.results.transactions = body;
                    modified_state.results.pagination = pagination;
                    modified_state.display_results = true;
                    set_state(modified_state);
                }
            })
            .catch((error) => {
                const modified_state = { ...state };
                modified_state.display_results = true;
                set_state(modified_state);

                console.error("Unable to get related payments:", error);

                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle"/> <span>Error!</span>
                        <div>Unable to get related payments.</div>
                    </div>
                    , {
                        autoClose: 5000
                    }
                );
            });
    }

    React.useEffect(() => {
        do_search(transId);
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    return (
        <Wrapper>
            <ContentContainer>

                <div>
                    <Container fluid={true}>
                        <h2>Related Payments</h2>
                        <hr />

                        <div className="account-prop-info"><strong>Trans ID: </strong><pre className="mb-0">{transId}</pre></div>


                        <div id="search-results-area" className="mt-3">
                            {
                                state.display_results == true ?
                                    (state.results.transactions.length > 0 ?
                                        <>
                                            <ResearchOptimizedTable transactions={state.results.transactions} readonly={true} failedPending={true} />
                                        </>
                                        : <em>No results found.</em>)
                                    : <div className="loader">Loading...</div>
                            }
                        </div>
                    </Container>
                </div>

            </ContentContainer>
        </Wrapper>
    );
}
export default RelatedPaymentsOptimized;