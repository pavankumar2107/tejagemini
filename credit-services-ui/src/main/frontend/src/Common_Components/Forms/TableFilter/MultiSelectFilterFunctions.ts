import { Row } from "@tanstack/react-table";

export const basicMultiSelectFilter = <T>(row: Row<T>, columnId: string, filterValues: T[]): boolean => filterValues.length === 0 || filterValues.includes( row.getValue(columnId) );