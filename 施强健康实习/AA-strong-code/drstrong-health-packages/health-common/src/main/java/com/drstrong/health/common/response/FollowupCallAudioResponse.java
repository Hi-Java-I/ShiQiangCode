package com.drstrong.health.common.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class FollowupCallAudioResponse implements Serializable {
    private Long id;
    private String tcccSessionId;
    private String tcccRecordId;
}
