import * as React from "react";
import Icon from "../../Common_Components/Shared_Page_Parts/Icon";
import { Allocation, BillerNotification } from "research";
import { BillerNotificationStatus } from "../../enums/research";

export type BillerNotificationStatusIconProps = {
	billerNotificationStatus: BillerNotificationStatus;
	allocations: Allocation[];
};

export function getNotificationStatus(allocations: Allocation[]): BillerNotificationStatus {
	return allocations && allocations.length > 0 ?
		Object.values(BillerNotificationStatus)
			// eslint-disable-next-line no-unexpected-multiline
			[
			allocations.reduce((countBillerNotifications: number, allocation: Allocation) => {
				return allocation.billerNotifications && countBillerNotifications + allocation.billerNotifications.length || countBillerNotifications;
			}, 0) == 0 ?
				Object.keys(BillerNotificationStatus).length-1
				:
				allocations.reduce((countBillerNotificationStatuses: number[], allocation: Allocation) => {
					for (const index in allocation.billerNotifications) {
						const billerNotification = allocation.billerNotifications[index];
						const i = Object.keys(BillerNotificationStatus).findIndex(status => status == billerNotification.billerNotificationStatus);
						countBillerNotificationStatuses[i]++;
					}
					return countBillerNotificationStatuses;
				}, new Array(Object.keys(BillerNotificationStatus).length).fill(0))
					.findIndex((statusCount, index) => {
						return statusCount > 0;
					})
			]
		:
		null;
}

export function BillerNotificationStatusIcon({allocations, billerNotificationStatus}: BillerNotificationStatusIconProps): React.ReactElement {
	let notificationStatusIcon: JSX.Element = null;

	if (billerNotificationStatus === BillerNotificationStatus.WAITING) {
		const most_recent_waiting = Math.max(...allocations.map(function(allocation: Allocation) {
			return Math.max(...allocation.billerNotifications.map(function(billerNotification: BillerNotification) {
				return new Date(billerNotification.createdTimestamp).getTime();
			}));
		}));

		let wait_time_elapsed = null;
		if (most_recent_waiting) {
			wait_time_elapsed = (new Date().getTime() - most_recent_waiting) / 1000;
		}

		const failed_cut_off = 7200; // 2 hours

		if (wait_time_elapsed && wait_time_elapsed > failed_cut_off) {
			notificationStatusIcon = <Icon title="Notification acknowledgement not received" colour="#ff1a1a" name="ki-x-alt" />;
		} else {
			notificationStatusIcon = <Icon title="Awaiting notification acknowledgement" colour="#218eff" name="ki-refresh" />;
		}
	}

	switch (billerNotificationStatus) {
	case BillerNotificationStatus.WAITING:
		// handled above
		break;
	case BillerNotificationStatus.NOTIFIED:
		notificationStatusIcon = <Icon title="Biller successfully notified" colour="#30a554" name="ki-checkmark" />;
		break;
	case BillerNotificationStatus.FAILED:
		notificationStatusIcon = <Icon title="Notification acknowledgement not received" colour="#ff1a1a" name="ki-x-alt" />;
		break;
	// eslint-disable-next-line no-fallthrough
	case null:
	case BillerNotificationStatus.NONE_SENT:
		notificationStatusIcon = <Icon title="No biller notifications sent" colour="#b8b8b8" name="ki-minus-alt" />;
		break;
	case BillerNotificationStatus.SKIPPED:
		notificationStatusIcon = <Icon title="Biller notifications are skipped" colour="#b8b8b8" name="ki-minus-alt" />;
		break;
	default:
		notificationStatusIcon = <Icon title="Unknown notification status" colour="#ff5e00" name="ki-question-circle" />;
	}
	
	return notificationStatusIcon;
}