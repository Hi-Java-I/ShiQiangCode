package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import org.apache.commons.lang3.builder.ToStringBuilder;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 常用处方详情VO
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/16 上午11:04
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HotRecomDetailVO implements Serializable {

    private static final long serialVersionUID = 2358383070314207130L;

    private Long id;
    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;
    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String remark;

    /**
     * 分组id
     */
    @ApiModelProperty("分组id")
    private Long groupId;

    /**
     * 分组名称
     */
    @ApiModelProperty(value = "分组名称")
    private String groupName;

    /**
     * 推荐方id
     */
    @ApiModelProperty("推荐方id")
    private Long prescriptionId;


    /**
     * 适应症
     */
    @ApiModelProperty("适应症")
    private List<String> diagnosis;

    /**
     * 适应症
     */
    @ApiModelProperty("适应症含有id的map")
    private List<DiagnosisVO>diagnosisVOList;

    /**
     * 药品列表
     */
    @ApiModelProperty("药品列表")
    private List<DrCommonPrescriptionDetailVO> skus;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
