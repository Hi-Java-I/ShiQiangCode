package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * <p>
 * 医生服务记录
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Data
public class DoctorServiceRecordRequest extends PageRequestDTO implements Serializable {


    private static final long serialVersionUID = 329263424693552372L;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 推送日期
     */
    @JsonFormat(pattern = DateUtil.DATE_FORMAT, timezone = "GMT+8")
    private LocalDate pushDate;

    /**
     * 服务日期
     */
    @JsonFormat(pattern = DateUtil.DATE_FORMAT, timezone = "GMT+8")
    private LocalDate serviceDate;

    /**
     * 统计日期  yyyy-mm-dd
     */
    @JsonFormat(pattern = DateUtil.DATE_FORMAT, timezone = "GMT+8")
    private LocalDate statisticsDate;
}
