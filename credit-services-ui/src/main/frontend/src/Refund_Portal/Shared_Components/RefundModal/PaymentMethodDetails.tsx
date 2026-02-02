import * as React from "react";
import { CreditCard, ElectronicFundsTransfer } from "research";
import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import { CreditCardExpiry } from "../../../classes/common";
import { PaymentDepositType, PaymentMethod } from "../../../enums/research";
import { useSelector } from "react-redux";
import { SiteState } from "../../../Store/Store";

export function PaymentMethodDetails(): JSX.Element {
	const refundModalState = useSelector((state: SiteState) => state.refundModalData);

	return <>
		<h4 className="mt-2">Payment Method</h4>

		<div className="well side-by-side-with-bg">
			{
				((): JSX.Element => {
					if (refundModalState.transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.CC) {
						const payment_info: CreditCard = refundModalState.transaction.paymentTransaction.payment.paymentMethodInfo as CreditCard;

						return (

							<>
								<div className="payment-method-td ">
									<span><Icon name="ki-credit-card" colour="#353131" /></span>
									<span>Credit Card</span>
								</div>

								<hr />

								<div className="cc-auth-flex-container">
									<div className="mr-2">
										<div className="modal-payment-method-info-cc-auth">
											<span><strong>Payer Name:</strong></span>
											<p
												className="cc-auth-payername">{payment_info.cardName?.remove_sensitive_cc_info(payment_info)}</p>
											<div className="payment-method-info cc-auth">
												<strong>{payment_info.cardType}</strong> ending
												in <strong>{payment_info.cardLastFour}</strong>
												{payment_info.cardExpDate != null && <>, expires <strong>{new CreditCardExpiry(payment_info.cardExpDate).format_expiry()}</strong></>}
											</div>
										</div>

										{
											refundModalState.transaction.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT ?
												<div className="cc-auth-info mt-1">
													<div>
														<span>Auth code:</span>
														<pre className="mb-0">{payment_info.cardAuth.authCode}</pre>
													</div>
													<div>
														<span>Auth token:</span>
														<pre className="mb-0">{payment_info.cardAuth.authToken}</pre>
													</div>
												</div>
												:
												""
										}
									</div>

									{
										refundModalState.transaction.paymentTransaction.payment.paymentDepositType == PaymentDepositType.DEPOSIT ?

											<div className="cc-auth-info mt-0">
												<div>
													<span>TX:</span>
													<pre className="mb-0">{payment_info.cardAuth.responseCode}</pre>
												</div>
												<div>
													<span>AVS:</span>
													<pre
														className="mb-0">{payment_info.cardAuth.AVSResponseCode ?? "".remove_underscores()}</pre>
												</div>
												<div>
													<span>CVV:</span>
													<pre
														className="mb-0">{payment_info.cardAuth.CVVResponseCode ?? "".remove_underscores()}</pre>
												</div>
											</div>
											:
											""
									}
								</div>
							</>
						);
					} else if (refundModalState.transaction.paymentTransaction.payment.paymentMethodIdentifier == PaymentMethod.EFT) {
						const payment_info: ElectronicFundsTransfer = refundModalState.transaction.paymentTransaction.payment.paymentMethodInfo as ElectronicFundsTransfer;
						return (
							<>
								<div className="payment-method-td ">
									<span><Icon name="ki-bank" colour="#353131" /></span> <span>Electronic Funds Transfer</span>
								</div>

								<hr />
								<div className="eft-validate-flex-container">
									<div className="eft-validate-info mt-0">
										<div>
											<span>Payer Name:</span>
											<pre className="mb-0">{payment_info.accountName}</pre>
										</div>
										<div>
											<span>Account #:</span>
											<pre className="mb-0">{payment_info.maskedAccountNumber}</pre>
										</div>
										<div>
											<span>Routing #:</span>
											<pre className="mb-0">{payment_info.routingNumber}</pre>
										</div>
										<div>
											<span>Response Code:</span>
											<pre className="mb-0">{payment_info.responseCode}</pre>
										</div>
									</div>
								</div>
							</>
						);
					}
				})()
			}
		</div>
	</>;
}