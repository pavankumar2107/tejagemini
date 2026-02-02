import * as React from "react";
import spinner from "./Assets/Images/rings.svg";

function SplashScreen(): JSX.Element {
	return (
		<div className="splash-container">
			<img width={400} height={400} src={spinner} />
		</div>
	);
}

export default SplashScreen;