import * as React from "react";
import ContentContainer from "../../Common_Components/Shared_Page_Parts/ContentContainer";
import "./Refunds_Upload.scss";

import {Container, Row, Col, Button} from "react-bootstrap";

import CreditServicesGlobals from "../../interfaces/global";

import RefundFileUploadHandler from "../Shared_Components/RefundFileUploadHandler/RefundFileUploadHandler";
import REFUND_FILE_TEMPLATE_HEADERS = CreditServicesGlobals.REFUND_FILE_TEMPLATE_HEADERS;

function Refunds_Upload(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {

	function exportRefundFileTemplate(): void {
		let csvArr: any[] = [];
		csvArr.unshift(REFUND_FILE_TEMPLATE_HEADERS);
		const csvString = csvArr.map(row => row.join(",")).join("\n");
		const blob = new Blob([csvString], {type: "text/csv"});
		const url = URL.createObjectURL(blob);
		const link = document.createElement("a");
		link.href = url;
		link.setAttribute("download", "refund_file_template.csv");

		document.body.appendChild(link);
		link.click();
		document.body.removeChild(link);
	}
	
	return (
		<ContentContainer>

			<div className="well">
				<Container fluid={true}>
					<h2>Upload Refund Files</h2>
					<hr />

					<Row className="justify-content-center"> 
						<Col className="mt-3 .text-center">
							<h4 className="centred mb-5"><strong>Upload files to create refunds</strong></h4>
							<div className="template-button-container">
								<Button variant={"info"} className={"btn btn-primary"} onClick={e => exportRefundFileTemplate()}>
									Download refund upload template
								</Button>
							</div>
							<RefundFileUploadHandler />

						</Col>
					</Row>

				</Container>
			</div>

		</ContentContainer>
	);
}
export default Refunds_Upload;