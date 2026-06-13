package com.drstrong.health.im.domain.msg;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/9/3
 * @Description:
 */
@Data
public class AsChater {
    private Long doctorId;
    private String doctorName;
    private String doctorHeadUrl;
    private Long patientId;
    private String patientName;
    private String patientHeadUrl;
    private Long assistentId;
    private String assistentName;
    private String assistentHeadUrl;
}