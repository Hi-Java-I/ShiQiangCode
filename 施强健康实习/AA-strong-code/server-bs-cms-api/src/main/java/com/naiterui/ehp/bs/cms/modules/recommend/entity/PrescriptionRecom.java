package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.drstrong.health.product.handler.mybatis.LongListTypeHandler;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 处方推荐表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("prescription_recom")
public class PrescriptionRecom implements java.io.Serializable {

    private Long id;

    /**
     * 推荐处方名称
     */
    private String name;

    /**
     * 审核状态(0:待审核,1:通过,2:不通过)
     */
    private Integer auditStatus;

    /**
     * 处方种类：1 西药处方 2 中药处方
     */
    private Integer recomType;

    /**
     * 编码
     */
    private String prescriptionSn;

    /**
     * 药品类型 jsonArry
     */
    @TableField(value = "medicine_type_info",typeHandler = JacksonTypeHandler.class)
    private List<Integer> medicineTypeInfo;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;

    /**
     * 用法用量
     */
    private String usageDosage;

    /**
     * 处方禁忌
     */
    private String prescriptionTaboo;

    /**
     * 推荐理由
     */
    private String recomReason;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    @Version
    private Integer version;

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
     * 医生ID
     */
    private Long doctorId;

    /**
     * 来源备注
     */
    private String sourceRemark;

    /**
     * 使用次数
     */
    private Integer frequency;

    /**
     * 后台配置的基础使用次数
     */
    private Integer baseFrequencyNum;

    /**
     * 图片地址,逗号分割
     */
    @TableField("imageUrl")
    private String imageUrl;

    /**
     * 推荐排序权重
     */
    private Integer suggestWeight;

    /**
     * 医生使用人数
     */
    private Integer doctorUseNum;

    @ApiModelProperty(value = "建议周期开始")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
    private Integer suggestionCycleEnd;

    @ApiModelProperty(value = "疗程")
    private String treatmentCourse;

    @ApiModelProperty(value = "参考文献(json)")
    private String recommendReference;

    @ApiModelProperty("是否使用过：1:使用过 0：未使用")
    private Integer used;

    /**
     * 是否删除
     */
    private Integer delFlag;

    /**
     * 关联业务ID
     */
    private String associatedBusinessId;

    /**
     * 自荐医生id
     * 通过JacksonTypeHandler.class这种方式查出的数据表面是List<Long>，但是实际是Integer 类型  后续很多场景下用到都会报错 Integer cannot parse to Long  因此修改查询方式
     */
//    @TableField(value = "self_recommend_doctor_info",typeHandler = JacksonTypeHandler.class)
    @TableField(exist = false)
    private List<Long> selfRecommendDoctorInfo;

    @TableField(value = "self_recommend_doctor_info")
    private String selfRecommendDoctorInfoIds;


    /**
     * 首次上架时间
     */
    private Date firstUseTime;

    /**
     * 最新上架使用时间
     */
    @ApiModelProperty("最新上架使用时间")
    private Date lastUseTime;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("前台分类")
    @TableField(value = "front_category_info", typeHandler = LongListTypeHandler.class)
    private List<Long> frontCategoryInfo;


    @Transactional
    public void setSelfRecommendDoctorInfoIds(String selfRecommendDoctorInfoIds) {
        this.selfRecommendDoctorInfoIds = selfRecommendDoctorInfoIds;
        if (StrUtil.isEmpty(selfRecommendDoctorInfoIds) || selfRecommendDoctorInfoIds.equals("[]")) {
            this.selfRecommendDoctorInfo = new ArrayList<>();
            return;
        }
        this.selfRecommendDoctorInfo = JSONArray.parseArray(selfRecommendDoctorInfoIds, Long.class);
    }

//    public void setSelfRecommendDoctorInfo(List<Long> selfRecommendDoctorInfo) {
//        if (CollectionUtil.isEmpty(this.selfRecommendDoctorInfo)) {
//            this.selfRecommendDoctorInfo = selfRecommendDoctorInfo;
//        }
//    }

}