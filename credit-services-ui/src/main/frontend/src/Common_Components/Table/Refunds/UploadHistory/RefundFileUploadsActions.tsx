import {RefundFileUploadRecord} from "../../../../Refund_Portal/UploadHistory/Refunds_UploadHistory";
import {
    RefundFileUploadHistoryTableAction
} from "../../../../Refund_Portal/Shared_Components/RefundFileUploadHistoryTable/RefundFileUploadHistoryTable";
import * as React from "react";
import {Button} from "react-bootstrap";

export function RefundFileUploadsActions(record: RefundFileUploadRecord, actions: RefundFileUploadHistoryTableAction[]) {
    return (
        <div
            className="d-inline-block"
            onClick={(e: React.MouseEvent): void => {
                e.preventDefault();
                e.stopPropagation();
            }}>
            {
                actions.map(function (action: RefundFileUploadHistoryTableAction, index: number) {
                    if (action.show) {
                        if (!action.show(record)) {
                            return;
                        }
                    }
                    return (
                        <>
                            <span key={index}>
                                {
                                    action.component ? action.component(record) :
                                        <Button
                                            size="sm"
                                            variant={action.colour as "info" || "info"}
                                            onClick={
                                                ((e: React.MouseEvent): void => {
                                                    action.action(e, record);
                                                })
                                            }
                                            disabled={action.disabled ? action.disabled(record) : false}>
                                            {action.text}
                                        </Button>
                                }
                            </span>
                            {actions.length - 1 > index ? <>&nbsp;</> : ""}
                        </>
                    );
                })
            }
        </div>
    );
}