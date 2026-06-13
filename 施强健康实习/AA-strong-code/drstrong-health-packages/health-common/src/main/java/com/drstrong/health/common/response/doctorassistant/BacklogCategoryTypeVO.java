package com.drstrong.health.common.response.doctorassistant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description BacklogCategoryTypeVO
 * @since 2025/6/9
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BacklogCategoryTypeVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Integer typeId;

    private String typeName;
}
