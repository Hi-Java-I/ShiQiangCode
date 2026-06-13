package com.drstrong.health.third.party.model.middle;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/5/8 15:59
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("通过健康医生添加学生 请求参数")
public class AddStudentWithDoctorRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;
    @ApiModelProperty("健康科室ID")
    private Long departmentId;
    @ApiModelProperty("健康科室名称")
    private String departmentName;
    @ApiModelProperty("健康医院ID")
    private Long hospitalId;
    @ApiModelProperty("健康医院名称")
    private String hospitalName;
    @ApiModelProperty("医生账户中心 id")
    @NotNull(message = "医生账户中心Id不能为空")
    private Long ucDoctorId;
    @ApiModelProperty("医生名称")
    private String doctorName;
}
