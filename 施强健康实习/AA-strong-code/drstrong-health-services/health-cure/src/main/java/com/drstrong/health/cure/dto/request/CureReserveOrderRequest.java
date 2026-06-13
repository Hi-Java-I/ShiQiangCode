package com.drstrong.health.cure.dto.request;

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
     * 患者ucid
     */
    private Long patientId;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约 4：预约挂号
     */
    @ApiModelProperty(value = "预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约 4：预约挂号")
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
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期
     * */
    private Integer reserveState;

    /**
     * 预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约 4：预约挂号
     */
    @ApiModelProperty(value = "预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约 4：预约挂号")
    private List<Integer> reserveTypes;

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
