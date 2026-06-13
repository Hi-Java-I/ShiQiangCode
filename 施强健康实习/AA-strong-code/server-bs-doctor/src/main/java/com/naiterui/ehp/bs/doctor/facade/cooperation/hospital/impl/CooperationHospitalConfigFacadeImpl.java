package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.Department;
import cn.strong.erp.query.model.DepartmentVo;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.common.dto.cooperationhospital.CooperationHospitalInfoDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cooperation.rerponse.CooperationInfoResponse;
import com.drstrong.health.user.api.ErpFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigPageDoctorBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.dto.ConfigInfoDTO;
import com.naiterui.ehp.bs.doctor.dto.CooperationInfoDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigJsonDTO;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.ConfigPreviewLogJson;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.CooperationHospitalLogDTO;
import com.naiterui.ehp.bs.doctor.enums.ChooseStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.enums.LogOptTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalFileFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalLogFacade;
import com.naiterui.ehp.bs.doctor.fegin.IStaffFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.CmsFeignPlus;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.reponse.CmsHospitalResponse;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.AreaDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.HospitalConfigSimpleVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.ConfigPreviewLogRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.ConfigureInfoSearchRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalCockpitsShowConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDoctorInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author lsx
 * @date 2024/03/19 15:55
 */
@Service
@Slf4j
public class CooperationHospitalConfigFacadeImpl implements CooperationHospitalConfigFacade {

    @Resource
    private CooperationHospitalConfigService cooperationHospitalConfigService;

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Resource
    private CooperationHospitalDoctorInfoService cooperationHospitalDoctorInfoService;

    @Resource
    private CooperationHospitalCockpitsShowConfigService cooperationHospitalCockpitsShowConfigService;

    @Resource
    private CooperationHospitalLogFacade cooperationHospitalLogFacade;

    @Resource
    private CooperationHospitalFileFacade cooperationHospitalFileFacade;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private IStaffFeignClient staffFeignClient;

    @Resource
    private ErpFacade erpFacade;

    @Resource
    private CmsFeignPlus cmsFeignPlus;

    @Value("${file.url}")
    private String fileUrl;

    private static final String SPLIT = "-";

    private static final String SPLIT_POINT = ",";

    private static final String DOCTOR_IMAGE_PATH = "/doctor/images";
    private static final String REDIS_KEY_DEPARTMENT_PREFIX = CommonConstant.REDIS_PRE_DR + "DEPARTMENT_PREFIX_";

    private static final Integer BEGIN_DEPARTMENT_ID = 1000;

    @Value("${cooperation.hospital.department.icon}")
    private String departmentIcon;

    @Value("#{'${cooperation.hospital.authority.job}'.split(',')}")
    private List<String> JOB_NAME_LIST;

    @Value("${cooperation.contains.department:false}")
    private boolean containsDepartment;

    /**
     * 数据量很少，直接全部查出来
     */
    @Override
    public List<HospitalConfigSimpleVO> searchHospitalConfigure(ConfigureInfoSearchRequest configureInfoSearchRequest) {
        Long ucUserId = UserUtil.getUserId();
        SimpleUcUserVO simpleUcUserVO = ucUserFacade.getUcUserInfoById(ucUserId).getData();
        AssertUtils.isTrue(Objects.nonNull(simpleUcUserVO) && CharSequenceUtil.isNotBlank(simpleUcUserVO.getErpId()), ResultStatus.INVALID_CLIENT.getMessage());

        StaffVo staffVo = staffFeignClient.getStaffBaseInfo(simpleUcUserVO.getErpId()).getData();
        List<DepartmentVo> departmentList = Collections.emptyList();
        if (Objects.isNull(staffVo) || CharSequenceUtil.isBlank(staffVo.getJobName()) || JOB_NAME_LIST.stream().noneMatch(x -> staffVo.getJobName().contains(x))) {
            Result<List<DepartmentVo>> departmentResult = staffFeignClient.getSubordinateDepartmentByStaff(simpleUcUserVO.getErpId());
            departmentList = departmentResult.getData();
            if (CollUtil.isEmpty(departmentList)) {
                return Collections.emptyList();
            }
        }

        String searchKey = configureInfoSearchRequest.getSearchKey();

        //医院或科室
        MutablePair<List<HospitalConfigureBO>, List<DepartmentConfigureBO>> hospitalOrDepartmentPair = cooperationHospitalConfigureService.getByHospitalNameOrDepartmentNameOrOfficialAccountName(searchKey, searchKey, searchKey);
        //医院
        List<Long> hospitalIdList = hospitalOrDepartmentPair.getLeft().stream().map(HospitalConfigureBO::getHospitalId).distinct().collect(Collectors.toList());
        //科室的医院id
        List<Long> hospitalIdByDepartmentList = hospitalOrDepartmentPair.getRight().stream().map(DepartmentConfigureBO::getHospitalId).distinct().collect(Collectors.toList());

        //配置扩展表
        List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList = cooperationHospitalConfigService.lambdaQuery().eq(CooperationHospitalConfigDO::getDelFlag, YesNoEnum.NO.getValue())
                .list();

        //过滤条件
        //一个医院一条记录
        cooperationHospitalConfigDOList = this.filterByHospitalModel(cooperationHospitalConfigDOList, hospitalIdList);
        //多个科室一条记录
        cooperationHospitalConfigDOList = this.filterByDepartmentModel(cooperationHospitalConfigDOList, hospitalIdByDepartmentList);
        //一个医生一条记录
        cooperationHospitalConfigDOList = this.filterByDoctor(cooperationHospitalConfigDOList, searchKey, searchKey);

        //转化对象
        return this.convertHospitalConfigSimpleVO(cooperationHospitalConfigDOList, hospitalOrDepartmentPair, departmentList);
    }

    /**
     * 合作医院过滤
     */
    private List<CooperationHospitalConfigDO> filterByHospitalModel(List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList, List<Long> hospitalIdList) {
        return cooperationHospitalConfigDOList.stream().filter(cooperationHospitalConfigDO -> {
            if (!Objects.equals(cooperationHospitalConfigDO.getConfigType(), ConfigTypeEnum.TYPE_HOSPITAL.getCode())) {
                return true;
            }
            return hospitalIdList.contains(cooperationHospitalConfigDO.getHospitalId());
        }).collect(Collectors.toList());
    }

    /**
     * 科室合作过滤
     */
    private List<CooperationHospitalConfigDO> filterByDepartmentModel(List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList, List<Long> hospitalIdList) {
        return cooperationHospitalConfigDOList.stream().filter(cooperationHospitalConfigDO -> {
            if (!Objects.equals(cooperationHospitalConfigDO.getConfigType(), ConfigTypeEnum.TYPE_DEPARTMENT.getCode())) {
                return true;
            }
            return hospitalIdList.contains(cooperationHospitalConfigDO.getHospitalId());
        }).collect(Collectors.toList());
    }

    /**
     * 医生合作过滤
     */
    private List<CooperationHospitalConfigDO> filterByDoctor(List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList, String officialAccountName, String doctorName) {
        return cooperationHospitalConfigDOList.stream().filter(cooperationHospitalConfigDO -> {
            if (!Objects.equals(cooperationHospitalConfigDO.getConfigType(), ConfigTypeEnum.TYPE_DOCTOR.getCode()) || (CharSequenceUtil.isBlank(officialAccountName) && CharSequenceUtil.isBlank(doctorName))) {
                return true;
            }
            String configStr = cooperationHospitalConfigDO.getConfigStr();
            if (CharSequenceUtil.isNotBlank(configStr)) {
                DoctorConfigJsonDTO doctorConfigJsonDTO = JSON.parseObject(configStr, DoctorConfigJsonDTO.class);

                //过滤公众号
                String doctorOfficialAccount = doctorConfigJsonDTO.getOfficialAccountName();
                if (CharSequenceUtil.isNotBlank(officialAccountName) && CharSequenceUtil.isNotBlank(doctorOfficialAccount) && doctorOfficialAccount.contains(officialAccountName)) {
                    return true;
                }

                return CharSequenceUtil.isNotBlank(doctorName) && CharSequenceUtil.isNotBlank(doctorConfigJsonDTO.getDoctorName()) && doctorConfigJsonDTO.getDoctorName().contains(doctorName);
            }
            return false;
        }).collect(Collectors.toList());
    }

