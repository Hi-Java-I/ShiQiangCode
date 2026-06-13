package com.drstrong.health.cure.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/6
 */
@Data
public class CureReserveSubmitRequest {

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本 未填写")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约")
    private Integer reserveEntry;

    /**
     * 预约医院ID
     */
    private Long hospitalId;
    /**
     * 预约医院名称
     */
    private String hospitalName;
    /**
     * 医生ucid
     */
    private Long ucDoctorId;
    /**
     * 预约时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;
    /**
     * 患者ucid
     */
    private Long ucPatientId;

    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 患者手机号码
     */
    private String patientPhone;
}
