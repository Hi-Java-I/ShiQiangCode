package com.naiterui.ehp.bs.doctor.vo;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.enums.SearchContactsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.*;

/**
 * 患者信息
 *
 * @version 2015年6月21日 下午9:48:11 by chenlin
 * @Description 概述
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientVo implements Serializable {

    /**
     * 扫码来源APP：<code>SCAN_CODE_SOURCE_APP</code>
     */
    public static final int SCAN_CODE_SOURCE_APP = 1;
    /**
     * 扫码来源PC：<code>SCAN_CODE_SOURCE_PC</code>
     */
    public static final int SCAN_CODE_SOURCE_PC = 2;

    /**
     * 关注来源:推荐活动
     */
    public static final int SCAN_CODE_SOURCE_CONSULT_ACTIVITY = 3;
    /**
     * 关注来源:线上诊室
     */
    public static final int SCAN_CODE_SOURCE_CONSULT_ROOM = 4;
    /**
     * 关注状态：关注
     */
    public static final int SUBSCRIBE_STATUS_SUBSCRIBE = 0;
    /**
     * 关注状态：取消关注
     */
    public static final int SUBSCRIBE_STATUS_UNSUBSCRIBE = 1;
    private static final long serialVersionUID = 7777894219108788289L;
    private Long id;

    @ApiModelProperty(value = "患者头像")
    private String patientIcon;

    @ApiModelProperty(value = "患者姓名或昵称")
    private String name;

    @ApiModelProperty(value = "与name的区别：不会被remarkName替换，有真实姓名则为真实姓名，没有则为昵称")
    private String realName;

    @ApiModelProperty(value = "患者性别：0.女  1.男")
    private Integer gender;

    @ApiModelProperty(value = "患者年龄")
    private Integer age;

    @ApiModelProperty(value = "创建时间")
    private Long createTime;
    // 备注名
    @ApiModelProperty(value = "患者备注名")
    private String remarkName;
    /**
     * abc分组名，不返回前端：<code>abcName</code>
     */
    @JsonIgnore
    private String abcName;
    /**
     * 是否屏蔽患者 true：评估 false：未屏蔽
     */
    @ApiModelProperty(value = "是否屏蔽患者 true：评估 false：未屏蔽")
    private boolean shield;

    /**
     * 患者abc分组值：<code>abcKey</code>
     */
    @JsonInclude(Include.NON_NULL)
    private String abcKey;

    /**
     * 城市名称：<code>cityName</code>
     */
    @ApiModelProperty(value = "城市名称")
    @JsonInclude(Include.NON_NULL)
    private String cityName;

    /**
     * 扫码来源 ：<code>source</code>
     */
    @ApiModelProperty(value = "扫码来源")
    private Integer source;

    /**
     * 图文咨询价格:<code>consultCost</code>
     */
    @ApiModelProperty(value = "图文咨询价格")
    private Integer consultCost;

    @ApiModelProperty(value = "是否默认图文咨询价格（0：否 1：是）")
    private Integer defaultConsultCost;

    @ApiModelProperty(value = "取消关注 0:未取消 1：取消")
    private Integer subscribe;

    @ApiModelProperty(value = "取消关注描述")
    private String subscribeMsg = "患者已取消关注公众号，无法接收消息。";

    @ApiModelProperty(value = "X天后复诊")
    private Long xdayRevisit;

    @ApiModelProperty(value = "X天后复诊描述")
    private String xdayRevisitMsg;

    @ApiModelProperty(value = "X天后无药")
    private Long xdayNoMedicine;

    @ApiModelProperty(value = "X天后无药描述")
    private String xdayNoMedicineMsg;

    @ApiModelProperty(value = "高复购 0:不显示 1:显示")
    private Integer repurchase = 0;

    @ApiModelProperty(value = "高复购描述")
    private String repurchaseMsg = "在最近3个月内，有2次以上购买过(签收)推荐的处方单里的药品。";

    @ApiModelProperty(value = "忠实用户 0:不显示 1:显示")
    private Integer loyalCustomers = 0;

    @ApiModelProperty(value = "忠实用户描述")
    private String loyalCustomersMsg = "半年内累计有过3次（含）以上购买记录（签收），或3个月内至少沟通过一次。";

    @ApiModelProperty(value = "诊断")
    private List<String> diagnosis = Lists.newArrayList();

    @ApiModelProperty(value = "我的分组")
    private List<String> myGroup = Lists.newArrayList();

    @ApiModelProperty(value = "我的标签")
    private List<String> myTag = Lists.newArrayList();

    @ApiModelProperty(value = "咨询次数")
    private Integer totalSession;

    @ApiModelProperty(value = "最近咨询时间")
    //@JsonFormat(pattern = "yyyy年MM月dd日")
    private String lastSessionTime;

    @ApiModelProperty(value = "入组时间")
    private String joinGroupTime;

    @ApiModelProperty(value = "临观入组状态")
    private Integer effective;

    @ApiModelProperty(value = "临观病历状态")
    private Integer caseStatus;

    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ApiModelProperty(value = "用户中心的患者用户id")
    private Long ucUserId = 0L;

    @ApiModelProperty(value = "患者id，BD工作台改造后，h5页面需要这个参数且名称和位置必须一致")
    private Long patientId;

    @ApiModelProperty(value = "用户中心的患者用户id, 统一字段名")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生id，BD工作台改造后，h5页面需要这个参数且名称和位置必须一致")
    private Long doctorId;

    @ApiModelProperty(value = "用户中心的医生id，BD工作台改造后，h5页面需要这个参数且名称和位置必须一致")
    private Long ucDoctorId;

    @ApiModelProperty("注册时间")
    private String registerTime;

    @ApiModelProperty("用药到期时间")
    private String dueAtTime;

    @ApiModelProperty("通用时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date commonTime;

    @ApiModelProperty("出入临观组记录")
    private List<JoinAndOutActivityGroupRecordVO> recordList;

    @ApiModelProperty("医患加入项目标签信息")
    private List<UserJoinProjectInfoVO.ProjectInfoVO> doctorPatientProjectLabelInfoList;

    @ApiModelProperty("患者图文咨询费用信息，单位已转换")
    private CureConsultFeeResponse cureConsultFeeResponse;

    public PatientVo fillPatientVoByRevisitTimeMap(Map<String, Object> revisitTimeMap) {
        // 2018/7/30 下午1:28 王泽浩 redis 中获取X天后复诊
        Object revisitTimeObj = revisitTimeMap.get(this.getId() + "");
        if (revisitTimeObj != null) {
            // X天后复诊：
            long daySub = DateUtil.getDaySub(new Date(), (Date) revisitTimeObj);
            if (daySub > -1) {
                this.setXdayRevisit(daySub);
                this.setXdayRevisitMsg(String.format("患者应该%s天后复诊，根据最近一份病历医嘱小结里的下次复诊时间计算而得。", daySub == 0 ? "今" : daySub));
            }
        }
        return this;
    }

    public PatientVo fillPatientVoByDiagnosisMap(Map<Long, List<String>> diagnosisMap) {
        // 2018/7/30 下午1:19 王泽浩 这里通过redis获取诊断
        List<String> diagnosisList = diagnosisMap.get(this.getId());
        if (CollectionUtil.isNotEmpty(diagnosisList)) {
            // 诊断
            this.setDiagnosis(diagnosisList);
        }
        return this;
    }

    public PatientVo fillPatientVoByXDayNoMedicineMap(Map<String, Object> xDayNoMedicineMap) {
        // 2018/7/30 下午1:19 王泽浩 这里通过redis获取X天无药
        Object xDayNoMedicineObj = xDayNoMedicineMap.get(this.getId() + "");
        // X天后无药
        if (xDayNoMedicineObj != null) {
            long daySub = DateUtil.getDaySub(new Date(), (Date) xDayNoMedicineObj);
            if (daySub > -1) {
                this.setXdayNoMedicine(daySub);
                // X天后无药描述
                this.setXdayNoMedicineMsg(String.format("%s天后患者吃完药了，建议关注患者病情和复购。", daySub == 0 ? "今" : daySub));
            }
        }
        return this;
    }

    public PatientVo fillPatientVoByGroupNams(Map<Long, List<String>> groupNams) {
        // 患者分组
        this.setMyGroup(groupNams.get(this.getId()));
        return this;
    }

    public PatientVo fillPatientVoByRevisitViewMap(Map<String, String> revisitViewMap) {
        List<String> result = new ArrayList<>();
        String revisitTime = revisitViewMap.getOrDefault(this.getId() + "", "1");
        switch (revisitTime) {
            case "":
            case "1":
            case "0":
                break;
            case "2":
                result.add("1次复诊");
                break;
            case "3":
                result.add("2次复诊");
                break;
            case "4":
                result.add("3次复诊");
                break;
            default:
                result.add("重点患者");
                break;
        }
        this.setMyTag(result);
        return this;
    }

    public PatientVo fillPatientVoByFinalConsultInfoVoMap(Map<Long, DoctorPatientConsultInfoVO> finalConsultInfoVoMap) {
        // 设置问诊次数和最近问诊时间
        Integer cnt = 0;
        String lastConsultTimeString = "";
        if (Objects.nonNull(finalConsultInfoVoMap)) {
            DoctorPatientConsultInfoVO vo = finalConsultInfoVoMap.get(this.getId());
            if (!Objects.equals(vo, null)) {
                cnt = vo.getConsultTimes();
                Date lastConsultTime = vo.getLastConsultTime();
                this.setCommonTime(lastConsultTime);
                if (lastConsultTime != null) {
                    lastConsultTimeString = DateUtil.formatDate(lastConsultTime, "yyyy年MM月dd日");
                }
            }
        }
        this.setTotalSession(cnt);
        this.setLastSessionTime(lastConsultTimeString);
        return this;
    }

    public PatientVo fillPatientVoByTimeType(Integer timeType, Map<Long, Date> timeMap) {
        if (MapUtil.isNotEmpty(timeMap) && Objects.nonNull(timeType)) {
            SearchContactsEnum searchContactsEnum = Optional.ofNullable(SearchContactsEnum.enumFromType(timeType))
                    .orElse(SearchContactsEnum.NOT_ARCHIVE);
            Date time = timeMap.get(this.getId());
            this.setCommonTime(time);
            String timeString = Optional.ofNullable(time).map(x -> DateUtil.formatDate(x, "yyyy年MM月dd日")).orElse(null);
            switch (searchContactsEnum) {
                case REGISTER_TIME:
                case CREATE_TIME:
                    this.setRegisterTime(timeString);
                    break;
                case EXPIRE_TIME:
                    this.setDueAtTime(timeString);
                    break;
                default:
                    break;
            }
        }
        return this;
    }
}
