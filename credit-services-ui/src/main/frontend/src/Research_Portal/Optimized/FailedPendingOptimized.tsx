/* eslint-disable @typescript-eslint/no-explicit-any */
import * as React from "react";
import {useEffect, useState} from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import "../Archived/Archived_Research.scss";

import "react-day-picker/lib/style.css";

import {toast} from "react-toastify";

import {PaymentExceptionsStatus, ReportGenerationStatus} from "../../enums/research";
import {ArchivedTransaction, OptimizedTransaction, Refund} from "research";
import CreditServicesGlobals from "../../interfaces/global";


import Wrapper from "../../Common_Components/Shared_Page_Parts/Wrapper";
import {AbortableResponse} from "../../Common_Components/Components/Interceptor";
import {TransactionReducer} from "../../Common_Components/Utilities/TransactionReducer";
import {ResearchSearchForm} from "../../Refund_Portal/Shared_Components/Search/ResearchSearchForm";
import {SearchPageType, SearchSwapButtons,} from "../../Refund_Portal/Shared_Components/Search/SearchSwapButtons";
import {useLocation} from "react-router-dom";
import {ModalAndQueryState} from "SearchState";
import {FormState} from "../../Refund_Portal/Shared_Components/Search/ResearchSearchReducer";
import {Container} from "react-bootstrap";
import RefundModal from "../../Refund_Portal/Shared_Components/RefundModal/RefundModal";
import {SiteConfig} from "../../Common_Components/SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../../Common_Components/SiteConfig/SiteConfigProvider";
import {ResearchOptimizedTable} from "../../Common_Components/Table/Optimized/ResearchOptimizedTable";


