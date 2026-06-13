package com.naiterui.ehp.bs.doctor.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/5/30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeChatMiniSceneRequest {

    private Long doctorId;

    private Long doctorUserId;

    private String doctorName;

    private Integer scanFlg;

    private Long inviterId;

    private Integer inviterAccountType;

    private String remarks;



}