    /**
     * 转化对象
     */
    private List<HospitalConfigSimpleVO> convertHospitalConfigSimpleVO(List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList, MutablePair<List<HospitalConfigureBO>, List<DepartmentConfigureBO>> hospitalOrDepartmentPair, List<DepartmentVo> departmentList) {

        List<HospitalConfigureBO> hospitalConfigureBOList = Optional.ofNullable(hospitalOrDepartmentPair.getLeft()).orElse(Collections.emptyList());
        Map<Long, HospitalConfigureBO> hospitalConfigureBoMap = hospitalConfigureBOList.stream().collect(Collectors.toMap(HospitalConfigureBO::getHospitalId, Function.identity(), (x, y) -> x));

        List<DepartmentConfigureBO> departmentConfigureBOList = hospitalOrDepartmentPair.getRight();
        Map<Long, List<DepartmentConfigureBO>> departmentConfigureBoMap = departmentConfigureBOList.stream().collect(Collectors.groupingBy(DepartmentConfigureBO::getHospitalId));

        List<Long> ucUserIdList = cooperationHospitalConfigDOList.stream().map(CooperationHospitalConfigDO::getChangedBy).filter(x -> Objects.nonNull(x) && !Objects.equals(x, 0L) && !Objects.equals(x, 1L)).collect(Collectors.toList());
        Map<Long, String> ucUserIdNameMap = this.getUcUserIdNameMap(ucUserIdList);

        //查询科室医院信息
        List<Long> hospitalIdByDepartmentList = hospitalOrDepartmentPair.getRight().stream().map(DepartmentConfigureBO::getHospitalId).distinct().collect(Collectors.toList());
        List<HospitalConfigureBO> hospitalConfigureList = cooperationHospitalConfigureService.getHospitalConfigureByIdList(hospitalIdByDepartmentList, ConfigTypeEnum.TYPE_HOSPITAL.getCode());
        Map<Long, HospitalConfigureBO> hospitalDepartmentMap = hospitalConfigureList.stream().collect(Collectors.toMap(HospitalConfigureBO::getHospitalId, Function.identity(), (x, y) -> x));

        List<HospitalConfigSimpleVO> hospitalConfigSimpleVoList = new ArrayList<>();
        for (CooperationHospitalConfigDO cooperationHospitalConfigDO : cooperationHospitalConfigDOList) {
            Integer configType = cooperationHospitalConfigDO.getConfigType();
            ConfigTypeEnum configTypeEnum = ConfigTypeEnum.getByCode(configType);

            Long hospitalId = cooperationHospitalConfigDO.getHospitalId();
            switch (configTypeEnum) {
                case TYPE_HOSPITAL:
                    hospitalConfigSimpleVoList.add(this.buildHospitalConfigSimpleVoByHospital(cooperationHospitalConfigDO, hospitalConfigureBoMap.get(hospitalId), ucUserIdNameMap));
                    break;
                case TYPE_DEPARTMENT:
                    hospitalConfigSimpleVoList.addAll(this.buildHospitalConfigSimpleVoByDepartment(cooperationHospitalConfigDO, hospitalDepartmentMap.get(hospitalId), departmentConfigureBoMap.get(hospitalId), ucUserIdNameMap));
                    break;
                case TYPE_DOCTOR:
                    hospitalConfigSimpleVoList.add(this.buildHospitalConfigSimpleVoByDoctor(cooperationHospitalConfigDO, ucUserIdNameMap));
                    break;
                default:
                    log.error("未知合作类型");
                    break;
            }
        }
        LocalDateTime now = LocalDateTime.now();
        List<String> departmentIdList = departmentList.stream().map(Department::getId).map(Object::toString).collect(Collectors.toList());
        return hospitalConfigSimpleVoList.stream().filter(hospitalConfigSimpleVO -> Objects.nonNull(hospitalConfigSimpleVO) && (CollUtil.isEmpty(departmentIdList) || departmentIdList.contains(hospitalConfigSimpleVO.getPromotionDepartmentId())))
                .sorted(Comparator.comparing(HospitalConfigSimpleVO::getCreatedAt).reversed())
                .map(hospitalConfigSimpleVO -> hospitalConfigSimpleVO.sensitive(now)).collect(Collectors.toList());
    }

    private HospitalConfigSimpleVO buildHospitalConfigSimpleVoByDoctor(CooperationHospitalConfigDO cooperationHospitalConfigDO, Map<Long, String> ucUserIdNameMap) {
        HospitalConfigSimpleVO hospitalConfigSimpleVO = new HospitalConfigSimpleVO();
        BeanUtil.copyProperties(cooperationHospitalConfigDO, hospitalConfigSimpleVO, CopyOptions.create().ignoreError().ignoreNullValue());

        String configStr = cooperationHospitalConfigDO.getConfigStr();
        if (CharSequenceUtil.isBlank(configStr)) {
            return null;
        }
        DoctorConfigJsonDTO doctorConfigJsonDTO = JSON.parseObject(configStr, DoctorConfigJsonDTO.class);
        hospitalConfigSimpleVO.setDoctorId(Objects.nonNull(cooperationHospitalConfigDO.getDoctorId()) ? String.valueOf(cooperationHospitalConfigDO.getDoctorId()) : null);
        hospitalConfigSimpleVO.setOfficialAccountName(doctorConfigJsonDTO.getOfficialAccountName());
        hospitalConfigSimpleVO.setHospitalName(doctorConfigJsonDTO.getHospitalName());
        hospitalConfigSimpleVO.setDoctorPhone(doctorConfigJsonDTO.getPhone());
        hospitalConfigSimpleVO.setDoctorName(doctorConfigJsonDTO.getDoctorName());
        hospitalConfigSimpleVO.setChangedName(ucUserIdNameMap.get(cooperationHospitalConfigDO.getChangedBy()));
        return hospitalConfigSimpleVO;
    }

    private List<HospitalConfigSimpleVO> buildHospitalConfigSimpleVoByDepartment(CooperationHospitalConfigDO cooperationHospitalConfigDO, HospitalConfigureBO hospitalConfigureBO, List<DepartmentConfigureBO> departmentConfigureBoList, Map<Long, String> ucUserIdNameMap) {
        if (CollUtil.isEmpty(departmentConfigureBoList) || Objects.isNull(hospitalConfigureBO)) {
            return Collections.emptyList();
        }

        return departmentConfigureBoList.stream().map(departmentConfigureBO -> {
            HospitalConfigSimpleVO hospitalConfigSimpleVO = new HospitalConfigSimpleVO();
            BeanUtil.copyProperties(cooperationHospitalConfigDO, hospitalConfigSimpleVO, CopyOptions.create().ignoreError().ignoreNullValue());

            hospitalConfigSimpleVO.setOfficialAccountName(departmentConfigureBO.getOfficialAccountName());
            hospitalConfigSimpleVO.setHospitalName(hospitalConfigureBO.getHospitalName());
            hospitalConfigSimpleVO.setDepartmentId(departmentConfigureBO.getId());
            hospitalConfigSimpleVO.setDepartmentName(departmentConfigureBO.getName());
            hospitalConfigSimpleVO.setChangedName(ucUserIdNameMap.get(cooperationHospitalConfigDO.getChangedBy()));
            hospitalConfigSimpleVO.setDoctorId(Objects.nonNull(cooperationHospitalConfigDO.getDoctorId()) ? String.valueOf(cooperationHospitalConfigDO.getDoctorId()) : null);
            return hospitalConfigSimpleVO;
        }).collect(Collectors.toList());
    }

