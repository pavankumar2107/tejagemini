/* eslint-disable no-unused-vars */
import React from "react";
import ReactDOM from "react-dom";

import { Alert } from "react-bootstrap";
import "bootstrap-css-only/css/bootstrap.min.css";

import { toast, ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.min.css";

import {BrowserRouter} from "react-router-dom";
import AuthDataProvider from "./Common_Components/Authentication/AuthDataProvider";
import SiteConfigProvider from "./Common_Components/SiteConfig/SiteConfigProvider";
import Router from "./Common_Components/Navigation/Router";
import "./index.scss";
import Header from "./Common_Components/Shared_Page_Parts/Header";

import {ErrorBoundary} from "react-error-boundary";

//import spinner from "./Common_Components/Shared_Page_Parts/Assets/Images/rings.svg";
import Icon from "./Common_Components/Shared_Page_Parts/Icon";

import * as Prototypes from "./Common_Components/Utilities/prototypes";
import UnauthorizedModal from "./Common_Components/Components/UnauthorizedModal/UnauthorizedModal";
import interceptor from "./Common_Components/Components/Interceptor";
import { Provider } from "react-redux";
import store from "./Store/Store";

// Timestamps for console logs
(() => {
	const originalLog = console.log;
	console.log = function () {
		const args = [].slice.call(arguments);
		// eslint-disable-next-line no-undef
		if (IS_DEV_MODE == "true" || IS_DUAL_MODE == "true" || window.OVERRIDE_IS_DEV_MODE === true) {
			originalLog.apply(console.log, [getCurrentDateString()].concat(args));
		} else {
			try {
				originalLog.apply(console.log, [getCurrentDateString()].concat(JSON.stringify(args)));
			} catch (ex) {
				originalLog.apply(console.log, ["JSON stringify failed:", getCurrentDateString()].concat(args));
			}
		}
	};

	const originalDebug = console.debug;
	console.debug = function () {
		const args = [].slice.call(arguments);

		let first_arg;
		if (args.length > 1 && args[0] != null && args[0].match(/background: /)) {
			first_arg = `%c${getCurrentDateString()} ${args[1]}`;
			args.splice(1, 1);
		} else {
			first_arg = getCurrentDateString();
		}

		//originalDebug.apply(console.debug, [first_arg].concat(args));
		// eslint-disable-next-line no-undef
		if (IS_DEV_MODE == "true" || IS_DUAL_MODE == "true" || window.OVERRIDE_IS_DEV_MODE === true) {
			originalDebug.apply(console.debug, [first_arg].concat(args));
		} else {
			try {
				originalDebug.apply(console.debug, [first_arg].concat(JSON.stringify(args)));
			} catch (ex) {
				originalDebug.apply(console.debug, ["JSON stringify failed:", first_arg].concat(args));
			}
		}
	};

	const originalError = console.error;
	console.error = function () {
		const args = [].slice.call(arguments);
		// eslint-disable-next-line no-undef
		if (IS_DEV_MODE == "true" || IS_DUAL_MODE == "true" || window.OVERRIDE_IS_DEV_MODE === true) {
			originalError.apply(console.error, [getCurrentDateString()].concat(args));
		} else {
			try {
				originalError.apply(console.error, [getCurrentDateString()].concat(JSON.stringify(args)));
			} catch (ex) {
				originalError.apply(console.error, ["JSON stringify failed:", getCurrentDateString()].concat(args));
			}
		}
	};

	function getCurrentDateString() {
		return `[${new Date().toISOString()}] ::`;
	}
})();

function GlobalErrorHandler(error, componentStack) {
	console.error("GlobalErrorHandler:", error, componentStack);
	toast.error(
		<div className="toast-format">
			<Icon name="ki-caution-circle"/> <span>Error!</span>
			<div>Unable to complete task due to uncaught error: {error.message}.</div>
		</div>
		, {
			autoClose: 10000
		}
	);
}

function GlobalErrorFallbackComponent({error, componentStack, resetErrorBoundary}) {
	return (
		<Alert variant="danger" className="m-4">
			<Alert.Heading>An unhandled error occurred.</Alert.Heading>
			<p>
				An unexpected error happened, which was not caught or handled by the application. This is not supposed to occur, please report it and include the error information included below.
			</p>
			<p>
				If you would like, you can <a href="javascript: void(0);" onClick={resetErrorBoundary}>try again</a> or <a href="javascript: void(0);" onClick={resetErrorBoundary}>close this error</a>.
			</p>
			<hr />
			<div className="mb-0">
				<div><pre>Error caught by GlobalErrorHandler boundary:</pre></div>
				<div><pre>{error.message}</pre></div>
				<div><pre>{componentStack}</pre></div>
			</div>
		</Alert>
	);
}

function FailureComponent({error, componentStack, resetErrorBoundary}) {
	return (
		<div style={{padding: "20px"}}>
			<p>
				An unexpected error happened during the initialisation of this site.
			</p>
			<hr />
			<div>
				<div><pre>Error caught by FailureHandler boundary:</pre></div>
				<div><pre>{error.message}</pre></div>
				<div><pre>{componentStack}</pre></div>
			</div>
		</div>
	);
}

function App() {
	//console.log("SPINNER:", spinner.toString());
	//const img = new Image();
	//img.src = spinner;
	
	const initial_state = {
		interceptor: null,
		handlers: {
			show_unauthorized_modal: false
		}
	};

	const [state, set_state] = React.useState(initial_state);

	React.useEffect(() => {
		console.debug("Setting fetch interceptor");

		var modified_state = { ...state };
		console.debug("Set fetch interceptor to (pre)", modified_state);
		modified_state.interceptor = interceptor(modified_state, set_state);
		console.debug("Set fetch interceptor to (post)", modified_state);
		set_state(modified_state);
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	React.useEffect(() => {
		console.debug("App state updated", state);
	}, [state]);

	return (
		<ErrorBoundary
			FallbackComponent={FailureComponent}
		>
			<BrowserRouter>
				<AuthDataProvider>
					<SiteConfigProvider>
						<Header />

						<ErrorBoundary
							onError={GlobalErrorHandler}
							FallbackComponent={GlobalErrorFallbackComponent}
						>
							<Router />
						</ErrorBoundary>

						<ToastContainer 
							position="top-right"
							autoClose={false}
							newestOnTop
							closeOnClick
							rtl={false}
							pauseOnVisibilityChange={false}
							draggable={false} 
						/>

						<UnauthorizedModal show={state.handlers.show_unauthorized_modal} />

					</SiteConfigProvider>
				</AuthDataProvider>
			</BrowserRouter>
		</ErrorBoundary>
	);
}

ReactDOM.render(<Provider store={store}><App /></Provider>, document.getElementById("root"));