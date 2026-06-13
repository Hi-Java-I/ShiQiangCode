/**
 *
 */
package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.common.enums.cure.ConsultFeeConfigStatusEnum;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.order.model.vo.PatientOrderVO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrMessageConsultCharge;
import com.naiterui.ehp.bp.domain.DrPatientGroupDetail;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IConsultSessionDao;
import com.naiterui.ehp.bs.doctor.dao.IDrMessageConsultChargeDao;
import com.naiterui.ehp.bs.doctor.dao.IDrPatientGroupDetailDao;
import com.naiterui.ehp.bs.doctor.dao.IPatientPersonDoctorDao;
import com.naiterui.ehp.bs.doctor.domain.MedicationRecom;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.plus.CureFeignPlus;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.DrMedicationRecomMapper;
import com.naiterui.ehp.bs.doctor.service.IDrMessageConsultChargeService;
import com.naiterui.ehp.bs.doctor.service.IPatientGroupService;
import com.naiterui.ehp.bs.doctor.service.IPatientService;
import com.naiterui.ehp.bs.doctor.service.IPatientV2Service;
import com.naiterui.ehp.bs.doctor.utils.ConsultChargeUtil;
import com.naiterui.ehp.bs.doctor.utils.PatientIntelligentLabelUtil;
import com.naiterui.ehp.bs.doctor.vo.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 医生图文咨询收费业务层
 * @author guoyongxiang
 * @since 2.7.0
 */
