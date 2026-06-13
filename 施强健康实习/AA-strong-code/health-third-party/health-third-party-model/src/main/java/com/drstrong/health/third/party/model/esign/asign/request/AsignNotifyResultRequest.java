package com.drstrong.health.third.party.model.esign.asign.request;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/19
 */
@Data
public class AsignNotifyResultRequest {

    private String action;
    private String contractNo;
    private String signTime;
    private String status;
    private String timestamp;
    private String validityTime;

}
