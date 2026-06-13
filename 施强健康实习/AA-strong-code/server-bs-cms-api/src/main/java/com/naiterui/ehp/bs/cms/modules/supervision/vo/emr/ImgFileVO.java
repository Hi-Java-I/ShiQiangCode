package com.naiterui.ehp.bs.cms.modules.supervision.vo.emr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

/**
 * 图片VO
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "ImgFileVO", description = "图片VO")
public class ImgFileVO implements Serializable {

    private static final long serialVersionUID = -13413905240718966L;
    @ApiModelProperty(value = "uuid目前没用")
    private String uuid;

    @ApiModelProperty(value = "图片url")
    private String imgUrl;

    public ImgFileVO(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public ImgFileVO(String uuid, String imgUrl) {
        this.uuid = uuid;
        this.imgUrl = imgUrl;
    }

    public String getUuid() {
        return this.uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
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
