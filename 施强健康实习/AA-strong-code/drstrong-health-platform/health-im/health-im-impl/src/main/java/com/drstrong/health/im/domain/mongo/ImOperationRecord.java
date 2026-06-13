package com.drstrong.health.im.domain.mongo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * @description: 环信群聊基本信息
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Document(collection = "im_operation_record")
@Data
@Accessors(chain = true)
public class ImOperationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * uuid
     */
    // private String uuid;

    /**
     * 操作方法
     */
    private String operationMethod;

    /**
     * 方法参数
     */
    private Map<String, Object> operationArgs;

    /**
     * 操作状态  0：未成功  1：已成功
     */
    private Integer status;

    /**
     * 描述字段  方便查找定位数据
     */
    private String description;

    /**
     * 失败描述
     */
    private String msg;

    /**
     * 操作时间
     */
    private Date createAt;

    /**
     * 修改时间
     */
    private Date changeAt;
}
