package com.drstrong.health.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/8/25 16:24
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityProjectCommonConfigEntity implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("邀请填写页中,填写名称的类别; 0-填写姓名+性别  1-填写姓氏+性别")
    private Integer patientNameType;
}
