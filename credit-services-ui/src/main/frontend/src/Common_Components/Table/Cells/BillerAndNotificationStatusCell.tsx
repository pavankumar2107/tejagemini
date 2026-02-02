import * as React from 'react';
import {
	BillerNotificationStatusIcon,
	BillerNotificationStatusIconProps,
	getNotificationStatus,
} from "../../Utilities/BillerNotificationStatusIcon";
import { BillerNotificationStatus } from "../../../enums/research";
import { Allocation } from "research";

export type BillerAndNotificationStatusProps = {
	allocations: Allocation[];
	children: React.ReactNode;
}

export function BillerAndNotificationStatusCell({allocations, children}: BillerAndNotificationStatusProps): JSX.Element {
	const billerNotificationStatus = getNotificationStatus(allocations);

	return (
		<pre className="mb-0">
			{
				billerNotificationStatus === BillerNotificationStatus.SKIPPED
					? billerNotificationStatus
					:
					<>
						{children}
						&nbsp;
						<BillerNotificationStatusIcon allocations={allocations} billerNotificationStatus={billerNotificationStatus} />
					</>
			}
		</pre>
	);
}