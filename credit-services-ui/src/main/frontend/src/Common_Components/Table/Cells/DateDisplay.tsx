import * as React from "react";
// add one more parameter date as string which can be null
export function DateDisplay({datetime, dateString}: {datetime?: number | string | Date, dateString?: string | null}): JSX.Element {
	let date;
	let time
	if (dateString) {
		date = dateString;
	}else{
		const dateTimeArray: string[] = new Date(datetime)
		.toLocaleString()
		.split(",");
		date = dateTimeArray[0] + ",";
		time = dateTimeArray[1];
	}
	return (
		<>
			<span className="date-field">{date}</span>
			<br />
			<span className="date-field">{time}</span>
		</>
	);
}