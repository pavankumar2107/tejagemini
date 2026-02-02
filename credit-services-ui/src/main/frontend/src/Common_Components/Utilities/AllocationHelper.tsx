import { Allocation } from "research";

export function safelySumAllocations(allocations: Allocation[]): number {
	return allocations.reduce((sum, alloc) => sum + Math.round(alloc.amount * 100), 0) / 100;
}
export function safelyAdd(number1: number, number2: number): number {
	return (Math.round(100 * number1) + Math.round(100 * number2)) / 100;
}
export function combineAllocations(...allocations: Allocation[][]): Allocation[] {
	return allocations.reduce((combined, allocation) => allocation.concat(combined), []);
}
export function resolveBillerInstanceId(billerInstanceId: string | null, allocation: Allocation): string {
	return billerInstanceId || allocation?.ban?.slice(-4);
}