export function unique<T>(value: T, index: number, array: T[]): boolean {
	return array.indexOf(value) === index;
}

export function flatten<T>(arr: T[][]): T[] {
	const flattenedArray: T[] = [];

	for( const item of arr ){
		flattenedArray.push(...item);
	}

	return flattenedArray;
}

export function sortDates(arr: string[]): string[] {
	return arr.sort(
		(dataA, dataB) => Date.parse(dataA) - Date.parse(dataB)
	);
}

export function datetimeToDate(datetimes: string[]): string[] {
	return datetimes.map(
		date => new Date(date).toISOString().substring(0, 10)
	);
}

export const arrayToMap = <T, K extends keyof any>(list: T[], getKey: (item: T) => K) =>
	list.reduce((previous, currentItem) => {
		const group = getKey(currentItem);
		if (!previous[group]) previous[group] = [];
		previous[group].push(currentItem);
		return previous;
	}, {} as Record<K, T[]>);