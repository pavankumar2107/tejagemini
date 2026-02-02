import { EFTReturnReasonCode } from "../../enums/research";

interface ReturnReasonCodeList {
	[name: string]: ReturnReasonCode;
}
interface ReturnReasonCode {
	name: string;
	detail: string;
	value: string;
	shouldWaiveFee: string;
}
export class PortalBaseConfig {
	enabled: boolean;
}
export interface GeneralSiteConfig {
	activeDivisionIds: string[];
	restrictedDivisionIds: string[];
	transactionResearchMonthsLimit: number;
	environment: string;
	featureFlag: boolean;
}
export class RefundsSpecificConfig extends PortalBaseConfig {
	approvalThreshold: number;
	maxNoteSize: number;
}
export class ChargebacksSpecificConfig extends PortalBaseConfig {
	chargebackAllowSubsequentStatusChangeThresholdSeconds: number;
}
export class ReturnsSpecificConfig extends PortalBaseConfig {
	returnReasons: ReturnReasonCodeList;
	maxCommentLength: number;
}
export class RestrictionsSpecificConfig extends PortalBaseConfig {
	restrictionExpiryUpdateReasons: string[];
	maxNoteSize: number;
}
export class MisappliedPaymentsSpecificConfig extends PortalBaseConfig {
	approvalThreshold: number;
	maxCommentLength: number;
}

export class ArchivedSpecificConfig extends PortalBaseConfig {
}

export class IncompleteFailedSpecificConfig extends PortalBaseConfig {
}
export class SiteConfig {
	general: GeneralSiteConfig;
    refunds: RefundsSpecificConfig;
    chargebacks: ChargebacksSpecificConfig;
    returns: ReturnsSpecificConfig;
    restrictions: RestrictionsSpecificConfig;
	misapplied: MisappliedPaymentsSpecificConfig;
	archived: ArchivedSpecificConfig;
	incompleteFailed: IncompleteFailedSpecificConfig;
}

class SiteConfigHandler {
	_has_config: boolean;
	site_config: SiteConfig;
	
	private handleConfigDependencies(): void {
		Object.values(this.site_config.returns.returnReasons).forEach(reasonCode => {
			EFTReturnReasonCode.reason_codes[reasonCode.name] = [
				reasonCode.value,
				reasonCode.detail,
				reasonCode.shouldWaiveFee
			];
		});
	}

	constructor() {
		this._has_config = false;
	}

	public get has_config(): boolean {
		return this._has_config;
	}

	public get get_site_config(): SiteConfig {
		return this.site_config;
	}

	public fetch_config(): Promise<SiteConfigHandler> {
		return new Promise<SiteConfigHandler>((resolve, reject) => {
			if ((window.location.hostname == "localhost" || window.location.hostname == "dev-credit-services.charter.com") && IS_DEV_MODE == "true") {
				fetch(BASE_URI + "/public/all.json")
					.then(response => response.json())
					.then((data: SiteConfig) => {
						console.log("got site config", data);
						this.site_config = data;
						this._has_config = true;

						this.handleConfigDependencies();
						resolve(this);
					})
					.catch((error) => {
						console.error("Failed to get site configuration", error);
						reject(this);
					});
			} else {
				fetch(BASE_URI + "/api/configuration/all")
					.then(response => response.json())
					.then((data: SiteConfig) => {
						console.log("got site config", data);
						this.site_config = data;
						this._has_config = true;

						this.handleConfigDependencies();
						resolve(this);
					})
					.catch((error) => {
						console.error("Failed to get site configuration", error);
						reject(this);
					});
			}
		});
	}
}

export default SiteConfigHandler;