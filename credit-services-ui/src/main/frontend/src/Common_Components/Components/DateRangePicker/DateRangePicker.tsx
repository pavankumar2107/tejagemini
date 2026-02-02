import * as React from "react";
import * as moment from "moment";

import { Form } from "react-bootstrap";

import DayPickerInput from "react-day-picker/DayPickerInput";
import "react-day-picker/lib/style.css";

import "./DateRangePicker.css";
//import { Modifier } from "react-day-picker/types/common";

export interface DateRangePickerProps {
	from_text: string;
	to_text: string;
	className?: string;
	from?: Date;
	to?: Date;
	extraInstructions?: boolean;
	disable_before?: Date;
	start_date_limit?: Date;
	setFromCallback?: (newDate: Date) => void;
	fromChangeCallback?: (newDate: Date) => void;
	toChangeCallback?: (newDate: Date) => void;
	durationCallback?: (newDurationDays: number) => void;
	maxDuration?: number;
}

function DateRangePicker(props: DateRangePickerProps): React.ReactElement {
	const [state, set_state] = React.useState({
		from: props.from ? props.from : undefined as Date,
		to: props.to ? props.to : undefined as Date,
		date_range_text_helper: ""
	});

	function update_duration(from: Date, to: Date): void {

		let duration_string = "";

		if (from != undefined && to != undefined) {
			const from_date = from;
			const to_date = to;

			if (from_date instanceof Date && !Number.isNaN(Number(from_date)) && to_date instanceof Date && !Number.isNaN(Number(to_date))) {
				// EPS-7819 - 'to' Date is inclusive, when both dates selected start duration at 1 day. ex: (from:6/1/22 to:6/1/22 = 1 day)
				const duration = moment.duration(new Date(to_date).getTime() - new Date(from_date).getTime()).add(1,"days");
				
				props.durationCallback(duration.asDays());
				duration_string = "(" + duration.humanize() + ")";
			}
		} else if (from instanceof Date && !Number.isNaN(Number(from))) {
			const duration = moment.duration(new Date().getTime() - new Date(from).getTime());
			props.durationCallback(duration.asDays());
		} else {
			props.durationCallback(null);
		}

		set_state({
			from: from,
			to: to,
			date_range_text_helper: duration_string
		});
	}

	React.useEffect(() => {
		update_duration(props.from, props.to);
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [props.from, props.to]);

	function handleFromChange(from: Date, _modifiers: never, dayPickerInput: DayPickerInput): void {
		// Change the from date and focus the "to" input field
		const input =  dayPickerInput.getInput() as HTMLInputElement;
		props.fromChangeCallback && props.fromChangeCallback(from);
	}

	function handleToChange(to: Date, _modifiers: never, dayPickerInput: DayPickerInput): void {
		props.toChangeCallback && props.toChangeCallback(to);
	}

	let from = state.from;
	let to = state.to;
	
	const modifiers = {
		start: from,
		end: to
	};

	return (
		<>
			<div className={`InputFromTo ${props.className}`}>
				<span className="InputFromTo-from">
					{
						props.extraInstructions ?
							<span className="date-extra-instruction">Start Date:</span>
							:
							""
					}
					<DayPickerInput

						ref={
							function(el): void {
								if (el == null) {
									return;
								}
								from = new Date(el.props.value);
							}
						}
						value={from}
						
						placeholder={props.from_text}
						format="LL"
						hideOnDayClick={false}
						clickUnselectsDay={true}

						dayPickerProps={{
							selectedDays: [from, { from, to }],
							disabledDays: { 
								after: props.start_date_limit ? props.start_date_limit : to,
								before: props.disable_before
							},
							toMonth: to,
							month: to,
							modifiers,
							numberOfMonths: 1
						}}
					
						onDayChange={handleFromChange}
					/>
					<div className="timerange">(00:00:00 UTC)</div>
				</span>
				<span className="DateRangePicker-divider">
					{" "}
				—
					{" "}
				</span>
				<span className="InputFromTo-to">
					{
						props.extraInstructions ?
							<span className="date-extra-instruction">End Date:</span>
							:
							""
					}
					<DayPickerInput
						ref={
							function(el): void {
								if (el == null) {
									return;
								}
								to = new Date(el.props.value);
							}
						}
						value={to || ""}
						placeholder={props.to_text}
						format="LL"
						hideOnDayClick={false}
						clickUnselectsDay={true}
						
						dayPickerProps={{
							selectedDays: [to, { from, to }],
							disabledDays: { before: from },
							modifiers,
							month: from,
							fromMonth: from,
							numberOfMonths: 1
						}}
						
						onDayChange={handleToChange}
					/>
					<div className="timerange">(23:59:59 UTC)</div>
				</span>
			</div>
			<Form.Text className={"text-muted"}>{state.date_range_text_helper}</Form.Text>
		</>
	);
}

export default DateRangePicker;