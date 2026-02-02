import * as React from "react";
import { Route } from "react-router-dom";

import { ErrorBoundary, FallbackProps } from "react-error-boundary";
import { toast } from "react-toastify";

import { Alert } from "react-bootstrap";
import Icon from "./Icon";

import Wrapper from "./Wrapper";
import Sidebar from "./Sidebar";

import Refunds_My_Tasks from "../../Refund_Portal/Refunds_My_Tasks";
import Refunds_Pending_Approvals from "../../Refund_Portal/Refunds_Pending_Approvals";
import Refunds_Exceptions from "../../Refund_Portal/Refunds_Exceptions";
import Refunds_Configuration from "../../Refund_Portal/Refunds_Configuration";

import Chargebacks_Research from "../../Chargeback_Portal/Research/Chargebacks_Research";
import Chargebacks_Inquiries from "../../Chargeback_Portal/Inquiries/Chargebacks_Inquiries";
import Chargebacks_Processing from "../../Chargeback_Portal/Processing/Chargebacks_Processing";
import Chargebacks_ManualEntry from "../../Chargeback_Portal/ManualEntry/Chargebacks_ManualEntry";
import Chargebacks_Upload from "../../Chargeback_Portal/Upload/Chargebacks_Upload";
import Chargebacks_UploadHistory from "../../Chargeback_Portal/UploadHistory/Chargebacks_UploadHistory";

import Returns_Research from "../../Returns_Portal/Research/Returns_Research";
import Returns_Exceptions from "../../Returns_Portal/Exceptions/Returns_Exceptions";
import Returns_ManualEntry from "../../Returns_Portal/ManualEntry/Returns_ManualEntry";
import Returns_Upload from "../../Returns_Portal/Upload/Returns_Upload";
import Returns_UploadHistory from "../../Returns_Portal/UploadHistory/Returns_UploadHistory";

import Restrictions_Research from "../../Restrictions_Portal/Research/Restrictions_Research";
import Restrictions_Account from "../../Restrictions_Portal/Account/Restrictions_Account";
import Restrictions_Add from "../../Restrictions_Portal/Add/Restrictions_Add";

import Blacklist_Add from "../../Blacklist_Portal/Add/Blacklist_Add";
import Blacklist_Research from "../../Blacklist_Portal/Research/Blacklist_Research";
import Blacklist_Upload from "../../Blacklist_Portal/Upload/Blacklist_Upload";
import Blacklist_UploadHistory from "../../Blacklist_Portal/UploadHistory/Blacklist_UploadHistory";

import RelatedPayments from "../../Research_Portal/RelatedPayments/RelatedPayments";
import Misapplied_Payments_Pending_Approvals from "../../Misapplied_Payments_Portal/Misapplied_Payments_Pending_Approvals";
import Misapplied_Payments_My_Tasks from "../../Misapplied_Payments_Portal/Misapplied_Payments_My_Tasks";
import Misapplied_Payments_My_Tasks_Optimized from "../../Misapplied_Payments_Portal/Misapplied_Payments_My_Tasks_Optimized";

import Properties from "../../properties/properties";
import { RoutedComponentProps } from "../Navigation/Router";
import Refunds_Upload from "../../Refund_Portal/Upload/Refunds_Upload";
import Refunds_UploadHistory from "../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
import ArchivedRelatedPayments from "../../Research_Portal/RelatedPayments/ArchivedRelatedPayments";
import Misapplied_Payments_Pending_Approvals_Optimized from "../../Misapplied_Payments_Portal/Misapplied_Payments_Pending_Approvals_Optimized";
import RelatedPaymentsOptimized from "../../Research_Portal/RelatedPayments/RelatedPaymentsOptimized";
import Refunds_My_Tasks_Optimized from "../../Refund_Portal/Opimized/Refunds_My_Tasks_Optimized";
import Refunds_Exceptions_Optimized from "../../Refund_Portal/Opimized/Refunds_Exceptions_Optimized";
import Refunds_Pending_Approvals_Optimized from "../../Refund_Portal/Opimized/Refunds_Pending_Approvals_Optimized";
import { SiteConfig } from "../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../Common_Components/SiteConfig/SiteConfigProvider";

function PageErrorHandler(error: Error, componentStack: string): void {
	console.error("PageErrorHandler:", error, componentStack);
	toast.error(
		<div className="toast-format">
			<Icon name="ki-caution-circle"/> <span>Error!</span>
			<div>Unable to complete task due to uncaught error: {error.message}.</div>
		</div>
		, {
			autoClose: 10000
		}
	);
}

function PageErrorFallbackComponent({error, componentStack, resetErrorBoundary}: FallbackProps): React.ReactElement {
	return (
		<Alert variant="danger" className="m-4">
			<Alert.Heading>An unhandled error occurred.</Alert.Heading>
			<p>
				An unexpected error happened, which was not caught or handled by the application. This is not supposed to occur, please report it and include the error information included below.
			</p>
			<p>
				If you would like, you can <a href="#!retry" onClick={resetErrorBoundary}>try again</a>.
			</p>
			<hr />
			<div className="mb-0">
				<div><pre>Error caught by PageErrorHandler boundary:</pre></div>
				<div><pre>{error.message}</pre></div>
				<div><pre>{componentStack}</pre></div>
			</div>
		</Alert>
	);
}

