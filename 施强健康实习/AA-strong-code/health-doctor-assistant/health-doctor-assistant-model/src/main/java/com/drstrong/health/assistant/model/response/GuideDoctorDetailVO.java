package com.drstrong.health.assistant.model.response;

import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author huangpeng
 * @description GuideDoctorDetailVO
 * @since 2024/12/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GuideDoctorDetailVO extends GroupMemberInfoVO {

    @ApiModelProperty("医生ID")
    private Long doctorId;
    /**
     * 出诊时间
     */
    @ApiModelProperty("出诊时间")
    private String consultationTime;

    @ApiModelProperty("门诊出诊时间更新人(角色-名字)")
    private String consultationTimeLastUpdateBy;

    @ApiModelProperty("门诊出诊时间更新时间")
    private Date consultationTimeLastUpdateAt;

    /**
     * 个人简介
     */
    @ApiModelProperty("个人简介")
    private String introduction;

    /**
     * 公告
     */
    @ApiModelProperty("公告")
    private String notice;

    /**
     * 医生职称Id
     */
    @ApiModelProperty("医生职称Id")
    private Integer doctorTitleId;

    /**
     * 是否注销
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

    @ApiModelProperty("协同备注")
    private String synergyRemark;

    private DoctorRemarkVO doctorRemarkVO;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("科室名称")
    private String doctorDepartmentName;

}
