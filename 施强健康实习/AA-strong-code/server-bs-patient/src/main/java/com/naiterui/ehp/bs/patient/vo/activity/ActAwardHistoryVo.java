package com.naiterui.ehp.bs.patient.vo.activity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

public class ActAwardHistoryVo implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -5558023319836206323L;
    private String nickName;
    private String headImgUrl;
    private String prizeCode;

    @JsonInclude(Include.NON_NULL)
    private String isSuccess;
    @JsonInclude(Include.NON_NULL)
    private String isHistory;
    @JsonInclude(Include.NON_NULL)
    private String isAddress;

    public String getNickName() {
        return this.nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getHeadImgUrl() {
        return this.headImgUrl;
    }

    public void setHeadImgUrl(String headImgUrl) {
        this.headImgUrl = headImgUrl;
    }

    public String getPrizeCode() {
        return this.prizeCode;
    }

    public void setPrizeCode(String prizeCode) {
        this.prizeCode = prizeCode;
    }

    public String getIsHistory() {
        return this.isHistory;
    }

    public void setIsHistory(String isHistory) {
        this.isHistory = isHistory;
    }

    public String getIsAddress() {
        return this.isAddress;
    }

    public void setIsAddress(String isAddress) {
        this.isAddress = isAddress;
    }

    public String getIsSuccess() {
        return this.isSuccess;
    }

    public void setIsSuccess(String isSuccess) {
        this.isSuccess = isSuccess;
    }

}
