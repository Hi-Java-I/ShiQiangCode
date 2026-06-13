package com.drstrong.health.common.response.hospital.followup;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName FollowupHospitalConfigResponse
 * @Description
 * @Author xuchenkang
 * @Date 2025/7/4 16:11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FollowupHospitalConfigResponse implements Serializable {
    private static final long serialVersionUID = 202507041612523523L;
    private String systemName;
    private String logo;
}
