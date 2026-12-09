package com.cg.bookstore_frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TitleAuthorDto {

    private String auId;
    private String titleId;
    private Integer auOrd;
    private Integer royaltyper;

    public TitleAuthorDto() {
    }

    public TitleAuthorDto(String auId, String titleId, Integer auOrd, Integer royaltyper) {
        this.auId = auId;
        this.titleId = titleId;
        this.auOrd = auOrd;
        this.royaltyper = royaltyper;
    }

    public String getAuId() {
        return auId;
    }

    public void setAuId(String auId) {
        this.auId = auId;
    }

    public String getTitleId() {
        return titleId;
    }

    public void setTitleId(String titleId) {
        this.titleId = titleId;
    }

    public Integer getAuOrd() {
        return auOrd;
    }

    public void setAuOrd(Integer auOrd) {
        this.auOrd = auOrd;
    }

    public Integer getRoyaltyper() {
        return royaltyper;
    }

    public void setRoyaltyper(Integer royaltyper) {
        this.royaltyper = royaltyper;
    }
}