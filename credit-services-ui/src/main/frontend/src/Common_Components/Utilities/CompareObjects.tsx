function CompareObjects(o1: Record<string, unknown>, o2: Record<string, unknown>): boolean {
    for (const p in o1) {
        if (Object.prototype.hasOwnProperty.call(o1, p)) {
            if(o1[p] !== o2[p]) {
                return false;
            }
        }
    }
    for (const p in o2) {
        if (Object.prototype.hasOwnProperty.call(o2, p)) {
            if(o1[p] !== o2[p]) {
                return false;
            }
        }
    }
    return true;
}

export default CompareObjects;