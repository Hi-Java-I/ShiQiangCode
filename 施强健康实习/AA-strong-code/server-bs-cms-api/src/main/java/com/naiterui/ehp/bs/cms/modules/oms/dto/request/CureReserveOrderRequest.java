package com.naiterui.ehp.bs.cms.modules.oms.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/6
 */
@Data
public class CureReserveOrderRequest {

    private Long id;

    /**
     * 订单号
     */
    private String reserveSn;
    /**
     * 患者ucid
     */
    private Long ucPatientId;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 预约类型0：门诊预约 1：检查预约 2：手术预约 3:线下预约
     */
    @ApiModelProperty(value = "预约类型0：门诊预约 1：检查预约 2：手术预约 3:线下预约")
    private Integer reserveType;
    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date reserveDate;
    /**
     * 创建日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtFrom;
    /**
     * 创建日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtTo;
    /**
     * 医生ucid
     */
    private Long ucDoctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 预约状态 0：待联系 1：已联系  2：已取消
     * */
    private Integer reserveState;

    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医院id
     */
    private Long hospitalId;
    /**
     * 合作医院id
     */
    private Long partnerHospitalDepartmentId;
    /**
     * 预约状态
     */
    @ApiModelProperty(value = "预约状态")
    private List<Integer> reserveStates;

    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date reserveStartDate;
    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date reserveEndDate;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

    @ApiModelProperty("就诊人IDs")
    private List<Long> patientProfileIds;
}
