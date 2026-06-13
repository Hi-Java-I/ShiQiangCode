package com.drstrong.health.imapi.domain.model;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Data
@Accessors(chain = true)
public class FilterNoResponseEntity implements Serializable {

    @ApiModelProperty(value = "连接的key： ucDoctorId-ucPatientId")
    private String dashedKey;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "群组ID")
    private Set<String> groupIds;

    @ApiModelProperty(value = "未回复人类型：1-患者 2-医生")
    private Integer noResponseAccountType;

    @ApiModelProperty(value = "基准时间戳 必传")
    private Long baseTime;

    @ApiModelProperty(value = "未响应时间：单位秒")
    private Long noResponseSeconds;

//    @ApiModelProperty(value = "未回复的群类型：ImGroupTypeEnum")
//    private List<Integer> noResponseGroupTypeList;
//
//    @ApiModelProperty(value = "未回复匹配是否成功")
//    private Boolean noResponseMatchResult;

    @ApiModelProperty(value = "有效聊天记录")
    private List<EffectiveSimpleChatRecord> effectiveChatRecordList;

    public void setFormatDashedKey(String dashedKey) {
        if (StrUtil.isEmpty(dashedKey)) {
            this.dashedKey = StrUtil.EMPTY;
            return;
        }
        this.dashedKey = dashedKey;
        String[] split = dashedKey.split(StrUtil.DASHED);
        if (split.length == 2) {
            this.ucDoctorId = Long.valueOf(split[0]);
            this.ucPatientId = Long.valueOf(split[1]);
        }
    }

}
