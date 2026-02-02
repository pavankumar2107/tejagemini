import * as React from "react";
import { toast } from "react-toastify";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faCopy } from "@fortawesome/free-regular-svg-icons";

export type CopyableTextProps = {
	text: string;
	styleOverride?: React.CSSProperties;
	displayIcon?: boolean;
};

function copyText(e: React.MouseEvent, text: string): void {
	navigator.clipboard.writeText(text).then(r => toast.info(`Copied, "${text}" to your clipboard!`, {autoClose: 3000}));
	e.stopPropagation();
}

export function CopyableText(props: CopyableTextProps): JSX.Element {
	return (
		<span
			className="copyable"
			style={{cursor: "copy", marginBottom: 0, ...(props.styleOverride ? props.styleOverride : {}), display: "inline-block", }}
			onClick={(e: React.MouseEvent): void => copyText(e, props.text)}
		>
			{props.text}
			{props.displayIcon ? <>{" "}<FontAwesomeIcon icon={faCopy} /></> : <></>}
		</span>
	);
}
