package com.naiterui.ehp.bs.recommend.vo.dto;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.TableName;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.util.RecommendPrescriptionUtils;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionReferenceVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@TableName(autoResultMap = true)
public class PrescriptionRecomDTO implements Serializable {

    private static final long serialVersionUID = 1763413763433890345L;

    private Long id;

    /**
     * 推荐处方名称
     */
    private String name;

    /**
     * 推荐处方编号
     */
    private String prescriptionSn;

    /**
     * 来源 1：平台 ， 2：医生
     */
    private String source;

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师
     */
    private String title;

    /**
     * 使用次数
     */
    private Integer frequency;

    /**
     * 来源备注
     */
    private String sourceRemark;

    /**
     * 基础使用次数
     */
    private Integer baseFrequencyNum;

    /**
     * 处方禁忌
     */
    private String prescriptionTaboo;

    /**
     * 用法用量
     */
    private String usageDosage;

    /**
     * 推荐理由
     */
    private String recomReason;

    /**
     * 作废状态：0 正常 1 作废
     */
    private Integer invalid;

    /**
     * 有效状态：0 无效 1 有效
     */
    private Integer effective;

    /**
     * 来源 1：平台 ， 2：医生
     */
    private Integer prescriptionSource;

    /**
     * 推荐处方图片
     */
    private String imageUrl;

    /**
     * CMS维护-医生使用次数
     */
    private Integer doctorUseNum;

    private Integer suggestWeight;

    private Integer suggestionCycleBegin;

    private Integer suggestionCycleEnd;

    private Integer suggestionCycleStr;

    private String treatmentCourse;

    private String completedCourse;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;


    private String recommendReferenceJson;

    private List<RecommendPrescriptionReferenceVO> recommendReference;

    public List<RecommendPrescriptionReferenceVO> getRecommendReference() {
        try {
            return CharSequenceUtil.isNotEmpty(recommendReferenceJson) ? JSON.parseArray(recommendReferenceJson, RecommendPrescriptionReferenceVO.class) : Lists.newArrayList();
        } catch (Exception e) {
            return Lists.newArrayList();
        }
    }

    public String getSuggestionCycleStr() {
        return RecommendPrescriptionUtils.getSuggestionCycleStr(suggestionCycleBegin, suggestionCycleEnd);
    }
}
