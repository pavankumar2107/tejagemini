/* eslint-disable @typescript-eslint/no-explicit-any */

export class CreditCardExpiry {
	year: number;
    month: number;

    constructor(creditCardExpiry: CreditCardExpiry) {
		if (creditCardExpiry != null) {
			this.year = creditCardExpiry.year && creditCardExpiry.year || null;
			this.month = creditCardExpiry.month && creditCardExpiry.month || null;
		}
    }
    
    format_expiry(): string {
		if (this.month && this.year) {
			return `${this.month.toString().padStart(2, "0")}/${this.year.toString()}`;
		} else {
			return "N/A";
		}
    }
}

export function basicClone<T>(data: T): T{
	return JSON.parse(JSON.stringify(data)) as T;
}

export class CloneUtil {
	public static clone<T>(item: any): T {
		if (!item) { return item; } // null, undefined values check
	
		const types = [ Number, String, Boolean ];
		let result;
	
		// normalizing primitives if someone did new String('aaa'), or new Number('444');
		types.forEach(function(type) {
			if (item instanceof type) {
				result = type( item );
			}
		});
	
		if (typeof result == "undefined") {
			if (Object.prototype.toString.call( item ) === "[object Array]") {
				result = [];
				item.forEach(function(child: any, index: number, array: any) { 
					result[index] = CloneUtil.clone( child );
				});
			} else if (typeof item == "object") {
				// testing that this is DOM
				if (item.nodeType && typeof item.cloneNode == "function") {
					result = item.cloneNode( true );    
				} else if (!item.prototype) { // check that this is a literal
					if (item instanceof Date) {
						result = new Date(item);
					} else {
						// it is an object literal
						result = {};
						for (const i in item) {
							(result as any)[i] = CloneUtil.clone( item[i] );
						}
					}
				} else {
					result = item;
				}
			} else {
				result = item;
			}
		}
	
		return result;
	}	
}