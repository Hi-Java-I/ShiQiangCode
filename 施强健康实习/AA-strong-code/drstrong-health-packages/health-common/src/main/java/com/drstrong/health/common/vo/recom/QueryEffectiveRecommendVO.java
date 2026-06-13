package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/8/21 21:07
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryEffectiveRecommendVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String parentSn;

    private String serialNumber;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Date createdAt;

    private Integer recomType;

    private Integer status;

    private Date expireAt;

    private Integer invalid;
}
