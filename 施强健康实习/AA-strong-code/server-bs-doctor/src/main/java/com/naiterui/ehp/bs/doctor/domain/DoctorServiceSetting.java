package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

@Data
@TableName("doctor_service_setting")
public class DoctorServiceSetting {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * ucUserId
     */
    @TableField("user_id")
    private Long userId;
    /**
     * 是否自动续方  0:否 1:是
     */
    @TableField("automatic_xufang")
    private Integer automaticXufang;

    /**
     * 按钮是否可见  0:否 1:是
     */
    @TableField("button_show")
    private Integer buttonShow;
    /**
     * 创建时间
     */
    @TableField("created_at")
    private Date createdAt;
    /**
     * 创建人
     */
    @TableField("created_by")
    private Long createdBy;
    /**
     * 更新时间
     */
    @TableField("changed_at")
    private Date changedAt;
    /**
     * 更新人
     */
    @TableField("changed_by")
    private Long changedBy;
    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    @TableLogic
    private Integer deleteFlag;

}
