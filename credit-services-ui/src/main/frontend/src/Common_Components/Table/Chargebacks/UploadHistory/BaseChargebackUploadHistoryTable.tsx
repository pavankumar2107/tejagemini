import * as React from "react";
import "../../../../Chargeback_Portal/Shared_Components/ChargebackFileUploadHistoryTable/ChargebackFileUploadHistoryTable.scss";
import "react-bootstrap-table-next/dist/react-bootstrap-table2.min.css";
import {
    ChargebackFileUploadRecord, ChargebackFileUploadStatus,
    ChargebackFileUploadStatusIcons, ChargebackParseError
} from "../../../../Chargeback_Portal/UploadHistory/Chargebacks_UploadHistory";
import {createColumnHelper, Row} from "@tanstack/react-table";
import {
    ChargebackUploadHistoryTableData,
    mapChargebackUploadHistoryToTableData
} from "./ChargebackUploadHistoryToTableData";
import {Badge, Button, Container} from "react-bootstrap";
import Icon from "../../../Shared_Page_Parts/Icon";
import {
    ChargebackFileUploadHistoryTableAction
} from "../../../../Chargeback_Portal/Shared_Components/ChargebackFileUploadHistoryTable/ChargebackFileUploadHistoryTable";
import {BaseTable} from "../../BaseTable";
import CreditServicesGlobals from "../../../../interfaces/global";
import {UploadHistoryFailedRecords} from "../UploadHistoryFailedRecords";
import DFR_CHARGEBACK_STRING = CreditServicesGlobals.DFR_CHARGEBACK_STRING;
import {basicMultiSelectFilter} from "../../../Forms/TableFilter/MultiSelectFilterFunctions";

export type BaseChargebackUploadHistoryTableProps = {
    chargebackFileUploadRecords: ChargebackFileUploadRecord[],
    actions: ChargebackFileUploadHistoryTableAction[],
    id: string
}

export function BaseChargebackUploadHistoryTable({chargebackFileUploadRecords, actions, id}: BaseChargebackUploadHistoryTableProps): JSX.Element {



    function expand_row(row: ChargebackFileUploadRecord): JSX.Element {
        return <UploadHistoryFailedRecords row={row} fileType={"chargeback"}/>
    }

    const tableData = chargebackFileUploadRecords.map((uploadRecord) =>
        mapChargebackUploadHistoryToTableData(uploadRecord)
    );

    const columnHelper = createColumnHelper<ChargebackUploadHistoryTableData>();

    const chargebackUploadHistoryColumns = [
        columnHelper.accessor("fileName", {
            header: "Filename",
            cell: (info) => {
                return (
                    <pre className="mb-0 pre-wrap force-word-break">
						{info.getValue()}
					</pre>
                );
            },
            meta: {
                simpleHeaderName: "Filename"
            }
        }),
        columnHelper.accessor("status", {
            header: "Status",
            cell: (info) => {
                return (
                    <div className="chargeback-file-success-failure-record">
                        <Badge className={`record-${info.getValue() && info.getValue().toLowerCase()}`} variant="secondary">
                            {
                                info.getValue() ?
                                    <>
                                        <Icon
                                            name={ChargebackFileUploadStatusIcons[info.getValue()]}
                                        />
                                        &nbsp;
                                    </>
                                    :
                                    ""
                            }
                            <span>{info.getValue() ? info.getValue() : "UNKNOWN"}</span>
                        </Badge>
                        {
                            info.getValue() == ChargebackFileUploadStatus.FAIL ?
                                <pre className="mb-0 chargeback-file-record-error-details">
									{info.row.original.uploadRecord.error_details && info.row.original.uploadRecord.error_details || <em>Unknown Error</em>}
								</pre>
                                :
                                ""
                        }
                    </div>
                );
            },
            meta: {
                simpleHeaderName: "Status",
                filterVariant: "select-multi"
            },
            enableSorting: false,
            filterFn: basicMultiSelectFilter,
        }),
        columnHelper.accessor("uploadRecord", {
            header: "Chargeback Records",
            cell: (info) => {
                return (
                    <pre className="mb-0">
						TOTAL:			{info.getValue().total_records_count}<br />
						PROCESSED:		{info.getValue().processed_records_count}<br />
						UNPROCESSED:		{(info.getValue().unprocessed_records_count)}<br />
						FAILED REFUNDS:		{(info.getValue().failed_refunds_records_count)}<br />
						NUMBER OF ERRORS:	{info.getValue().failed_records_count}
					</pre>
                );
            },
            meta: {
                simpleHeaderName: "Chargeback Records"
            },
            enableSorting: false,
            enableColumnFilter: false
        }),
        columnHelper.accessor("uploader", {
            header: "Uploader & Timestamp",
            cell: (info) => {
                return (
                    <div className="chargebacks-records-uploader">
                        {info.row.original.uploadRecord.filename.includes(DFR_CHARGEBACK_STRING) ?
                            <Badge variant="info">Automated Download</Badge> :
                            <Badge
                                variant="secondary">{info.getValue()?.name && info.getValue().name.combined_name ||
                                <em>Unknown Name</em>} ({info.getValue()?.ID})</Badge>}
                            <Badge
                                variant="dark">{new Date(info.row.original.uploadRecord.upload_timestamp).toUTCDateTimeString()}</Badge>
                        </div>
                );
            },
            meta: {
                simpleHeaderName: "Uploader & Timestamp"
            },
            enableSorting: false,
            enableColumnFilter: false
        }),
        columnHelper.accessor("uploadRecord", {
            header: "Actions",
            cell: (info) => {
                return (
                    <div
                        className="d-inline-block"
                        onClick={(e: React.MouseEvent): void => {
                            e.preventDefault();
                            e.stopPropagation();
                        }}>
                        {
                            actions.map(function (action: ChargebackFileUploadHistoryTableAction, index: number) {
                                if (action.show) {
                                    if (!action.show(info.getValue())) {
                                        return;
                                    }
                                }
                                return (
                                    <>
										<span key={index}>
											{
                                                action.component ? action.component(info.getValue()) :
                                                    <Button
                                                        size="sm"
                                                        variant={action.colour as "info" || "info"}
                                                        onClick={
                                                            ((e: React.MouseEvent): void => {
                                                                action.action(e, info.getValue());
                                                            })
                                                        }
                                                        disabled={action.disabled ? action.disabled(info.getValue()) : false}>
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
            },
            meta: {
                simpleHeaderName: "Actions"
            },
            enableSorting: false,
            enableColumnFilter: false
        })
    ]

    return (
        <div id={id} className="mt-2">
            <Container fluid={true}>
                <BaseTable
                    columns={chargebackUploadHistoryColumns}
                    data={tableData}
                    getRowCanExpand={(): boolean => true}
                    renderSubComponent={({row}: {
                        row: Row<ChargebackUploadHistoryTableData>;
                    }): JSX.Element =>
                        row.original.uploadRecord.failed_records_count > 0 ?
                        expand_row(row.original.uploadRecord) :
                        <em>No errors.</em>
                    }
                />
            </Container>
        </div>
    )
}