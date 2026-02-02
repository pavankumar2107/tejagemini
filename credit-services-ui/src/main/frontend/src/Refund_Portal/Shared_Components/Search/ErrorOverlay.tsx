import * as React from "react";
import { Overlay, Tooltip } from "react-bootstrap";
import { FormInputState } from "./ResearchSearchReducer";

type ErrorOverlayProps = {
	element: HTMLElement;
	data: FormInputState;
	name: string;
};

export function ErrorOverlay(props: ErrorOverlayProps): JSX.Element {
	return (
		<Overlay
			target={props.element}
			show={
				!!props.data.errors.length &&
				props.data.focus &&
				!!props.data.value.length
			}
			placement="top"
		>
			{(oProps: any): React.ReactElement => (
				<Tooltip id={`${props.name}-tooltip`} {...oProps} className="tooltip">
					{props.data.errors.join(" ")}
				</Tooltip>
			)}
		</Overlay>
	);
}
