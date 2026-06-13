package com.drstrong.health.common.response.cure;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 复诊注销日志response
 *
 * @Author ：leonis wu
 * @Date ： Created in 09:32 2024/9/5
 * @Description：复诊注销日志response
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class ReConsultWriteOffRecordResponse {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 核销人用户中心id
     */
    private Long ucUserId;

    /**
     * 身份标识  1 医生，0患者，6销售， 7 医助
     */
    private Integer accountType;

    /**
     * 核销源类型：1-扫码，2-问诊
     */
    private Integer sourceBusinessType;

    /**
     * 核销源业务id：扫码id，问诊id
     */
    private String sourceBusinessId;

    /**
     * 核销预约订单号
     */
    private String reserveSn;

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 删除标记  1表示已删除
     */
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;
}
