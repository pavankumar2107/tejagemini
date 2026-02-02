import * as React from "react";
import { BlacklistedPaymentMethodType, BlacklistStatus } from "../../../../enums/research";
import { toast } from "react-toastify";
import { AbortableResponse } from "../../../Components/Interceptor";
import { APIResponseStatus, BlacklistedCreditCard, BlacklistedEFT, BlacklistedPaymentMethod } from "../../../../interfaces/research";
import { CopyableText } from "../../../Utilities/CopyableText";
import { Button } from "react-bootstrap";
import Icon from "../../../Shared_Page_Parts/Icon";
import CreditServicesGlobals from "global";
import { useAuthDataContext } from "../../../Authentication/AuthDataProvider";
import { BlacklistPaymentMethodTableData } from "./BlacklistPaymentMethodToTableMapping";



function do_disable(id: number, blacklist_type: BlacklistedPaymentMethodType): void {

  // determine which endpoint to hit
  let uri: string;
  if (blacklist_type == BlacklistedPaymentMethodType.CC) {
    uri = "credit-card";
  } else {
    uri = "eft";
  }
  uri += "/" + String(id);
  fetch(`${BASE_URI}/api/blacklist/${uri}`, {
    method: "DELETE",
    headers: {
      "Content-Type": "application/json"
    }
  })
    .then((response: AbortableResponse) => {
      if (response.abort) {
        // abort (we don't have to do anything because it will resolve a promise with value undefined)
      } else if (response.ok) {
        return response.json();
      } else {
        throw new Error("Non-200 Response Code");
      }
    })
    .then((data: APIResponseStatus) => {
      if (data) {
        if (!data.success) {
          toast.error(
            <div className="toast-format">
              <Icon name="ki-caution-circle" /> <span>Error!</span>
              <div>Unable to submit blacklisted payment method: {data.errorMessage}.</div>
            </div>
            , {
              autoClose: 10000
            }
          );
        } else {
          toast.success(
            <div className="toast-format">
              <Icon name="ki-checkmark" /> <span>Success!</span>
              <div>Blacklisted Payment Method disabled.</div>
            </div>
            , {
              autoClose: 3000
            }
          );
        }
      }
    })
    .catch((error) => {
      toast.error(
        <div className="toast-format">
          <Icon name="ki-caution-circle" /> <span>Error!</span>
          <div>Unable to disable blacklisted payment method: {error.toString()}.</div>
        </div>
        , {
          autoClose: 10000
        }
      );
    });
}

function show_disable_button(): boolean {
  const { auth_data } = useAuthDataContext();
  const auth: CreditServicesGlobals.User = auth_data.get_user;
  return auth.permissions.includes("credit-services.blacklist.disable");
}

export function BlacklistResearchExpandedInfo({
  blacklist_payment_method,
  blacklist_type
}: { blacklist_payment_method: BlacklistPaymentMethodTableData, blacklist_type: BlacklistedPaymentMethodType }): JSX.Element {

  const pm_info: JSX.Element[] = [];

  if (blacklist_type == BlacklistedPaymentMethodType.CC) {
    const cc = blacklist_payment_method as BlacklistedCreditCard;
    pm_info.push(
      <tr key={`cc-info-${blacklist_payment_method.id}`} className="cc-info-row">
        <td>Credit Card</td>
        <td><CopyableText displayIcon={true} text={cc.token} /></td>
      </tr>
    );
  } else {
    const eft = blacklist_payment_method as BlacklistedEFT;
    pm_info.push(
      <tr key={`eft-info-${blacklist_payment_method.id}`} className="eft-info-row">
        <td>EFT</td>
        <td>{eft.accountNumber}</td>
        <td>{eft.routingNumber}</td>
        <td>{eft.returnReasonCode}</td>
      </tr>
    );
  }

  const disable_info: JSX.Element[] = [];
  // save the current id for disabling later
  if (blacklist_payment_method.blacklistStatus == BlacklistStatus.ACTIVE && show_disable_button()) {
    disable_info.push(
      <tr key={`disable-info-${blacklist_payment_method.id}`} className="disable-info-row">
        <td><Button variant="primary" onClick={() => do_disable(blacklist_payment_method.id, blacklist_type)}>Disable</Button></td>
      </tr>
    );
  }

  return (
    <div>
      <table className="expanded-table">
        <thead>
          {blacklist_type == BlacklistedPaymentMethodType.CC ?
            <tr>
              <td>Type</td>
              <td>Token</td>
            </tr>
            :
            <tr>
              <td>Type</td>
              <td>Account Number</td>
              <td>Routing Number</td>
              <td>Reason Code</td>
            </tr>
          }
        </thead>
        <tbody>
          {pm_info}
          {disable_info}
        </tbody>
      </table>
    </div>
  );
};
