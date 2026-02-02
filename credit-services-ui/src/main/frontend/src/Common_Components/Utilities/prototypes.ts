import { CreditCard } from "research";
import { CreditCardExpiry } from "../../classes/common";

String.prototype.remove_underscores = function (): string {
	return this.replace(/_/g, " ");
};

String.prototype.fixLocalBaseUri = function (): string {
	return this.replace(new RegExp("^https://localhost:9042"), "");
};

String.prototype.is_empty = function(): boolean {
	return (this.length === 0 || !this.trim());
};

String.prototype.remove_sensitive_cc_info = function(cc?: CreditCard): string {
	const regex = /(?:\d[ -]*?){13,16}/g;

	if (regex.test(this)) {
		const str = this.replaceAll(regex, "").trim();
		return `${str} ${cc?.cardType} *${cc?.cardLastFour}`;
	}
	
	return this;
};

Number.prototype.format_money = function(): string {
	return this.toLocaleString(undefined, {minimumFractionDigits: 2, maximumFractionDigits: 2});
};

Number.prototype.format_number = function(): string {
	return this.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
};

Date.prototype.toUTCDateTimeString = function(multiline?: boolean): string {
	const thisDate = this as Date; // phooey typescript
	return thisDate.toUTCDateString() + ", " + thisDate.toUTCTimeString();
};
Date.prototype.toUTCDateString = function(): string {
	const thisDate = this as Date; // phooey typescript
	return (thisDate.getUTCMonth()+1) + "/" + thisDate.getUTCDate() + "/" + thisDate.getUTCFullYear();
};
Date.prototype.toUTCTimeString = function(): string {
	const thisDate = this as Date; // phooey typescript

	let hours = thisDate.getUTCHours();
	const minutes = thisDate.getUTCMinutes();
	const seconds = thisDate.getUTCSeconds();
	let period = null;

	if (hours >= 12) {
		hours = hours - 12;
		period = "PM";
	} else {
		if (hours == 0) {
			hours = 12;
		}
		period = "AM";
	}

	return (
		hours.toString().padStart(2, "0") +
		":" +
		minutes.toString().padStart(2, "0") +
		":" +
		seconds.toString().padStart(2, "0") +
		" " +
		period
	);
};