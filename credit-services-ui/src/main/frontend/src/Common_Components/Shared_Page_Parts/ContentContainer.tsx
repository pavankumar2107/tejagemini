import * as React from "react";

function ContentContainer(props: any): JSX.Element {

	const styles = { padding: props.padding || "20px" };

	return (
		<div id="content_container" style={styles}>
			{props.children}
		</div>
	);
}
export default ContentContainer;