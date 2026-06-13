package com.drstrong.health.user.vo.contract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName UserDiagnosisActionProcessEventContent
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 17:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDiagnosisActionProcessEventContent implements Serializable {
    private static final long serialVersionUID = 202503151730523523L;
    /**
     * 诊断id
     */
    private String diagnosesId;
}
