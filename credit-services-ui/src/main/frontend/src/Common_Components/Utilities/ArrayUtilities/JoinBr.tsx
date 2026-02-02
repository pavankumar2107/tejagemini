import * as React from "react";

export function JoinBr<T>({list}: {list: T[]}): JSX.Element {
	return <>{list.map((item,idx) => (<span key={idx}>{item}{idx < list.length - 1 ? <br /> : <></>}</span>))}</>;
}