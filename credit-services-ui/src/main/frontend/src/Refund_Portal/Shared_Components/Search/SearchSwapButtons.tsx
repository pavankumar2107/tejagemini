import * as React from "react";
import Properties from "../../../properties/properties";
import { Link } from "react-router-dom";
import { SiteConfig } from "../../../Common_Components/SiteConfig/SiteConfigHandler";
import { useSiteConfigContext } from "../../../Common_Components/SiteConfig/SiteConfigProvider";

export enum SearchPageType {
	RECENT,
	ARCHIVE,
	FAILED_PENDING,
	SEARCH_OPTIMIZED,
	FAILED_PENDING_OPTIMIZED
}

type SearchSwapButtonsProps = {
	page: SearchPageType;
};

export function SearchSwapButtons(props: SearchSwapButtonsProps): JSX.Element {
	const siteConfig: SiteConfig = useSiteConfigContext().get_site_config;
	const featureFlagEnabled = siteConfig.general.featureFlag;

	function RecentButton(): JSX.Element {
		return (
			<Link
				to={`${Properties.getBaseUri()}/research/`}
				className="btn btn-primary"
			>
				Search Recent
			</Link>
		);
	}

	function ArchiveButton(): JSX.Element {
		return siteConfig.archived.enabled ? (
			<Link
				to={`${Properties.getBaseUri()}/research/archived`}
				className="btn btn-secondary"
			>
				Search Archive
			</Link>
		) : (
			<></>
		);
	}

	function FailedPendingButton(): JSX.Element {
		return siteConfig.incompleteFailed.enabled ? (
			<Link
				to={`${Properties.getBaseUri()}/research/incomplete`}
				className="btn btn-danger"
			>
				Search Failed/Pending Payments
			</Link>
		) : (
			<></>
		);
	}

	function SearchOptimizedButton(): JSX.Element {
		return (
			<Link
				to={`${Properties.getBaseUri()}/research/optimized`}
				className="btn btn-primary"
			>
				Search Recent/Archived
			</Link>
		);
	}

	function FailedPendingOptimizedButton(): JSX.Element {
		return (
			<Link
				to={`${Properties.getBaseUri()}/research/incomplete-optimized`}
				className="btn btn-danger"
			>
				Search Failed/Pending
			</Link>
		);
	}

	return featureFlagEnabled ? (
		props.page === SearchPageType.SEARCH_OPTIMIZED ?
			<>
				<FailedPendingOptimizedButton/>
			</>
			: <>
				<SearchOptimizedButton/>
				</>
	) : (
		props.page === SearchPageType.RECENT ?
		<>
			<ArchiveButton /> <FailedPendingButton />
		</>
			: props.page === SearchPageType.ARCHIVE ?

				<>
					<RecentButton /> <FailedPendingButton />
				</>
				: <>
					<RecentButton /> <ArchiveButton />
				</>

	);
}
