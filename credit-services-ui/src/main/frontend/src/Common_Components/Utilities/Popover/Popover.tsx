import * as React from "react";
import { Children, useEffect, useRef, useState } from "react";

import "./styles.css";

type PopoverProps = {
	children: React.ReactNode;
	forceClose?: boolean;
	onClose?: () => void;
	onOpen?: () => void;
	parentSelector?: string;
}

export function Popover(props: PopoverProps): JSX.Element {
	const floatingRef = useRef<HTMLDivElement>();
	const anchorRef = useRef<HTMLDivElement>();

	const [isOpen, setIsOpen] = useState(false);

	const children = Children.toArray(props.children);

	function calculateAndSetPopoverPosition(): void{
		if( floatingRef && anchorRef ){
			let referencePosition;

			if( props.parentSelector ){
				const parentElement = anchorRef.current.closest(props.parentSelector);

				if( parentElement !== null ){
					referencePosition = parentElement.getBoundingClientRect();
				}else{
					referencePosition = anchorRef.current.getBoundingClientRect();
				}
			}else{
				referencePosition = anchorRef.current.getBoundingClientRect();
			}

			const popoverWidth = floatingRef.current.getBoundingClientRect().width;

			const xAdjustment = (popoverWidth - referencePosition.width) / 2;

			floatingRef.current.style.left = `${referencePosition.left + window.scrollX - xAdjustment}`;
			floatingRef.current.style.top = `${referencePosition.top + window.scrollY - 35}`;
		}
	}

	useEffect(() => {
		calculateAndSetPopoverPosition();
	});

	useEffect(() => {
		if( props.forceClose && isOpen ){
			setIsOpen(false);
			props.onClose && props.onClose();
		}
	}, [isOpen, props.forceClose]);

	useEffect(() => {
		if( isOpen ){
			calculateAndSetPopoverPosition();

			// eslint-disable-next-line @typescript-eslint/ban-ts-ignore
			// @ts-ignore
			floatingRef.current.showPopover();

			props.onOpen();
		}else{
			// eslint-disable-next-line @typescript-eslint/ban-ts-ignore
			// @ts-ignore
			floatingRef.current.hidePopover();
		}
	}, [isOpen]);

	useEffect(() => {
		if( floatingRef?.current ){
			floatingRef.current.addEventListener( "toggle", (e) => {
				// eslint-disable-next-line @typescript-eslint/ban-ts-ignore
				// @ts-ignore
				if( e.newState === "closed" ){
					setIsOpen(false);
				}
			});
		}
	}, [floatingRef]);

	return (
		<>
			<div ref={anchorRef} onClick={(): void => setIsOpen(true)} className="d-inline-block">
				{children[0]}
			</div>
				<div
					{...{"popover":""}}
					className="popovers"
					ref={floatingRef}
				>
					{children[1]}
				</div>
		</>
	);
}
