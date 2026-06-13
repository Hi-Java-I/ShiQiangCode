package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@ApiModel("医生团队数据-处方明细列表")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamRecommendResponse {

    @ApiModelProperty(value = "父处方编号")
    private String parentSn;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生头像")
    private String doctorHeadImg;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者真实姓名")
    private String patientName;

    @ApiModelProperty(value = "患者昵称")
    private String nickName;

    @ApiModelProperty(value = "展示的 患者姓名")
    private String formatPatientName;

    @ApiModelProperty(value = "处方开具时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date recommendTime;

    @ApiModelProperty(value = "购买状态 0:未购 1:部分购买 2:全部购买")
    private Integer buyState;

    @ApiModelProperty(value = "售后状态 0:无售后 1:部分售后 2:全部售后")
    private Integer postsaleState;

    @ApiModelProperty("业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核")
    private Integer businessStatus;

    @ApiModelProperty("业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核")
    private String businessStatusValue;

    @ApiModelProperty("药品总价")
    private BigDecimal skuTotalPrice;

    @ApiModelProperty("药品信息")
    private List<DoctorTeamSkuInfoResponse> skuInfoList;

}
