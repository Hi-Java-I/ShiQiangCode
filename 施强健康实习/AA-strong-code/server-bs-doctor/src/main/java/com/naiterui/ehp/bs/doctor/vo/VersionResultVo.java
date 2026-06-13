package com.naiterui.ehp.bs.doctor.vo;

import com.naiterui.ehp.bs.doctor.dto.UpdateVersionDetailDTO;

import java.io.Serializable;
import java.util.List;

public class VersionResultVo implements Serializable {

    private static final long serialVersionUID = 8972161900210716043L;
    
    //0 最新版本  1 建议升级  2 强制升级
    private Integer result;
    private String url ;
    private String prompt ;
    //最新版本号
    private String lastVerNum;
    //最新版本大小
    private String lastVerSize;

    private List<UpdateVersionDetailDTO> updateVersionDetailList;

    public List<UpdateVersionDetailDTO> getUpdateVersionDetailList() {
        return updateVersionDetailList;
    }

    public void setUpdateVersionDetailList(List<UpdateVersionDetailDTO> updateVersionDetailList) {
        this.updateVersionDetailList = updateVersionDetailList;
    }

    public Integer getResult() {
        return result;
    }

    public void setResult(Integer result) {
        this.result = result;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getLastVerNum() {
        return lastVerNum;
    }

    public void setLastVerNum(String lastVerNum) {
        this.lastVerNum = lastVerNum;
    }

    public String getLastVerSize() {
        return lastVerSize;
    }

    public void setLastVerSize(String lastVerSize) {
        this.lastVerSize = lastVerSize;
    }

}