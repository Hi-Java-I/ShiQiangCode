package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户使用反馈表
 * </p>
 *
 * @author zkp
 * @since 2021-09-04
 */
@Data
@TableName("feedback")
public class FeedbackEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 反馈类型: 1 功能建议 2 闪退卡顿 3 其他
     */
    private Integer feedbackType;

    /**
     * 反馈详情
     */
    private String feedbackDetail;

    /**
     * 相关图片地址
     */
    private String picUrls;

    /**
     * 联系手机号
     */
    private String phone;

    /**
     * 来源 0:患者APP,1:医生APP,2:患者微信
     */
    private Integer feedbackSource;

    /**
     * 机型等日志
     */
    private String feedbackLogs;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    private Boolean isDeleted;

    private Integer version;

    /**
     * 手机密文
     */
    @EncryptField(coveredBy = "phone")
    private String encryptMobile;
}
