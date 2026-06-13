package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 宣教搜索VO
 * @since 2.16
 */
@ApiModel(value = "WorkTimeOnEduVO", description = "出诊时间及宣教未读标识VO")
public class WorkTimeOnEduVO {

    @ApiModelProperty(value = "出诊时间")
    private List<DrConsultVO> workTime;

    @ApiModelProperty(value = "大白云诊时间")
    private List<DrBayConsultVO> cloudWorkTime;

    @ApiModelProperty(value = "宣教未读标识0有未读宣教1已读")
    private Integer eduUnreadSign;

    public List<DrConsultVO> getWorkTime() {
        return workTime;
    }

    public void setWorkTime(List<DrConsultVO> workTime) {
        this.workTime = workTime;
    }

    public List<DrBayConsultVO> getCloudWorkTime() {
        return cloudWorkTime;
    }

    public void setCloudWorkTime(List<DrBayConsultVO> cloudWorkTime) {
        this.cloudWorkTime = cloudWorkTime;
    }

    public Integer getEduUnreadSign() {
        return eduUnreadSign;
    }

    public void setEduUnreadSign(Integer eduUnreadSign) {
        this.eduUnreadSign = eduUnreadSign;
    }

}
