import * as React from "react";
import { Link, useHistory } from "react-router-dom";
import Icon from "./Icon";
import Properties from "../../properties/properties";
import {
	AuthContext,
	useAuthDataContext,
} from "../Authentication/AuthDataProvider";
import CreditServicesGlobals from "global";
import { ChangeEvent } from "react";
import {SiteConfig} from "../SiteConfig/SiteConfigHandler";
import {useSiteConfigContext} from "../SiteConfig/SiteConfigProvider";

function Userbar(props: any): JSX.Element {
	const { auth_data, switchOrganization }: AuthContext = useAuthDataContext();
	const auth: CreditServicesGlobals.User = auth_data.get_user;
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const history = useHistory();
	const nonReachLocations = ["/misapplied-payments/", "/credit-services-ui/misapplied-payments/"];

	console.log(auth_data);

	function isInNonReachTab(pathName: string) : boolean {
		return nonReachLocations.includes(pathName);
	}

	const handleOrgSwitch = (e: ChangeEvent<HTMLSelectElement>): void => {
		console.log(e.target.value);
		switchOrganization(e.target.value);
		if(isInNonReachTab(history.location.pathname) && e.target.value === "Reach"){
			if(window.location.hostname === "localhost"){
				history.replace('/');
			}
			else {
				history.replace('/credit-services-ui/');
			}
		}
	};

	return (
		<div id="userbar" className="mr-1 mt-1">
			<ul>
				<li>
					<Link to={`${Properties.base_uri}/auth/account`}>
						<Icon name="ki-person" colour="#333333" />{" "}
						<span className="text-dark">My Account</span>
					</Link>
				</li>
				<li>
					Current Org:{" "}
					{auth.availableOrganizations.length > 1 ? (
						<select
							onChange={handleOrgSwitch}
							className="form-control"
							style={{ display: "inline-block", width: "auto", height: "auto" }}
							value={auth.selectedOrganization}
						>
							{auth.availableOrganizations.map((organization, idx) => (
								<option value={organization} key={idx}>
									{organization}
								</option>
							))}
						</select>
					) : (
						auth.selectedOrganization
					)}
				</li>
			</ul>
		</div>
	);
}

export default Userbar;