    private HospitalConfigSimpleVO buildHospitalConfigSimpleVoByHospital(CooperationHospitalConfigDO cooperationHospitalConfigDO, HospitalConfigureBO hospitalConfigureBO, Map<Long, String> ucUserIdNameMap) {
        if (Objects.isNull(hospitalConfigureBO)) {
            return null;
        }
        HospitalConfigSimpleVO hospitalConfigSimpleVO = new HospitalConfigSimpleVO();
        BeanUtil.copyProperties(cooperationHospitalConfigDO, hospitalConfigSimpleVO, CopyOptions.create().ignoreError().ignoreNullValue());

        hospitalConfigSimpleVO.setDoctorId(Objects.nonNull(cooperationHospitalConfigDO.getDoctorId()) ? String.valueOf(cooperationHospitalConfigDO.getDoctorId()) : null);
        hospitalConfigSimpleVO.setOfficialAccountName(hospitalConfigureBO.getOfficialAccountName());
        hospitalConfigSimpleVO.setHospitalName(hospitalConfigureBO.getHospitalName());
        hospitalConfigSimpleVO.setHospitalName(hospitalConfigureBO.getHospitalName());
        hospitalConfigSimpleVO.setChangedName(ucUserIdNameMap.get(cooperationHospitalConfigDO.getChangedBy()));
        return hospitalConfigSimpleVO;
    }

