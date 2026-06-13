package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liping
 * @since 2023/6/20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MedicationPlanMqMsg extends BaseMessage {

    public static final Integer MAX_RETRY_TIMES = 5;

    /**
     * 处方id
     */
    private Long recomId;

    /**
     * 线下病历id
     */
    private String offlineCaseId;

    /**
     * 处方类型：1 西药处方 2 中药处方 3 线下处方
     */
    private Integer recomType;

    /**
     * 签收订单/上传线下病历时间
     */
    private Date signOrUploadDate;

    /**
     * 重试次数（最多5次）
     */
    private Integer retryTimes = 0;

    @Override
    public String getSerialNumber() {
        return this.recomId.toString() + "-" + this.retryTimes.toString();
    }

    public Boolean retryTimesAdd() {
        if (this.retryTimes > MAX_RETRY_TIMES) {
            return Boolean.FALSE;
        } else {
            this.retryTimes++;
            return Boolean.TRUE;
        }
    }

}
