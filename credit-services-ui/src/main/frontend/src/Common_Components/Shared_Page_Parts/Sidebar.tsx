import * as React from "react";
import {Link} from "react-router-dom";
import Icon from "./Icon";

import { useAuthDataContext } from "../../Common_Components/Authentication/AuthDataProvider";
import CreditServicesGlobals from "../../interfaces/global";

import "../Common/Sidebar.scss";
import AuthenticationHandler from "../Authentication/AuthenticationHandler";
import { SiteConfig } from "../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../SiteConfig/SiteConfigProvider";

interface SidebarProps {
	route: CreditServicesGlobals.UserRoute;
	routes: CreditServicesGlobals.UserRoute[];
	active: string;
}

function Sidebar(props: SidebarProps): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const {auth_data} = useAuthDataContext();

	function get_sidebar_state_from_cookie(): boolean {
		const cookie = document.cookie
			.split("; ")
			.find(row => row.startsWith("sidebar_collapsed"));

		if (cookie) {
			return cookie.split("=")[1] == "true";
		} else {
			return false;
		}
	}

	const [sidebar_state, set_sidebar_state] = React.useState({
		collapsed: get_sidebar_state_from_cookie()
	});

	function toggle_sidebar(e: React.MouseEvent<HTMLAnchorElement, MouseEvent>): void {
		e.preventDefault();

		document.cookie = `sidebar_collapsed=${!sidebar_state.collapsed}`;

		set_sidebar_state({ collapsed: !sidebar_state.collapsed });
	}

	console.log("Sidebar active", props.active);
	console.log("Sidebar path", props.route.path);
	console.log("Sidebar link", props.route.link);

	const navs: React.ReactElement[] = [];

	console.debug("SIDEBAR PROPS", props);

	if (props.active != null) {
		props.routes.forEach((element: CreditServicesGlobals.UserRoute, index: number) => { // make a type for elements
			if (element.visible === false) {
				return;
			}

			if (element.requiredPermission) {
				if (!element.requiredPermission.every((p, i) => {
					return auth_data.get_user.permissions.includes(p);
				}))
					return;
			}

			if (element.name && element.portal === props.active) {
				navs.push(<li className={
					props.route.link && element.path == props.route.link || element.path == props.route.path ?
						"active" : ""
				} key={index}><Link to={element.link || element.path}>{element.icon ? <><span className="sidebar-icon"><Icon name={element.icon} /></span><span className="sidebar-link-spacing">&nbsp;</span></> : ""}<span className="sidebar-link-name"><span>{element.name}</span></span></Link></li>);
			}
		});
	}

	return (
		<div id="sidebar" className={`${sidebar_state.collapsed == true ? "collapsed " : ""} ${siteConfig.general.environment}-sidebar`}>
			<a id="sidebar-toggle" onClick={toggle_sidebar} href="#">
				<Icon name="ki-chevron-left" />
			</a>

			<div id="sidebar-portal-name">
				<svg viewBox={`0 0 ${(props.active || "Unknown Portal").length * 13} 18`}>
					<text x="0" y="15">{props.active || "Unknown Portal"}</text>
				</svg>
			</div>

			<div id="sidebar-nav">
				<ul>
					{navs}
				</ul>
			</div>
		</div>
	);
}
export default Sidebar;