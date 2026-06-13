/**
 *
 */
package com.naiterui.ehp.bs.recommend.bo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 组合处方BO
 * @author zhangzhenwu
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CombinationPrescriptionBO implements Serializable {

    private static final long serialVersionUID = -1343971331282138191L;

    /**
     * 推荐处方编码
     */
    private String prescriptionSn;

    /**
     * 处方类型
     */
    private Integer prescriptionType;

    /**
     * 处方业务类型
     */
    private Integer prescriptionBusinessType;


    /**
     * 推荐处方虚拟父实例sn
     */
    private String recommendInstanceSn;


    /**
     * 缓存参数key
     */
    private List<String> paramKeys;


    /**
     * 0:未授权免签,1:已授权免签
     */
    private Integer authorizeSign;


    /**
     * 关联协定方sn列表
     */
    private List<String> relationPrescriptionSnList;


    /**
     * 处方类型 1西药 2中药 3推荐+协定(多)组合
     */
    private Integer prescriptionFlowType;


    /**
     * 电子签名页链接地址
     */
    private String eSignLink;

    /**
     * 处方实例id
     */
    private Long recommendId;


    @ApiModelProperty(value = "处方父实例编号")
    private String parentInstanceSn;

}
