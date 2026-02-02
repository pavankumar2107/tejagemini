import * as React from "react";
import {useEffect} from "react";
import {ArchivedTransaction} from "research";
import {SiteConfig} from "../../SiteConfig/SiteConfigHandler";
import {SearchPageType} from "../../../Refund_Portal/Shared_Components/Search/SearchSwapButtons";
import {AbortableResponse} from "../../Components/Interceptor";
import {toast} from "react-toastify";
import Icon from "../../Shared_Page_Parts/Icon";
import {ConvertTransaction} from "../../Utilities/TransactionExpandedInfo";
import {TransactionStatus} from "../../../enums/research";

interface OptimizedConvertTransactionProps {
    spsTransId?: string;
    siteConfig?: SiteConfig;
    isArchive?: boolean;
    chargebackSequenceNumber?: string;
    hasPaymentExceptionRetrievalErrors?: boolean;
    retrievalErrors?: Error[];
    canReverseRefund?: boolean;
    searchPageType?: SearchPageType;
    transactionStatus?: TransactionStatus;
}

export function OptimizedConvertTransaction(props: OptimizedConvertTransactionProps): JSX.Element {
    const[transaction, setTransaction] = React.useState<ArchivedTransaction>(null);
    const[isLoading, setIsLoading] = React.useState(true);


    function do_search(transId: string): void {
        setIsLoading(true);
        let path =
            BASE_URI +
            (IS_DEV_MODE === "true"
                ? "/public/archived-transaction-by-trans-id.json"
                : `/api/transactions/v2/${transId}`);
        if(props.transactionStatus !== undefined && props.transactionStatus !== TransactionStatus.COMPLETE) {
            path += `?status=COMPLETE&invert_status=true`;
        }
        else {
            path += `?status=COMPLETE&invert_status=false`;
        }


        fetch(path)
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
                    const transaction: ArchivedTransaction = data;
                    if(transaction){
                        setTransaction(transaction)
                        setIsLoading(false)
                        console.debug("Transaction Details: ", transaction)
                    }
                    else {
                        throw new Error(`Unable to get Transaction Details: ${transId}`)
                    }
                }
            })
            .catch((error) => {
                console.error("Unable to open Refund Modal", error);

                toast.error(
                    <div className="toast-format">
                        <Icon name="ki-caution-circle" /> <span>Error!</span>
                        <div>Unable to open Refund Modal due to a server error.</div>
                    </div>,
                    {
                        autoClose: 4000,
                    }
                );

            })
    }

    useEffect(() => {
        if (props.spsTransId) {
            do_search(props.spsTransId);
        }
    }, []);



    return (
        isLoading ? <p>Loading...</p> : <ConvertTransaction row={transaction} canReverseRefund={props.canReverseRefund} siteConfig={props.siteConfig} />
    )

}