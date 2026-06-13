/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 推荐用药列表
 * @author guoyongxiang
 * @since 2.2.0
 */
@Data
@ApiModel(value = "健康辅助方列表VO")
public class HealthLiteVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4686782757941606882L;

    @ApiModelProperty(value = "联合处方编号")
    private String parentSn;

    @ApiModelProperty(value = "健康辅助方id")
    private Long id;
    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    @ApiModelProperty(value = "患者姓名")
    private String name;
    @ApiModelProperty(value = "患者备注名")
    private String remarkName;
    @ApiModelProperty(value = "患者头像")
    private String headUrl;
    @ApiModelProperty(value = "是否购买，0：未购，1：已购")
    private Integer status;
    @ApiModelProperty(value = "订单展示状态(1:待付款, 2:待发货, 3:待收货, 4:已完成, 5:已取消)")
    private Integer orderDisplayStatus;
    @ApiModelProperty(value = "订单ID")
    private Long orderId;
    @ApiModelProperty(value = "商品 List")
    private List<RecomSkuVO> skus;
    @ApiModelProperty(value = "处方时间")
    private Date createdAt;

    @ApiModelProperty(value = "作废状态，0：正常，1：作废")
    private Integer invalid;

    @ApiModelProperty(value = "作废时间")
    private Date invalidAt;

    @ApiModelProperty(value = "过期状态，0：有效，1：失效")
    private Integer expireStatus;

    @ApiModelProperty(value = "过期时间，0：有效，1：失效")
    private Date expireAt;

    @ApiModelProperty(value = "关联业务类型:1-协定方,4-推荐处方,5-健康用品,6-套餐,7-单药品")
    private Set<Integer> policyBusinessCodeList;

    public Integer getExpireStatus() {
        if (Objects.isNull(expireAt)) {
            return 0;
        }
        return expireAt.before(new Date()) ? 1 : 0;
    }

    /**
     * 构造函数
     */
    public HealthLiteVO() {
        super();
    }

    /**
     * 构造函数
     * @param id
     * @param patientId
     * @param name
     * @param remarkName
     * @param createdAt
     */
    public HealthLiteVO(Long id, Long patientId, Date createdAt, Integer status) {
        super();
        this.id = id;
        this.patientId = patientId;
        this.name = "";
        this.remarkName = "";
        this.createdAt = createdAt;
        this.status = status;
        this.headUrl = "";
    }

    /**
     * 构造函数
     * @param id
     * @param patientId
     * @param name
     * @param remarkName
     * @param createdAt
     */
    public HealthLiteVO(Long id, Long patientId, String name, String remarkName, String headUrl, Date createdAt, Integer status) {
        super();
        this.id = id;
        this.patientId = patientId;
        this.name = name;
        this.remarkName = remarkName;
        this.createdAt = createdAt;
        this.status = status;
        this.headUrl = headUrl;
    }

}
