import * as React from "react";

import { Route, Switch } from "react-router-dom";
import { useAuthDataContext } from "../Authentication/AuthDataProvider";

import AuthenticationFailure from "../Authentication/AuthenticationFailure";

import Account from "../Authentication/Account";

import CreditServicesGlobals from "../../interfaces/global";
import Properties from "../../properties/properties";
import Page_Container from "../../Common_Components/Shared_Page_Parts/PageContainer";
import Refunds_Research from "../../Refund_Portal/Research/Refunds_Research";
import Archive_Based_Research from "../../Research_Portal/Archived/Archive_Based_Research";
import RelatedPayments from "../../Research_Portal/RelatedPayments/RelatedPayments";
import ArchivedRelatedPayments from "../../Research_Portal/RelatedPayments/ArchivedRelatedPayments";
import ResearchOptimized from "../../Research_Portal/Optimized/ResearchOptimized";
import FailedPendingOptimized from "../../Research_Portal/Optimized/FailedPendingOptimized";
import RelatedPaymentsOptimized from "../../Research_Portal/RelatedPayments/RelatedPaymentsOptimized";
export interface RoutedComponentProps {
	key: number;
	exact: boolean;
	path: string;
	route: CreditServicesGlobals.UserRoute;
	defined_routes: CreditServicesGlobals.UserRoute[];
	active_portal: string;
	component(props: any): JSX.Element;
}

const AuthenticatedRoute = (
	props: RoutedComponentProps
): React.ReactElement => {
	console.log("ROUTER -> AUTH", props);
	const {auth_data} = useAuthDataContext();
	const RoutedComponent =
		auth_data.is_authenticated === true
			? props.component
			: AuthenticationFailure;

	return (
		<Route
			{...props}
			component={(): React.ReactElement => <RoutedComponent {...props} />}
		/>
	);
};

