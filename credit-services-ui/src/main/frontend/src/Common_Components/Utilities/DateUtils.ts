export function dateFilter(epoch: number, filterValue: any): boolean {
	let valid: boolean;

	if (!filterValue[0]) {
		if (!filterValue[1]) {
			valid = true;
		} else {
			valid = epoch <= Date.parse(filterValue[1]);
		}
	} else if (!filterValue[1]) {
		valid = epoch >= Date.parse(filterValue[0]);
	} else {
		valid =
			epoch >= Date.parse(filterValue[0]) &&
			epoch <= Date.parse(filterValue[1]);
	}

	return valid;
}