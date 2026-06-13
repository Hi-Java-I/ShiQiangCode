package com.drstrong.health.cure.service.handler;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.cure.feign.DoctorFeign;
import com.drstrong.health.cure.util.JacksonUtils;
import com.drstrong.health.cure.vo.doctor.CureDoctorVO;
import com.drstrong.health.cure.vo.old.PatientRemarkNameVO;
import com.drstrong.health.cure.vo.patient.CurePatientVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lx
 * @date 2021/12/23 10:07
 */
@Slf4j
@Component
public class UserHandler {

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Value("${doctor.img-url}")
    private String doctorUrl;

    @Autowired
    private DoctorFeign doctorFeign;


    /**
     * 根据医生用户中心id获取医生信息
     *
     * @param ucDoctorId
     * @return {@link DoctorVO}
     * @author lx
     * @date 2021/12/23 10:30
     */
    public DoctorVO getDoctorInfoByUcDoctorId(Long ucDoctorId){
        Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(Arrays.asList(ucDoctorId));
        if (listResult == null || !listResult.isSuccess()) {
            return null;
        }
        List<DoctorVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        return data.get(0);
    }

    /**
     * 根据医生用户中心id获取医生信息
     *
     * @param ucDoctorId
     * @return {@link CureDoctorVO}
     * @author lx
     * @date 2021/12/23 10:30
     */
    public CureDoctorVO getDoctorVOInfoByUcDoctorId(Long ucDoctorId){
        Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(Arrays.asList(ucDoctorId));
        if (listResult == null || !listResult.isSuccess()) {
            return null;
        }
        List<DoctorVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        CureDoctorVO cureDoctorVO = new CureDoctorVO();
        BeanUtils.copyProperties(data.get(0),cureDoctorVO);
        return cureDoctorVO;
    }


