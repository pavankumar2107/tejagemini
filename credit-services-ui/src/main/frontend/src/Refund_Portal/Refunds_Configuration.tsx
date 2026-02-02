import * as React from "react";
import ContentContainer from "../Common_Components/Shared_Page_Parts/ContentContainer";
import { Container, Form, Row, Col, InputGroup, FormControl, Button } from "react-bootstrap";
import { useSiteConfigContext } from "../Common_Components/SiteConfig/SiteConfigProvider";
import SiteConfigHandler, { SiteConfig } from "../Common_Components/SiteConfig/SiteConfigHandler";

const well = {
	backgroundColor: "whitesmoke",
	padding: "25px",
	width: "100%"
};

function Refunds_Configuration(props: any): JSX.Element {
	const site_config_data: SiteConfigHandler = useSiteConfigContext();
	const site_config: SiteConfig = site_config_data.get_site_config;

	return (
		<ContentContainer>

			<div style={well}>
				<Container fluid={true}>
					<h2>Refunds Portal Configuration</h2>
					<hr />

					<Form id="research-queries" className="mb-0">

						<Row className="justify-content-center"> 
							<Col xl={4} lg={6} md={8} className="mt-3">
								<h6>Set minimum refund amount requiring supervisor approval</h6>
								<Form.Group controlId="BAN">
									<InputGroup className="mb-3">

										<InputGroup.Prepend>
											<InputGroup.Text>$</InputGroup.Text>
										</InputGroup.Prepend>

										<FormControl placeholder="e.g. 1000" value={ site_config.refunds.approvalThreshold+"" } />

										<InputGroup.Append>
											<Button variant="primary">Submit</Button>
										</InputGroup.Append>

									</InputGroup>
								</Form.Group>
							</Col>
						</Row>

					</Form>
				</Container>
			</div>

		</ContentContainer>
	);
}
export default Refunds_Configuration;