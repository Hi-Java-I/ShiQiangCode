package com.naiterui.ehp.bs.doctor.vo;

import com.google.common.base.MoreObjects;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 打赏详情
 * @author 王泽浩
 * @since 1.0.0
 */
@ApiModel(value = "打赏道具信息", description = "打赏道具信息")
public class RewardPropVO implements java.io.Serializable {
    private static final long serialVersionUID = 951451595360445383L;

    /**
     * 打赏商品ID
     */
    @ApiModelProperty(value = "打赏商品ID")
    private long id;

    /**
     * 打赏图片地址
     */
    @ApiModelProperty(value = "打赏图片地址")
    private String imgUrl;

    public RewardPropVO(long id, String imgUrl) {
        this.id = id;
        this.imgUrl = imgUrl;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("id", id).add("imgUrl", imgUrl).toString();
    }
}
