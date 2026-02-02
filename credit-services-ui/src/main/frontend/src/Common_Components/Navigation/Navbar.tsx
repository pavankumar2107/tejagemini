import * as React from "react";
import {Link, withRouter} from "react-router-dom";
import Properties from "../../properties/properties";
import { SiteConfig } from "../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../SiteConfig/SiteConfigProvider";

function Navbar(props: any): React.ReactElement {
	let base_uri = Properties.base_uri.replace(new RegExp("^https://dev-credit-services.charter.com:9042"), ""); // ewwy debug things
	base_uri = base_uri.replace(new RegExp("^https://localhost:9042"), "");

	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const featureFlagEnabled = siteConfig.general.featureFlag;

	return (
		<div id="navbar">
			<ul>
				<li className={new RegExp(`^${base_uri}(/|/research/)$`).test(props.location.pathname) ? "active" : ""}>
					<Link to={`${base_uri}/research/`}>Research</Link>
				</li>
				{
					siteConfig.refunds.enabled &&
					<li className={new RegExp(`^${base_uri}/refunds/`).test(props.location.pathname) ? "active" : ""}>
						<Link to={`${base_uri}/refunds/`}>Refunds</Link>
					</li>
				}
				<li className={new RegExp(`^${base_uri}/chargebacks/`).test(props.location.pathname) ? "active" : ""}>
					<Link to={`${base_uri}/chargebacks/`}>Chargebacks</Link>
				</li>
				<li className={new RegExp(`^${base_uri}/returns/`).test(props.location.pathname) ? "active" : ""}>
					<Link to={`${base_uri}/returns/`}>Returns</Link>
				</li>
				{
					siteConfig.restrictions.enabled &&
					<li className={new RegExp(`^${base_uri}/restrictions/`).test(props.location.pathname) ? "active" : ""}>
						<Link to={`${base_uri}/restrictions/`}>Restrictions</Link>
					</li>
				}
				<li className={new RegExp(`^${base_uri}/blacklist/`).test(props.location.pathname) ? "active" : ""}>
					<Link to={`${base_uri}/blacklist/`}>Blacklist</Link>
				</li>
				{
					siteConfig.misapplied.enabled &&
					<li className={new RegExp(`^${base_uri}/misapplied-payments/`).test(props.location.pathname) ? "active" : ""}>
						<Link to={`${base_uri}/misapplied-payments/`}>Misapplied Payments</Link>
					</li>
				}
			</ul>
		</div>
	);
}
export default withRouter(Navbar);