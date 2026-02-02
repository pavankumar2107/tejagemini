import * as React from "react";
import logo from "./Assets/Images/charter-spectrum-logo.svg";
import {Link} from "react-router-dom";
import Properties from "../../properties/properties"

function Logo(): JSX.Element {
	return (
		<div className="site-logo-container">
			<Link to={`${Properties.base_uri}/`}><img src={logo} /></Link>
		</div>
	);
}
export default Logo;