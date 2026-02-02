import * as React from "react";
import SiteConfigHandler, {SiteConfig} from "./SiteConfigHandler";
import SplashScreen from "../Shared_Page_Parts/SplashScreen";
import { useAuthDataContext } from "../Authentication/AuthDataProvider";
import { useEffect } from "react";

export const SiteConfigContext = React.createContext(null);

function SiteConfigProvider(props: any): JSX.Element {
	const localStorageKey = "site-config";
	const [config_data, set_config_data] = React.useState<SiteConfigHandler>(null);
	const {auth_data} = useAuthDataContext();
	console.log("SITE CONFIG DATA:", "INIT", config_data, "BASE URI:", `'${BASE_URI}'`, "IS_DEV_MODE:", `'${IS_DEV_MODE}'`);

	useEffect(() => {
		const site_config_handler = new SiteConfigHandler();

		site_config_handler.fetch_config().then(
			function(site_config_result) { // successful auth
				if (site_config_result) {
					set_config_data(site_config_result);
					localStorage.setItem(localStorageKey, JSON.stringify(site_config_result));
				}
			}
		);
	}, [auth_data]);

	useEffect(() => {
		const handleStorageChange = (event: {
			key: string;
			newValue: string;
		}): void => {
			if (event.key === localStorageKey) {
				const newData = JSON.parse(event.newValue);
				const siteConfigHandler: SiteConfigHandler = new SiteConfigHandler();
				siteConfigHandler._has_config = newData._has_config;
				siteConfigHandler.site_config = newData.site_config;

				set_config_data(siteConfigHandler);
			}
		};

		window.addEventListener("storage", handleStorageChange);

		return (): void => {
			window.removeEventListener("storage", handleStorageChange);
		};
	}, []);

	if (config_data !== null) {
		return (
			<SiteConfigContext.Provider value={config_data} {...props}>
				{props.children}
			</SiteConfigContext.Provider>
		);
	} else {
		return (
			<SiteConfigContext.Provider value={config_data} {...props}>
				<SplashScreen />
			</SiteConfigContext.Provider>
		);
	}
}

export const useSiteConfigContext = () => React.useContext(SiteConfigContext);
export default SiteConfigProvider;