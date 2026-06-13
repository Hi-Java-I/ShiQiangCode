package com.drstrong.health.user.dto.response.activity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName ActivityWomenReachMsgResponse
 * @Description
 * @Author xuchenkang
 * @Date 2025/8/28 10:09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActivityWomenReachMsgResponse implements Serializable {
    private static final long serialVersionUID = 202508281012523523L;

    private Long phoneNum;

    private Long patientId;

    private Long orgId;

    private String orgName;

    private Long scaleRecordId;

    private Long scaleResultId;
}
