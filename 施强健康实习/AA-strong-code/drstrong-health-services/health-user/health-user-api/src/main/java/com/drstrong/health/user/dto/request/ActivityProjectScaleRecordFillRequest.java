package com.drstrong.health.user.dto.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 表单记录填写request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:02 2025/3/16
 * @description ：表单记录填写request
 */
@Data
@Accessors(chain = true)
public class ActivityProjectScaleRecordFillRequest {

    /**
     * 量表填写记录id
     */
    private Long scaleResultId;

    /**
     * 量表填写结果
     */
    private String scaleJson;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 医生ucID
     */
    private Long ucDoctorId;
}
