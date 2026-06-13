package com.drstrong.health.third.party.model.supplier.zb.dto;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/21 17:28
 */
@Data
public class SaveZbRequestDTO extends BaseMessage implements Serializable {
    private static final long serialVersionUID = 4575021494134526929L;

    private Integer zbType;

    private Map<String, Object> params;

    private String response;

    private Integer businessType;

    private String businessSn;

    private Integer httpStatus;
}