    /**
     * 获取用户名
     */
    private Map<Long, String> getUcUserIdNameMap(List<Long> ucUserIdList) {
        Map<Long, String> ucUserIdNameMap = new HashMap<>();
        if (CollUtil.isEmpty(ucUserIdList)) {
            return ucUserIdNameMap;
        }
        List<SimpleUcUserVO> simpleUcUserVOList = Optional.ofNullable(ucUserFacade.getUcUserInfoByIds(ucUserIdList).getData()).orElse(Collections.emptyList());
        ucUserIdNameMap = simpleUcUserVOList.stream().collect(Collectors.toMap(SimpleUcUserVO::getId, simpleUcUserVO -> CharSequenceUtil.isNotBlank(simpleUcUserVO.getRealName()) ? simpleUcUserVO.getRealName() : CharSequenceUtil.isNotBlank(simpleUcUserVO.getNickname()) ? simpleUcUserVO.getNickname() : simpleUcUserVO.getId().toString()));
        return ucUserIdNameMap;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long saveDoctorConfigInfo(DoctorConfigDTO doctorConfigDTO) {

        //校验医生ID+公众号名称是否重复
        checkDoctorInfoRepeat(doctorConfigDTO);

        if (Objects.nonNull(doctorConfigDTO.getId())) {
            //编辑
            this.updateDoctor(doctorConfigDTO);
            return doctorConfigDTO.getId();
        } else {
            //新增
            return this.saveDoctor(doctorConfigDTO);
        }
    }

    @Override
    public DoctorConfigDTO findDoctorInfo(Long id) {
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.getById(id);
        if (Objects.isNull(cooperationHospitalConfigDO)) {
            return null;
        }
        DoctorConfigDTO doctorConfigDTO = new DoctorConfigDTO();
        BeanUtils.copyProperties(cooperationHospitalConfigDO, doctorConfigDTO);
        DoctorConfigJsonDTO doctorConfigJsonDTO = JSONUtil.toBean(cooperationHospitalConfigDO.getConfigStr(), DoctorConfigJsonDTO.class);
        BeanUtils.copyProperties(doctorConfigJsonDTO, doctorConfigDTO);
        return doctorConfigDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveHosdepConfigInfo(ConfigInfoDTO configInfoDTO) {
        if (Objects.isNull(configInfoDTO.getId())) {
            //添加操作校验医院是否重复
            this.checkHospitalRepeat(configInfoDTO.getRealHospitalId());
            //生成知情同意书地址
            String url = cooperationHospitalFileFacade.uploadPdfFileByDefaultHtml(configInfoDTO.getRealHospitalId(), configInfoDTO.getHospitalConfigureBO().getHospitalName());
            configInfoDTO.setUrl(cooperationHospitalFileFacade.getAllPath(url));
        } else {
            //医院、科室合作编辑异步生成日志
            this.recordLog(CooperationHospitalLogDTO.builder()
                    .configType(configInfoDTO.getConfigType())
                    .optType(LogOptTypeEnum.EDIT.getCode())
                    .realHospitalId(configInfoDTO.getRealHospitalId())
                    .createdBy(UserUtil.getUserId())
                    .optData(configInfoDTO).build());
        }
        //保存/编辑合作医院配置扩展主表
        Long configId = this.saveOrUpdateConfig(configInfoDTO);
        //保存/编辑医院信息
        this.saveOrUpdateHospitalInfo(configInfoDTO);
        //保存/编辑科室信息
        this.saveOrUpdateDepartmentInfo(configInfoDTO);
        //保存/编辑医生信息
        CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO = this.saveOrUpdateDoctorInfo(configInfoDTO);

        Boolean isEdit = Objects.nonNull(configInfoDTO.getId()) && configInfoDTO.getId() > 0;
        //2024-08-12 配置医生的数据，如果有新增医生，需要添加同步数据到驾驶舱配置表里
        addHospitalCockpitsDoctor(configInfoDTO, configId, isEdit);
        //2024-07-29 需要根据配置id去同步更新驾驶舱配置的数据
        checkRemoveHospitalDoctor(cooperationHospitalDoctorInfoDO, configInfoDTO, isEdit);
    }

    /**
     * 新增驾驶舱配置列表
     * @param configId 配置主键id
     * @param configInfoDTO 配置信息
     */
    private void addHospitalCockpitsDoctor(ConfigInfoDTO configInfoDTO, Long configId, Boolean isEdit){
        if(isEdit){
            return;
        }

        List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList= getCooperationHospitalCockpitsShowConfigList(configInfoDTO, configId);
        if(CollectionUtils.isNotEmpty(showConfigDOList)){
            cooperationHospitalCockpitsShowConfigService.saveBatch(showConfigDOList);
        }
    }

    /**
     * 获取驾驶舱配置的对象
     * @param configInfoDTO 对象
     * @param configId 配置id
     * @return List<CooperationHospitalCockpitsShowConfigDO>
     */
    private List<CooperationHospitalCockpitsShowConfigDO> getCooperationHospitalCockpitsShowConfigList(ConfigInfoDTO configInfoDTO, Long configId) {
        List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList= new ArrayList<>();

        if(ConfigTypeEnum.TYPE_DOCTOR.getCode().equals(configInfoDTO.getConfigType())){
            //个人合作
            configInfoDTO.getConfigPageDoctorBOS().forEach(configPageDoctorBO -> {
                CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO = new CooperationHospitalCockpitsShowConfigDO();
                cockpitsShowConfigDO.setDepartmentId(0L);
                cockpitsShowConfigDO.setDoctorIds("["+configPageDoctorBO.getDoctorId()+"]");
                //公共字段赋值
                setCommonFieldValue(cockpitsShowConfigDO, configInfoDTO.getConfigType(), configId);
                showConfigDOList.add(cockpitsShowConfigDO);
            });
        }else{
            //医院合作、科室合作
            configInfoDTO.getDepartmentConfigureBOList().forEach(departmentConfigBO -> {
                List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoList = departmentConfigBO.getDoctorBaseInfoList();
                CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO = new CooperationHospitalCockpitsShowConfigDO();
                cockpitsShowConfigDO.setDepartmentId(departmentConfigBO.getId());
                //公共字段赋值
                setCommonFieldValue(cockpitsShowConfigDO, configInfoDTO.getConfigType(), configId);
                if(CollectionUtils.isNotEmpty(doctorBaseInfoList)) {
                    List<String> doctorIdlist = doctorBaseInfoList.stream().map(x->String.valueOf(x.getDoctorId())).collect(Collectors.toList());
                    cockpitsShowConfigDO.setDoctorIds("["+String.join(",",doctorIdlist)+"]");
                    showConfigDOList.add(cockpitsShowConfigDO);
                }
            });
        }
        return showConfigDOList;
    }

    /**
     * 公共字段赋值
     * @param cockpitsShowConfigDO 配置对象
     * @param configType 配置类型
     * @param configId 配置主键 id
     */
    private void setCommonFieldValue(CooperationHospitalCockpitsShowConfigDO cockpitsShowConfigDO, Integer configType, Long configId){
        cockpitsShowConfigDO.setChangedBy(UserUtil.getUserId());
        cockpitsShowConfigDO.setCreatedBy(UserUtil.getUserId());
        cockpitsShowConfigDO.setConfigId(configId);
        cockpitsShowConfigDO.setConfigType(configType);
        cockpitsShowConfigDO.setHasCooperation(ChooseStatusEnum.YES.getCode());
        cockpitsShowConfigDO.setDelFlag(0);
    }

    /**
     * 检查编辑时，是否移除了医生的数据
     * @param cooperationHospitalDoctorInfoDO
     * @param configInfoDTO 配置信息
     */
    private void checkRemoveHospitalDoctor(CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO,ConfigInfoDTO configInfoDTO, Boolean isEdit){
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoList = new ArrayList<>();

        if(!isEdit){
           return;
        }

        String doctorStr = cooperationHospitalDoctorInfoDO.getDoctorIdStr();
        if(StringUtils.isNotEmpty(doctorStr)){
            doctorBaseInfoList = JSONUtil.toList(doctorStr, SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
        }

        //删除不存在的医生驾驶舱配置
        List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList = cooperationHospitalCockpitsShowConfigService.getCooperationHospitalCockpitsShowConfigList(Collections.singletonList(configInfoDTO.getId()));
        if(CollectionUtils.isNotEmpty(showConfigDOList)){
            deleteNoExistDoctorConfig(showConfigDOList, doctorBaseInfoList);
        }
    }

    /**
     * 删除数据库中不存在的配置列表
     * @param showConfigDOList 配置集合
     * @param doctorBaseInfoList 医生基础配置对象列表
     */
    private void deleteNoExistDoctorConfig(List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList, List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoList){
        List<CooperationHospitalCockpitsShowConfigDO> deleteDoctorConfigList = new ArrayList<>();
        List<CooperationHospitalCockpitsShowConfigDO> updateDoctorConfigList = new ArrayList<>();

        //获取该配置下所有的医生信息
        List<Long> doctorIdList = doctorBaseInfoList.stream().map(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDoctorId).collect(Collectors.toList());
        //部门合作或者医生合作
        showConfigDOList.forEach(showConfigDO->{
                String strDoctorIdList = showConfigDO.getDoctorIds().replace("[","").replace("]","");
                if(StringUtils.isNotEmpty(strDoctorIdList)){
                    List<Long> existDoctorIdList = Arrays.stream(strDoctorIdList.split(",")).map(Long::parseLong).collect(Collectors.toList());
                    if(CollectionUtils.isNotEmpty(existDoctorIdList)){
                        existDoctorIdList = existDoctorIdList.stream().filter(doctorIdList::contains).collect(Collectors.toList());
                        showConfigDO.setChangedBy(UserUtil.getUserId());
                        //判断目前数据库中的医生id是否和当前页面配置的匹配
                        if(CollectionUtils.isNotEmpty(existDoctorIdList)){
                            showConfigDO.setDoctorIds("["+StringUtils.join(existDoctorIdList,",")+"]");
                            updateDoctorConfigList.add(showConfigDO);
                        }else{
                            deleteDoctorConfigList.add(showConfigDO);
                        }
                    }
                }
        });

        if(CollectionUtils.isNotEmpty(deleteDoctorConfigList)){
            List<Long> idList = deleteDoctorConfigList.stream().map(CooperationHospitalCockpitsShowConfigDO::getId).collect(Collectors.toList());
            cooperationHospitalCockpitsShowConfigService.deleteCooperationHospitalCockpits(idList);
        }

        if(CollectionUtils.isNotEmpty(updateDoctorConfigList)){
            cooperationHospitalCockpitsShowConfigService.saveOrUpdateBatch(updateDoctorConfigList);
        }
    }

    /**
     * 保存/编辑医生信息
     *
     * @param configInfoDTO
     */
    private CooperationHospitalDoctorInfoDO saveOrUpdateDoctorInfo(ConfigInfoDTO configInfoDTO) {
        List<DepartmentConfigBO> departmentConfigureBOList = CollUtil.isEmpty(configInfoDTO.getDepartmentConfigureBOList()) ? new ArrayList<>() : configInfoDTO.getDepartmentConfigureBOList();
        List<Long> departmentIdList = departmentConfigureBOList.stream().map(DepartmentConfigBO::getId).collect(Collectors.toList());
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoList = new ArrayList<>();
        departmentConfigureBOList.forEach(d -> doctorBaseInfoList.addAll(d.getDoctorBaseInfoList()));
        CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO = new CooperationHospitalDoctorInfoDO();
        cooperationHospitalDoctorInfoDO.setAreaId(configInfoDTO.getHospitalConfigureBO().getAreaId());
        cooperationHospitalDoctorInfoDO.setHospitalId(configInfoDTO.getHospitalConfigureBO().getHospitalId());
        cooperationHospitalDoctorInfoDO.setDepartmentIdStr(JSONUtil.toJsonStr(departmentIdList));
        cooperationHospitalDoctorInfoDO.setDoctorIdStr(JSONUtil.toJsonStr(doctorBaseInfoList));
        List<CooperationHospitalDoctorInfoDO> byHospitalIds = cooperationHospitalDoctorInfoService.findByHospitalIds(Collections.singleton(configInfoDTO.getHospitalConfigureBO().getHospitalId()));
        if (CollUtil.isNotEmpty(byHospitalIds)) {
            cooperationHospitalDoctorInfoDO.setId(byHospitalIds.get(0).getId());
            cooperationHospitalDoctorInfoDO.setChangedBy(UserUtil.getUserId());
            cooperationHospitalDoctorInfoDO.setChangedAt(LocalDateTime.now());
        } else {
            cooperationHospitalDoctorInfoDO.setCreatedBy(UserUtil.getUserId());
            cooperationHospitalDoctorInfoDO.setCreatedAt(LocalDateTime.now());
        }
        cooperationHospitalDoctorInfoService.saveOrUpdate(cooperationHospitalDoctorInfoDO);
        return cooperationHospitalDoctorInfoDO;
    }

    /**
     * 保存编辑科室信息
     *
     * @param configInfoDTO
     */
    private void saveOrUpdateDepartmentInfo(ConfigInfoDTO configInfoDTO) {
        Map<Long, MutablePair<LocalDateTime, Long>> departmentDateMap = new HashMap<>();
        List<CooperationHospitalConfigureDO> cooperationHospitalConfigureDOS = cooperationHospitalConfigureService.findByHospitalIdAndConfigureType(configInfoDTO.getHospitalConfigureBO().getHospitalId(), 1);
        if (CollUtil.isNotEmpty(cooperationHospitalConfigureDOS)) {
            //保留原有科室对应的信息
            cooperationHospitalConfigureDOS.forEach(c -> departmentDateMap.put(c.getDepartmentId(), MutablePair.of(c.getCreatedAt(), c.getCreatedBy())));
            //删除原有科室信息
            cooperationHospitalConfigureService.deleteByIds(cooperationHospitalConfigureDOS.stream().map(CooperationHospitalConfigureDO::getId).collect(Collectors.toList()));
        }
        List<DepartmentConfigBO> departmentConfigureBOList = configInfoDTO.getDepartmentConfigureBOList();
        if (CollUtil.isNotEmpty(departmentConfigureBOList)) {
            //校验科室名称和公众号名称不能重复
            checkDepartmentAndOfficialRepeat(departmentConfigureBOList, configInfoDTO.getConfigType());
            //处理并填充科室ID
            this.handleEmptyDepartment(departmentConfigureBOList, configInfoDTO.getRealHospitalId());
            List<CooperationHospitalConfigureDO> cooperationHospitalConfigureDOList = departmentConfigureBOList.stream().map(d -> buildDepartmentDO(configInfoDTO, d, departmentDateMap)).collect(Collectors.toList());
            cooperationHospitalConfigureService.saveBatch(cooperationHospitalConfigureDOList);
        }

    }

    /**
     * 校验科室名称和公众号名称不能重复
     *
     * @param departmentConfigureBOList
     */
    private void checkDepartmentAndOfficialRepeat(List<DepartmentConfigBO> departmentConfigureBOList, Integer configType) {
        //校验科室名称不能重复
        List<String> departmentNameList = departmentConfigureBOList.stream().map(DepartmentConfigBO::getName).collect(Collectors.toList());
        AssertUtils.isTrue(departmentNameList.stream().collect(Collectors.collectingAndThen(Collectors.toSet(), set -> set.size() == departmentNameList.size())), "科室名称不能重复");
        if (ConfigTypeEnum.TYPE_DEPARTMENT.getCode().equals(configType)) {
            List<String> officialAccountNameList = departmentConfigureBOList.stream().map(DepartmentConfigBO::getOfficialAccountName).collect(Collectors.toList());
            AssertUtils.isTrue(officialAccountNameList.stream().collect(Collectors.collectingAndThen(Collectors.toSet(), set -> set.size() == officialAccountNameList.size())), "科室公众号名称不能重复");
        }
    }

    /**
     * 处理并填充科室ID
     *
     * @param departmentConfigureBOList
     * @param realHospitalId
     */
    private void handleEmptyDepartment(List<DepartmentConfigBO> departmentConfigureBOList, Long realHospitalId) {
        List<DepartmentConfigBO> emptyDepartmentConfigBOList = departmentConfigureBOList.stream().filter(d -> Objects.isNull(d.getId())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(emptyDepartmentConfigBOList)) {
            emptyDepartmentConfigBOList.forEach(e -> {
                e.setId(RedisUtil.keyOps().incr(REDIS_KEY_DEPARTMENT_PREFIX + realHospitalId) + BEGIN_DEPARTMENT_ID);
                handleEmptyDepartmentDoctorInfo(e.getDoctorBaseInfoList(), e.getId());
            });
        }
    }

    /**
     * 处理并填充科室ID-下面的医生信息
     *
     * @param doctorBaseInfoList
     * @param departmentId
     */
    private void handleEmptyDepartmentDoctorInfo(List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoList, Long departmentId) {
        if (CollUtil.isNotEmpty(doctorBaseInfoList)) {
            doctorBaseInfoList.forEach(d -> d.setDepartmentId(departmentId));
        }
    }

    /**
     * 转换生成科室信息
     *
     * @param configInfoDTO
     * @param departmentConfigBO
     * @return
     */
    private static CooperationHospitalConfigureDO buildDepartmentDO(ConfigInfoDTO configInfoDTO, DepartmentConfigBO departmentConfigBO, Map<Long, MutablePair<LocalDateTime, Long>> departmentDateMap) {
        DepartmentConfigureBO departmentConfigureBO = new DepartmentConfigureBO();
        BeanUtils.copyProperties(departmentConfigBO, departmentConfigureBO);
        CooperationHospitalConfigureDO cooperationHospitalConfigureDO = new CooperationHospitalConfigureDO();
        cooperationHospitalConfigureDO.setConfigureType(1);
        cooperationHospitalConfigureDO.setAreaId(configInfoDTO.getHospitalConfigureBO().getAreaId());
        cooperationHospitalConfigureDO.setHospitalId(configInfoDTO.getHospitalConfigureBO().getHospitalId());
        cooperationHospitalConfigureDO.setDepartmentId(departmentConfigureBO.getId());
        cooperationHospitalConfigureDO.setConfigureStr(JSONUtil.toJsonStr(departmentConfigureBO));
        cooperationHospitalConfigureDO.setChangedAt(LocalDateTime.now());
        cooperationHospitalConfigureDO.setChangedBy(UserUtil.getUserId());
        MutablePair<LocalDateTime, Long> localDateTimeLongMutablePair = departmentDateMap.get(cooperationHospitalConfigureDO.getDepartmentId());
        cooperationHospitalConfigureDO.setCreatedAt(Objects.isNull(localDateTimeLongMutablePair) ? LocalDateTime.now() : localDateTimeLongMutablePair.left);
        cooperationHospitalConfigureDO.setCreatedBy(Objects.isNull(localDateTimeLongMutablePair) ? UserUtil.getUserId() : localDateTimeLongMutablePair.right);
        return cooperationHospitalConfigureDO;
    }

    /**
     * 异步记录日志
     *
     * @param cooperationHospitalLogDTO
     */
    private void recordLog(CooperationHospitalLogDTO cooperationHospitalLogDTO) {
        CompletableFuture.runAsync(() -> cooperationHospitalLogFacade.recordLog(cooperationHospitalLogDTO));
    }

    /**
     * 保存/编辑医院信息
     *
     * @param configInfoDTO
     */
    private void saveOrUpdateHospitalInfo(ConfigInfoDTO configInfoDTO) {
        CooperationHospitalConfigureDO hospitalConfigureDo = new CooperationHospitalConfigureDO();
        hospitalConfigureDo.setConfigureType(0);
        hospitalConfigureDo.setAreaId(configInfoDTO.getHospitalConfigureBO().getAreaId());
        hospitalConfigureDo.setHospitalId(configInfoDTO.getHospitalConfigureBO().getHospitalId());
        hospitalConfigureDo.setDepartmentId(0L);
        hospitalConfigureDo.setConfigureStr(JSONUtil.toJsonStr(configInfoDTO.getHospitalConfigureBO()));
        hospitalConfigureDo.setChangedAt(LocalDateTime.now());
        hospitalConfigureDo.setChangedBy(UserUtil.getUserId());
        List<CooperationHospitalConfigureDO> byHospitalIdAndConfigureType = cooperationHospitalConfigureService.findByHospitalIdAndConfigureType(hospitalConfigureDo.getHospitalId(), 0);
        if (CollUtil.isEmpty(byHospitalIdAndConfigureType)) {
            hospitalConfigureDo.setCreatedAt(LocalDateTime.now());
            hospitalConfigureDo.setCreatedBy(UserUtil.getUserId());
        } else {
            CooperationHospitalConfigureDO cooperationHospitalConfigureDO = byHospitalIdAndConfigureType.get(0);
            hospitalConfigureDo.setId(cooperationHospitalConfigureDO.getId());
            HospitalConfigureBO hospitalConfigureBo = setHospitalLogo(configInfoDTO, cooperationHospitalConfigureDO);
            hospitalConfigureDo.setConfigureStr(JSONUtil.toJsonStr(hospitalConfigureBo));
        }
        cooperationHospitalConfigureService.saveOrUpdate(hospitalConfigureDo);
    }

    private HospitalConfigureBO setHospitalLogo(ConfigInfoDTO configInfoDTO, CooperationHospitalConfigureDO cooperationHospitalConfigureDO) {
        HospitalConfigureBO hospitalConfigureBo = configInfoDTO.getHospitalConfigureBO();
        HospitalConfigureBO hospitalConfigureBO = JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), HospitalConfigureBO.class);
        hospitalConfigureBo.setHospitalLogo(Objects.nonNull(hospitalConfigureBO) ? hospitalConfigureBO.getHospitalLogo(): null);
        return hospitalConfigureBo;
    }

    /**
     * 保存/编辑合作医院配置扩展主表
     *
     * @param configInfoDTO
     */
    private Long saveOrUpdateConfig(ConfigInfoDTO configInfoDTO) {
        CooperationHospitalConfigDO cooperationHospitalConfigDO = new CooperationHospitalConfigDO();
        BeanUtils.copyProperties(configInfoDTO, cooperationHospitalConfigDO);
        cooperationHospitalConfigDO.setHospitalId(configInfoDTO.getHospitalConfigureBO().getHospitalId());
        cooperationHospitalConfigDO.setConfigStr(JSONUtil.toJsonStr(configInfoDTO.getConfigPageDoctorBOS()));
        cooperationHospitalConfigDO.setChangedAt(LocalDateTime.now());
        cooperationHospitalConfigDO.setChangedBy(UserUtil.getUserId());
        if (Objects.isNull(configInfoDTO.getId())) {
            cooperationHospitalConfigDO.setCreatedAt(LocalDateTime.now());
            cooperationHospitalConfigDO.setCreatedBy(UserUtil.getUserId());
        }
        cooperationHospitalConfigService.saveOrUpdate(cooperationHospitalConfigDO);

        return cooperationHospitalConfigDO.getId();
    }

    /**
     * 医院重复性校验（不包含个人合作模式的医院）
     *
     * @param realHospitalId
     */
    private void checkHospitalRepeat(Long realHospitalId) {
        AssertUtils.isTrue(Objects.isNull(cooperationHospitalConfigService.getByRealHospitalIdNotContainPersonalConfig(realHospitalId)), "该医院已经合作过了");
    }

    @Override
    public List<String> findAllIcon() {
        return Arrays.asList(departmentIcon.split(SPLIT_POINT));
    }

    /**
     * 更新合作状态
     *
     * @param id
     */
    @Override
    public void updateCompleteStatus(Long id) {
        cooperationHospitalConfigService.updateCompleteStatus(id);
    }

    @Override
    public DoctorInfoVO previewDoctorInfo(Long id) {
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.findById(id);
        AssertUtils.isTrue(Objects.nonNull(cooperationHospitalConfigDO), "该记录不存在");
        List<DoctorInfoVO> doctorInfoVOS = doctorMapper.queryCooperationHospitalDoctorInfo(Collections.singletonList(cooperationHospitalConfigDO.getDoctorId()));
        AssertUtils.isTrue(CollUtil.isNotEmpty(doctorInfoVOS), "医生信息不存在");
        DoctorInfoVO doctorInfoVO = doctorInfoVOS.get(0);
        doctorInfoVO.setHeadUrl(fileUrl + DOCTOR_IMAGE_PATH + doctorInfoVO.getHeadUrl());
        DoctorConfigJsonDTO doctorConfigJsonDTO = JSONUtil.toBean(cooperationHospitalConfigDO.getConfigStr(), DoctorConfigJsonDTO.class);
        doctorInfoVO.setHospitalName(doctorConfigJsonDTO.getHospitalName());
        return doctorInfoVO;
    }

    @Override
    public void recordPreviewLog(ConfigPreviewLogRequest configPreviewLogRequest) {
        ConfigPreviewLogJson configPreviewLogJson = new ConfigPreviewLogJson();
        BeanUtils.copyProperties(configPreviewLogRequest, configPreviewLogJson);
        //预览生成日志
        this.recordLog(CooperationHospitalLogDTO.builder()
                .configType(configPreviewLogRequest.getConfigType())
                .optType(LogOptTypeEnum.PREVIEW.getCode())
                .realHospitalId(configPreviewLogRequest.getRealHospitalId())
                .createdBy(UserUtil.getUserId())
                .optData(configPreviewLogJson).build());
    }

    @Override
    public ConfigInfoDTO findConfigInfo(Long realHospitalId) {
        ConfigInfoDTO configInfoDTO = new ConfigInfoDTO();
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.getByRealHospitalIdNotContainPersonalConfig(realHospitalId);
        AssertUtils.isTrue(Objects.nonNull(cooperationHospitalConfigDO), "该合作不存在");
        //封装主表信息
        BeanUtils.copyProperties(cooperationHospitalConfigDO, configInfoDTO);
        //封装首页已设个信息
        configInfoDTO.setConfigPageDoctorBOS(JSONUtil.toList(cooperationHospitalConfigDO.getConfigStr(), ConfigPageDoctorBO.class));
        //查询医生、科室信息
        List<CooperationHospitalConfigureDO> cooperationHospitalConfigureDOS = cooperationHospitalConfigureService.getByHospitalId(cooperationHospitalConfigDO.getHospitalId());
        //封装医生信息
        CooperationHospitalConfigureDO hospitalConfigureDO = cooperationHospitalConfigureDOS.stream().filter(c -> c.getConfigureType() == 0).findFirst().get();
        configInfoDTO.setHospitalConfigureBO(JSONUtil.toBean(hospitalConfigureDO.getConfigureStr(), HospitalConfigureBO.class));
        //封装科室信息
        List<CooperationHospitalConfigureDO> departmentConfigureDOS = cooperationHospitalConfigureDOS.stream().filter(c -> c.getConfigureType() == 1).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(departmentConfigureDOS)) {
            List<DepartmentConfigBO> departmentConfigBOS = departmentConfigureDOS.stream().map(d -> JSONUtil.toBean(d.getConfigureStr(), DepartmentConfigBO.class)).collect(Collectors.toList());
            //封装科室下的医生信息
            this.fillDoctorInfo(departmentConfigBOS, cooperationHospitalConfigDO.getHospitalId());
            configInfoDTO.setDepartmentConfigureBOList(departmentConfigBOS);
        }
        return configInfoDTO;
    }

