import CreditServicesGlobals from "../../interfaces/global";
import { SuccessToast, FailureToast } from "../Components/Toasts";
import User = CreditServicesGlobals.User;


class AuthenticationHandler {
	_is_authenticated: boolean;
	user: CreditServicesGlobals.User;
	
	constructor() {
		this._is_authenticated = false;
	}

	public get is_authenticated(): boolean {
		return this._is_authenticated;
	}

	public get get_user(): CreditServicesGlobals.User {
		return this.user;
	}

	
	public set set_user(newUser: CreditServicesGlobals.User) {
		this.user = newUser;
	}
	
	public authenticate(): Promise<AuthenticationHandler> {
		return new Promise<AuthenticationHandler>((resolve, reject) => {

			console.debug("BASE_URI", BASE_URI);
			console.debug("IS_DEV_MODE", IS_DEV_MODE);
			if ((window.location.hostname == "localhost" || window.location.hostname == "dev-credit-services.charter.com") && IS_DEV_MODE == "true") {
				setTimeout(() => { // this should be a HTTP request
					// check the response
					let user: CreditServicesGlobals.User;

					if (window.location.hash == "#supervisor") {
						user = {
							ID: "1",
							name: {
								forename: "Clint",
								surname: "Myers",
								combined_name: "Clint Myers"
							},
							email_address: "C-Clint.Myers@charter.com",
							roles: [ CreditServicesGlobals.Role.SUPERVISOR ],
							permissions: ["credit-services.global.read"],
							availableOrganizations: ["Reach", "Core"],
							selectedOrganization: "Core",
							canApproveOwnRefund: false
						};
					} else {
						user = {
							ID: "1",
							name: {
								forename: "Sebastian",
								surname: "King",
								combined_name: "Sebastian King",
							},
							email_address: "C-Sebastian.King@charter.com",
							roles: [ CreditServicesGlobals.Role.AGENT ],
							permissions: [
								"credit-services.global.read",
								"credit-services.blacklist.create",
								"credit-services.blacklist.disable",
								"credit-services.chargeback.create",
								"credit-services.chargeback.handle-inquiry",
								"credit-services.chargeback.handle-manual-allocation",
								"credit-services.chargeback.set-representment-status",
								"credit-services.returns.create",
								"credit-services.returns.handle-exception",
								"credit-services.returns.reverse-fee",
								"credit-services.misapplied-payments.create",
								"credit-services.misapplied-payments.handle-approval",
								"credit-services.refunds.create",
								"credit-services.refunds.update",
								"credit-services.refunds.handle-exception",
								"credit-services.refunds.handle-approval",
								"credit-services.refunds.handle-rejected-approval",
								"credit-services.refunds.full-reversal",
								"credit-services.refunds.partial-reversal",
								"credit-services.restrictions.create",
								"credit-services.restrictions.update",
								"credit-services.testing.tester"
							],
							availableOrganizations: ["Reach", "Core"],
							selectedOrganization: "Core",
							canApproveOwnRefund: false
						};
					}

					// the user is authenticated
					console.log(user, "has logged in");
					this.user = user;
					this._is_authenticated = true;
					resolve(this);
				}, 2000);

			} else {
				fetch(BASE_URI + "/api/agents/user_info")
					.then(response => response.json())
					.then((data: CreditServicesGlobals.User) => {
						console.log("got auth user info", data);
						this.user = data;
						this._is_authenticated = true;
						resolve(this);
					})
					.catch((error) => {
						console.error("Failed to authenticate", error);
						reject(this);
					});
			}

		});
	}

	public updatePermission(dl: string): Promise<AuthenticationHandler>{
		return new Promise<AuthenticationHandler>((resolve,reject) => {
			fetch(BASE_URI + "/api/agents/user_info_update", {
				method: "POST",
				body: dl
			})
			.then(response => response.json())
			.then((data: CreditServicesGlobals.User) => {
				this.user = data;
				this._is_authenticated = true;
				SuccessToast("Permissions updated");
				resolve(this);
			}).catch((error) => {
				console.error("Failed to authenticate", error);
				FailureToast("Failed to update Permission");
				reject(this);
			});
		});
	}

	public switchOrganization(organization: string, existingUser: User): Promise<AuthenticationHandler> {
		return new Promise((resolve, reject) => {
			if( IS_DEV_MODE === "true" ){
				this._is_authenticated = true;
				this.user = {
					...existingUser,
					selectedOrganization: organization
				};
				SuccessToast("Organization successfully switched");
				resolve(this);
			}else{
				fetch(BASE_URI + "/api/agents/switch_organization", {
					method: "POST",
					body: organization
				})
					.then(response => response.json())
					.then((data: CreditServicesGlobals.User) => {
						this.user = data;
						this._is_authenticated = true;
						SuccessToast("Organization successfully switched");
						resolve(this);
					}).catch((error) => {
					console.error("Failed to authenticate", error);
					FailureToast(`Failed to switch to organization: ${organization}`);
				});
			}
		});
	}
}

export default AuthenticationHandler;