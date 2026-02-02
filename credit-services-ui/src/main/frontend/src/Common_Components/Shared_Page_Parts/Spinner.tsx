import * as React from "react";
import spinner from "./Assets/Images/rings.svg";

export interface SpinnerProps {
	size?: number;
	className?: string;
}

function Spinner(props: SpinnerProps): JSX.Element {
	return (
		<img className={props.className && props.className || ""} src={spinner} />
	);
}
export default Spinner;