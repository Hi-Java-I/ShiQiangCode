package com.naiterui.ehp.bs.doctor.domain.cooperation.hospital;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 16:13
 * memo: 合作医院驾驶舱数据展示配置表(黑名单)
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cooperation_hospital_cockpits_show_config")
public class CooperationHospitalCockpitsShowConfigDO implements Serializable {

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    private Integer configType;

    /**
     * 合作医院配置表关联id
     */
    private Long configId;

    /**
     * 是否合作 0:否 1:是
     */
    private Integer hasCooperation;

    /**
     * 科室id
     */
    private Long departmentId;

    /**
     * 合作日期
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED, insertStrategy = FieldStrategy.IGNORED)
    private LocalDate cooperationDate;

    /**
     * 医生列表Id集合
     */
    private String doctorIds;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 标记状态
     */
    private Integer delFlag;

    /**
     * 操作人
     */
    private Long createdBy;

    /**
     * 操作时间
     */
    private LocalDateTime createdAt;

    /**
     * 操作人
     */
    private Long changedBy;

    /**
     * 操作时间
     */
    private LocalDateTime changedAt;
}
