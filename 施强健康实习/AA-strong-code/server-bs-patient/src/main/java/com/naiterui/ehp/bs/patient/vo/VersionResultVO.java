package com.naiterui.ehp.bs.patient.vo;

import java.io.Serializable;

public class VersionResultVO implements Serializable {

    private static final long serialVersionUID = 8972161900210716043L;

    // 0 最新版本 1 建议升级 2 强制升级
    private Integer result;
    private String url;
    private String prompt;
    // 最新版本号
    private String lastVerNum;
    // 最新版本大小
    private String lastVerSize;

    public Integer getResult() {
        return this.result;
    }

    public void setResult(Integer result) {
        this.result = result;
    }

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPrompt() {
        return this.prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getLastVerNum() {
        return this.lastVerNum;
    }

    public void setLastVerNum(String lastVerNum) {
        this.lastVerNum = lastVerNum;
    }

    public String getLastVerSize() {
        return this.lastVerSize;
    }

    public void setLastVerSize(String lastVerSize) {
        this.lastVerSize = lastVerSize;
    }

}