@Service
public class DrMessageConsultChargeServiceImpl implements IDrMessageConsultChargeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrMessageConsultChargeServiceImpl.class);

    /** 全选 */
    private static final Integer SELECTED_ALL = 1;
    /** 字符串列表分隔符 */
    private static final String SPLIT_STR = ",";

    /** 未分组ID */
    private static final Long UNGROUPED_ID = 0L;
    /** 未分组名称 */
    private static final String UNGROUPED_NAME = "未分组患者";

    @Resource
    private OrderRemoteApi orderRemoteApi;

    @Autowired
    private IDrMessageConsultChargeDao drMessageConsultChargeDao;
    @Autowired
    private IConsultSessionDao consultSessionDao;
    @Autowired
    private IPatientPersonDoctorDao patientPersonDoctorDao;
    @Autowired
    private IPatientGroupService patientGroupService;
    @Autowired
    private IDrPatientGroupDetailDao drPatientGroupDetailDao;
    @Autowired
    private IPatientService patientService;
    @Autowired
    private IPatientV2Service patientV2Service;
    @Autowired
    private DrMedicationRecomMapper drMedicationRecomMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Resource
    CureFeignPlus cureFeignPlus;

    @Override
    public Integer getChargeById(Long doctorId, Long patientId) {
        return this.drMessageConsultChargeDao.getChargeById(doctorId, patientId);
    }

    @Override
    public void saveCharge(Long doctorId, Integer charge, Integer selectedAll, String groupIdStr, String patientIdStr)
            throws BusinessException {

        // 全选免费直接批量删除
        /*if (charge < 1 && SELECTED_ALL.equals(selectedAll)) {
            this.deleteChargeAll(doctorId);
        } else {

            // 获取选中患者列表
            Set<Long> patientIds = this.getSelectedPatientIds(doctorId, selectedAll, groupIdStr, patientIdStr);

            // 设置免费
            if (charge < 1) {
                this.deleteCharge(doctorId, patientIds);
            } else {
                this.updateCharge(doctorId, charge, patientIds);
            }
        }*/

        // 获取选中患者列表
        Set<Long> patientIds = this.getSelectedPatientIds(doctorId, selectedAll, groupIdStr, patientIdStr);
        this.updateCharge(doctorId, charge, patientIds);
    }

    /**
     * 获取选中的患者列表
     * DrMessageConsultChargeServiceImpl.getSelectedPatientIds()
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     * @param doctorId
     * @param selectedAll
     * @param groupIdStr
     * @param patientIdStr
     * @return
     * @throws BusinessException
     */
    private Set<Long> getSelectedPatientIds(Long doctorId, Integer selectedAll, String groupIdStr, String patientIdStr)
            throws BusinessException {

        Set<Long> patientIdSet = new HashSet<>();

        // 全选查询医生所有患者进行设置
        if (SELECTED_ALL.equals(selectedAll)) {

            // 查询医生所有的患者列表
            List<Long> patientIds = this.patientPersonDoctorDao.getPatientIdsByDoctorId(doctorId);
            patientIdSet.addAll(patientIds);

        } else {

            if (!StringUtils.isBlank(groupIdStr) && groupIdStr.length() > 0) {
                List<Long> groupIds = StringUtil.convertLongStr2List(groupIdStr, ",");
                // 全选了某个分组
                List<Long> patientIds = this.getPatientIdListByGroupIds(groupIds, doctorId);

                // 包含未分组的患者
                if (groupIds.contains(UNGROUPED_ID)) {
                    List<Long> ungroupedPatientIds = this.getUngroupedPatientIds(doctorId);
                    patientIds.addAll(ungroupedPatientIds);
                }

                patientIdSet.addAll(patientIds);
            }

            if (!StringUtils.isBlank(patientIdStr) && patientIdStr.length() > 0) {
                // 单独选择的患者
                List<Long> patientIds = StringUtil.convertLongStr2List(patientIdStr, SPLIT_STR);
                patientIdSet.addAll(patientIds);
            }
        }

        if (patientIdSet.size() < 1) {
            LOGGER.warn("未选择有效患者doctorId {}, selectedAll {}, groupIdStr {}, patientIdStr {}", doctorId, selectedAll, groupIdStr, patientIdStr);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "未选择有效患者");
        }
        List<Long> result = patientV2Service.removeHaiNanPatientId(new ArrayList<>(patientIdSet), doctorId);
        return new HashSet<>(result);
    }

    /**
     * 删除患者收费设置
     * DrMessageConsultChargeServiceImpl.deleteChargeAll()
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     * @param doctorId
     * @throws BusinessException
     */
    private void deleteChargeAll(Long doctorId) {
        this.drMessageConsultChargeDao.deleteChareByDoctorId(doctorId);
    }

    /**
     * 删除指定患者收费设置
     * DrMessageConsultChargeServiceImpl.deleteCharge()
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     * @param doctorId
     * @param patientIds
     */
    private void deleteCharge(Long doctorId, Set<Long> patientIds) {
        this.drMessageConsultChargeDao.deleteChareByDoctorId(doctorId, patientIds);
    }

    /**
     * 更新患者收费设置
     * DrMessageConsultChargeServiceImpl.updateCharge()
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     * @param doctorId
     * @param charge
     * @param patientIds
     */
    private void updateCharge(Long doctorId, Integer charge, Set<Long> patientIds) {

        Set<PatientMessageChargeVO> chargeVOSet = new HashSet<>();

        // 转换患者列表为费用设置VO列表
        this.convertChargeSet(chargeVOSet, charge, patientIds);

        // 批量保存收费设置
        this.drMessageConsultChargeDao.saveChargeByDoctorId(doctorId, chargeVOSet);
    }

    /**
     * 将患者ID列表转换成收费患者列表
     * DrMessageConsultChargeServiceImpl.convertChargeSet()
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     * @param chargeVOSet
     * @param charge
     * @param patientIds
     */
    private void convertChargeSet(Set<PatientMessageChargeVO> chargeVOSet, Integer charge, Set<Long> patientIds) {
        for (Long patientId : patientIds) {
            chargeVOSet.add(new PatientMessageChargeVO(patientId, charge));
        }
    }

    /**
     * 根据分组ID列表获取患者ID列表
     * DrMessageConsultChargeServiceImpl.getPatientIdListByGroupIds()
     * @Author guoyongxiang
     * @Date 2017年4月2日
     * @since 2.7.0
     * @param groupIds
     * @param doctorId
     * @return
     */
    private List<Long> getPatientIdListByGroupIds(List<Long> groupIds, Long doctorId) {
        List<DrPatientGroupDetail> groupPatients = this.drPatientGroupDetailDao.getDetailByGroupIds(groupIds, doctorId);

        List<Long> patientIds = new ArrayList<>();
        for (DrPatientGroupDetail groupPatient : groupPatients) {
            Long patientId = groupPatient.getPatientId();

            if (!patientIds.contains(patientId)) {
                patientIds.add(patientId);
            }
        }
        return patientV2Service.removeHaiNanPatientId(patientIds, doctorId);
    }

    @Override
    public List<PatientGroupVo> getPatientGroups(Long doctorId) {
        // 查询患者分组列表
        List<PatientGroupVo> group = this.patientGroupService.findPatientGroupByDoctorId(doctorId);

        // 增加未分组
        List<Long> ungroupedPatientIds = this.getUngroupedPatientIds(doctorId);
        group.add(new PatientGroupVo(UNGROUPED_ID, UNGROUPED_NAME, (long) ungroupedPatientIds.size()));

        // 过滤空分组
        List<PatientGroupVo> patientGroup = new ArrayList<>();
        for (PatientGroupVo vo : group) {
            if (vo.getGroupCount() > 0) {
                patientGroup.add(vo);
            }
        }

        return patientGroup;
    }

    /**
     * 根据医生id获取为分组患者信息
     * DrMessageConsultChargeServiceImpl.getUngroupedPatientIds()
     * @Author guoyongxiang
     * @Date 2017年4月2日
     * @since 2.7.0
     * @param doctorId
     * @return
     */
    private List<Long> getUngroupedPatientIds(Long doctorId) {

        // 查询已分组患者列表
        List<DrPatientGroupDetail> groupPatientList = this.drPatientGroupDetailDao.getDetailByDoctorId(doctorId);
        Map<Long, DrPatientGroupDetail> patientIdMap = groupPatientList.stream()
                                                                       .collect(Collectors.toMap(DrPatientGroupDetail::getPatientId,
                                                                               groupPatient -> groupPatient, (a, b) -> b));

        // 查询医生所有患者列表
        List<Long> allPatientIds = this.patientPersonDoctorDao.getPatientIdsByDoctorId(doctorId);

        // 排除未分组用户
        return patientV2Service.removeHaiNanPatientId(allPatientIds, doctorId).stream().filter(patientId -> !patientIdMap.containsKey(patientId)).collect(Collectors.toList());
    }

    @Override
    public List<ConsultChargePatientGroupDetailVO> getPatientsByGroupId(Long groupId, Long doctorId, Integer setStatus) throws Exception {
        Doctor doctor = doctorMapper.selectById(doctorId);
        // 根据分组ID查询组内患者
        Set<Long> patientIdSet = new HashSet<>();

        if (UNGROUPED_ID.equals(groupId)) {
            // 未分组
            List<Long> ungroupedPatientIds = this.getUngroupedPatientIds(doctorId);
            patientIdSet.addAll(ungroupedPatientIds);
        } else {
            // 已分组
            List<Long> groupPatientIds = this.drPatientGroupDetailDao.getPatientIdsByGroupId(groupId, doctorId);
            patientIdSet.addAll(groupPatientIds);
        }
        // 移除海南患者
        List<Long> patientIds = patientV2Service.removeHaiNanPatientId(new ArrayList<>(patientIdSet), doctorId);

        // 获取患者姓名信息
        List<PatientVo> patientVOList = this.patientService.getPatientsByDoctorId(doctorId, patientIds);

        // 查询收费价格
        Map<Long, Integer> chargeMap = this.drMessageConsultChargeDao.getChargeListByDoctorId(doctorId);

        // 查询最新的医患图文咨询费配置信息
        Set<Long> ucPatientIds = patientVOList.stream().map(PatientVo::getUcUserId).collect(Collectors.toSet());
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder()
                .ucDoctorId(doctor.getUcUserId())
                .ucPatientIds(ucPatientIds)
                .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode()).build();
        List<CureConsultFeeResponse> cureConsultFeeResponseList = cureFeignPlus.queryConsultFeeConfigByUcDoctorId(cureChargeFeeRequest);
        Map<Long, List<CureConsultFeeResponse>> patientFeeConfigListMap = cureConsultFeeResponseList.stream().collect(Collectors.groupingBy(CureConsultFeeResponse::getUcPatientId));
        // 组装收费价格
        List<ConsultChargePatientGroupDetailVO> chargeList = new ArrayList<>();
        for (PatientVo patient : patientVOList) {
            Long patientId = patient.getId();
            // 患者姓名
            String name = patient.getName();
            if (!StringUtils.isBlank(patient.getRemarkName())) {
                name = patient.getRemarkName();
            }
            // 收费金额
            Integer charge = ConsultChargeUtil.getConsultCharge(chargeMap, patientId);
            // 获取最新的医患图文咨询费配置信息，并根据入参进行筛选
            List<CureConsultFeeResponse> consultFeeResponseList = patientFeeConfigListMap.get(patient.getUcUserId());
            chargeList.add(ConsultChargePatientGroupDetailVO.builder()
                    .patientId(patientId)
                    .ucPatientId(patient.getUcUserId())
                    .name(name).headUrl(patient.getPatientIcon())
                    .age(patient.getAge())
                    .gender(patient.getGender())
                    .consultCost(charge)
                    .realName(patient.getRealName())
                    .remarkName(patient.getRemarkName())
                    .cureConsultFeeResponse(CollectionUtil.isEmpty(consultFeeResponseList) ? null : ConsultChargeUtil.unitConverConsultFeeConfig(consultFeeResponseList.get(0)))
                    .build());
        }
        if (ObjectUtil.isNotNull(setStatus)) {
            // 根据入参过滤
            if (Objects.equals(0, setStatus)) {
                chargeList.removeIf(patientVo -> patientVo.getCureConsultFeeResponse() != null);
            } else {
                chargeList.removeIf(patientVo -> patientVo.getCureConsultFeeResponse() == null);
            }
        }
        return chargeList;
    }

    /**
     * 患者复诊标识刷新
     *
     * @param initFlag
     */
    @Override
    @Transactional(readOnly = true, rollbackFor = Exception.class)
    @Async
    public void refreshRevist(boolean initFlag) {
        Date dateLt = new Date();
        Date dateGte = DateUtil.minusMinutes(dateLt, 30);
        if (initFlag) {
            dateGte = DateUtil.parseStrToDateTime("2020-01-01 00:00:00");
        }
        //List<RevisitFlagVO> revisitFlagVO = drMessageConsultChargeDao.findRevisitFlag(dateGte, dateLt);
        List<RevisitFlagVO> revisitFlagVO = Lists.newArrayList();
        List<PatientOrderVO> patientOrderVOList = orderRemoteApi.getOrderInfoByOrderTime(dateGte, dateLt).getData();
        if (CollectionUtils.isNotEmpty(patientOrderVOList)) {
            List<MedicationRecom> medicationRecomList = drMedicationRecomMapper.selectList(new LambdaUpdateWrapper<MedicationRecom>().in(MedicationRecom::getId, patientOrderVOList.stream().map(PatientOrderVO::getRecomId).collect(Collectors.toSet())));
            Map<Long, MedicationRecom> recomIdAndMedicationRecomMap = medicationRecomList.stream().collect(Collectors.toMap(MedicationRecom::getId, Function.identity()));
            List<Patient> patientList = patientService.getPatientByUcIds(patientOrderVOList.stream().map(PatientOrderVO::getUcPatientId).collect(Collectors.toList()));
            Map<Long, Patient> ucPatientIdMap = patientList.stream().collect(Collectors.toMap(Patient::getUcUserId, Function.identity()));
            for (PatientOrderVO patientOrderVO : patientOrderVOList) {
                RevisitFlagVO vo = new RevisitFlagVO();
                vo.setDoctorId(patientOrderVO.getDoctorId());
                vo.setPatientId(ucPatientIdMap.get(patientOrderVO.getUcPatientId()).getId());
                vo.setRecomId(patientOrderVO.getRecomId());
                vo.setSessionId(recomIdAndMedicationRecomMap.get(patientOrderVO.getRecomId()).getSessionId());
                revisitFlagVO.add(vo);
            }
        }

        revisitFlagVO.forEach(flagVO -> {
            PatientIntelligentLabelUtil.putRevisitFlag(flagVO.getDoctorId(), flagVO.getPatientId(), flagVO.getSessionId());
        });
    }

    /**
     * 患者会话信息刷新
     *
     * @param initFlag
     */
    @Override
    @Transactional(readOnly = true, rollbackFor = Exception.class)
    @Async
    public void refreshSession(boolean initFlag) {
        Date dateLt = new Date();
        Date dateGte = DateUtil.minusMinutes(dateLt, 30);
        if (initFlag) {
            dateGte = DateUtil.parseStrToDateTime("2020-01-01 00:00:00");
        }
        List<ConsultSession> consultSessions = consultSessionDao.getConsultSession(dateGte, dateLt);
        consultSessions.forEach(consultSession -> {
            PatientIntelligentLabelUtil.putSessionFlag(consultSession.getDoctorId(), consultSession.getPatientId(), consultSession.getId(), consultSession.getStartTime());
        });
    }




    @Override
    public void deleteConsultAllowed(Long doctorId, Integer selectedAll, String groupIdStr, String patientIdStr) throws BusinessException {
        // 获取选中患者列表
        Set<Long> patientIds = this.getSelectedPatientIds(doctorId, selectedAll, groupIdStr, patientIdStr);
        patientIds.forEach(patientId->{
            //清除禁言标记
            RedisUtil.keyOps().delete(getConsultAllowedKey(doctorId, patientId));
        });
    }



    /**
     * 获取医生和患者聊天通道是否禁言的标记
     */
    public static String getConsultAllowedKey(Long doctorId, Long patientId) {
        return "consult_allowed_" + doctorId + "_" + patientId;
    }


    /**
     * 根据用户 uid 查询医生问诊诊费信息
     *
     * @param doctorIds 医生 id
     * @param patientId 用户的id(注意是用户中心的 id)
     * @return 医生问诊诊费
     * @author liuqiuyi
     * @date 2022/3/29 09:25
     */
    @Override
    public List<MessageConsultChargeVO> getMessageConsultChargeInfo(Set<Long> doctorIds, Long patientId) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            LOGGER.error("invoke DrMessageConsultChargeServiceImpl.getMessageConsultChargeInfo() param is null");
            return Lists.newArrayList();
        }
        // 1.如果用户 id 为 null,查询医生的全局诊费
        if (Objects.isNull(patientId)) {
            List<DrMessageConsultCharge> consultChargeList = drMessageConsultChargeDao.getChargeByPatientIds(doctorIds, 0L);
            return buildConsultChargeInfo(consultChargeList);
        }
        // 2.如果用户 id 不为 null,先查询医生单独设置给这个用户的诊费
        List<DrMessageConsultCharge> consultChargeList = drMessageConsultChargeDao.getChargeByPatientIds(doctorIds, patientId);
        // 筛选出没有单独给用户设置诊费的医生
        Set<Long> hasUserChargeDoctorIdList = consultChargeList.stream().map(charge -> charge.getChargePK().getDoctorId()).collect(Collectors.toSet());
        Set<Long> noUserChargerDoctorList = difference(doctorIds, hasUserChargeDoctorIdList);
        // 组装返回值
        List<MessageConsultChargeVO> consultChargeVOList = buildConsultChargeInfo(consultChargeList);
        if (CollectionUtils.isEmpty(noUserChargerDoctorList)) {
            return consultChargeVOList;
        }
        // 3.如果某些医生没有单独给这个用户设置诊费,取这些医生的全局诊费
        List<DrMessageConsultCharge> consultCharges = drMessageConsultChargeDao.getChargeByPatientIds(noUserChargerDoctorList, 0L);
        consultChargeVOList.addAll(buildConsultChargeInfo(consultCharges));
        return consultChargeVOList;
    }

    private List<MessageConsultChargeVO> buildConsultChargeInfo(List<DrMessageConsultCharge> consultChargeList){
        if (CollectionUtils.isEmpty(consultChargeList)) {
            return Lists.newArrayList();
        }
        List<MessageConsultChargeVO> consultChargeVOList = Lists.newArrayListWithCapacity(consultChargeList.size());
        consultChargeList.forEach(drMessageConsultCharge -> {
            MessageConsultChargeVO chargeVO = new MessageConsultChargeVO();
            chargeVO.setPrice(drMessageConsultCharge.getCharge());
            chargeVO.setDoctorId(drMessageConsultCharge.getChargePK().getDoctorId());
            chargeVO.setPatientId(drMessageConsultCharge.getChargePK().getPatientId());
            consultChargeVOList.add(chargeVO);
        });
        return consultChargeVOList;
    }

    private Set<Long> difference(Set<Long> sourceDoctorIds, Set<Long> targetDoctorIds) {
        return Sets.difference(sourceDoctorIds, targetDoctorIds);
    }
}
