package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description PatientHealthColumnVO
 * @since 2025/8/6
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者工作台健康专栏")
public class SavePatientHealthColumnReq implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    private Integer type;

    private Integer sort;

    private String title;

    private String image;

    private String linkUrl;

    private String labelInfo;

    private List<Long> departmentInfo;
}
