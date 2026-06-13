package com.drstrong.health.cure.dto.trace;

import com.drstrong.health.assistant.cycle.enums.DiseaseCourseCycleBusinessTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/11/30 14:27
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("添加全病程周期的埋点对象")
public class AddDiseaseCourseCycleEventTraceDto implements BaseEvent {

    @ApiModelProperty("医生id")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("全病程周期id")
    private Long diseaseCourseCycleId;

    @ApiModelProperty("业务来源关联id")
    private String businessSourceId;

    @ApiModelProperty("业务类型")
    private DiseaseCourseCycleBusinessTypeEnum courseCycleBusinessTypeEnum;

    @ApiModelProperty("业务发生时间")
    private LocalDateTime businessTime;

    @ApiModelProperty("具体业务详情,要求包含业务来源,便于业务跟踪 JSON存储")
    private String cycleBusinessDetailInfo;

    @Override
    public String getCode() {
        if (Objects.isNull(courseCycleBusinessTypeEnum)) {
            throw new BusinessException("业务类型不能为空");
        }
        return courseCycleBusinessTypeEnum.getBusinessCode();
    }

    @Override
    public String getName() {
        if (Objects.isNull(courseCycleBusinessTypeEnum)) {
            throw new BusinessException("业务类型不能为空");
        }
        return courseCycleBusinessTypeEnum.getValue();
    }
}
