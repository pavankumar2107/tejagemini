import * as React from "react";
import {useDispatch, useSelector} from "react-redux";
import {SiteState} from "../../Store/Store";
import {useState} from "react";
import {ModalAndQueryState} from "SearchState";
import {OptimizedTransaction, Refund, Transaction} from "research";
import {SiteConfig} from "../../Common_Components/SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../Common_Components/SiteConfig/SiteConfigProvider";
import {FormState} from "../../Refund_Portal/Shared_Components/Search/ResearchSearchReducer";
import {AbortableResponse} from "../../Common_Components/Components/Interceptor";
import {ResearchResponse} from "../../Refund_Portal/Research/Refund.types";
import {setSearchResults, updateTransaction} from "../../Store/OptimizedResearchReducer";
import {toast} from "react-toastify";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import Wrapper from "../../Common_Components/Shared_Page_Parts/Wrapper";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import {Container} from "react-bootstrap";
import {SearchPageType, SearchSwapButtons} from "../../Refund_Portal/Shared_Components/Search/SearchSwapButtons";
import {ResearchSearchForm} from "../../Refund_Portal/Shared_Components/Search/ResearchSearchForm";
import {BaseTransactionTable} from "../../Common_Components/Table/PrimaryResearchTables/BaseTransactionTable";
import RefundModal from "../../Refund_Portal/Shared_Components/RefundModal/RefundModal";
import {RefundModalFormState} from "../../Refund_Portal/Shared_Components/RefundModal/RefundModalFormReducer";
import {
    createReversalRequest
} from "../../Refund_Portal/Shared_Components/Utilities/SubmissionHandlers/RefundReversalSubmissionHandler";
import {
    createRefundRequest
} from "../../Refund_Portal/Shared_Components/RefundModal/RefundModalSubComponents/RefundModalUtilities";
import MisappliedPaymentsModal from "../Shared_Components/MisappliedPaymentsModal/MisappliedPaymentsModal";
import ValidationErrorModal from "../../Refund_Portal/Shared_Components/ValidationErrorModal/ValidationErrorModal";
import {ResearchOptimizedTable} from "../../Common_Components/Table/Optimized/ResearchOptimizedTable";
import {ReportGenerationStatus} from "../../enums/research";

