package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleModifyMqMsg extends BaseMessage {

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
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除or更新，true表示删除，false表示跟新
     */
    private Boolean deleteFlag;

    @Override
    public String getSerialNumber() {
        return  "M-" + this.businessType + "-" + this.businessId;
    }
}
