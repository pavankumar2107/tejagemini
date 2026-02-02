import * as React from "react";
import { InputHTMLAttributes, useEffect, useRef, useState } from "react";

export type DebouncedInputProps = InputHTMLAttributes<HTMLInputElement> & {
	onChange: (value: string | number) => void;
	debounce: number;
	defaultValue?: string | number;
	onEnterPressed?: () => void;
	forceFocus?: boolean;
};

const terminatingKeys: string[] = ["Enter", "Escape"];

export function DebouncedInput({
	defaultValue,
	onChange,
	debounce,
	onEnterPressed,
	forceFocus,
	...props
}: DebouncedInputProps): JSX.Element {
	const ref = useRef<HTMLInputElement>(null);

	const [value, setValue] = useState(defaultValue);

	useEffect(() => {
		if (forceFocus !== undefined) {
			ref.current.focus();
		}
	}, [forceFocus]);

	useEffect(() => {
		setValue(defaultValue);
	}, [defaultValue]);

	useEffect(() => {
		const timeout = setTimeout((): void => {
			onChange(value);
		}, debounce);

		return (): void => clearTimeout(timeout);
		// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [value]);

	return (
		<input
			ref={ref}
			onChange={(e): void => {
				setValue(e.target.value);
			}}
			onKeyDown={(e: React.KeyboardEvent<HTMLInputElement>): void => {
				if (terminatingKeys.includes(e.key)) {
					e.currentTarget.blur();
					onEnterPressed && onEnterPressed();

					onChange(e.currentTarget.value);
				}
			}}
			value={value}
			{...props}
		/>
	);
}
