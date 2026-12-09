package com.cg.frontend.dto;

public class TitleAuthorDto {

    private String titleId;
    private String auId;
    private Integer auOrd;
    private Integer royaltyper;

    public String getTitleId() {
        return titleId;
    }

    public void setTitleId(String titleId) {
        this.titleId = titleId;
    }

    public String getAuId() {
        return auId;
    }

    public void setAuId(String auId) {
        this.auId = auId;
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