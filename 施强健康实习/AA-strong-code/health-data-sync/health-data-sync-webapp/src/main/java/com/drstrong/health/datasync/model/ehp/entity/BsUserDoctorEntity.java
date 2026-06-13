package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/6/30 21:39
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("bs_user_doctor")
public class BsUserDoctorEntity {
    private Long id;            // 主键ID
    private Long businessId;    // 医药代表ID
    private Long doctorId;      // 医生ID
    private Integer udStatus;   // 状态0:正常，1:禁用，2删除
    private Date createdAt;     // 创建时间
    private String createdBy;   // 创建人
    private String changedBy;   // 修改人
    private Date changedAt;     // 修改时间
}
