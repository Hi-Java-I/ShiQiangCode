package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @Author
 * @Description 更新 prescription_instance_medication_policy 表的 policy_value_info 字段
 * @CDate 2025/1/10
 */
@Data
public class CompensationPrescriptionPolicyRequest {

    /**
     * 是否健康辅助方 0 否 1 是
     */
//    private Integer isHealthPrescription;
//
//    private List<Long> instanceIds;

    private List<String> instanceSns;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * policyValueInfo有值时 是否覆盖重算: 0 否  1 是
     */
    private Integer overwrite = 0;

    /**
     * 是否更新标识
     */
    private Integer updateFlag = 0;

}