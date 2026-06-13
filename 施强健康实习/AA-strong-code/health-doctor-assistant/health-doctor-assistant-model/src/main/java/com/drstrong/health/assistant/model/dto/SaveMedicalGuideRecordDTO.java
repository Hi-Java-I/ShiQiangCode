package com.drstrong.health.assistant.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description SaveMedicalGuideRecordDTO
 * @since 2024/11/26
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaveMedicalGuideRecordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long ucPatientId;

    private String groupId;

    private Integer userSource;

}
