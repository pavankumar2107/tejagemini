import { faCopy } from "@fortawesome/free-regular-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import * as React from "react";

export function ColumnDataCopyable(): JSX.Element {
	return <FontAwesomeIcon icon={faCopy} title="Elements in this column are copyable" />;
}