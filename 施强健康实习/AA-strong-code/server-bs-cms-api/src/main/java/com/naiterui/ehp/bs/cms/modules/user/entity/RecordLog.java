package com.naiterui.ehp.bs.cms.modules.user.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import com.naiterui.ehp.bs.cms.common.json.Dict;

import lombok.Data;
import lombok.EqualsAndHashCode;

import io.swagger.annotations.ApiModelProperty;


/**
 * 备案日志
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("cms_operate_record_log")
public class RecordLog extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 3250799198649767014L;
    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id")
    private Long doctorId;
    /**
     * 账号状态
     */
    @ApiModelProperty(value = "备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败  描述使用statusDescribe字段")
    @Dict(type = "doctor_record_status")
    private Integer status;
    /**
     * 原因
     */
    @ApiModelProperty(value = "原因")
    private String reason;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

}
