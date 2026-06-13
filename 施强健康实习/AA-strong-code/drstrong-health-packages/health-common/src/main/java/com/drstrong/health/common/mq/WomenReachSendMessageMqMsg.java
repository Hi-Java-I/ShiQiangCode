package com.drstrong.health.common.mq;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 需求跟踪消息创建mq
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WomenReachSendMessageMqMsg extends BaseMessage {

    private Long id;
    /**
     * 项目id
     */
    private Long projectId;
    /**
     * 机构id
     */
    private Long orgId;

    /**
     * 用户类型 AccountTypeEnum
     */
    private Integer userType;
    /**
     * 平台用户id
     */
    private Long ucUserId;

    /**
     * 填写量表时间
     */
    private Date writingAt;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 推送用户类型 0-系统，1-患者，2-医生，3-BD 4-健管
     */
    private Integer pushUserType;

    /**
     * 推送用户ID（根据类型指向医生/患者表）
     */
    private Long pushUcUserId;

    /**
     * 量表id
     */
    private Long scaleId;
    /**
     * 量表结果id
     */
    private Long scaleResultId;
    /**
     * 量表状态
     */
    private Integer scaleStatus;

    /**
     * 量表识别图片
     */
    private List<String> scaleImages;

    /**
     * 推荐医生用户中心ID
     */
    private Long recommendUcDoctorId;
    /**
     * 推荐医生的key
     */
    private String recommendKey;

    /**
     * 推送IM的群组号
     */
    private String imGroupId;

    /**
     * 触达状态：0-未触达，1-已触达
     */
    private Integer reachStatus;

    private Date createdAt;
    private Long createdBy;
    private Date changedAt;
    private Long changedBy;
    private Integer delFlag;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
