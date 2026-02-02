import * as React from "react";

function Wrapper(props: any): JSX.Element {
	return (
		<div className="wrapper">
			{props.children}
		</div>
	);
}
export default Wrapper;