function FailedPendingOptimized(
    _props: CreditServicesGlobals.PageProps<void>
): JSX.Element {
    const location = useLocation();

    const [moreResultsAreAvailable, setMoreResultsAreAvailable] = useState(false);

    const [searchPage, setSearchPage] = useState<SearchPageType>();

    useEffect(() => {
        if (/incomplete$/.test(location.pathname)) {
            setSearchPage(SearchPageType.FAILED_PENDING);
        }
        else if(/incomplete-optimized$/.test(location.pathname)) {
            setSearchPage(SearchPageType.FAILED_PENDING);
        }
        else {
            setSearchPage(SearchPageType.ARCHIVE);
        }
    }, [location.pathname]);

    const initial_state: ModalAndQueryState = {
        display_validation_error_modal: false,
        display_refund_modal: false,
        display_reversal_modal: false,
        display_misapplied_payments_modal: false,
        display_results: false,

        refund_modal_readonly: false,
        reversal_modal_readonly: false,

        search_query: "",

        data_refund_modal: undefined as ArchivedTransaction,
        data_refund_modal_refund_request_id: "",

        data_reversal_modal: undefined as ArchivedTransaction,
        data_reversal_modal_refund_request_id: "",
        data_reversal_modal_reversal_request_id: "",

        data_misapplied_payments_modal: undefined as ArchivedTransaction,

        sort_field: "",
        sort_order: "",
    };

    const [state, set_state] = React.useState(initial_state);
    const [results, resultsDespatch] = TransactionReducer<OptimizedTransaction>();
    const [isSearching, setIsSearching] = useState(false);
    const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
    const validDivs = [...siteConfig.general.activeDivisionIds, ...siteConfig.general.restrictedDivisionIds];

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
        fetch(
            `${BASE_URI}/api/transactions/archived/export/generate${state.search_query}`
        )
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
                                `${BASE_URI}/api/transactions/archived/export/status?searchIdentifier=${encodeURIComponent(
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
                                        window.location.href = `${BASE_URI}/api/transactions/archived/export?searchIdentifier=${encodeURIComponent(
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

    function do_search(formData?: FormState, page = 1): void {
        if (!isSearching) {
            let search_query = "";

            if (formData) {
                if (formData.internal.allowed.value) {
                    const search_form = formData.data;

                    /* EPS-10188: this is a short term fix for the date slowing down otherwise indexed queries,
                    this should be removed once EPS-8031 is implemented */
                    // get data from forms
                    let date_range_to = "";
                    let date_range_from = "";
                    date_range_to = search_form.toDate.value
                        ? new Date(search_form.toDate.value.trim())
                            .toISOString()
                            .replace(/T.*/, "")
                        : "";
                    date_range_from = search_form.fromDate.value
                        ? new Date(search_form.fromDate.value)
                            .toISOString()
                            .replace(/T.*/, "")
                        : "";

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
                            sort_by = "receiptTimestamp";
                            sort_direction = "DESC";
                    }

                    if(Object.keys(search_form.div_id.value).length != 0){
                        if(!validDivs.includes(search_form.div_id.value)){
                            alert("This division is not a part of the selected organization");
                            return;
                        }
                    }
                    const div_id_encoded = encodeURIComponent(search_form.div_id.value.trim());
                    const ban_encoded = encodeURIComponent(search_form.ban.value.trim());
                    const date_range_to_encoded = encodeURIComponent(date_range_to.trim());
                    const date_range_from_encoded = encodeURIComponent(date_range_from.trim());
                    const amount_encoded = encodeURIComponent(search_form.amount.value.trim());
                    const amount_comparison_encoded = encodeURIComponent(
                        search_form.search_query_payment_amount_comparator.value.trim()
                    );
                    const amount_to_encoded = encodeURIComponent(
                        search_form.amount_to.value.trim()
                    );
                    const last4_encoded = encodeURIComponent(search_form.last4.value);
                    const cc_first6_encoded = encodeURIComponent(
                        search_form.cc_first6.value.trim()
                    );
                    const payment_method_type_encoded = encodeURIComponent(
                        search_form.search_query_payment_type.value.trim().toUpperCase()
                    );

                    const transaction_type_encoded = encodeURIComponent(
                        search_form.search_query_transaction_type.value.trim().toUpperCase()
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
                        transaction_type_encoded;

                    if (searchPage === SearchPageType.FAILED_PENDING) {
                        const searchQueryStatuses = formData.internal.search_query_statuses
                            .value
                            ? formData.internal.search_query_statuses.value.split(",")
                            : [];
                         if(searchQueryStatuses?.length) {
                            const statuses = [];
                            if (searchQueryStatuses.includes("PENDING")) {
                                statuses.push(
                                    "PENDING",
                                    "AUTHORIZED",
                                    "PENDING_CHILDREN",
                                    "SUBMITTED",
                                    "SUBMITTING",
                                    "PROVIDER"
                                );
                            }
                            if (searchQueryStatuses.includes("FAILED")) {
                                statuses.push("COMPLETE_ERROR");
                            }
                            if (searchQueryStatuses.includes("CANCELLED")) {
                                statuses.push("CANCELLED");
                            }
                            search_query += "&status=" + statuses.join("&status=");
                        }
                    } else {
                        search_query += "&status=COMPLETE";
                    }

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
                        ? "/public/research-archive.json"
                        : "/api/transactions/v2");

                set_state({ ...state, display_results: false });
                document.getElementById("search-results-area").classList.add("show");

                fetch(search_path + search_query + "&page=" + page)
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
                            setMoreResultsAreAvailable(moreRecordsAreAvailable);

                            set_state(modified_state);

                            resultsDespatch({
                                type: "updateAll",
                                payload: transactions
                            });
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

                        const modified_state = { ...state };
                        modified_state.display_results = true;
                        set_state(modified_state);

                        resultsDespatch({
                            type: "updateAll",
                            payload: [],
                            pagination: null,
                        });
                    })
                    .finally(() => setIsSearching(false));
            }
        }
    }

    function onSortChange(field: string, order: string): void {
        console.debug("SORT CHANGED");

        const modified_state = { ...state };
        modified_state.sort_field = field;
        modified_state.sort_order = order;
        set_state(modified_state);
    }

    function onPageChange(page: number): void {
        do_search(null as never, page);
    }

    const well = {
        backgroundColor: "whitesmoke",
        padding: "25px",
        width: "100%",
        borderRadius: "10px",
    };

    function display_if_pending_refund(transaction: ArchivedTransaction): boolean {
        if (Object.keys(transaction.refunds).length > 0) {
            for (const key in Object.keys(transaction.refunds)) {
                const index = Object.keys(transaction.refunds)[key];

                const current_refund: Refund = transaction.refunds[index];

                if (current_refund.status === PaymentExceptionsStatus.PENDING) {
                    return true;
                }
            }
        }
        return false;
    }

    function launch_refund_modal(
        e: React.MouseEvent,
        transaction: ArchivedTransaction,
        readOnly?: boolean,
        refund_request_id = ""
    ): void {
        const modified_state = { ...state };
        modified_state.display_refund_modal = true;
        modified_state.data_refund_modal = transaction;
        modified_state.data_refund_modal_refund_request_id = refund_request_id;

        if (readOnly) {
            modified_state.refund_modal_readonly = readOnly;
        } else {
            modified_state.refund_modal_readonly = false;
        }


        set_state(modified_state); // trigger the modal
    }

    function display_if_not_pending_refund(transaction: ArchivedTransaction): boolean {
        return !display_if_pending_refund(transaction);
    }
    return (
        <div id="page_container">
            <Wrapper>
                <ContentContainer>
                    <div>
                        <Container fluid={true}>
                            <h2>
                                Search for{" "}
                                <span className="font-weight-bold">
									{searchPage === SearchPageType.ARCHIVE
                                        ? "archived"
                                        : "pending & failed"}{" "}
								</span>
                                transactions -&nbsp;
                                <SearchSwapButtons page={SearchPageType.FAILED_PENDING_OPTIMIZED} />
                            </h2>

                            <hr />

                            <ResearchSearchForm page={searchPage} onSubmit={do_search} optimized={false}/>
                        </Container>
                    </div>

                    <div id="more-results-available-notification" style={well} className={"mt-3" + (moreResultsAreAvailable ? "" : " d-none")}>
                        <p className="text-center font-weight-bold h4">Your search returned more than the allowed {results.transactions.length} results.  To view the additional results, please refine your search.</p>
                    </div>

                    <div id="search-results-area" style={well} className="mt-3">
                        {state.display_results == true ? (
                            results.transactions.length > 0 ? (
                                <>
                                    <button
                                        className="btn btn-secondary"
                                        onClick={exportTransactionResults}
                                    >
                                        Export
                                    </button>
                                    <ResearchOptimizedTable
                                        transactions={results.transactions}
                                        readonly={true}
                                        failedPending={true}
                                    />
                                </>
                            ) : (
                                <em>No results found.</em>
                            )
                        ) : (
                            <div className="loader">Loading...</div>
                        )}
                    </div>
                </ContentContainer>



                <RefundModal />
            </Wrapper>
        </div>
    );
}

export default FailedPendingOptimized;
