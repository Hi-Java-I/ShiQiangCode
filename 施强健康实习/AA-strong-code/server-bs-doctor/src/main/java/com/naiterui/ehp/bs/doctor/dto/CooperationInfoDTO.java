package com.naiterui.ehp.bs.doctor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author lsx
 * @date 2024/03/21 17:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CooperationInfoDTO implements Serializable {
    private static final long serialVersionUID = 5562359006356357566L;

    private Integer configureType;

    private Long cooperationId;

    private String cooperationName;

    private String doctorIdStr;

}
