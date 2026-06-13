/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.models.auth.In;
import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 推荐用药列表
 * @author guoyongxiang
 * @since 2.2.0
 */
@Data
@ApiModel(value = "推荐用药列表VO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecomLiteVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4686782757941606882L;

    @ApiModelProperty(value = "联合处方编号")
    private String parentSn;

    @ApiModelProperty(value = "推荐id")
    private Long id;

    @ApiModelProperty(value = "处方编号")
    private String serialNumber;

    @ApiModelProperty(value = "联合时才有该值,所有的子处方编码")
    private Set<String> instanceSnList;

    @ApiModelProperty(value = "联合处方内部类型，1，治疗方案，2用药建议")
    private Integer unionPrescriptionInnerType;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    @ApiModelProperty(value = "患者姓名")
    private String name;
    @ApiModelProperty(value = "患者备注名")
    private String remarkName;
    @ApiModelProperty(value = "患者头像")
    private String headUrl;
    @ApiModelProperty(value = "推荐用药是否购药，0：未购，1：已购，3：少购买，4：已取消，5：已作废， 6：已作废处方，已购买， 7： 已作废处方，少购买")
    private Integer status;
    @ApiModelProperty(value = "推荐用药是否购药文本内容(已购买；未购买；少购买；已取消；已作废；已作废处方，已购买；已作废处方，少购买)")
    private String statusInfo;
    @ApiModelProperty(value = "订单展示状态(0:未购,1:待付款, 2:待发货, 3:待收货, 4:已完成, 5:已取消)")
    private Integer orderDisplayStatus;
    @ApiModelProperty(value = "子订单ID集合")
    private List<Long> orderIdList;
    @ApiModelProperty(value = "推荐用药商品")
    private List<RecomSkuVO> skus;
    @ApiModelProperty(value = "推荐时间")
    private Date createdAt;
    @ApiModelProperty(value = "推荐单作废状态，0：正常，1：作废")
    private Integer invalid;

    @ApiModelProperty(value = "作废时间")
    private Date invalidAt;

    @ApiModelProperty(value = "推荐单失效状态，0：有效，1：失效")
    private Integer expireStatus;

    @ApiModelProperty(value = "失效时间")
    private Date expireAt;

    @ApiModelProperty(value = "处方类型：1 西药处方 2 中药处方")
    private Integer recomType;
    @ApiModelProperty(value = "0:审核中,1:审核通过,2:审核不通过,3:取消审核")
    private Integer auditStatus;

    @ApiModelProperty(value = "关联业务类型:1-协定方,4-推荐处方,5-健康用品,6-套餐,7-单药品")
    private Set<Integer> policyBusinessCodeList;

    @ApiModelProperty(value = "临观显示")
    private Integer activityFlag;

    /**
     * 构造函数
     */
    public RecomLiteVO() {
        super();
    }

    /**
     * 构造函数
     * @param id
     * @param patientId
     * @param createdAt
     * @param status
     * @param invalid
     */
    public RecomLiteVO(Long id, Long patientId, Date createdAt, Integer status, Integer invalid) {
        super();
        this.id = id;
        this.patientId = patientId;
        this.name = "";
        this.remarkName = "";
        this.createdAt = createdAt;
        this.status = status;
        this.headUrl = "";
        this.invalid = invalid;
    }

    /**
     * 构造函数
     * @param id
     * @param patientId
     * @param name
     * @param remarkName
     * @param createdAt
     */
    public RecomLiteVO(Long id, Long patientId, String name, String remarkName, String headUrl, Date createdAt, Integer status) {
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
