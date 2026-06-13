package com.drstrong.health.datasync.model.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/11/19 9:57
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医患全病程周期初始化参数")
public class DiseaseCourseCycleInitRequest implements Serializable {
    private static final long serialVersionUID = 7626424982785432490L;

    @NotNull(message = "开始时间不能为空")
    private String startTime;

    @NotNull(message = "结束时间不能为空")
    private String endTime;

    private Long ucDoctorId;

    private Long ucPatientId;
}