    /**
     * 根据医患关系获取患者信息
     * 根据患者用户中心id可能获取多条，不再使用多条默认取桐庐这个规则，
     * 而是如果有医生信息，获取对应医生绑定的患者的信息，同时绑定多个，再取桐庐
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return {@link PatientVO}
     * @author lx
     * @date 2021/12/23 10:31
     */
    public PatientVO getPatientInfoByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId){
        Result<Long> patientIdResult = ucUserFacade.getPatientIdByUcDoctorAndPatientId(ucPatientId, ucDoctorId);
        if (patientIdResult == null || !patientIdResult.isSuccess()) {
            return null;
        }
        Long patientId = patientIdResult.getData();
        if (patientId == null) {
            return null;
        }
        Result<List<PatientVO>> listResult = patientFacade.selectByPatientIds(Arrays.asList(patientId));
        if (listResult == null || !listResult.isSuccess()) {
            return null;
        }
        List<PatientVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        return data.get(0);
    }


    /**
     * 获取医生和患者姓名
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return {@link NameVO}
     * @author lx
     * @date 2021/12/23 15:18
     */
    public NameVO getNameInfoByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId){
        DoctorVO doctorVO = getDoctorInfoByUcDoctorId(ucDoctorId);
        String doctorName = doctorVO == null ? "" : doctorVO.getName();

        String patientName = "";
        if (ucPatientId != null) {
            PatientVO patientVO = getPatientInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
            if (patientVO != null) {
                patientName = StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName();
            }
        }

        NameVO nameVO = new NameVO();
        nameVO.setDoctorName(doctorName);
        nameVO.setPatientName(patientName);
        return nameVO;
    }

    /**
     * 获取医生和患者id
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return {@link IdVO}
     * @author lx
     * @date 2021/12/29 10:44
     */
    public IdVO getIdInfoByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId){
        DoctorVO doctorVO = getDoctorInfoByUcDoctorId(ucDoctorId);
        Long doctorId = doctorVO == null ? null : doctorVO.getId();

        Long patientId = null;
        if (ucPatientId != null) {
            PatientVO patientVO = getPatientInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
            if (patientVO != null) {
                patientId = patientVO.getId();
            }
        }

        IdVO idVO = new IdVO();
        idVO.setDoctorId(doctorId);
        idVO.setPatientId(patientId);
        return idVO;
    }

    /**
     * 获取医生和患者id和姓名
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return {@link NameAndIdVo}
     */
    public NameAndIdVo getNameAndIdInfoByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        DoctorVO doctorVO = getDoctorInfoByUcDoctorId(ucDoctorId);
        Long doctorId = doctorVO == null ? null : doctorVO.getId();
        String doctorName = doctorVO == null ? "" : doctorVO.getName();

        Long patientId = null;
        String patientName = "";
        if (ucPatientId != null) {
            PatientVO patientVO = getPatientInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
            if (patientVO != null) {
                patientName = StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName();
                patientId = patientVO.getId();
            }
        }

        NameAndIdVo nameAndIdVo = new NameAndIdVo();
        nameAndIdVo.setDoctorId(doctorId);
        nameAndIdVo.setPatientId(patientId);
        nameAndIdVo.setDoctorName(doctorName);
        nameAndIdVo.setPatientName(patientName);
        return nameAndIdVo;
    }


    /**
     * 批量获取医生list信息
     *
     * @param ucDoctorIds
     * @return {@link List< DoctorVO>}
     * @author lx
     * @date 2022/1/7 15:19
     */
    public List<DoctorVO> selectDoctorInfoByUcDoctorIds(List<Long> ucDoctorIds){
        List<DoctorVO> doctorVOS = new ArrayList<>();
        Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIdsPost(ucDoctorIds);
        if (result != null && result.isSuccess()) {
            doctorVOS = result.getData();
        }
        return doctorVOS;
    }

    /**
     * 批量获取患者list信息
     *
     * @param ucPatientIds
     * @return {@link List< PatientVO>}
     * @author lx
     * @date 2022/1/7 15:19
     */
    public List<PatientVO> selectPatientInfoByUcPatientIds(List<Long> ucPatientIds){
        Result<List<PatientVO>> result = patientFacade.selectByUcUserIdsPost(ucPatientIds);
        if (result == null || !result.isSuccess()) {
            return new ArrayList<>();
        }
        List<PatientVO> patientVOS = result.getData();
        if (CollectionUtils.isEmpty(patientVOS)) {
            return new ArrayList<>();
        }
        for (PatientVO patientVO : patientVOS) {
            // 如果患者的实名为空，则取患者的昵称
            patientVO.setName(StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName());
        }
        return patientVOS;
    }

    /**
     * 批量获取医生map信息：DoctorVO
     *
     * @param ucDoctorIds
     * @return {@link Map< Long, DoctorVO>}
     * @author lx
     * @date 2022/1/7 15:25
     */
    public Map<Long, DoctorVO> selectDoctorMapByUcDoctorIds(List<Long> ucDoctorIds){
        List<DoctorVO> doctorVOS = selectDoctorInfoByUcDoctorIds(ucDoctorIds);
        return doctorVOS.stream().map(doctorVO -> {
            // 医生头像拼接域名
            doctorVO.setHeadUrl(doctorUrl + doctorVO.getHeadUrl());
            return doctorVO;
        }).collect(Collectors.toMap(DoctorVO::getUcUserId, t -> t, (v1, v2) -> v1));
    }

    /**
     * 批量获取患者map信息：PatientVO
     *
     * @param ucPatientIds
     * @return {@link Map< Long, PatientVO>}
     * @author lx
     * @date 2022/1/7 15:25
     */
    public Map<Long, PatientVO> selectPatientMapByUcPatientIds(List<Long> ucPatientIds){
        List<PatientVO> patientVOS = selectPatientInfoByUcPatientIds(ucPatientIds);
        return patientVOS.stream().collect(Collectors.toMap(PatientVO::getUcUserId, t -> t, (v1, v2) -> v1));
    }

    /**
     * 获取初始患者信息
     * */
    public Map<Long, PatientVO> selectOriginPatientVOMapByUcPatientIds(List<Long> ucPatientIds){
        List<PatientVO> patientVOList = new ArrayList<>();
        Result<List<PatientVO>> result = patientFacade.selectByUcUserIdsPost(ucPatientIds);
        if (result != null && result.isSuccess()) {
            patientVOList = result.getData();
        }
        return patientVOList.stream().collect(Collectors.toMap(PatientVO::getUcUserId, t -> t, (v1, v2) -> v1));
    }


    /**
     *  获取医生用户的患者备用名信息
     * */
    public Map<Long, PatientRemarkNameVO> selectPatientRemarkNameVOMapByUcPatientIds(Long ucDoctorId, List<Long> ucPatientIds){
        //获取患者备注
        List<PatientRemarkNameVO> patientRemarkNameVOList = new ArrayList<>();
        CommonResponse<List<PatientRemarkNameVO>> result = doctorFeign.getDoctorPatientRemarkInfo(ucDoctorId, ucPatientIds);
        if (result != null && !result.isSuccess()) {
            patientRemarkNameVOList = result.getData();
        }
        return patientRemarkNameVOList.stream().collect(Collectors.toMap(PatientRemarkNameVO::getUcPatientId, t -> t, (v1, v2) -> v1));
    }

    /**
     * 批量获取医生map信息：CureDoctorVO
     *
     * @param ucDoctorIds
     * @return {@link Map< Long, CureDoctorVO>}
     * @author lx
     * @date 2022/1/7 15:30
     */
    public Map<Long, CureDoctorVO> selectDoctorVOMapByUcDoctorIds(List<Long> ucDoctorIds){
        List<DoctorVO> doctorVOS = selectDoctorInfoByUcDoctorIds(ucDoctorIds);
        List<CureDoctorVO> doctorVOList = BeanMapper.mapList(doctorVOS, DoctorVO.class, CureDoctorVO.class);
        return doctorVOList.stream().map(doctorVO -> {
            // 医生头像拼接域名
            doctorVO.setHeadUrl(doctorUrl + doctorVO.getHeadUrl());
            return doctorVO;
        }).collect(Collectors.toMap(CureDoctorVO::getUcUserId, t -> t, (v1, v2) -> v1));
    }

    /**
     * 批量获取患者map信息：CurePatientVO
     *
     * @param ucPatientIds
     * @return {@link Map< Long, CurePatientVO>}
     * @author lx
     * @date 2022/1/7 15:30
     */
    public Map<Long, CurePatientVO> selectPatientVOMapByUcPatientIds(List<Long> ucPatientIds){
        List<PatientVO> patientVOS = selectPatientInfoByUcPatientIds(ucPatientIds);
        List<CurePatientVO> patientVOList = BeanMapper.mapList(patientVOS, PatientVO.class, CurePatientVO.class);
        return patientVOList.stream().collect(Collectors.toMap(CurePatientVO::getUcUserId, t -> t, (v1, v2) -> v1));
    }

    /**
     * 批量和获取患者信息
     * 患者的取名逻辑优先级：优先取医生给患者设置的备注名，其次患者真实姓名，最后取患者昵称
     *
     * @param ucDoctorId
     * @param ucPatientIds
     * @return {@link Map< Long, CurePatientVO>}
     * @author lx
     * @date 2022/1/7 15:22
     */
    public Map<Long, CurePatientVO> selectPatientRemarkVOMapByUcPatientIds(Long ucDoctorId, List<Long> ucPatientIds){
        List<PatientVO> patientVOS = selectPatientInfoByUcPatientIds(ucPatientIds);
        // 获取医生给患者设置的备注名称
        CommonResponse<List<PatientRemarkNameVO>> commonResponse = doctorFeign.getDoctorPatientRemarkInfo(ucDoctorId, ucPatientIds);
        List<PatientRemarkNameVO> remarkNameVOS = new ArrayList<>();
        if (commonResponse != null && commonResponse.isSuccess()) {
            remarkNameVOS = commonResponse.getData();
        }
        Map<Long, PatientRemarkNameVO> nameVOMap = null;
        if (!CollectionUtils.isEmpty(remarkNameVOS)) {
            nameVOMap = remarkNameVOS.stream().collect(Collectors.toMap(PatientRemarkNameVO::getUcPatientId, t -> t, (v1, v2) -> v1));
        }
        List<CurePatientVO> patientVOList = BeanMapper.mapList(patientVOS, PatientVO.class, CurePatientVO.class);
        Map<Long, PatientRemarkNameVO> finalNameVOMap = nameVOMap;
        return patientVOList.stream().map(curePatientVO -> {
            if (!CollectionUtils.isEmpty(finalNameVOMap)) {
                PatientRemarkNameVO patientRemarkNameVO = finalNameVOMap.get(curePatientVO.getUcUserId());
                if (patientRemarkNameVO != null && !StringUtils.isEmpty(patientRemarkNameVO.getRemarkName())) {
                    curePatientVO.setName(patientRemarkNameVO.getRemarkName());
                    curePatientVO.setAge(patientRemarkNameVO.getAge());
                    curePatientVO.setGender(patientRemarkNameVO.getGender());
                }
            }
            return curePatientVO;
        }).collect(Collectors.toMap(CurePatientVO::getUcUserId, t -> t, (v1, v2) -> v1));
    }

    /**
     * 获取医生信息json字符串
     *
     * @param ucDoctorId
     * @return {@link String}
     * @author lx
     * @date 2022/1/18 10:46
     */
    public String getDoctorInfoJsonStringByUcDoctorId(Long ucDoctorId){
        return JacksonUtils.toJsonString(getDoctorInfoMapByUcDoctorId(ucDoctorId));
    }

    public Map<String, Object> getDoctorInfoMapByUcDoctorId(Long ucDoctorId){
        Map<String, Object> doctorMap = new HashMap<>(16);
        Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(Arrays.asList(ucDoctorId));
        if (listResult == null || !listResult.isSuccess()) {
            return doctorMap;
        }
        List<DoctorVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            return doctorMap;
        }
        DoctorVO doctorVO = data.get(0);
        doctorMap.put("doctorName", doctorVO.getName());
        doctorMap.put("hospital", doctorVO.getHospitalName());
        return doctorMap;
    }

    @Data
    public class NameVO{
        private String doctorName;
        private String patientName;
    }

    @Data
    public class IdVO{
        private Long doctorId;
        private Long patientId;
    }

    @Data
    public class NameAndIdVo{
        private Long doctorId;
        private Long patientId;
        private String doctorName;
        private String patientName;
    }

    /**
     * 根据用户中心id获取患者的互联网医院id
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return {@link Integer}
     * @author lx
     * @date 2022/4/24 15:48
     */
    public Integer getPatientAgencyId(Long ucPatientId, Long ucDoctorId) {
        Result<Long> result = ucUserFacade.getPatientIdByUcDoctorAndPatientId(ucPatientId, ucDoctorId);
        Long patientId = Optional.ofNullable(result).map(Result::getData).orElse(null);
        if (patientId == null) {
            log.error("未绑定医患关系，ucPatientId={}，ucDoctorId={}", ucPatientId, ucDoctorId);
            throw new BusinessException("未绑定医患关系");
        }

        Result<List<PatientVO>> listResult = patientFacade.selectByPatientIds(Arrays.asList(patientId));
        return Optional.ofNullable(listResult)
                .map(Result::getData).map(patientVOS -> patientVOS.get(0))
                .map(PatientVO::getAgencyId)
                .orElse(-1);
    }
}
