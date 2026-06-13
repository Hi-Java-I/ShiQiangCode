package com.naiterui.ehp.bs.patient.vo.doctor;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 打赏道具VO
 * @author xuchong
 * @since 1.0.0
 * @version 2016-6-14 上午10:42:53 by xuchong
 */
public class RewardPropVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6691886403337203593L;

    /**
     * 打赏道具id
     */
    private Long rewardId;
    /**
     * 打赏道具名称
     */
    private String name;

    /**
     * 打赏道具图片
     */
    private String imgUrl;

    /**
     * 打赏道具价格
     */
    private Integer price;

    /**
     * 打赏道具积分值
     */
    private Integer point;

    /**
     * 打赏描述信息
     */
    private String rewardDesc;

    /**
     * 免费次数
     */
    @JsonInclude(Include.NON_NULL)
    private Integer freeNum;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImgUrl() {
        return this.imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public Integer getPrice() {
        return this.price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Long getRewardId() {
        return this.rewardId;
    }

    public void setRewardId(Long rewardId) {
        this.rewardId = rewardId;
    }

    public Integer getPoint() {
        return this.point;
    }

    public void setPoint(Integer point) {
        this.point = point;
    }

    public String getRewardDesc() {
        return this.rewardDesc;
    }

    public void setRewardDesc(String rewardDesc) {
        this.rewardDesc = rewardDesc;
    }

    public Integer getFreeNum() {
        return this.freeNum;
    }

    public void setFreeNum(Integer freeNum) {
        this.freeNum = freeNum;
    }

    @Override
    public String toString() {
        return "RewardPropVO{" + "rewardId=" + this.rewardId + ", name='" + this.name + '\'' + ", imgUrl='" + this.imgUrl + '\'' + ", price="
                + this.price + ", point=" + this.point + ", rewardDesc='" + this.rewardDesc + '\'' + ", freeNum=" + this.freeNum + '}';
    }
}
