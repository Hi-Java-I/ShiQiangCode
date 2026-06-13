package com.drstrong.health.assistant.model.response;

import com.drstrong.health.common.response.cure.GlobalConsultFeeResponse;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 群组医生信息
 * @author zzw
 */
@Data
public class DoctorInfoVO extends GroupMemberInfoVO {

    /**
     * 出诊时间
     */
    @ApiModelProperty(value = "出诊时间", required = false)
    private String consultationTime;

    @ApiModelProperty(value = "门诊出诊时间更新人(角色-名字)", required = false)
    private String consultationTimeLastUpdateBy;

    @ApiModelProperty(value = "门诊出诊时间更新时间", required = false)
    private Date consultationTimeLastUpdateAt;

    /**
     * 个人简介
     */
    @ApiModelProperty(value = "个人简介", required = false)
    private String introduction;

    /**
     * 公告
     */
    @ApiModelProperty(value = "公告", required = false)
    private String notice;

    /**
     *  医生职称Id
     */
    @ApiModelProperty(value = "医生职称Id",required = false)
    private Integer doctorTitleId;

    /**
     *  是否注销
     */
    @ApiModelProperty("是否注销（ 0：未注销，1：已注销）")
    private Integer isCancel;

    /*2024.09.19补充*/
    /**
     * 默认问诊费 0:免费
     */
    @ApiModelProperty("默认问诊费 0:免费")
    private Integer defaultCharge;

    /**
     * 当前患者的诊费
     */
    @ApiModelProperty("当前患者的诊费")
    private Integer thisPatientCharge;

    /**
     * 当前患者的诊费,包含次数和问诊时间
     */
    @ApiModelProperty("当前患者的诊费,包含次数和问诊时间")
    private String thisPatientChargeString;

    /**
     * 门诊患者首次免费开关 1:打开 0:关闭
     */
    @ApiModelProperty("门诊患者首次免费开关 1:打开 0:关闭")
    private Integer firsCureFree;

    /**
     * 医生发起问诊默认免费开关 1:打开 0:关闭
     */
    @ApiModelProperty("医生发起问诊默认免费开关 1:打开 0:关闭")
    private Integer doctorAddCureFree;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    private Date changeAt;

    @ApiModelProperty("医生默认图文问诊费配置")
    private List<GlobalConsultFeeResponse> doctorDefaultConsultFeeConfigList;

    @ApiModelProperty("医生默认电话问诊费配置")
    private List<GlobalConsultFeeResponse> doctorPhoneDefaultConsultFeeConfigList;

    @ApiModelProperty("医生默认视频问诊费配置")
    private List<GlobalConsultFeeResponse> doctorVideoDefaultConsultFeeConfigList;
    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */
    @ApiModelProperty(value = "职业类别(1-医生, 2-心理咨询师)")
    private Integer careerType;

    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */
    @ApiModelProperty(value = "职业类别(1-医生, 2-心理咨询师)")
    private String careerTypeDesc;
}
