import * as React from "react";
import { Button, OverlayTrigger, Tooltip } from "react-bootstrap";

type RestrictedActionProps = {
	id: string;
	message: string;
	onClick?: (e: React.MouseEvent) => void;
	classes?: string;
};

export function RestrictedAction({message, id, onClick, classes}: RestrictedActionProps): JSX.Element {
	function restrictionTooltip(props: any): JSX.Element {
		return <Tooltip id={id} {...props}>
			{message}
		</Tooltip>;
	}

	return <OverlayTrigger
		placement="top"
		delay={{ show: 250, hide: 400 }}
		overlay={restrictionTooltip}
	>
		<Button
			variant="danger"
			className={"m-2 no-cursor " + classes}
			size="sm"
			onClick={
				(e): void => onClick && onClick(e)
			}
		>Restricted</Button>
	</OverlayTrigger>;
}