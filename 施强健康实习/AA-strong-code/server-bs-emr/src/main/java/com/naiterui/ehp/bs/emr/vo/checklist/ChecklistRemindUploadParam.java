package com.naiterui.ehp.bs.emr.vo.checklist;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zws
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChecklistRemindUploadParam {

    @ApiModelProperty("检查单记录id")
    @NotNull(message = "检查单记录id不能为空")
    private Long checklistId;

    @ApiModelProperty("群聊ID")
    // @NotNull(message = "群聊id不能为空")
    private Long groupId;

    @ApiModelProperty("群聊类型,私聊群为2")
    private Integer groupType;

    @ApiModelProperty("检查单文件信息")
    @NotNull(message = "检查单文件不能为空")
    private List<PatientDisease.FileVO> urlList;
}
