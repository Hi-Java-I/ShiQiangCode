package com.naiterui.ehp.bs.cms.modules.drugblacklist.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @author zws
 * 患者药品黑名单
 */
@Data
@Builder
@TableName("patient_drug_blacklist")
public class PatientDrugBlacklist {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("患者老id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("状态：0关闭 1开启")
    private Integer status;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("创建人id")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("修改人id")
    private Long changedBy;

    @ApiModelProperty("删除标记：0-未删除，1-已删除")
    @TableLogic
    private Integer deleteFlag;
}
