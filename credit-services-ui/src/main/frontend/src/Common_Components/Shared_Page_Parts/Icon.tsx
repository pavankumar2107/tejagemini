import * as React from "react";
import spectrum_icons from "./Assets/Kite_Icons_Cascade/kite-icons.svg";

function Icon(props: {
	name: string;
	colour?: string;
	className?: string;
	title?: string;
}): JSX.Element {

	const styles: {[key: string]: string | number} = {};

	if (props.colour != null) {
		styles.fill = props.colour;
	}

	if (props.name.indexOf("-") == -1) {
		console.warn(`Icon Warning: No prefix specified '${props.name}'`);
	}

	return (
		<span className={"icon" + (props.className ? ` ${props.className}` : "")} title={props.title}>
			<svg className="ki" style={styles}>
				<use xlinkHref={`${spectrum_icons}#${props.name}`}></use>
			</svg>
		</span>
	);
}

export default Icon;