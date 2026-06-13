package com.naiterui.ehp.bs.recommend.bean.mongo;

import java.util.Date;

import org.springframework.data.annotation.Id;

import lombok.Builder;
import lombok.Data;

/**
 * 用药提醒信息
 *
 * @author gaoliangliang
 * @date 2019-06-20 15:24
 * @since 1.0.0
 */
@Data
@Builder(toBuilder = true)
public class DrugRemindTrigger {
    @Id
    private String id;
    private Long doctorId;
    private Long patientId;
    private Long recomId;
    private Date nextRemindAt;

    private Long orderId;
    private Long orderItemId;
}
