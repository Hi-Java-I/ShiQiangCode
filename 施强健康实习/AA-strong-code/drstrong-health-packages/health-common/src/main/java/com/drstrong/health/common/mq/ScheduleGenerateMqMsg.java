package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleGenerateMqMsg extends BaseMessage {

    /**
     * 日程拥有者id
     */
    private Long ownerId;

    /**
     * 日程拥有者用户中心id
     */
    private Long ucOwnerId;

    /**
     * 日程拥有者用户类型
     * @see com.drstrong.health.common.enums.UserTypeEnum
     */
    private Integer ownerType;

    /**
     * 待办标题
     */
    private String title;

    /**
     * 待办内容
     */
    private String content;

    /**
     * 业务类型
     * @see com.drstrong.health.common.enums.ScheduleBusinessTypeEnum
     */
    private Integer businessType;

    /**
     * 业务id：0预约挂号为记录id、1在线问诊为医患群id
     */
    private String businessId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 提醒时间
     */
    private Date remindTime;

    /**
     * 创建人类型 1 医生，0患者，6 bd  7 医助
     */
    private Integer createdByIdentity;

    /**
     * 创建人
     */
    private Long createdBy;

    @Override
    public String getSerialNumber() {
        return  "G-" + this.businessType + "-" + this.businessId;
    }
}
