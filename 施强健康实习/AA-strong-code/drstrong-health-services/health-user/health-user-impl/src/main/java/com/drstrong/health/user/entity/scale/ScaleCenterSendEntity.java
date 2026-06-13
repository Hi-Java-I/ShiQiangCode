package com.drstrong.health.user.entity.scale;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/9/30 9:35
 * @ClassName: ScaleCenterSendEntity
 * @Description : 量表中心发送记录表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("scale_center_send")
public class ScaleCenterSendEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 量表中心量表ID
     */
    private Long scaleCenterId;

    /**
     * 发送人类型
     */
    private Integer sendUserType;

    /**
     * 发送人用户ID（ucId）
     */
    private Long sendUserId;

    /**
     * 接收人类型
     */
    private Integer receiveUserType;

    /**
     * 接收人用户ID（ucId）
     */
    private Long receiveUserId;

    /**
     * 量表初始化结果ID
     */
    private Long scaleResultId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 版本号
     */
    @Version
    private Integer version;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableLogic
    private Integer delFlag;
}
