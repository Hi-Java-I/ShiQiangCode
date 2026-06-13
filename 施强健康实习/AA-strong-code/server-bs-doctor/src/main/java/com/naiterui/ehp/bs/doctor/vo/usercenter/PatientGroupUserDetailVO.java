package com.naiterui.ehp.bs.doctor.vo.usercenter;

import com.drstrong.health.common.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.utils.ABCUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zws
 * 医生分组患者详情信息
 */
@Data
@Accessors(chain = true)
public class PatientGroupUserDetailVO implements Serializable {

    private static final long serialVersionUID = -3408451985574837169L;

    public static final String UN_GROUP_NAME = "未分组";

    @ApiModelProperty("分组ID")
    private Long id;

    @ApiModelProperty("分组名")
    private String groupName;

    @ApiModelProperty("分组人数")
    private Integer groupCount;

    @ApiModelProperty("分组简介")
    private String activityGroupIntroduction;

    @ApiModelProperty("是否平台组")
    private Boolean systemGroupFlag;

    @ApiModelProperty(value = "活动开始时间")
    private Date beginTime;

    @ApiModelProperty(value = "活动结束时间")
    private Date endTime;

    @ApiModelProperty("分组中的患者")
    private List<PatientVo> patientVoList;

    @ApiModelProperty("入组方式:0-综合入组,1-自动入组")
    private Integer groupingMode;


    /**
     * 组装分组结果
     * patientGroupUserDetailVOList为最后组装结果
     */
    public static void buildByPatientVoListAndPatientGroupUserDetailVOList(List<PatientVo> patientVoList, List<PatientGroupUserDetailVO> patientGroupUserDetailVOList) {
        //1.组装分组结果
        List<Long> groupPatientIdList = new ArrayList<>();
        Map<Long, PatientVo> patientVoMap = patientVoList.stream().collect(Collectors.toMap(PatientVo::getId, Function.identity()));
        for (PatientGroupUserDetailVO patientGroupUserDetailVO : patientGroupUserDetailVOList) {
            List<PatientVo> groupPatientList = patientGroupUserDetailVO.getPatientVoList();
            //已分组患者
            List<Long> idList = groupPatientList.stream().map(PatientVo::getId).collect(Collectors.toList());
            groupPatientIdList.addAll(idList);
            //患者id转化为患者详情
            groupPatientList = idList.stream().map(patientVoMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            //组内按字母排序
            try {
                groupPatientList = ABCUtil.toABC(groupPatientList, "abcName").stream()
                        .flatMap(x -> x.getVoList().stream()).collect(Collectors.toList());
            } catch (Exception e) {
                throw new BusinessException("分组患者字母排序失败");
            }
            patientGroupUserDetailVO.setPatientVoList(groupPatientList)
                    .setGroupCount(groupPatientList.size());
        }
        //2.增加未分组
        List<Long> allPatientIdList = patientVoList.stream().map(PatientVo::getId).collect(Collectors.toList());
        List<Long> unGroupPatientIdList = allPatientIdList.stream()
                .filter(x -> !groupPatientIdList.contains(x)).distinct().collect(Collectors.toList());
        List<PatientVo> unGroupPatientList = unGroupPatientIdList.stream().map(patientVoMap::get)
                .filter(Objects::nonNull).collect(Collectors.toList());
        //组内按字母排序
        try {
            unGroupPatientList = ABCUtil.toABC(unGroupPatientList, "abcName").stream()
                    .flatMap(x -> x.getVoList().stream()).collect(Collectors.toList());
        } catch (Exception e) {
            throw new BusinessException("未分组患者字母排序失败");
        }
        patientGroupUserDetailVOList.add(new PatientGroupUserDetailVO()
                .setSystemGroupFlag(Boolean.FALSE)
                .setGroupName(PatientGroupUserDetailVO.UN_GROUP_NAME)
                .setGroupCount(unGroupPatientIdList.size())
                .setPatientVoList(unGroupPatientList));
    }

    /**
     * 组装分组结果
     * patientGroupUserDetailVO为最后组装结果
     */
    public static void buildByPatientVoListAndPatientGroupUserDetailVO(List<PatientVo> patientVoList, PatientGroupUserDetailVO vo) {
        //1.组装分组结果
        Map<Long, PatientVo> patientVoMap = patientVoList.stream().collect(Collectors.toMap(PatientVo::getId, Function.identity()));
            List<PatientVo> groupPatientList = vo.getPatientVoList();
            //已分组患者
            List<Long> idList = groupPatientList.stream().map(PatientVo::getId).collect(Collectors.toList());
            //患者id转化为患者详情
            groupPatientList = idList.stream().map(patientVoMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            //组内按字母排序
            try {
                groupPatientList = ABCUtil.toABC(groupPatientList, "abcName").stream()
                        .flatMap(x -> x.getVoList().stream()).collect(Collectors.toList());
            } catch (Exception e) {
                throw new BusinessException("分组患者字母排序失败");
            }
            vo.setPatientVoList(groupPatientList)
                    .setGroupCount(groupPatientList.size());

    }

}
