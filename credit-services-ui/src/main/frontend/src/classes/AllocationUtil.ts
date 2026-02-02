import { Allocation } from "research";

class AllocationUtil {
	public static equals = (allocationA: Allocation, allocationB: Allocation): boolean => 
		String(allocationA.ban) === String(allocationB.ban) &&
		String(allocationA.scDivId) === String(allocationB.scDivId);
}

export default AllocationUtil;