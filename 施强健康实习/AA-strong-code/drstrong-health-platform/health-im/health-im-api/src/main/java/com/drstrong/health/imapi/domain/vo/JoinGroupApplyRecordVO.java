package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author lx
 * @date 2021/11/2 14:31
 */
@Data
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JoinGroupApplyRecordVO implements Serializable {

    private static final long serialVersionUID = 4324005349439681701L;
    @ApiModelProperty(value = "申请情况：0没有申请记录，1有当前群的申请记录，2有其他群的申请记录，3医生有多条待处理的申请入群通知")
    private Integer type;
}