function ResearchOptimized(): JSX.Element {
    const optimizedResearchState = useSelector((state: SiteState) => state.optimizedResearch);
    const refundModalData = useSelector((state: SiteState) => state.refundModalData);
    const dispatch = useDispatch();

    const [moreResultsAreAvailable, setMoreResultsAreAvailable] = useState(false);

    const initial_state: Omit<ModalAndQueryState, "refund_modal_readonly"|"data_refund_modal_refund_request_id"|"display_misapplied_payments_modal"|"data_misapplied_payments_modal"|"display_refund_modal"|"data_refund_modal"> = {
        display_validation_error_modal: false,
        display_reversal_modal: false,
        display_results: false,

        reversal_modal_readonly: false,

        search_query: "",

        data_reversal_modal: undefined as Transaction,
        data_reversal_modal_refund_request_id: "",
        data_reversal_modal_reversal_request_id: "",

        sort_field: "",
        sort_order: "",
    };

    const [state, set_state] = React.useState(initial_state);
    const [isSearching, setIsSearching] = useState(false);

    const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

    function exportTransactionResults(
        event: React.MouseEvent<HTMLButtonElement>
    ): void {
        const target = event.currentTarget;

        if (target instanceof HTMLButtonElement) {
            target.classList.add("in-progress");
        }

        function resolve(): void {
            target.classList.remove("in-progress");
        }

        let searchIdentifier: string = null;

        // start report generation
        fetch(`${BASE_URI}/api/transactions/v2/export/generate${state.search_query}`)
            .then((response: AbortableResponse) => {
                if (response.abort) {
                    // abort (we don't have to do anything because it will resolve a promise with value undefined)
                } else if (response.ok) {
                    return response.text(); //response.json();
                } else {
                    throw new Error("Non-200 Response Code");
                }
            })
            .then((data) => {
                console.debug("Awaiting generation for", data);
                if (!data) {
                    alert("Failed to begin report generation. Please report this.");
                    resolve();
                    return;
                } else {
                    searchIdentifier = data;

                    // poll for report generation
                    if (searchIdentifier != null) {
                        const pollingInterval = setInterval(() => {
                            fetch(
                                `${BASE_URI}/api/transactions/v2/export/status?searchIdentifier=${encodeURIComponent(
                                    searchIdentifier
                                )}`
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
                                .then((data: ReportGenerationStatus) => {
                                    console.log("Polling result", data);
                                    if (data == ReportGenerationStatus.COMPLETED) {
                                        window.location.href = `${BASE_URI}/api/transactions/export?searchIdentifier=${encodeURIComponent(
                                            searchIdentifier
                                        )}`;

                                        clearInterval(pollingInterval);
                                        resolve();
                                    }
                                })
                                .catch((error: Error) => {
                                    console.error(
                                        "Unable to poll transactions search results report generation:",
                                        error
                                    );
                                });
                        }, 500);
                    } else {
                        toast.error(
                            <div className="toast-format">
                                <Icon name="ki-caution-circle" /> <span>Error!</span>
                                <div>
                                    Unable to start transactions search results report generation.
                                </div>
                            </div>,
                            {
                                autoClose: 5000,
                            }
                        );

                        resolve();
                    }
                }
            })
            .catch((error: Error) => {
                console.error(
                    "Unable to start transactions search results report generation:",
                    error
                );

                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle" /> <span>Error!</span>
                        <div>
                            Unable to start transactions search results report generation.
                        </div>
                    </div>,
                    {
                        autoClose: 5000,
                    }
                );

                resolve();
                return;
            });
    }

    function do_search(formData?: FormState): void {
        if (!isSearching) {
            let search_query = "";

            if (formData) {
                if (formData.internal.allowed.value) {
                    const search_form = formData.data;

                    const searchFormValues = Object.entries(search_form).filter(
                        ([name]) => !["fromDate", "toDate"].includes(name)
                    );

                    const nonEmptyFields = searchFormValues.filter(
                        ([, data]) => data.value
                    );
                    const isQuickFieldSpecified = nonEmptyFields.some(([name]) =>
                        formData.internal.quickSearchFields.value.includes(
                            name as keyof FormState["data"]
                        )
                    );

                    /* EPS-10188: this is a short term fix for the date slowing down otherwise indexed queries,
                    this should be removed once EPS-8031 is implemented */
                    // get data from forms
                    let date_range_to = "";
                    let date_range_from = "";
                    if (!isQuickFieldSpecified) {
                        date_range_to = search_form.toDate.value
                            ? new Date(search_form.toDate.value)
                                .toISOString()
                                .replace(/T.*/, "")
                            : "";
                        date_range_from = search_form.fromDate.value
                            ? new Date(search_form.fromDate.value)
                                .toISOString()
                                .replace(/T.*/, "")
                            : "";
                    }

                    let sort_by;
                    let sort_direction = state.sort_order;

                    switch (state.sort_field) {
                        case "paymentTransaction.timestamp":
                            sort_by = "timestamp";
                            break;
                        case "paymentTransaction.amount":
                            sort_by = "amount";
                            break;
                        case "paymentTransaction.status":
                            sort_by = "status";
                            break;
                        default:
                            sort_by = "processedTimestamp";
                            sort_direction = "DESC";
                    }

                    if(Object.keys(search_form.div_id.value).length != 0){
                        const validDivs = [...siteConfig.general.restrictedDivisionIds, ...siteConfig.general.activeDivisionIds];
                        if(!validDivs.includes(search_form.div_id.value)){
                            alert("This division is not a part of the selected organization");
                            return;
                        }
                    }

                    const div_id_encoded = encodeURIComponent(search_form.div_id.value.trim());
                    const ban_encoded = encodeURIComponent(search_form.ban.value.trim());
                    const date_range_to_encoded = encodeURIComponent(date_range_to);
                    const date_range_from_encoded = encodeURIComponent(date_range_from);
                    const amount_encoded = encodeURIComponent(search_form.amount.value.trim());
                    const transaction_type_encoded = encodeURIComponent(
                        search_form.search_query_transaction_type.value.trim().toUpperCase()
                    );
                    const amount_comparison_encoded = encodeURIComponent(
                        search_form.search_query_payment_amount_comparator.value.trim()
                    );
                    const amount_to_encoded = encodeURIComponent(
                        search_form.amount_to.value.trim()
                    );
                    const last4_encoded = encodeURIComponent(search_form.last4.value.trim());
                    const cc_first6_encoded = encodeURIComponent(
                        search_form.cc_first6.value.trim()
                    );
                    const payment_method_type_encoded = encodeURIComponent(
                        search_form.search_query_payment_type.value.trim().toUpperCase()
                    );
                    const provider_ref_trans_id_encoded = encodeURIComponent(
                        search_form.providerRefTransId.value.trim()
                    );
                    const sps_trans_id_encoded = encodeURIComponent(
                        search_form.spsTransId.value.trim()
                    );
                    const refund_trans_id_encoded = encodeURIComponent(
                        search_form.refundTransactionId.value.trim()
                    );
                    const sort_by_encoded = encodeURIComponent(sort_by);
                    const sort_direction_encoded = encodeURIComponent(sort_direction);
                    const status = encodeURIComponent("COMPLETE");

                    search_query +=
                        "?div_id=" +
                        div_id_encoded +
                        "&ban=" +
                        ban_encoded +
                        "&provider_ref_trans_id=" +
                        provider_ref_trans_id_encoded +
                        "&sps_trans_id=" +
                        sps_trans_id_encoded +
                        "&refund_trans_id=" +
                        refund_trans_id_encoded +
                        "&date_range_to=" +
                        date_range_to_encoded +
                        "&date_range_from=" +
                        date_range_from_encoded +
                        "&amount=" +
                        amount_encoded +
                        "&amount_comparison=" +
                        amount_comparison_encoded +
                        "&amount_to=" +
                        amount_to_encoded +
                        "&transaction_type=" +
                        transaction_type_encoded +
                        "&status=" +
                        status;

                    switch (search_form.search_query_payment_type.value.toUpperCase()) {
                        case "CC":
                            search_query +=
                                "&last4=" + last4_encoded + "&cc_first6=" + cc_first6_encoded;
                            break;
                        case "EFT":
                            search_query += "&last4=" + last4_encoded;
                            break;
                        case "ALL":
                            search_query += "&last4=" + last4_encoded;
                            break;
                        default:
                            console.log("Error: Unknown payment type.");
                            break;
                    }

                    search_query +=
                        "&payment_method_type=" +
                        payment_method_type_encoded +
                        "&sort_by=" +
                        sort_by_encoded +
                        "&sort_direction=" +
                        sort_direction_encoded;
                }
            } else if (state.search_query) {
                search_query = state.search_query;
            }

            if (search_query) {
                const search_path =
                    BASE_URI +
                    (IS_DEV_MODE === "true"
                        ? "/public/refunds-research-optimized.json"
                        : "/api/transactions/v2");

                setIsSearching(true);
                set_state({ ...state, display_results: false });
                document.getElementById("search-results-area").classList.add("show");

                fetch(search_path + search_query)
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
                            modified_state.display_results = true;
                            modified_state.search_query = search_query;
                            const transactions: OptimizedTransaction[] = data.records;
                            const moreRecordsAreAvailable: boolean = data.moreRecordsAreAvailable;


                            if( moreRecordsAreAvailable ){
                                setMoreResultsAreAvailable(true);
                            }else{
                                setMoreResultsAreAvailable(false);
                            }

                            dispatch(setSearchResults(transactions ?? []));

                            set_state(modified_state);

                        }
                    })
                    .catch((error) => {
                        console.error("Unable to get Transactions", error);

                        toast.error(
                            <div className="toast-format">
                                <Icon name="ki-caution-circle" /> <span>Error!</span>
                                <div>Unable to get transactions due to a server error.</div>
                            </div>,
                            {
                                autoClose: 4000,
                            }
                        );

                        set_state({ ...state, display_results: true });

                        dispatch(setSearchResults([]));
                    })
                    .finally(() => setIsSearching(false));
            }
        }
    }

    const well = {
        backgroundColor: "whitesmoke",
        padding: "25px",
        width: "100%",
        borderRadius: "10px",
    };


    return (
        <div id="page_container">
            <Wrapper>
                <ContentContainer>
                    <div>
                        <Container fluid={true}>
                            <h2>
                                Search for transactions -&nbsp;
                                <SearchSwapButtons page={SearchPageType.SEARCH_OPTIMIZED} />
                            </h2>

                            <hr />

                            <ResearchSearchForm
                                page={SearchPageType.RECENT}
                                onSubmit={do_search}
                                optimized={true}
                            />
                        </Container>
                    </div>

                    <div id="more-results-available-notification" style={well} className={"mt-3" + (moreResultsAreAvailable ? "" : " d-none")}>
                        <p className="text-center font-weight-bold h4">Your search returned more than the allowed {optimizedResearchState.transactions.length} results.  To view the additional results, please refine your search.</p>
                    </div>

                    <div id="search-results-area" style={well} className="mt-3">
                        {state.display_results == true ? (
                            optimizedResearchState.transactions.length > 0 ? (
                                <>
                                    <button
                                        className="btn btn-secondary mb-2"
                                        onClick={exportTransactionResults}
                                    >
                                        Export
                                    </button>

                                    <ResearchOptimizedTable
                                        readonly={false}
                                        transactions={optimizedResearchState.transactions}
                                        failedPending={false}
                                    />
                                </>
                            ) : (
                                <em>No results found.</em>
                            )
                        ) : (
                            <div className="loader"></div>
                        )}
                    </div>
                </ContentContainer>

                <RefundModal
                    submitHandler={
                        async (e: React.MouseEvent<HTMLButtonElement>, refundModalState: RefundModalFormState, transaction: Transaction, refund: Refund): Promise<boolean> => {
                            let hide = false;
                            let updatedTransaction: Transaction;

                            if( refundModalData.reversal ){
                                updatedTransaction = await createReversalRequest(e, refundModalState, transaction, refund);
                            }else{
                                updatedTransaction = await createRefundRequest(e, refundModalState, transaction, refund);
                            }

                            if( updatedTransaction ){
                                hide = true;

                            }

                            return hide;
                        }
                    }
                />

                <MisappliedPaymentsModal />

                <ValidationErrorModal />
            </Wrapper>
        </div>
    );
}

export default ResearchOptimized;