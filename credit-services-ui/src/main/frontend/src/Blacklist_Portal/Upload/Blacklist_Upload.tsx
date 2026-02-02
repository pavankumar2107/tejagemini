import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Blacklist_Upload.scss";

import { Container, Row, Col } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";

import BlacklistFileUploadHandler from "../Shared_Components/BlacklistFileUploadHandler/BlacklistFileUploadHandler";

// eslint-disable-next-line @typescript-eslint/no-empty-interface
export interface BlacklistUploadState {
	// empty
}

function Blacklist_Upload(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const initial_state: BlacklistUploadState = {};

	const [state, set_state] = React.useState(initial_state);

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Upload Blacklist Files</h2>
					<hr />

					<Row className="justify-content-center"> 
						<Col className="mt-3">
							<h4 className="centred mb-5"><strong>Upload files to bulk add blacklist entries</strong></h4>
							
							<BlacklistFileUploadHandler
								uploader_state={state}
								uploader_set_state={set_state}
							/>

						</Col>
					</Row>

				</Container>
			</div>

		</ContentContainer>
	);
}
export default Blacklist_Upload;