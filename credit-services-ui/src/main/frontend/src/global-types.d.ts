import { CreditCard } from "research";

export {};

// START prototype modifications

declare global {
	interface String {
		remove_underscores(): string;
		fixLocalBaseUri(): string;
	}
	interface String {
		is_empty(): boolean;
		remove_sensitive_cc_info(cc?: CreditCard): string;
	}
	interface Number {
		format_money(): string;
		format_number(): string;
	}
	interface Date {
		toUTCDateTimeString(): string;
		toUTCDateString(): string;
		toUTCTimeString(): string;
	}
}