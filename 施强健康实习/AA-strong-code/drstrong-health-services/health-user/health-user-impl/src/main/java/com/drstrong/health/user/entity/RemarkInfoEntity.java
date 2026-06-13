package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 备注信息表
 * </p>
 *
 * @author liping
 * @since 2022-08-08
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
@TableName("remark_info")
public class RemarkInfoEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 备注人id
     */
    private Long remarkId;

    /**
     * 备注人类别：1-BD
     */
    private Integer remarkPersonType;

    /**
     * 被备注人id
     */
    private Long beRemarkId;

    /**
     * 被备注人用户中心id
     */
    private Long beRemarkUcUserId;


    /**
     *  就诊人ID
     */
    private Long patientProfileId;

    /**
     * 备注内容
     */
    private String beRemarkContent;

    /**
     * 被备注内容类别：1-名称，2-其他
     */
    private Integer beRemarkType;

    /**
     * 被备注人类别：1-患者，2-医生
     */
    private Integer beRemarkPersonType;

    /**
     * 扩展字段：bd给患者备注时，为医生用户中心id
     */
    private Long businessId;

    /**
     * 删除标记：0-正常，1-删除  
     */
    private Integer delFlag;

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


}
