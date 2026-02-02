import * as React from "react";
import "./Returns_Upload.scss";

import CreditServicesGlobals from "global";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import { Container, Row, Col } from "react-bootstrap";

import ReturnsAutomationFileUploadHandler from "../Shared_Components/ReturnsAutomationFileUploadHandler/ReturnsAutomationFileUploadHandler";
import ForteSuccessFileUploadHandler from "../Shared_Components/ForteSuccessFileUploadHandler/ForteSuccessFileUploadHandler";
import ForteFailureFileUploadHandler from "../Shared_Components/ForteFailureFileUploadHandler/ForteFailureFileUploadHandler";

export interface ReturnsUploadState {
	// nowt
}

function Returns_Upload(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const initial_state: ReturnsUploadState = {};

	const [state, set_state] = React.useState(initial_state);

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Upload Returns Files</h2>
					<hr />

					<Row className="justify-content-center">
						<Col className="mt-3">
							<h4 className="centred mb-5"><strong>Upload files to update returns</strong></h4>

							<ForteSuccessFileUploadHandler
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
export default Returns_Upload;