function PageContainer(props: RoutedComponentProps): JSX.Element {
	let base_uri = Properties.base_uri.replace(new RegExp("^https://dev-credit-services.charter.com:9042"), ""); // ewwy debug things
	base_uri = base_uri.replace(new RegExp("^https://localhost:9042"), "");

	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const featureFlagEnabled: boolean = siteConfig.general.featureFlag;

	return (
		<div id="page_container">
			<Wrapper>
				<Sidebar route={props.route} active={props.active_portal} routes={props.defined_routes} />
				<ErrorBoundary
					onError={PageErrorHandler}
					FallbackComponent={PageErrorFallbackComponent}
				>
					{
						featureFlagEnabled ? (
							<>
								<Route exact path={`${base_uri}/refunds`} component={Refunds_My_Tasks_Optimized} />
								<Route path={`${base_uri}/refunds/my-tasks-optimized`} component={Refunds_My_Tasks_Optimized} />
								<Route path={`${base_uri}/refunds/exceptions-optimized`} component={Refunds_Exceptions_Optimized}/>
								<Route path={`${base_uri}/refunds/pending-approvals-optimized`} component={Refunds_Pending_Approvals_Optimized} />
							</>
						) :
						(
							<>
								<Route exact path={`${base_uri}/refunds`} component={Refunds_My_Tasks} />
								<Route path={`${base_uri}/refunds/my-tasks`} component={Refunds_My_Tasks} />
								<Route path={`${base_uri}/refunds/pending-approvals`} component={Refunds_Pending_Approvals} />
								<Route path={`${base_uri}/refunds/exceptions`} component={Refunds_Exceptions} />
							</>
						)
					}
					<Route path={`${base_uri}/refunds/upload`} component={Refunds_Upload} />
					<Route path={`${base_uri}/refunds/upload-history`} component={Refunds_UploadHistory} />
					<Route path={`${base_uri}/refunds/configuration`} component={Refunds_Configuration} />

					<Route exact path={`${base_uri}/chargebacks`} component={Chargebacks_Research} />
					<Route path={`${base_uri}/chargebacks/research`} component={Chargebacks_Research} />
					<Route path={`${base_uri}/chargebacks/inquiries`} component={Chargebacks_Inquiries} />
					<Route path={`${base_uri}/chargebacks/processing`} component={Chargebacks_Processing} />
					<Route path={`${base_uri}/chargebacks/manual-entry`} component={Chargebacks_ManualEntry} />
					<Route path={`${base_uri}/chargebacks/upload`} component={Chargebacks_Upload} />
					<Route path={`${base_uri}/chargebacks/upload-history`} component={Chargebacks_UploadHistory} />
					
					<Route exact path={`${base_uri}/returns`} component={Returns_Research} />
					<Route path={`${base_uri}/returns/research`} component={Returns_Research} />
					<Route path={`${base_uri}/returns/exceptions`} component={Returns_Exceptions} />
					<Route path={`${base_uri}/returns/manual-entry`} component={Returns_ManualEntry} />
					<Route path={`${base_uri}/returns/upload`} component={Returns_Upload} />
					<Route path={`${base_uri}/returns/upload-history`} component={Returns_UploadHistory} />

					<Route exact path={`${base_uri}/restrictions`} component={Restrictions_Research} />
					<Route path={`${base_uri}/restrictions/research`} component={Restrictions_Research} />
					<Route path={`${base_uri}/restrictions/add`} component={Restrictions_Add} />
					<Route path={`${base_uri}/restrictions/account/:ban`} component={Restrictions_Account} />

					<Route exact path={`${base_uri}/blacklist`} component={Blacklist_Research} />
					<Route path={`${base_uri}/blacklist/research`} component={Blacklist_Research} />
					<Route path={`${base_uri}/blacklist/add`} component={Blacklist_Add} />
					<Route path={`${base_uri}/blacklist/upload`} component={Blacklist_Upload} />
					<Route path={`${base_uri}/blacklist/upload-history`} component={Blacklist_UploadHistory} />
					
					<Route path={`${base_uri}/related-payments/:transId`} component={RelatedPayments} />
					<Route path={`${base_uri}/related-payments-optimized/:transId`} component={RelatedPaymentsOptimized} />
					<Route path={`${base_uri}/archived/related-payments/:transId`} component={ArchivedRelatedPayments} />

					<Route exact path={`${base_uri}/misapplied-payments`} component={Misapplied_Payments_My_Tasks} />
					<Route path={`${base_uri}/misapplied-payments/my-tasks`} component={Misapplied_Payments_My_Tasks} />
					<Route path={`${base_uri}/misapplied-payments/my-tasks-optimized`} component={Misapplied_Payments_My_Tasks_Optimized} />
					<Route path={`${base_uri}/misapplied-payments/pending-approvals`} component={Misapplied_Payments_Pending_Approvals} />
					<Route path={`${base_uri}/misapplied-payments/pending-approvals-optimized`} component={Misapplied_Payments_Pending_Approvals_Optimized} />

				</ErrorBoundary>
			</Wrapper>
		</div>
	);
}
export default PageContainer;