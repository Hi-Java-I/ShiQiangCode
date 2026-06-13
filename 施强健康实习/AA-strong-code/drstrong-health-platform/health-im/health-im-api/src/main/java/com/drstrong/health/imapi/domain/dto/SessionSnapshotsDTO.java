package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 会话列表快照 入参
 * @author: xushaohua
 * @date: 2021-11-8
 */
@Accessors(chain = true)
@Data
public class SessionSnapshotsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 会话列表信息
     */
    @ApiModelProperty(value = "会话列表快照信息")
    @Valid
    private List<SessionSnapshotInfo> sessionRecords;

    /**
     *  1 医生，0患者，6医助
     */
    @ApiModelProperty(value = "身份信息 1 医生，0患者，6医助")
    @NotNull(message = "身份信息不能为空")
    private Integer identityType;

    /**
     *  用户中心id
     */
    @ApiModelProperty(value = "用户中心id")
    @NotNull(message = "ucUserId不能为空")
    private Long ucUserId;

    /**
     * 参数太多 不需要打印在日志中所以简要输出即可
     * @return
     */
    @Override
    public String toString() {
        return "SessionSnapshotsDTO{" +
                "ucUserId=" + ucUserId +
                ", identityType=" + identityType +
                ", sessionRecords.size=" + (sessionRecords == null ? 0 : sessionRecords.size()) +
                '}';
    }
}
