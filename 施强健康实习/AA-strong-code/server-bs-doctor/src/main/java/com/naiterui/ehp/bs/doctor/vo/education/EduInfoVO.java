package com.naiterui.ehp.bs.doctor.vo.education;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 宣教VO

 * @version 2017年3月29日 by wangchuan [2.16修改]
 */
@ApiModel(value = "EduInfoVO", description = "宣教VO")
public class EduInfoVO implements Serializable {
    private static final long serialVersionUID = -3356545401191916527L;

    @ApiModelProperty(value = "宣教ID")
    private Long eduId;             // 宣教id

    @ApiModelProperty(value = "宣教标题")
    private String eduTitle;        // 宣教标题

    @ApiModelProperty(value = "宣教来源")
    private String eduOrigin;       // 宣教来源

    @ApiModelProperty(value = "宣教URL")
    private String eduUrl;          // 宣教URL

    @ApiModelProperty(value = "宣教阅读次数")
    private int readCount;         // 患者阅读数

    @ApiModelProperty(value = "宣教患者阅读人数")
    private int readersNumber;

    public EduInfoVO() {
        super();
    }

    public EduInfoVO(Long eduId, String eduTitle, String eduOrigin, String eduUrl) {
        super();
        this.eduId = eduId;
        this.eduTitle = eduTitle;
        this.eduOrigin = eduOrigin;
        this.eduUrl = eduUrl;
    }

    public Long getEduId() {
        return eduId;
    }

    public void setEduId(Long eduId) {
        this.eduId = eduId;
    }

    public String getEduTitle() {
        return eduTitle;
    }

    public void setEduTitle(String eduTitle) {
        this.eduTitle = eduTitle;
    }

    public String getEduOrigin() {
        return eduOrigin;
    }

    public void setEduOrigin(String eduOrigin) {
        this.eduOrigin = eduOrigin;
    }

    public String getEduUrl() {
        return eduUrl;
    }

    public void setEduUrl(String eduUrl) {
        this.eduUrl = eduUrl;
    }

    public int getReadCount() {
        return readCount;
    }

    public void setReadCount(int readCount) {
        this.readCount = readCount;
    }

    public int getReadersNumber() {
        return readersNumber;
    }

    public void setReadersNumber(int readersNumber) {
        this.readersNumber = readersNumber;
    }

}
