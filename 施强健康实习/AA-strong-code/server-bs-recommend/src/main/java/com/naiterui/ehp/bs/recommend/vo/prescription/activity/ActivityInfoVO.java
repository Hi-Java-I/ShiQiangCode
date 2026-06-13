package com.naiterui.ehp.bs.recommend.vo.prescription.activity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 医生端线下临观处方详情
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class ActivityInfoVO {

    /**
     * 推荐处方id
     */
    @ApiModelProperty(value = "推荐处方id, 当为线上处方时才有值",required = false)
    private Long recommendTemplateId;

    /**
     * 推荐处方id
     */
    @ApiModelProperty(value = "推荐处方模板名称, 当为线上处方时才有值",required = false)
    private String recommendTemplateName;

    /**
     * 活动id
     */
    @ApiModelProperty(value = "活动id",required = true)
    private Long activityTemplateId;

    /**
     * 活动名称
     */
    @ApiModelProperty(value = "活动名称",required = true)
    private String activityTemplateName;

    /**
     * 处方开具时间
     * */
    @ApiModelProperty(value = "处方开具时间")
    private Date presSendTime;

    /**
     * 治疗状态
     */
    @ApiModelProperty(value = "治疗状态0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效",required = true)
    private Integer cureStatus;

    /**
     * 判定治疗状态人id （医助用户中心id）
     */
    @ApiModelProperty(value = "判定治疗状态人id （医助用户中心id）",required = true)
    private Long assertCureBy;

    /**
     * 判定治疗状态人姓名（医助姓名）
     */
    @ApiModelProperty(value = "判定治疗状态人姓名（医助姓名）",required = true)
    private String assertCureName;

    /**
     * 判定时间
     */
    @ApiModelProperty(value = "判定时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assertCureTime;

    /**
     * 结算状态
     */
    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算",required = true)
    private Integer accountStatus;

    /**
     * 确定结算人id （医助用户中心id）
     */
    @ApiModelProperty(value = "确定结算人id （医助用户中心id）",required = true)
    private Long assertAccountBy;

    /**
     * 判定结算状态人姓名（医助姓名）
     */
    @ApiModelProperty(value = "判定结算状态人姓名（医助姓名）",required = true)
    private String assertAccountName;

    /**
     * 确定结算时间
     */
    @ApiModelProperty(value = "确定结算时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assertAccountTime;

}
