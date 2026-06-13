package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.naiterui.ehp.bp.domain.PatientGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分组信息
 */
@Data
@AllArgsConstructor
@Accessors(chain = true)
public class PatientGroupVo implements Serializable {

    private static final long serialVersionUID = -6217154293797532457L;
    @ApiModelProperty(value = "分组ID")
    @JsonInclude(Include.NON_NULL)
    private Long id;

    @ApiModelProperty(value = "分组名 ")
    private String groupName;

    @ApiModelProperty("是否平台组")
    private Boolean systemGroupFlag;

    @ApiModelProperty(value = "平台组简介")
    private String activityGroupIntroduction;

    @ApiModelProperty(value = "活动开始时间")
    private Date beginTime;

    @ApiModelProperty(value = "活动结束时间")
    private Date endTime;

    @JsonInclude(Include.NON_NULL)
    private Long groupCount;

    /**
     * 患者是否属于分组：0.不属于 1.属于
     */
    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "0.不属于 1.属于")
    private Integer included;

    @ApiModelProperty("入组方式:0-综合入组,1-自动入组")
    private Integer groupingMode;

    /**
     * 患者是否属于分组： 1.属于
     */
    public static final Integer PATIENT_INCLUDED_TRUE = 1;
    /**
     * 患者是否属于分组：0.不属于
     */
    public static final Integer PATIENT_INCLUDED_FALSE = 0;
   
    public PatientGroupVo() {
        super();
    }

    public PatientGroupVo(Long id, String groupName, Long groupCount) {
        super();
        this.id = id;
        this.groupName = groupName;
        this.groupCount = groupCount;
    }

    /**
     * 构建医生简单分组信息，分组中无患者
     */
    public static List<PatientGroupVo> buildPatientGroupVoListByPatientGroupListAndGroupPatientCountMap(List<PatientGroup> patientGroupList,
                                                                                                        Map<Long, Long> groupPatientCountMap) {
        return patientGroupList.stream().map(patientGroup -> {
            Long groupId = patientGroup.getId();
            // 分组内患者计数
            Long patientCount = groupPatientCountMap.get(groupId);
            Long count = patientCount == null ? 0 : patientCount;
            return new PatientGroupVo()
                    .setGroupName(patientGroup.getName())
                    .setId(groupId)
                    .setSystemGroupFlag(Boolean.FALSE)
                    .setGroupCount(count);
        }).collect(Collectors.toList());
    }

}
