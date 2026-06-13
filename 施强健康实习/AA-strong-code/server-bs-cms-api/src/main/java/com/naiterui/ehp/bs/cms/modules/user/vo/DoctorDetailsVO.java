package com.naiterui.ehp.bs.cms.modules.user.vo;

import java.util.List;

import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *       医生详情
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-05-15 12:57
 * @since 1.0.0
 */
@Data
@ApiModel(description = "医生详情")
public class DoctorDetailsVO {

    @ApiModelProperty(value = "医生Id")
    private Long doctorId;

    @ApiModelProperty(value = "用户中心id")
    private Long ucUserId;

    /**
     * 基本资料
     */
    @ApiModelProperty(value = "基本资料")
    private DoctorBaseInfoVO baseInfo;

    @ApiModelProperty(value = "资质信息")
    private DoctorLicenceVO licences;

    @ApiModelProperty(value = "银行卡信息")
    private List<BankCardVO> bankcards;

    /**
     * 咨询记录
     */
    private List<ConsultSessionVO> consultSessionList;

}
