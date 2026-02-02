import * as React from "react";
import "./Account.scss";

import CreditServicesGlobals from "../../interfaces/global";
import { Button } from "react-bootstrap";
import { AUTH_LOCAL_STORAGE_KEY, useAuthDataContext } from "./AuthDataProvider";
import { SiteConfig } from "../SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../SiteConfig/SiteConfigProvider";

function Account(props: CreditServicesGlobals.PageProps<void>): React.ReactElement {
	const dlSelectMessage = "=--Select a DL to impersonate--,";
	const {auth_data} = useAuthDataContext();
	const user: CreditServicesGlobals.User = auth_data.get_user;
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const [dlList, setDlList] = React.useState([dlSelectMessage]);
	const [chosenDL, setDL] = React.useState(dlSelectMessage);
	const [dlCount, setCount] = React.useState(0);
	const [selfApproveRefundChecked, setSelfApproveRefundChecked] = React.useState(user.canApproveOwnRefund);

	function getDl(): Promise<CreditServicesGlobals.ActiveDirectoryDlEntry> {
		return new Promise<CreditServicesGlobals.ActiveDirectoryDlEntry>((resolve, reject) => {
			fetch(BASE_URI + "/api/fetch/active_directory_dl_list")
				.then(response => response.json())
				.then((data: CreditServicesGlobals.ActiveDirectoryDlEntry) => {
					resolve(data);
				}).catch((error) => {
					reject(error);
				});
		});
	}

	React.useEffect(() => {
		if (CreditServicesGlobals.LOWER_ENV_LIST.includes(siteConfig.general.environment)) {
			getDl().then((result) => {
				if (result){
					setDlList([dlSelectMessage, ...result.dlList]);
				}
			});
		}
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, []);

	const handleSelfApprovalChange = (event: React.ChangeEvent<HTMLInputElement>) => {
		const isChecked = event.target.checked;
		setSelfApproveRefundChecked(isChecked);
		user.canApproveOwnRefund = isChecked;
		auth_data.set_user = user;
		localStorage.setItem(AUTH_LOCAL_STORAGE_KEY, JSON.stringify(auth_data));
	};

	function HandlePermission(
		props: {
			permissions: CreditServicesGlobals.Permission[];
		}
	): React.ReactElement {
		const checkedPermissionList = new Map<CreditServicesGlobals.Permission, boolean>();

		CreditServicesGlobals.PERMISSION_LIST.map((permission) => props.permissions.includes(permission) ?
			checkedPermissionList.set(permission, true) : checkedPermissionList.set(permission, false));

		const [checkedPermission, setCheckedPermission] = React.useState(checkedPermissionList);

		const handleOnChange = (permissionChanged: CreditServicesGlobals.Permission) => {
			const updatedCheckedPermissionList = new Map<CreditServicesGlobals.Permission, boolean>(checkedPermission);
			updatedCheckedPermissionList.set(permissionChanged, !(checkedPermission.get(permissionChanged)));
			setCheckedPermission(updatedCheckedPermissionList);
			const newPermissions =
				CreditServicesGlobals.PERMISSION_LIST.filter(newPermission =>
					updatedCheckedPermissionList.get(newPermission));
			user.permissions = newPermissions;
			auth_data.set_user = user;

			localStorage.setItem(AUTH_LOCAL_STORAGE_KEY, JSON.stringify(auth_data));
		};

		return (
			<ol>
				{CreditServicesGlobals.PERMISSION_LIST.map((permissionItem) => {
					return (
						<li key={permissionItem}>
							<input
								key={permissionItem}
								type="checkbox"
								id={permissionItem}
								name={permissionItem}
								value={permissionItem}
								checked={checkedPermission.get(permissionItem)}
								onChange={() => handleOnChange(permissionItem)}
							/>
							<label>
								{permissionItem}
							</label>
						</li>
					);
				}
				)}
			</ol>
		);
	}

	function ChooseDL(): React.ReactElement {
		const getPermissionOnDLSelection = () => {
			event.preventDefault();

			auth_data.updatePermission(chosenDL).then(() => {
				setCount(dlCount + 1);
				setSelfApproveRefundChecked(false);
				localStorage.setItem(AUTH_LOCAL_STORAGE_KEY, JSON.stringify(auth_data));
			});
		};

		return (<>
			<select style={{width: "fit-content"}} className="form-control d-inline-block mr-3" onChange={event => setDL(event.target.value)}
				defaultValue={chosenDL}>
				{
					dlList.map((dl_name, index) => {
						return (<option key={index} value={dl_name} >{dl_name.substring(dl_name.indexOf("=") + 1, dl_name.indexOf(","))}</option>);
					})
				}
			</select>
			<Button type="button" disabled={dlSelectMessage === chosenDL} onClick={getPermissionOnDLSelection}>Submit</Button>
		</>);
	}

	return (
		<div className="account-info">
			<ul>
				<li><strong>ID</strong><span>{user.ID}</span></li>
				<li><strong>E-mail</strong><span>{user.email_address}</span></li>
				{CreditServicesGlobals.LOWER_ENV_LIST.includes(siteConfig.general.environment) ? (
					<li>
						<p><strong>Choose DL</strong></p>
						<span>
							<ChooseDL />
						</span>
					</li>) : ("")}
				<li><strong>First Name</strong><span>{user.name.forename}</span></li>
				<li><strong>Last Name</strong><span>{user.name.surname}</span></li>
				<li><strong>Roles</strong><span>{user.roles.join(", ")}</span></li>
				{CreditServicesGlobals.LOWER_ENV_SELF_REFUND_APPROVAL_LIST.includes(siteConfig.general.environment) &&
					<li>
						<strong style={{width: "50%"}}>Enable Refund Self-Approval</strong><br/>
						<label className="toggle-switch">
							<input type="checkbox"
							   checked={selfApproveRefundChecked}
							   onChange={handleSelfApprovalChange}
							/>
							<span className="slider"></span>
						</label>
					</li>
				}
				{CreditServicesGlobals.LOWER_ENV_LIST.includes(siteConfig.general.environment) ? (<li><strong>Permissions</strong><span><HandlePermission
					permissions={user.permissions}
				/>
				</span></li>) :
					(<li><strong>Permissions</strong><span><ul>{user.permissions.map((permission, idx) => { return <li key={idx}>{permission}</li>; })}</ul></span></li>)}
			</ul>
		</div>
	);
}

export default Account;
