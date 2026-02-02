package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

public class SearchParamsModel {
    @JsonIgnore
    public String getSearchIdentifier() {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(this.toString().getBytes());

            BigInteger bigInt = new BigInteger(1, digest);
            StringBuilder md5String = new StringBuilder(bigInt.toString(16));

            while(md5String.length() < 32 ){
                md5String.insert(0, "0");
            }

            return md5String.toString() + "-" + Instant.now().getEpochSecond(); // search is time-dependent, because new entries will affect the results
        } catch (NoSuchAlgorithmException ex) {
            throw new ValidationException("MD5 algorithm not found.");
        }
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
