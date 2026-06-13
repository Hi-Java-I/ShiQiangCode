package com.drstrong.health.common.request.cure;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
public class CureReserveOrderNewRequest {

    private static final long serialVersionUID = 1L;

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 999;

    private Integer page;

    private Integer pageSize;

    private Long id;

    private Long ucUserId;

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

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    /**
     * 预约类型0：门诊预约 1：检查预约 2：手术预约 3:线下预约
     */
    @ApiModelProperty(value = "预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约")
    private Integer reserveType;
    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date reserveDate;

    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDateMin;

    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDateMax;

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
     */
    private Integer reserveState;

    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期
     */
    private List<Integer> reserveStateList;

    @ApiModelProperty(value = "是否查询绑定关系详情 不传默认不查  传true时查询比如处方类型")
    private Boolean relationDetail;

    private List<Long> idList;

    /**
     * 医生用户中心id集合
     */
    private List<Long> ucDoctorIdList;

    private boolean reserveDateReserveAscFlag = false;

    private boolean reserveDateReserveDescFlag;

}