    @Override
    public List<ErpDepartmentVO> getSubDepartment() {
        Long ucUserId = UserUtil.getUserId();
        SimpleUcUserVO simpleUcUserVO = ucUserFacade.getUcUserInfoById(ucUserId).getData();
        AssertUtils.isTrue(Objects.nonNull(simpleUcUserVO) && CharSequenceUtil.isNotBlank(simpleUcUserVO.getErpId()), ResultStatus.INVALID_CLIENT.getMessage());

        StaffVo staffVo = staffFeignClient.getStaffBaseInfo(simpleUcUserVO.getErpId()).getData();
        List<ErpDepartmentVO> erpDepartmentVOList = erpFacade.getWholeDepartmentTree().getData();
        List<ErpDepartmentVO> departmentVOList = erpDepartmentVOList.stream().filter(x -> Objects.equals(x.getDptName(), "宣广中心"))
                .collect(Collectors.toList());
        if (Objects.nonNull(staffVo) && CharSequenceUtil.isNotBlank(staffVo.getJobName()) && JOB_NAME_LIST.stream().anyMatch(x -> staffVo.getJobName().contains(x))) {
            return departmentVOList;
        }
        Result<List<Department>> directSubDepartmentResult = staffFeignClient.getDirectSubDepartment(simpleUcUserVO.getErpId());
        if (CollUtil.isEmpty(directSubDepartmentResult.getData())) {
            return Collections.emptyList();
        }
        List<Department> departmentList = directSubDepartmentResult.getData();
        List<Long> departmentIdList = departmentList.stream().map(Department::getId).collect(Collectors.toList());
        return this.getPermissionDepartmentPath(departmentIdList, departmentVOList);
    }

