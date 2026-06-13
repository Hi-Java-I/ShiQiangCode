package com.drstrong.health.assistant.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DaShiftStatusLogDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    private Long id;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 部门信息包含兼职，多个用,分割
     */
    private String departmentIds;

    /**
     * 原始坐班状态0:坐班中，1:休息
     */
    private Integer originalShiftStatus;

    /**
     * 当前坐班状态0:坐班中，1:休息
     */
    private Integer currentShiftStatus;

    /**
     * 工作时长(秒)
     */
    private Long workingSeconds;

    /**
     * 切换原因
     */
    private String switchReason;

    /**
     * 切换坐班类型 0自动切换 1手动切换（指包含健管手动切换坐班的情况）
     */
    private Integer switchShiftType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    public static DaShiftStatusLogDTO buildDefault(Long ucUserId, Integer originalShiftStatus, Integer currentShiftStatus, String departmentIds, String switchReason, Integer switchShiftType) {
        return DaShiftStatusLogDTO.builder()
                .ucUserId(ucUserId)
                .departmentIds(departmentIds)
                .originalShiftStatus(originalShiftStatus)
                .currentShiftStatus(currentShiftStatus)
                .createdBy(ucUserId)
                .changedBy(ucUserId)
                .switchReason(switchReason)
                .switchShiftType(switchShiftType)
                .build();
    }
}
