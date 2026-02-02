import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Chargebacks_Upload.scss";

import { Container, Row, Col } from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";

import ChargebackFileUploadHandler from "../Shared_Components/ChargebackFileUploadHandler/ChargebackFileUploadHandler";

export interface ChargebacksUploadState {
}

function Chargebacks_Upload(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	const initial_state: ChargebacksUploadState = {};

	const [state, set_state] = React.useState(initial_state);

	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Upload Chargeback Files</h2>
					<hr />

					<Row className="justify-content-center"> 
						<Col className="mt-3">
							<h4 className="centred mb-5"><strong>Upload files to update chargebacks</strong></h4>
							
							<ChargebackFileUploadHandler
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
export default Chargebacks_Upload;