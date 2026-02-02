import { CreditCardChargeback, Allocation } from "../interfaces/research";

export class ChargebackClass {
	public static requiresManualAllocation(chargeback: CreditCardChargeback): boolean {
		if (chargeback.allocations?.length == 0 || chargeback.manualAllocationRequired == true) {
			return true;
		}
		return false;
	}
}