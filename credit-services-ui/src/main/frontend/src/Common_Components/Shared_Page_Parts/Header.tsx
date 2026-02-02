import * as React from "react";
import { Helmet } from "react-helmet";

import Navbar from "../Navigation/Navbar";
import Userbar from "./Userbar";
import Logo from "./Logo";
import "../Common/Header.scss";
import Version from "./Version";
import { SiteConfig } from "../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../SiteConfig/SiteConfigProvider";

function Header(props: any): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;

	return (
		<div id="header" className={`${siteConfig.general.environment}-header`}>
			<Helmet>
				<title>{ props.title }</title>
			</Helmet>
			<Logo />
			<Navbar />
			<Version />
			<Userbar />
		</div>
	);
}
export default Header;