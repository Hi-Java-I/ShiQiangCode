package com.naiterui.ehp.bs.cms.modules.supervision.vo.emr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "MCaseFileImgVO", description = "患者病历图片VO")
public class MCaseFileImgVO implements Serializable {

    private static final long serialVersionUID = -8206940462710324387L;
    @ApiModelProperty(value = "上传时间")
    private Long uploadTime;

    @ApiModelProperty(value = "图片地址")
    private String imgUrl;

    public MCaseFileImgVO() {

    }

    public MCaseFileImgVO(Long uploadTime, String imgUrl) {
        this.uploadTime = uploadTime;
        this.imgUrl = imgUrl;
    }

    public Long getUploadTime() {
        return this.uploadTime;
    }

    public void setUploadTime(Long uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getImgUrl() {
        return this.imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
