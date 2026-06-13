package com.drstrong.health.common.im;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * 病情描述
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MedicalConditionDescriptionMessage implements ImMessage {

    @ApiModelProperty(value = "医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者uc_id")
    private Long ucPatientId;

    @ApiModelProperty(value = "问诊ID")
    private Long consultId;

    @ApiModelProperty(value = "业务类型")
    private Integer businessType;

    @ApiModelProperty(value = "业务ID")
    private Long businessId;

    @ApiModelProperty(value = "病情描述内容")
    private String descriptionContent;

    @ApiModelProperty(value = "图片列表")
    private List<String> images;

    @ApiModelProperty(value = "检查单id")
    private Long checklistId;

    @ApiModelProperty(value = "上传时间")
    private String addTime;

    public String getImages() {
        if (CollUtil.isEmpty(images)) {
            images = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(images);
    }
}