    @Override
    public List<DoctorCooperationInfoResponse> getCooperationInfoByDoctorId(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException("医生id不能为空");
        List<Long> hospitalIds = cooperationHospitalConfigService.getCooperationHospitalConfigByDoctorId(doctorId);
        List<CooperationInfoDTO> cooperationInfoDTOS = cooperationHospitalConfigureService.getCooperationInfoByDoctorId(doctorId);
        List<DoctorCooperationInfoResponse> result = new ArrayList<>();
        if (CollectionUtil.isEmpty(cooperationInfoDTOS)) {
            return result;
        }

        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequests = JSONUtil.toList(cooperationInfoDTOS.get(0).getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
        List<Long> departmentIds = doctorBaseInfoRequests.stream().filter(o -> Objects.equals(o.getDoctorId(), doctorId)).map(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDepartmentId).collect(Collectors.toList());

        if(CollectionUtil.isNotEmpty(hospitalIds)){
            // 处理 医院合作 的数据
            for (CooperationInfoDTO cooperationInfoDTO : cooperationInfoDTOS.stream().filter(o -> o.getConfigureType() == 0).collect(Collectors.toList())) {
                result.add(new DoctorCooperationInfoResponse(cooperationInfoDTO.getConfigureType(), cooperationInfoDTO.getCooperationId(), cooperationInfoDTO.getCooperationName()));
            }
            return result;
        }

        for (CooperationInfoDTO dto : cooperationInfoDTOS) {
            // 处理 科室合作 的数据
            if (containsDepartment && dto.getConfigureType() == 1 && departmentIds.contains(dto.getCooperationId())) {
                result.add(new DoctorCooperationInfoResponse(dto.getConfigureType(), dto.getCooperationId(), dto.getCooperationName()));
            }
            if (dto.getConfigureType() == 0) {
                result.add(new DoctorCooperationInfoResponse(dto.getConfigureType(), dto.getCooperationId(), dto.getCooperationName()));
            }
        }
        return result;
    }

    @Override
    public Map<Long, List<DoctorCooperationInfoResponse>> getCooperationInfoByDoctorIds(DoctorCooperationInfoRequest doctorCooperationInfoRequest) {
        Map<Long, List<DoctorCooperationInfoResponse>> result = new HashMap<>();
        if (CollectionUtil.isNotEmpty(doctorCooperationInfoRequest.getDoctorIds())) {
            doctorCooperationInfoRequest.getDoctorIds().forEach(doctorId -> {
                result.put(doctorId, getCooperationInfoByDoctorId(doctorId));
            });
        }
        if (CollectionUtil.isNotEmpty(doctorCooperationInfoRequest.getUcDoctorIds())) {
            doctorCooperationInfoRequest.getUcDoctorIds().forEach(ucDoctorId -> {
                result.put(ucDoctorId, getCooperationInfoByDoctorId(doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, ucDoctorId)).getId()));
            });
        }
        return result;
    }

    @Override
    public List<CooperationHospitalDoctorInfoResponse> getCooperationHospitalDoctorInfoByDoctorIds(DoctorCooperationInfoRequest doctorCooperationInfoRequest) {
        List<CooperationHospitalDoctorInfoResponse> result = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(doctorCooperationInfoRequest.getDoctorIds())) {
            doctorCooperationInfoRequest.getDoctorIds().forEach(doctorId -> {
                if (Objects.nonNull(getCooperationHospitalInfoByDoctorId(doctorId))){
                    result.add(getCooperationHospitalInfoByDoctorId(doctorId));
                }

            });
        }
        if (CollectionUtil.isNotEmpty(doctorCooperationInfoRequest.getUcDoctorIds())) {
            doctorCooperationInfoRequest.getUcDoctorIds().forEach(ucDoctorId -> {
                if (Objects.nonNull(getCooperationHospitalInfoByDoctorId(doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, ucDoctorId)).getId()))){
                    result.add(getCooperationHospitalInfoByDoctorId(doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, ucDoctorId)).getId()));
                }
            });
        }
        if (CollectionUtils.isEmpty(result)) {
            return result;
        }
        return result.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public CooperationHospitalInfoDTO getCooperationHospitalByHospitalId(Long hospitalId) {
        AssertUtils.notNull(hospitalId, "医院id为空");
        List<CooperationHospitalConfigureDO> cooperatioHospitalList = cooperationHospitalConfigureService.findByHospitalIdAndConfigureType(hospitalId, ConfigTypeEnum.TYPE_HOSPITAL.getCode());
        return Optional.ofNullable(cooperatioHospitalList).map(item -> getCooperationHospitalInfoDto(cooperatioHospitalList)).orElse(null);
    }

    @Override
    public CooperationHospitalInfoDTO getCooperationDepartmentByHospitalIdAndDepartId(Long hospitalId, Long departmentId) {
        AssertUtils.notTrue(Objects.isNull(hospitalId) || Objects.isNull(departmentId), "医院id和部门id不能为空");
        CooperationHospitalInfoDTO cooperationHospital = getCooperationHospitalByHospitalId(hospitalId);
        if (Objects.isNull(cooperationHospital)) {
            return null;
        }
        DepartmentConfigureBO departmentConfigureBo = getDepartmentConfigureStrByHospitalIdAndDepartId(hospitalId, departmentId);
        if (Objects.isNull(departmentConfigureBo)) {
            return cooperationHospital;
        }
        cooperationHospital.setDepartmentName(departmentConfigureBo.getName());
        return cooperationHospital;
    }

    @Override
    public HospitalShippingAddressDTO getCooperationHospitalShippingAddress(Long hospitalId) {
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.getByHospitalIdNotContainPersonalConfig(hospitalId);
        if (Objects.isNull(cooperationHospitalConfigDO)) {
            return null;
        }
        CmsHospitalResponse hospitalResponse = cmsFeignPlus.getHospitalById(Math.toIntExact(cooperationHospitalConfigDO.getRealHospitalId()));
        // 查不到医院信息或者未开启地址直接返回null
        if (Objects.isNull(hospitalResponse) || !YesNoEnum.YES.getValue().equals(hospitalResponse.getAddressSwitch())) {
            return null;
        }
        return buildHospitalShippingAddressDTO(hospitalResponse);
    }

    private HospitalShippingAddressDTO buildHospitalShippingAddressDTO(CmsHospitalResponse hospitalResponse) {
        if (Objects.isNull(hospitalResponse)) {
            return null;
        }
        HospitalShippingAddressDTO hospitalShippingAddressDTO = new HospitalShippingAddressDTO();
        hospitalShippingAddressDTO.setAddressProvinceId(hospitalResponse.getAddressProvinceId());
        hospitalShippingAddressDTO.setAddressCityId(hospitalResponse.getAddressCityId());
        hospitalShippingAddressDTO.setAddressAreaId(hospitalResponse.getAddressAreaId());
        hospitalShippingAddressDTO.setReceiver(hospitalResponse.getReceiver());
        hospitalShippingAddressDTO.setAddr(hospitalResponse.getAddr());
        hospitalShippingAddressDTO.setAddressPhone(hospitalResponse.getAddressPhone());
        hospitalShippingAddressDTO.setHospitalId(hospitalResponse.getUnitId());
        return hospitalShippingAddressDTO;
    }

    @Override
    public HospitalShippingAddressDTO getHospitalShippingAddress(Long hospitalId) {
        CmsHospitalResponse hospitalResponse = cmsFeignPlus.getHospitalById(Math.toIntExact(hospitalId));
        // 查不到医院信息或者未开启地址直接返回null
        if (Objects.isNull(hospitalResponse) || !YesNoEnum.YES.getValue().equals(hospitalResponse.getAddressSwitch())) {
            return null;
        }
        return buildHospitalShippingAddressDTO(hospitalResponse);
    }

    private DepartmentConfigureBO getDepartmentConfigureStrByHospitalIdAndDepartId(Long hospitalId, Long departmentId) {
        List<CooperationHospitalConfigureDO> cooperationDeparmentList = cooperationHospitalConfigureService.getHospitalAndConfigureList(hospitalId, departmentId);
        if (CollectionUtil.isEmpty(cooperationDeparmentList)) {
            return null;
        }
        CooperationHospitalConfigureDO cooperationHospitalConfigureDO = cooperationDeparmentList.get(0);
        String configureStr = cooperationHospitalConfigureDO.getConfigureStr();
        if (StringUtils.isEmpty(configureStr)) {
            return null;
        }
        return JSON.parseObject(configureStr, DepartmentConfigureBO.class);
    }

    private CooperationHospitalInfoDTO getCooperationHospitalInfoDto(List<CooperationHospitalConfigureDO> cooperatioHospitalList) {
        CooperationHospitalConfigureDO cooperationHospitalConfigureDO = cooperatioHospitalList.get(0);
        String configureStr = cooperationHospitalConfigureDO.getConfigureStr();
        if (StringUtils.isEmpty(configureStr)) {
            return null;
        }
        HospitalConfigureBO hospitalConfigureBO = JSON.parseObject(configureStr, HospitalConfigureBO.class);
        CooperationHospitalInfoDTO cooperationHospitalInfoDto = new CooperationHospitalInfoDTO();
        cooperationHospitalInfoDto.setHospitalName(hospitalConfigureBO.getHospitalName());
        cooperationHospitalInfoDto.setHospitalLogo(hospitalConfigureBO.getHospitalLogo());
        return cooperationHospitalInfoDto;
    }

    private CooperationHospitalDoctorInfoResponse getCooperationHospitalInfoByDoctorId(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException("医生id不能为空");
        CooperationHospitalDoctorInfoDO cooperationInfoDTO = cooperationHospitalConfigureService.getCooperationHospitalDoctorInfoInfoByDoctorId(doctorId);
        if (Objects.isNull(cooperationInfoDTO)){
            return null;
        }
        return BeanUtil.copyProperties(cooperationInfoDTO, CooperationHospitalDoctorInfoResponse.class);
    }

    /**
     * 获取职级部门全路径
     */
    public List<ErpDepartmentVO> getPermissionDepartmentPath(List<Long> deptIdList, List<ErpDepartmentVO> erpDepartmentVOList) {
        if (CollUtil.isEmpty(erpDepartmentVOList) || CollUtil.isEmpty(deptIdList)) {
            return Collections.emptyList();
        }
        List<ErpDepartmentVO> resultList = new ArrayList<>();
        for (ErpDepartmentVO erpDepartmentVO : erpDepartmentVOList) {
            ErpDepartmentVO department = JSON.parseObject(JSON.toJSONString(erpDepartmentVO), ErpDepartmentVO.class);
            department.setChild(null);
            resultList.add(department);
            if (!this.findSubdivision(department, deptIdList, erpDepartmentVO.getChild())) {
                resultList.remove(department);
            }
        }
        return resultList;
    }

    private boolean findSubdivision(ErpDepartmentVO result, List<Long> deptIdList, List<ErpDepartmentVO> erpDepartmentVOList) {
        if (CollUtil.isEmpty(erpDepartmentVOList)) {
            return false;
        }
        boolean res = false;
        for (ErpDepartmentVO erpDepartmentVO : erpDepartmentVOList) {
            ErpDepartmentVO department = JSON.parseObject(JSON.toJSONString(erpDepartmentVO), ErpDepartmentVO.class);
            List<ErpDepartmentVO> departmentVOList = Optional.ofNullable(result.getChild()).orElse(new ArrayList<>());
            departmentVOList.add(department);
            result.setChild(departmentVOList);
            if (deptIdList.contains(erpDepartmentVO.getId())) {
                res = true;
                continue;
            }
            department.setChild(null);
            boolean subRes = this.findSubdivision(department, deptIdList, erpDepartmentVO.getChild());
            res = res || subRes;
            if (!subRes) {
                departmentVOList.remove(department);
            }
        }
        return res;
    }

    /**
     * 封装科室下的医生信息
     *
     * @param departmentConfigBOS
     * @param hospitalId
     */
    private void fillDoctorInfo(List<DepartmentConfigBO> departmentConfigBOS, Long hospitalId) {
        List<CooperationHospitalDoctorInfoDO> cooperationHospitalDoctorInfoDOS = cooperationHospitalDoctorInfoService.findByHospitalIds(Collections.singleton(hospitalId));
        if (CollUtil.isNotEmpty(cooperationHospitalDoctorInfoDOS)) {
            List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequests = JSONUtil.toList(cooperationHospitalDoctorInfoDOS.get(0).getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
            Map<Long, List<SaveConfigureInfoRequest.DoctorBaseInfoRequest>> depMap = doctorBaseInfoRequests.stream().collect(Collectors.groupingBy(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDepartmentId));
            departmentConfigBOS.forEach(d -> d.setDoctorBaseInfoList(depMap.getOrDefault(d.getId(), Collections.emptyList())));
        }
    }

    /**
     * 个人合作模式编辑
     *
     * @param doctorConfigDTO
     */
    private void updateDoctor(DoctorConfigDTO doctorConfigDTO) {
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.findById(doctorConfigDTO.getId());
        cooperationHospitalConfigDO.setPromotionDepartmentName(doctorConfigDTO.getPromotionDepartmentName());
        DoctorConfigJsonDTO doctorConfigJsonDTO = JSONUtil.toBean(cooperationHospitalConfigDO.getConfigStr(), DoctorConfigJsonDTO.class);
        doctorConfigJsonDTO.setOfficialAccountName(doctorConfigDTO.getOfficialAccountName());
        cooperationHospitalConfigDO.setConfigStr(JSONUtil.toJsonStr(doctorConfigJsonDTO));
        cooperationHospitalConfigDO.setChangedBy(UserUtil.getUserId());
        cooperationHospitalConfigDO.setChangedAt(LocalDateTime.now());
        cooperationHospitalConfigService.updateConfig(cooperationHospitalConfigDO);
        //个人合作编辑异步生成日志
        this.recordLog(CooperationHospitalLogDTO.builder()
                .configType(ConfigTypeEnum.TYPE_DOCTOR.getCode())
                .optType(LogOptTypeEnum.EDIT.getCode())
                .realHospitalId(doctorConfigDTO.getRealHospitalId())
                .createdBy(UserUtil.getUserId())
                .optData(doctorConfigDTO).build());
    }

    /**
     * 个人合作模式新增
     *
     * @param doctorConfigDTO
     */
    private Long saveDoctor(DoctorConfigDTO doctorConfigDTO) {
        CooperationHospitalConfigDO cooperationHospitalConfigDO = new CooperationHospitalConfigDO();
        BeanUtils.copyProperties(doctorConfigDTO, cooperationHospitalConfigDO);
        cooperationHospitalConfigDO.setConfigType(ConfigTypeEnum.TYPE_DOCTOR.getCode());
        cooperationHospitalConfigDO.setHospitalId(doctorConfigDTO.getRealHospitalId());
        DoctorConfigJsonDTO doctorConfigJsonDTO = new DoctorConfigJsonDTO();
        BeanUtils.copyProperties(doctorConfigDTO, doctorConfigJsonDTO);
        cooperationHospitalConfigDO.setConfigStr(JSONUtil.toJsonStr(doctorConfigJsonDTO));
        cooperationHospitalConfigDO.setCreatedAt(LocalDateTime.now());
        cooperationHospitalConfigDO.setChangedAt(LocalDateTime.now());
        cooperationHospitalConfigDO.setCreatedBy(UserUtil.getUserId());
        cooperationHospitalConfigDO.setChangedBy(UserUtil.getUserId());
        cooperationHospitalConfigService.saveConfig(cooperationHospitalConfigDO);
        return cooperationHospitalConfigDO.getId();
    }

    /**
     * 校验医生ID+公众号名称是否重复
     *
     * @param doctorConfigDTO
     */
    private void checkDoctorInfoRepeat(DoctorConfigDTO doctorConfigDTO) {
        Long doctorId = doctorConfigDTO.getDoctorId();
        Long id = doctorConfigDTO.getId();
        String officialAccountName = doctorConfigDTO.getOfficialAccountName();
        List<CooperationHospitalConfigDO> cooperationHospitalConfigDOS = cooperationHospitalConfigService.findByDoctorId(doctorId);
        if (CollectionUtils.isEmpty(cooperationHospitalConfigDOS)) {
            return;
        }
        List<MutablePair<Long, String>> mappingList = cooperationHospitalConfigDOS.stream().map(c -> {
            DoctorConfigJsonDTO doctorConfigJsonDTO = JSONUtil.toBean(c.getConfigStr(), DoctorConfigJsonDTO.class);
            return MutablePair.of(c.getId(), StringUtils.join(Arrays.asList(c.getDoctorId(), doctorConfigJsonDTO.getOfficialAccountName()), SPLIT));
        }).collect(Collectors.toList());
        if (Objects.nonNull(id)) {
            List<MutablePair<Long, String>> notContainsMappingList = mappingList.stream().filter(m -> !m.left.equals(id)).collect(Collectors.toList());
            AssertUtils.isTrue(notContainsMappingList.stream().noneMatch(m -> StringUtils.join(Arrays.asList(doctorId, officialAccountName), SPLIT).equals(m.right)), "该医生公众号已经存在");
        } else {
            AssertUtils.isTrue(mappingList.stream().noneMatch(m -> StringUtils.join(Arrays.asList(doctorId, officialAccountName), SPLIT).equals(m.right)), "该医生公众号已经存在");
        }

    }
}