function Router(): React.ReactElement {
	let base_uri = Properties.base_uri.replace(
		new RegExp("^https://dev-credit-services.charter.com:9042"),
		""
	); // ewwy debug things
	base_uri = base_uri.replace(new RegExp("^https://localhost:9042"), "");
	console.debug("Router base uri:", base_uri);

	const routes: CreditServicesGlobals.UserRoute[] = [
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/auth/account`,
			component: Account,
		},
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/`,
			link: `${base_uri}/research`,
			component: Refunds_Research,
			portal: "Research",
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/`,
			link: `${base_uri}/research`,
			component: Refunds_Research,
			portal: "Research",
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/research`,
			link: `${base_uri}/research`,
			component: Refunds_Research,
			portal: "Research",
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/research/archived`,
			link: `${base_uri}/research/archived`,
			component: Archive_Based_Research,
			portal: "Research",
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/research/incomplete`,
			link: `${base_uri}/research/incomplete`,
			component: Archive_Based_Research,
			portal: "Research",
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			exact: true,
			link: `${base_uri}/research/incomplete-optimized`,
			path: `${base_uri}/research/incomplete-optimized`,
			component: FailedPendingOptimized,
			portal: "Research",
			requiredPermission: ["credit-services.online.platform.viewer"]
		},
		// refunds section
		// agents
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/refunds/`,
			link: `${base_uri}/refunds/my-tasks`,
			component: Page_Container,
			portal: "Refunds",
		},
		{
			authenticated: true,
			path: `${base_uri}/refunds/my-tasks`,
			component: Page_Container,
			portal: "Refunds",
			name: "My Tasks",
			icon: "ki-list-alt",
			requiredPermission: ["credit-services.legacy.portal.viewer"],
		},
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/refunds/my-tasks-optimized`,
			component: Page_Container,
			portal: "Refunds",
			name: "My Tasks",
			icon: "ki-list-alt",
			requiredPermission: ["credit-services.online.platform.viewer"]
		},
		// supervisors
		{
			authenticated: true,
			path: `${base_uri}/refunds/pending-approvals`,
			component: Page_Container,
			portal: "Refunds",
			name: "Pending Approvals",
			icon: "ki-more-horz",
			requiredPermission: ["credit-services.refunds.handle-approval", "credit-services.legacy.portal.viewer"],
		},
		{
			authenticated: true,
			path: `${base_uri}/refunds/pending-approvals-optimized`,
			component: Page_Container,
			portal: "Refunds",
			name: "Pending Approvals",
			icon: "ki-more-horz",
			requiredPermission: ["credit-services.refunds.handle-approval", "credit-services.online.platform.viewer"],
		},
		{
			authenticated: true,
			path: `${base_uri}/refunds/exceptions`,
			component: Page_Container,
			portal: "Refunds",
			name: "Exceptions",
			icon: "ki-caution-alert",
			requiredPermission: ["credit-services.refunds.handle-exception", "credit-services.legacy.portal.viewer"],
		},
		{
			authenticated: true,
			path: `${base_uri}/refunds/exceptions-optimized`,
			component: Page_Container,
			portal: "Refunds",
			name: "Exceptions",
			icon: "ki-caution-alert",
			requiredPermission: ["credit-services.refunds.handle-exception", "credit-services.online.platform.viewer"],
		},
		{
			authenticated: true,
			path: `${base_uri}/refunds/upload`,
			component: Page_Container,
			portal: "Refunds",
			name: "Upload",
			icon: "ki-upload",
			requiredPermission: ["credit-services.refunds.create"]
		},
		{
			authenticated: true,
			path: `${base_uri}/refunds/upload-history`,
			component: Page_Container,
			portal: "Refunds",
			name: "Upload History",
			icon: "ki-download",
		},
		{
			authenticated: true,
			path: `${base_uri}/refunds/configuration`,
			component: Page_Container,
			portal: "Refunds",
			name: "Configuration",
			icon: "ki-maintenance",
		},
		// chargebacks section,
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/chargebacks/`,
			link: `${base_uri}/chargebacks/research`,
			component: Page_Container,
			portal: "Chargebacks",
		},
		{
			authenticated: true,
			path: `${base_uri}/chargebacks/research`,
			component: Page_Container,
			portal: "Chargebacks",
			name: "Research",
			icon: "ki-search",
		},
		{
			authenticated: true,
			path: `${base_uri}/chargebacks/inquiries`,
			component: Page_Container,
			portal: "Chargebacks",
			name: "Inquiries",
			icon: "ki-menu",
			requiredPermission: ["credit-services.chargeback.handle-inquiry"]
		},
		{
			authenticated: true,
			path: `${base_uri}/chargebacks/processing`, // include unallocated
			component: Page_Container,
			portal: "Chargebacks",
			name: "Processing",
			icon: "ki-autopay",
		},
		{
			authenticated: true,
			path: `${base_uri}/chargebacks/manual-entry`,
			component: Page_Container,
			portal: "Chargebacks",
			name: "Enter a Chargeback",
			icon: "ki-plus-circle",
			requiredPermission: ["credit-services.chargeback.create"],
		},
		{
			authenticated: true,
			path: `${base_uri}/chargebacks/upload`,
			component: Page_Container,
			portal: "Chargebacks",
			name: "Upload",
			icon: "ki-upload",
			requiredPermission: ["credit-services.chargeback.create"],
		},
		{
			authenticated: true,
			path: `${base_uri}/chargebacks/upload-history`,
			component: Page_Container,
			portal: "Chargebacks",
			name: "Upload History",
			icon: "ki-download",
		},
		// returns section,
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/returns/`,
			link: `${base_uri}/returns/research`,
			component: Page_Container,
			portal: "Returns",
		},
		{
			authenticated: true,
			path: `${base_uri}/returns/research`,
			component: Page_Container,
			portal: "Returns",
			icon: "ki-search",
			name: "Research",
		},
		{
			authenticated: true,
			path: `${base_uri}/returns/exceptions`,
			component: Page_Container,
			portal: "Returns",
			name: "Exceptions",
			icon: "ki-caution-alert",
		},
		{
			authenticated: true,
			path: `${base_uri}/returns/manual-entry`,
			component: Page_Container,
			portal: "Returns",
			name: "Enter a Return",
			icon: "ki-plus-circle",
			requiredPermission: ["credit-services.returns.create"],
		},
		{
			authenticated: true,
			path: `${base_uri}/returns/upload`,
			component: Page_Container,
			portal: "Returns",
			name: "Upload",
			icon: "ki-upload",
			requiredPermission: ["credit-services.returns.create"],
		},
		{
			authenticated: true,
			path: `${base_uri}/returns/upload-history`,
			component: Page_Container,
			portal: "Returns",
			name: "Upload History",
			icon: "ki-download",
		},
		// restrictions section
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/restrictions/`,
			link: `${base_uri}/restrictions/research`,
			component: Page_Container,
			portal: "Restrictions",
		},
		{
			authenticated: true,
			path: `${base_uri}/restrictions/research`,
			component: Page_Container,
			portal: "Restrictions",
			name: "Research",
			icon: "ki-search",
		},
		{
			authenticated: true,
			path: `${base_uri}/restrictions/add`,
			component: Page_Container,
			portal: "Restrictions",
			name: "Add Restriction",
			icon: "ki-plus",
			requiredPermission: ["credit-services.restrictions.create"],
		},
		{
			authenticated: true,
			path: `${base_uri}/restrictions/account/:ban`,
			component: Page_Container,
			portal: "Restrictions",
			name: "Research",
			icon: "ki-search",
			visible: false,
		},
		// blacklist section
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/blacklist/`,
			link: `${base_uri}/blacklist/research`,
			component: Page_Container,
			portal: "Blacklist",
		},
		{
			authenticated: true,
			path: `${base_uri}/blacklist/research`,
			component: Page_Container,
			portal: "Blacklist",
			name: "Research",
			icon: "ki-search",
		},
		{
			authenticated: true,
			path: `${base_uri}/blacklist/add`,
			component: Page_Container,
			portal: "Blacklist",
			name: "Add Blacklisted Item",
			icon: "ki-plus",
			requiredPermission: ["credit-services.blacklist.create"],
		},
		{
			authenticated: true,
			path: `${base_uri}/blacklist/upload`,
			component: Page_Container,
			portal: "Blacklist",
			name: "Upload",
			icon: "ki-upload",
			requiredPermission: ["credit-services.blacklist.create"],
		},
		{
			authenticated: true,
			path: `${base_uri}/blacklist/upload-history`,
			component: Page_Container,
			portal: "Blacklist",
			name: "Upload History",
			icon: "ki-download",
		},
		// Misapplied
		{
			authenticated: true,
			path: `${base_uri}/related-payments/:transId`,
			component: RelatedPayments,
			portal: "Related Payments",
			name: "Related Payments",
			icon: "ki-search",
			visible: false,
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			path: `${base_uri}/related-payments-optimized/:transId`,
			component: RelatedPaymentsOptimized,
			portal: "Related Payments",
			name: "Related Payments",
			icon: "ki-search",
			visible: false,
			requiredPermission: ["credit-services.online.platform.viewer"]
		},
		{
			authenticated: true,
			path: `${base_uri}/archived/related-payments/:transId`,
			component: ArchivedRelatedPayments,
			portal: "Archived Related Payments",
			name: "Archived Related Payments",
			icon: "ki-search",
			visible: false,
		},
		{
			authenticated: true,
			exact: true,
			path: `${base_uri}/misapplied-payments/`,
			link: `${base_uri}/misapplied-payments/my-tasks`,
			component: Page_Container,
			portal: "Misapplied",
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			path: `${base_uri}/misapplied-payments/my-tasks`,
			component: Page_Container,
			portal: "Misapplied",
			name: "My Tasks",
			icon: "ki-list-alt",
			requiredPermission: ["credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			path: `${base_uri}/misapplied-payments/my-tasks-optimized`,
			component: Page_Container,
			portal: "Misapplied",
			name: "My Tasks Optimized",
			icon: "ki-list-alt",
			requiredPermission: ["credit-services.online.platform.viewer"],
		},
		{
			authenticated: true,
			path: `${base_uri}/misapplied-payments/pending-approvals`,
			component: Page_Container,
			portal: "Misapplied",
			name: "Pending Approvals",
			icon: "ki-more-horz",
			requiredPermission: ["credit-services.misapplied-payments.handle-approval", "credit-services.legacy.portal.viewer"]
		},
		{
			authenticated: true,
			path: `${base_uri}/misapplied-payments/pending-approvals-optimized`,
			component: Page_Container,
			portal: "Misapplied",
			name: "Pending Approvals Optimized",
			icon: "ki-more-horz",
			requiredPermission: ["credit-services.misapplied-payments.handle-approval","credit-services.online.platform.viewer"],
		},
		{
			authenticated: true,
			exact: true,
			link: `${base_uri}/research/optimized`,
			path: `${base_uri}/research/optimized`,
			component: ResearchOptimized,
			portal: "Research",
			requiredPermission: ["credit-services.online.platform.viewer"]
		}
	];

	const results: any[] = [];
	routes.forEach((element, index) => {
		const RouteComponent =
			element.authenticated && element.authenticated == true
				? AuthenticatedRoute
				: Route;

		results.push(
			<RouteComponent
				key={index}
				exact={element.exact && element.exact == true}
				path={element.path}
				route={element}
				defined_routes={routes}
				active_portal={element.portal || null}
				component={element.component}
			/>
		);
	});

	return <Switch>{results}</Switch>;
}
export default Router;
