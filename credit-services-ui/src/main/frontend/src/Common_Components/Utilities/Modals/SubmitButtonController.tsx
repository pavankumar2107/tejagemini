import inline_spinner from "!!raw-loader!../../Shared_Page_Parts/Assets/Images/rings.svg";

export class SubmitButtonController {
	private target: HTMLButtonElement;

	constructor(event: React.FormEvent<HTMLButtonElement>) {
		if (!(event.target instanceof HTMLButtonElement)) {
			return;
		}

		const target: HTMLButtonElement = event.target as HTMLButtonElement;

		if (target.children.length > 0) {
			if (target.children[0] instanceof SVGSVGElement) {
				if (target.children[0].outerHTML === inline_spinner) {
					// submission already in progress
					return;
				}
			}
		}

		target.classList.add("in-progress");

		this.target = target;
	}

	public done(): void {
		this.target.classList.remove("in-progress");
	}
}

export default SubmitButtonController;