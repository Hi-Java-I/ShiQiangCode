package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

/**
 * @ClassName ReConsultationReservationWriteOffRecord
 * @Description 预约单核销记录表
 * @Author xuchenkang
 * @Date 2024/4/8 14:19
 */
@Data
@Slf4j
@TableName("re_consultation_reservation_write_off_record")
public class ReConsultationReservationWriteOffRecord {
    @TableId(value = "id",type = IdType.AUTO)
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
    @TableLogic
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
