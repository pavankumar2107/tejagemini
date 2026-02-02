package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * Read-Only. Represents the customer account associated with the stored payment method.
 */

@Validated
@NoArgsConstructor
public class AccountResource {
    @JsonProperty("billerAccountNumber")
    private String billerAccountNumber = null;

    @JsonProperty("spcDivisionNumber")
    private String spcDivisionNumber = null;

    @JsonProperty("soloAccountId")
    private Long soloAccountId = null;

    @JsonProperty("statementCode")
    private Long statementCode = null;

    public AccountResource(String billerAccountNumber, String spcDivisionNumber, Long soloAccountId) {
        this.billerAccountNumber = billerAccountNumber;
        this.spcDivisionNumber = spcDivisionNumber;
        this.soloAccountId = soloAccountId;
    }

    public AccountResource billerAccountNumber(String billerAccountNumber) {
        this.billerAccountNumber = billerAccountNumber;
        return this;
    }

    /**
     * Get billerAccountNumber
     *
     * @return billerAccountNumber
     **/
    public String getBillerAccountNumber() {
        return billerAccountNumber;
    }

    public void setBillerAccountNumber(String billerAccountNumber) {
        this.billerAccountNumber = billerAccountNumber;
    }

    public AccountResource spcDivisionNumber(String spcDivisionNumber) {
        this.spcDivisionNumber = spcDivisionNumber;
        return this;
    }

    /**
     * Get spcDivisionNumber
     *
     * @return spcDivisionNumber
     **/
    public String getSpcDivisionNumber() {
        return spcDivisionNumber;
    }

    public void setSpcDivisionNumber(String spcDivisionNumber) {
        this.spcDivisionNumber = spcDivisionNumber;
    }

    public AccountResource soloAccountId(Long soloAccountId) {
        this.soloAccountId = soloAccountId;
        return this;
    }

    /**
     * Get soloAccountId
     *
     * @return soloAccountId
     **/
    public Long getSoloAccountId() {
        return soloAccountId;
    }

    public void setSoloAccountId(Long soloAccountId) {
        this.soloAccountId = soloAccountId;
    }

    public AccountResource statementCode(Long statementCode) {
        this.statementCode = statementCode;
        return this;
    }

    /**
     * Get statementCode
     *
     * @return statementCode
     **/
    public Long getStatementCode() {
        return statementCode;
    }

    public void setStatementCode(Long statementCode) {
        this.statementCode = statementCode;
    }

    @Override
    public int hashCode() {
        return Objects.hash(billerAccountNumber, spcDivisionNumber, soloAccountId, statementCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        AccountResource account = (AccountResource) o;
        return Objects.equals(this.billerAccountNumber, account.billerAccountNumber) &&
                Objects.equals(this.spcDivisionNumber, account.spcDivisionNumber) &&
                Objects.equals(this.soloAccountId, account.soloAccountId) &&
                Objects.equals(this.statementCode, account.statementCode);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
