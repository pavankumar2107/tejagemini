import * as React from "react";
import AuthenticationHandler from "./AuthenticationHandler";
import SplashScreen from "../Shared_Page_Parts/SplashScreen";
import CreditServicesGlobals from "../../interfaces/global";
import { useEffect } from "react";

export const AuthDataContext = React.createContext(null);

export type AuthContext = {
	auth_data: AuthenticationHandler;
	switchOrganization: (organization: string) => void;
};

export const AUTH_LOCAL_STORAGE_KEY = "auth-details";

function AuthDataProvider(props: any): JSX.Element {
	const auth_handler = new AuthenticationHandler();
	const [auth_data, set_auth_data] = React.useState<AuthenticationHandler>(null);

	const switchOrganization = (organization: string): void => {
		const newAuthHandler = new AuthenticationHandler();
		newAuthHandler.switchOrganization(organization, auth_data.get_user).then(
			function (auth_data_result) { // successful auth
				if (auth_data_result) {
					set_auth_data(auth_data_result);
					localStorage.setItem(AUTH_LOCAL_STORAGE_KEY, JSON.stringify(auth_data_result));
				}
			}
		);
	};
	
	React.useEffect(() => {
		auth_handler.authenticate().then(
			function (auth_data_result) { // successful auth
				if (auth_data_result) {
					console.log("AUTH DATA:", auth_data_result);
					set_auth_data(auth_data_result);
					localStorage.setItem(AUTH_LOCAL_STORAGE_KEY, JSON.stringify(auth_data_result));
				}
			}
		);
	}, []); // passing the empty array makes the function passed only execute on mount

	useEffect(() => {
		const handleStorageChange = (event: {
			key: string;
			newValue: string;
		}): void => {
			if (event.key === AUTH_LOCAL_STORAGE_KEY) {
				const newData = JSON.parse(event.newValue);
				const authHandler: AuthenticationHandler = new AuthenticationHandler();
				authHandler._is_authenticated = newData._is_authenticated;
				authHandler.user = newData.user;

				set_auth_data(authHandler);
			}
		};

		window.addEventListener("storage", handleStorageChange);

		return (): void => {
			window.removeEventListener("storage", handleStorageChange);
		};
	}, []);

	if (auth_data !== null) {
		return (
			<AuthDataContext.Provider value={{auth_data, switchOrganization}} {...props}>
				{props.children}
			</AuthDataContext.Provider>
		);
	} else {
		return (
			<AuthDataContext.Provider value={{auth_data, switchOrganization}} {...props}>
				<SplashScreen />
			</AuthDataContext.Provider>
		);
	}
}






export class PermissionCheck {

	public static hasFeeReversalPermission(user: CreditServicesGlobals.User): boolean {
		return user.permissions.includes("credit-services.returns.reverse-fee");
	}
	public static hasRefundFullReversalPermission(user: CreditServicesGlobals.User): boolean {
		return user.permissions.includes("credit-services.refunds.full-reversal");
	}
	public static hasRefundPartialReversalPermission(user: CreditServicesGlobals.User): boolean {
		return user.permissions.includes("credit-services.refunds.partial-reversal");
	}
}

export const useAuthDataContext = () => React.useContext(AuthDataContext);
export default AuthDataProvider;