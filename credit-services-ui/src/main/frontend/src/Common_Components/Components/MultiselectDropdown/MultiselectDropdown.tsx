import * as React from "react";
import "./MultiselectDropdown.scss";
import Icon from "../../../Common_Components/Shared_Page_Parts/Icon";
import { Badge } from "react-bootstrap";

interface MultiselectDropdownProps {
    values: string[];
    onSelect(index: number): void;
}

interface MultiselectDropdownState {
    display_dropdown: boolean;
    selected: number[];
}

function arraysEqual(a: unknown[], b: unknown[]): boolean {
	if (a === b) return true;
	if (a == null || b == null) return false;
	if (a.length !== b.length) return false;
  
	a.sort();
	b.sort();
  
	for (let i = 0; i < a.length; ++i) {
		if (a[i] !== b[i]) return false;
	}
	return true;
}

function MultiselectDropdown(props: MultiselectDropdownProps): React.ReactElement {

	const initial_state: MultiselectDropdownState = {
		display_dropdown: false,
		selected: []
	};

	const [state, set_state] = React.useState(initial_state);
	const state_ref = React.useRef(state);
	state_ref.current = state;
    
	const wrapperRef = React.useRef(null);
	React.useEffect(() => {
		function handleClickOutside(event: MouseEvent): void {
			if (wrapperRef.current && !wrapperRef.current.contains(event.target)) {                
				const modified_state = { ...state_ref.current };
				modified_state.display_dropdown = false;
				set_state(modified_state);
			}
		}
        
		document.addEventListener("mousedown", handleClickOutside);
		return (): void => {
			document.removeEventListener("mousedown", handleClickOutside);
		};
	// eslint-disable-next-line react-hooks/exhaustive-deps
	}, [wrapperRef]);
    

	function handleClick(event: React.MouseEvent<HTMLDivElement, MouseEvent>): void {
		const modified_state = { ...state };
		modified_state.display_dropdown = true;
		set_state(modified_state);
	}
    
	function handleSelection(event: React.MouseEvent<HTMLDivElement, MouseEvent>): void {
		const target: HTMLDivElement = event.target as HTMLDivElement;
		//console.debug(target.getAttribute("data-selection-key"), event, target);
		const selected_index = parseInt(target.closest("div").getAttribute("data-selection-key"));
        
		const modified_state = { ...state };
        
		if (selected_index == -1) {
			const full_array = Array.from(Array(props.values.length).keys());

			if (arraysEqual(state.selected, full_array)) {
				modified_state.selected = [];
			} else {
				modified_state.selected = Array.from(Array(props.values.length).keys());
			}
		} else {
			const index_of_selected = state.selected.indexOf(selected_index);
			if (index_of_selected == -1) {
				modified_state.selected.push(selected_index);
			} else {
				modified_state.selected.splice(index_of_selected, 1);
			}
		}
        
		props.onSelect(selected_index);

		set_state(modified_state);
	}

	return (
		<div className="multiselect-dropdown">
			<div onClick={handleClick}>

				{
					state.selected.length > 0 ?
						<div className="selected">
							{
								state.selected.map(function (index) {
									return <Badge variant="secondary" key={index}>{props.values[index].remove_underscores()}</Badge>;
								})
							}
						</div>
						:
						<>Choose a status...</>
				}

				<Icon name="ki-chevron-down" colour="inherit" />
			</div>

			{
				state.display_dropdown ?
					<div ref={wrapperRef} onClick={handleSelection} className="dropdown">
						<div key={-1} data-selection-key={-1}>
							<span className="value" data-selection-key={-1}>
								{
									state.selected.length == props.values.length ? 
										<><Icon name="ki-list-close" colour="inherit"/> De-select All</>
										:
										<><Icon name="ki-list-expand" colour="inherit"/> Select All</>
								}
							</span>
						</div>

						{
							props.values.map(function (value: string, index) {
								return (
									<div key={index} data-selection-key={index}>
										<span className={"checkbox" + (state.selected.indexOf(index) != -1 ? " selected" : "")}>
											<Icon name="ki-checkmark" colour="green" />
										</span>
										<span className="value" data-selection-key={index}>{value.remove_underscores()}</span>
									</div>
								);
							})
						}
					</div>
					:
					""
			}
		</div>
	);
}

export default MultiselectDropdown;