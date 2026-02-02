export function getDateDaysAgo(daysAgo: number, resetTime = true): Date {
	const date = new Date(Date.now() - daysAgo * 24 * 60 * 60 * 1000);
	if (resetTime) {
		//dateRangePicker defaults selected date hour to 12, here we are mimicing that
		date.setHours(12, 0, 0, 0);
	}
	return date;
}

export function getDateMonthsAgo(months: number): Date {
	const d = new Date();
	const day = d.getDate();
	d.setMonth(d.getMonth() - months);
	if (d.getDate() != day) d.setDate(0);
	d.setHours(0, 0, 0, 0);

	return d;
}
