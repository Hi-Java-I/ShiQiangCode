package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.List;


@Data
public abstract class BaseMedicalRecordConsultRoom implements Serializable {
    /**
     * 线上诊室病历版本类型  旧版本
     */
    public static final int CONSULT_ROOM_TYPE_OLD = 0;
    /**
     * 线上诊室病历版本类型  新版本
     */
    public static final int CONSULT_ROOM_TYPE_NEW = 1;
    /**
     * 是否初复诊 初诊
     */
    public static final int FIRSTDIAGNOSIS_TYPE_YES = 0;

    /**
     * 是否初复诊 复诊
     */
    @SuppressWarnings("unused")
    public static final int FIRSTDIAGNOSIS_TYPE_NO = 1;

    /**
     * 联话电话
     */
    private String patientPhone;

    /**
     * 疾病主题
     */
    private String consultTheme;

    /**
     * 病情主诉
     */
    private String mainComplaint;

    /**
     * 药品食物过敏史
     * 患者端：您平常会对什么样的食物或者药物过敏？
     * cms：药品食物过敏史
     */
    private String medicAllergys;

    /**
     * 既往病史
     */
    private String pastHistory;

    /**
     * 图片列表
     */
    private List<MCaseFileImg> imgList;

    /**
     * 线上诊室类型 0或null: 线上诊室1.0    1:线上诊室2.0
     */
    private Integer type;

    /**
     * 是否初复诊  0:初诊 1:复诊
     * 患者端：您之前是否前往医院看过医生？
     * CMS:初复诊
     */
    private Integer firstDiagnosis;

    /**
     * 疾病处理情况
     */
    private String diseaseManagement;

    /**
     * 症状时长
     * 患者端：这些的症状持续多长时间了？
     * CMS: 症状时长
     */
    private String symptomsOfTime;

    /**
     * 其他不适
     * 患者端：您的身体有没有其他不适？
     * CMS：其他不适
     */
    private String otherUnwell;

    /**
     * 血压-低 (舒张压)
     * 线上诊室2.0版本去除此字段
     */
    @Deprecated
    private Integer diastole;

    /**
     * 血压-高 (收缩压)
     * 线上诊室2.0版本去除此字段
     */
    @Deprecated
    private Integer systolic;
    /**
     * 治疗情况
     * 2.0去掉此字段
     */
    @Deprecated
    private String treatment;
    /**
     * 患病时长
     * 2.0去掉此字段
     */
    @Deprecated
    private String sickenDate;
    /**
     * 用药情况
     * 2.0版本去掉此字段
     */
    @Deprecated
    private String useDrug;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
