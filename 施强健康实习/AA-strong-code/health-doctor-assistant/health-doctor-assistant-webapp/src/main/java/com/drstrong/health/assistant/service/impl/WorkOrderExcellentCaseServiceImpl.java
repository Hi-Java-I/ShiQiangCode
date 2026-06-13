package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.WorkOrderExcellentCaseMapper;
import com.drstrong.health.assistant.entity.WorkOrderExcellentCase;
import com.drstrong.health.assistant.enums.ExcellentAuditStatusEnum;
import com.drstrong.health.assistant.feign.AdAssistantFeignClient;
import com.drstrong.health.assistant.feign.HealthDoctorFeignClient;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.domain.BdInfo;
import com.drstrong.health.assistant.model.domain.StaffInfo;
import com.drstrong.health.assistant.model.dto.*;
import com.drstrong.health.assistant.model.request.BdInfosRequest;
import com.drstrong.health.assistant.model.response.ExcellentCaseExportVO;
import com.drstrong.health.assistant.model.response.ExcellentCaseRemoteVO;
import com.drstrong.health.assistant.model.response.ExcellentCaseVO;
import com.drstrong.health.assistant.model.response.excellentCase.CheckExcellentCaseUploadVO;
import com.drstrong.health.assistant.service.IWorkOrderExcellentCaseService;
import com.drstrong.health.assistant.util.EasyExcelUtils;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dto.MatchUserByNameDTO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UcUserInfoVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WorkOrderExcellentCaseServiceImpl extends ServiceImpl<WorkOrderExcellentCaseMapper, WorkOrderExcellentCase> implements IWorkOrderExcellentCaseService {

    @Autowired
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private HealthDoctorFeignClient healthDoctorFeignClient;

    @Resource
    private AdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public CheckExcellentCaseUploadVO excellentCaseUploadAndCheck(MultipartFile file) {
        return checkCaseAndGetInfo(file, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    @Override
    public CheckExcellentCaseUploadVO excellentCaseSave(MultipartFile file, List<ExcellentCaseUploadDTO> cases) {
        // redis锁防重复插入
        String redisKey = RedisKeyGenerator.genUploadAndSaveExcellentCase(UserUtil.getUserId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "SAVING", 10, TimeUnit.SECONDS);
        AssertUtils.notTrue(absent == null || !absent, "请勿重复上传");
        try {
            // 先校验一遍
            List<WorkOrderInfoResp> workOrderInfoRespList = new ArrayList<>();
            List<DaDoctorAssistantVO> daDoctorAssistantVOList = new ArrayList<>();
            CheckExcellentCaseUploadVO vo = checkCaseAndGetInfo(file, cases, workOrderInfoRespList, daDoctorAssistantVOList);
            if (!vo.isSuccess()) {
                return vo;
            }

            // 批量查询这些医生对应的BD信息  构造需要的Map数据
            Map<Long, List<WorkOrderInfoResp>> workOrderMap = workOrderInfoRespList.stream().collect(Collectors.groupingBy(WorkOrderInfoResp::getId));
            Map<String, List<DaDoctorAssistantVO>> daInfoMap = daDoctorAssistantVOList.stream().collect(Collectors.groupingBy(DaDoctorAssistantVO::getErpId));
            List<Long> doctorIds = extractDoctorIds(workOrderInfoRespList);
            Map<Long, BdInfo> doctorBindingBdMap = getDoctorBindingBdMap(doctorIds);

            Date now = new Date();
            Long userId = UserUtil.getUserId();

            List<WorkOrderExcellentCase> excellentCases = new ArrayList<>();
            cases = vo.getCases();
            for (ExcellentCaseUploadDTO caseDTO : cases) {
                WorkOrderExcellentCase workOrderExcellentCase = buildExcellentCase(caseDTO, workOrderMap, daInfoMap, doctorBindingBdMap, now, userId);
                excellentCases.add(workOrderExcellentCase);
            }

            // 批量保存工单优秀案例
            this.saveBatch(excellentCases);
            return CheckExcellentCaseUploadVO.saveSuccess();
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    private Long getCurrentDeptId(Long ucUserId) {
        try {
            Result<StaffInfo> staffInfoResult = adAssistantFeignClient.getBaseInfoAndJurisdictionDeptIds(ucUserId, StrUtil.EMPTY);
            log.info("查询部门信息 getBaseInfoAndJurisdictionDeptIds, result={}", staffInfoResult);
            return staffInfoResult.getData().getDptId();
        } catch (Exception e) {
            log.error("查询部门信息失败", e);
        }
        return -1L;
    }

    private Set<Long> getJurisdictionDeptIds(Long ucUserId) {
        try {
            Result<StaffInfo> staffInfoResult = adAssistantFeignClient.getBaseInfoAndJurisdictionDeptIds(ucUserId, StrUtil.EMPTY);
            log.info("查询管辖部门信息 getBaseInfoAndJurisdictionDeptIds, result={}", staffInfoResult);
            return staffInfoResult.getData().getJurisdictionDeptIds();
        } catch (Exception e) {
            log.error("查询管辖部门信息失败", e);
        }
        return new HashSet<>();
    }

    @Override
    public ExcellentCaseVO excellentCaseDetail(Long excellentCaseId) {

        WorkOrderExcellentCase excellentCase = this.getById(excellentCaseId);
        AssertUtils.notNull(excellentCase, "未查询到该优秀案例");

        List<ExcellentCaseVO> caseVOS = this.transToExcellentCaseVO(Collections.singletonList(excellentCase));
        return caseVOS.get(0);
    }

    @Override
    public PageResult<ExcellentCaseVO> excellentCaseList(ExcellentCaseListDTO dto) {

        // 健管姓名不为空时，先去查询健管ucUserId
        Set<Long> daUserIds = new HashSet<>();
        if (StrUtil.isNotEmpty(dto.getDaName())) {
            // 模糊匹配查询健管
            MatchUserByNameDTO matchUserByNameDTO = new MatchUserByNameDTO();
            matchUserByNameDTO.setFuzzyMatch(true);
            matchUserByNameDTO.setMatchName(dto.getDaName());
            matchUserByNameDTO.setAccountType(Collections.singletonList(AccountTypeEnum.DOCTOR_ASSISTANT.getValue()));
            List<UcUserInfoVO> result = userFeignPlus.matchingByNames(matchUserByNameDTO);
            if (CollectionUtil.isEmpty(result)) {
                return new PageResult<>(new ArrayList<>(), 0, dto.getPageSize(), dto.getPageNo());
            }
            daUserIds = result.stream().map(UcUserInfoVO::getUcUserId).collect(Collectors.toSet());
        }

        // 构造查询条件
        LambdaQueryWrapper<WorkOrderExcellentCase> req = Wrappers.<WorkOrderExcellentCase>lambdaQuery()
                .eq(dto.getExcellentCaseId() != null, WorkOrderExcellentCase::getId, dto.getExcellentCaseId())
                .eq(WorkOrderExcellentCase::getExcellentUserRoleType, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                .eq(Objects.nonNull(dto.getExcellentUserId()), WorkOrderExcellentCase::getExcellentUserId, dto.getExcellentUserId())
                .in(CollectionUtil.isNotEmpty(daUserIds), WorkOrderExcellentCase::getExcellentUserId, daUserIds)
                .in(CollectionUtil.isNotEmpty(dto.getWorkOrderTypes()), WorkOrderExcellentCase::getWorkOrderType, dto.getWorkOrderTypes())
                .in(CollectionUtil.isNotEmpty(dto.getWorkOrderIds()), WorkOrderExcellentCase::getWorkOrderId, dto.getWorkOrderIds())
                .in(CollectionUtil.isNotEmpty(dto.getDeptIds()), WorkOrderExcellentCase::getDeptId, dto.getDeptIds())
                .ge(dto.getCreatedAtMin() != null, WorkOrderExcellentCase::getCreatedAt, dto.getCreatedAtMin())
                .le(dto.getCreatedAtMax() != null, WorkOrderExcellentCase::getCreatedAt, dto.getCreatedAtMax())
                .ge(dto.getAuditTimeMin() != null, WorkOrderExcellentCase::getAuditTime, dto.getAuditTimeMin())
                .le(dto.getAuditTimeMax() != null, WorkOrderExcellentCase::getAuditTime, dto.getAuditTimeMax());

        // 添加对 bdInfo 中 dptName、branchCompany、job 字段的模糊查询
        req.apply(dto.getDptName() != null,
                        "JSON_EXTRACT(bd_info, '$.dptName') LIKE {0}",
                        "%" + dto.getDptName() + "%")
                .apply(dto.getBranchCompanyName() != null,
                        "JSON_EXTRACT(bd_info, '$.branchOfficeName') LIKE {0}",
                        "%" + dto.getBranchCompanyName() + "%")
                .apply(dto.getMajorAreaName() != null,
                        "JSON_EXTRACT(bd_info, '$.majorAreaName') LIKE {0}",
                        "%" + dto.getMajorAreaName() + "%");

        // 查询部门信息
        if (dto.getWhetherSelectPower()) {
            Set<Long> jurisdictionDeptIds = getJurisdictionDeptIds(UserUtil.getUserId());
            if (CollectionUtil.isEmpty(jurisdictionDeptIds)) {
                // 如果不是管理员，则只查询当前用户的上传的数据
                req.eq(WorkOrderExcellentCase::getCreatedBy, UserUtil.getUserId());
            } else {
                // 如果是管理员，则查询当前用户的上传数据和当前用户管辖部门下的上传数据
                req.and(wrapper -> wrapper.eq(WorkOrderExcellentCase::getCreatedBy, UserUtil.getUserId())
                        .or(subWrapper -> {
                            // 遍历 jurisdictionDeptIds 集合，为每个 deptId 生成一个 FIND_IN_SET 的条件
                            jurisdictionDeptIds.forEach(deptId -> {
                                subWrapper.or().apply("FIND_IN_SET({0}, department_ids)", deptId);
                            });
                        })
                );
            }
        }
        // 条件查询
        Page<WorkOrderExcellentCase> page = new Page<>(dto.getPageNo(), dto.getPageSize());
        Page<WorkOrderExcellentCase> pageResult = this.page(page, req.orderByDesc(WorkOrderExcellentCase::getId));
        List<WorkOrderExcellentCase> records = pageResult.getRecords();
        List<ExcellentCaseVO> vo = this.transToExcellentCaseVO(records);

        return new PageResult<>(vo, (int) pageResult.getTotal(), dto.getPageSize(), dto.getPageNo());
    }

    @Override
    public Long excellentCaseDelete(ExcellentCaseDeleteDTO deleteDTO) {
        WorkOrderExcellentCase excellentCase = this.getById(deleteDTO.getExcellentCaseId());
        AssertUtils.notNull(excellentCase, "未查询到该优秀案例");

        this.update(Wrappers.<WorkOrderExcellentCase>lambdaUpdate()
                .eq(WorkOrderExcellentCase::getId, deleteDTO.getExcellentCaseId())
                .set(WorkOrderExcellentCase::getDelFlag, Boolean.TRUE)
                .set(WorkOrderExcellentCase::getChangedBy, UserUtil.getUserId())
                .set(WorkOrderExcellentCase::getChangedAt, new Date()));

        return deleteDTO.getExcellentCaseId();
    }

    @Override
    public Long excellentCaseUpdate(ExcellentCaseUpdateDTO updateDTO) {

        WorkOrderExcellentCase excellentCase = this.getById(updateDTO.getExcellentCaseId());
        AssertUtils.notNull(excellentCase, "未查询到该优秀案例");

        this.update(Wrappers.<WorkOrderExcellentCase>lambdaUpdate()
                .eq(WorkOrderExcellentCase::getId, updateDTO.getExcellentCaseId())
                .set(WorkOrderExcellentCase::getCaseBackground, updateDTO.getCaseBackground())
                .set(WorkOrderExcellentCase::getCaseContent, updateDTO.getCaseContent())
                .set(WorkOrderExcellentCase::getCaseResult, updateDTO.getCaseResult())
                .set(WorkOrderExcellentCase::getCaseValue, updateDTO.getCaseValue())
                .set(WorkOrderExcellentCase::getChangedBy, UserUtil.getUserId())
                .set(WorkOrderExcellentCase::getChangedAt, new Date()));

        return updateDTO.getExcellentCaseId();
    }

    @Override
    public List<ExcellentCaseVO> transToExcellentCaseVO(List<WorkOrderExcellentCase> excellentCases) {
        List<ExcellentCaseVO> vos = new ArrayList<>();
        if (CollectionUtil.isEmpty(excellentCases)) {
            return vos;
        }
        // 批量查询工单信息
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        Set<Long> workOrderIds = excellentCases.stream().map(WorkOrderExcellentCase::getWorkOrderId).collect(Collectors.toSet());
        req.setIds(workOrderIds);
        List<WorkOrderInfoResp> workOrderInfoResps = workOrderCenterFeignPlus.queryWorkOrderList(req);
        Map<Long, WorkOrderInfoResp> workOrderInfoRespMap = workOrderInfoResps.stream().collect(Collectors.toMap(WorkOrderInfoResp::getId, i -> i));

        // 查询健管信息
        Set<Long> ucUserIds = new HashSet<>();
        excellentCases.forEach(excellentCase -> {
            ucUserIds.add(excellentCase.getExcellentUserId());
            ucUserIds.add(excellentCase.getCreatedBy());
        });
        List<DaDoctorAssistantVO> daUcUserInfos = userFeignPlus.getDaUcUserInfoByIds(new ArrayList<>(ucUserIds));
        AssertUtils.notTrue(CollectionUtil.isEmpty(daUcUserInfos), "查询健管信息失败");
        Map<Long, List<DaDoctorAssistantVO>> ucUserInfoMap = daUcUserInfos.stream().collect(Collectors.groupingBy(DaDoctorAssistantVO::getUcUserId));

        for (WorkOrderExcellentCase excellentCase : excellentCases) {
            WorkOrderInfoResp workOrderInfoResp = workOrderInfoRespMap.get(excellentCase.getWorkOrderId());
            HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
            BdInfo bdInfoVO = this.transToBdInfoVO(excellentCase.getBdInfo());
            DaDoctorAssistantVO excellentUserInfo = new DaDoctorAssistantVO();
            DaDoctorAssistantVO createdByInfo = new DaDoctorAssistantVO();
            List<DaDoctorAssistantVO> excellentUserInfoList = ucUserInfoMap.get(excellentCase.getExcellentUserId());
            if (CollectionUtil.isNotEmpty(excellentUserInfoList)) {
                excellentUserInfo = excellentUserInfoList.get(0);
            }
            List<DaDoctorAssistantVO> createdByInfoList = ucUserInfoMap.get(excellentCase.getCreatedBy());
            if (CollectionUtil.isNotEmpty(createdByInfoList)) {
                createdByInfo = createdByInfoList.get(0);
            }

            ExcellentCaseVO vo = BeanMapper.map(excellentCase, ExcellentCaseVO.class);
            vo.setExcellentUserRoleType(excellentCase.getExcellentUserRoleType());
            vo.setWorkOrderId(excellentCase.getWorkOrderId());
            vo.setWorkOrderType(excellentCase.getWorkOrderType());
            vo.setCaseBackground(excellentCase.getCaseBackground());
            vo.setCaseContent(excellentCase.getCaseContent());
            vo.setCaseResult(excellentCase.getCaseResult());
            vo.setCaseValue(excellentCase.getCaseValue());
            vo.setAuditStatus(excellentCase.getAuditStatus());
            vo.setAuditStatusValue(ExcellentAuditStatusEnum.getExcellentAuditStatusValueByCode(excellentCase.getAuditStatus()));
            vo.setAuditRemarks(excellentCase.getAuditRemarks());
            vo.setAuditTime(excellentCase.getAuditTime());
            vo.setCreatedAt(excellentCase.getCreatedAt());
            vo.setCreatedBy(excellentCase.getCreatedBy());

            // 需要特殊处理
            vo.setExcellentCaseId(excellentCase.getId());
            vo.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(excellentCase.getWorkOrderType()));
            vo.setFormatDoctorName(info.getUcDoctorName(), info.getDoctorId());
            vo.setFormatPatientName(info.getUcPatientName(), workOrderInfoResp.getBusinessType());

            vo.setFormatBdName(bdInfoVO.getBdName(), bdInfoVO.getBdErpId());
            vo.setDptName(bdInfoVO.getDptName());
            vo.setBranchCompanyName(bdInfoVO.getBranchOfficeName());
            vo.setMajorAreaName(bdInfoVO.getMajorAreaName());

            vo.setFormatDaName(excellentUserInfo.getRealName(), excellentUserInfo.getErpId());
            vo.setCreatedByName(createdByInfo.getRealName());

            vo.setUcPatientId(info.getUcPatientId());
            vo.setUcPatientName(info.getUcPatientName());
            vo.setAssistantDoctorGroupId(info.getAssistantDoctorGroupId());
            vo.setAssistantPatientGroupId(info.getAssistantPatientGroupId());
            vo.setDoctorPatientGroupId(info.getDoctorPatientGroupId());
            vo.setGuideConsultGroupId(info.getGuideConsultGroupId());

            vos.add(vo);
        }
        return vos;
    }

    @Override
    public BdInfo transToBdInfoVO(String bdInfo) {
        if (StrUtil.isEmpty(bdInfo)) {
            return new BdInfo();
        }
        return JSON.parseObject(bdInfo, BdInfo.class);
    }

    @Override
    public void excellentCaseExport(ExcellentCaseListDTO excellentCaseListDTO, HttpServletResponse response) throws IOException {
        excellentCaseListDTO.setPageSize(ExcellentCaseListDTO.maxPageSize);
        PageResult<ExcellentCaseVO> excellentCaseVOPageResult = this.excellentCaseList(excellentCaseListDTO);
        List<ExcellentCaseVO> listResult = excellentCaseVOPageResult.getList();
        AssertUtils.notTrue(CollectionUtils.isEmpty(listResult), "导出数据为空");
        List<ExcellentCaseExportVO> exportVOS = BeanMapper.mapList(listResult, ExcellentCaseVO.class, ExcellentCaseExportVO.class);

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("优秀案例导出数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ExcellentCaseExportVO.class).sheet("优秀案例导出数据").doWrite(exportVOS);
        log.info("ExcellentCaseController.excellentCaseExport 导出成功, ucUserId={}, exportVOS.size={}", UserUtil.getUserId(), exportVOS.size());
    }

    @Override
    public void excellentCaseTemplateExport(HttpServletResponse response) throws IOException {
        // 导出excel表格模板，模板内容为 ExcellentCaseVO.class
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("优秀案例导入模板", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ExcellentCaseUploadDTO.class).sheet("优秀案例导入模板").doWrite(new ArrayList<>());
        log.info("ExcellentCaseController.excellentCaseTemplateExport 导出成功, ucUserId={}", UserUtil.getUserId());
    }

    @Override
    public List<ExcellentCaseVO> excellentCaseListByWorkOrderIds(List<Long> workOrderIds) {
        if (CollectionUtil.isEmpty(workOrderIds)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<WorkOrderExcellentCase> queryWrapper = Wrappers.<WorkOrderExcellentCase>lambdaQuery()
                .in(WorkOrderExcellentCase::getWorkOrderId, workOrderIds);
        List<WorkOrderExcellentCase> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<SimpleUcUserVO> ucUserInfos = userFeignPlus.getUcUserInfoByIds(list.stream().map(WorkOrderExcellentCase::getCreatedBy).collect(Collectors.toList()));
        AssertUtils.notTrue(CollectionUtil.isEmpty(ucUserInfos), "查询健管信息失败");
        Map<Long, List<SimpleUcUserVO>> ucUserInfoMap = ucUserInfos.stream().collect(Collectors.groupingBy(SimpleUcUserVO::getId));
        ArrayList<ExcellentCaseVO> vos = new ArrayList<>();
        for (WorkOrderExcellentCase workOrderExcellentCase : list) {
            ExcellentCaseVO vo = new ExcellentCaseVO();
            BeanUtils.copyProperties(workOrderExcellentCase, vo);
            List<SimpleUcUserVO> createdByInfoList = ucUserInfoMap.get(workOrderExcellentCase.getCreatedBy());
            if (CollectionUtil.isNotEmpty(createdByInfoList) && Objects.nonNull(createdByInfoList.get(0))) {
                vo.setCreatedByName(createdByInfoList.get(0).getRealName());
            }
            vos.add(vo);
        }
        return vos;
    }

    @Override
    public PageResult<ExcellentCaseVO> innerExcellentCasePage(ExcellentCaseListDTO excellentCaseListDTO) {
        excellentCaseListDTO.setWhetherSelectPower(false);
        return this.excellentCaseList(excellentCaseListDTO);
    }

    @Override
    public ExcellentCaseRemoteVO getExcellentCaseDetailRemote(Long excellentCaseId) {
        WorkOrderExcellentCase excellentCase = this.getById(excellentCaseId);
        AssertUtils.notNull(excellentCase, "未查询到该优秀案例");
        WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(excellentCase.getWorkOrderId());
        // 查询健管信息
        Set<Long> ucUserIds = new HashSet<>();
        ucUserIds.add(excellentCase.getExcellentUserId());
        ucUserIds.add(excellentCase.getCreatedBy());
        List<SimpleUcUserVO> ucUserInfos = userFeignPlus.getUcUserInfoByIds(new ArrayList<>(ucUserIds));
        Map<Long, List<SimpleUcUserVO>> ucUserInfoMap = ucUserInfos.stream().collect(Collectors.groupingBy(SimpleUcUserVO::getId));

        HealthExtraInfo info = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
        BdInfo bdInfoVO = this.transToBdInfoVO(excellentCase.getBdInfo());
        SimpleUcUserVO excellentUserInfo = new SimpleUcUserVO();
        SimpleUcUserVO createdByInfo = new SimpleUcUserVO();
        List<SimpleUcUserVO> excellentUserInfoList = ucUserInfoMap.get(excellentCase.getExcellentUserId());
        if (CollectionUtil.isNotEmpty(excellentUserInfoList)) {
            excellentUserInfo = excellentUserInfoList.get(0);
        }
        List<SimpleUcUserVO> createdByInfoList = ucUserInfoMap.get(excellentCase.getCreatedBy());
        if (CollectionUtil.isNotEmpty(createdByInfoList)) {
            createdByInfo = createdByInfoList.get(0);
        }
        ExcellentCaseRemoteVO vo = BeanMapper.map(excellentCase, ExcellentCaseRemoteVO.class);
        vo.setExcellentUserRoleType(excellentCase.getExcellentUserRoleType());
        vo.setWorkOrderId(excellentCase.getWorkOrderId());
        vo.setWorkOrderType(excellentCase.getWorkOrderType());
        vo.setCaseBackground(excellentCase.getCaseBackground());
        vo.setCaseContent(excellentCase.getCaseContent());
        vo.setCaseResult(excellentCase.getCaseResult());
        vo.setCaseValue(excellentCase.getCaseValue());
        vo.setAuditStatus(excellentCase.getAuditStatus());
        vo.setAuditStatusValue(ExcellentAuditStatusEnum.getExcellentAuditStatusValueByCode(excellentCase.getAuditStatus()));
        vo.setAuditRemarks(excellentCase.getAuditRemarks());
        vo.setAuditTime(excellentCase.getAuditTime());
        vo.setCreatedAt(excellentCase.getCreatedAt());
        vo.setCreatedBy(excellentCase.getCreatedBy());
        vo.setExcellentCaseId(excellentCase.getId());
        vo.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(excellentCase.getWorkOrderType()));
        vo.setDoctorName(info.getUcDoctorName());
        vo.setPatientName(info.getUcPatientName());
        vo.setBdName(bdInfoVO.getBdName());
        vo.setDptName(bdInfoVO.getDptName());
        vo.setBranchCompanyName(bdInfoVO.getBranchOfficeName());
        vo.setMajorAreaName(bdInfoVO.getMajorAreaName());
        vo.setDaName(excellentUserInfo.getRealName());
        vo.setCreatedByName(createdByInfo.getRealName());
        vo.setUcPatientId(info.getUcPatientId());
        vo.setUcPatientName(info.getUcPatientName());
        vo.setAssistantDoctorGroupId(info.getAssistantDoctorGroupId());
        vo.setAssistantPatientGroupId(info.getAssistantPatientGroupId());
        vo.setDoctorPatientGroupId(info.getDoctorPatientGroupId());
        vo.setGuideConsultGroupId(info.getGuideConsultGroupId());
        return vo;
    }

    @Override
    public void repairExcellentBdInfo(RepairExcellentCaseDTO repairExcellentCaseDTO) {
        log.info("开始修复数据, repairExcellentCaseDTO={}", repairExcellentCaseDTO);
        // 获取需要处理的数据
        List<WorkOrderExcellentCase> cases = new ArrayList<>();
        if (repairExcellentCaseDTO.getRepairAllFlag() != null && repairExcellentCaseDTO.getRepairAllFlag()) {
            // 处理所有 excellentCase
            cases = this.list(Wrappers.<WorkOrderExcellentCase>lambdaQuery().eq(WorkOrderExcellentCase::getDelFlag, 0));
        } else {
            AssertUtils.notTrue(CollectionUtil.isEmpty(repairExcellentCaseDTO.getExcellentCaseId()), "参数错误");
            cases = this.list(Wrappers.<WorkOrderExcellentCase>lambdaQuery().in(WorkOrderExcellentCase::getId, repairExcellentCaseDTO.getExcellentCaseId()));
        }
        if (CollectionUtil.isEmpty(cases)) {
            log.info("未查询到需要处理的数据, 结束处理");
            return;
        }

        // 开始处理  更新bdInfo字段
        // 查询工单信息
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        Set<Long> workOrderIds = cases.stream().map(WorkOrderExcellentCase::getWorkOrderId).collect(Collectors.toSet());
        req.setIds(workOrderIds);
        List<WorkOrderInfoResp> workOrderInfoResps = workOrderCenterFeignPlus.queryWorkOrderList(req);

        // 批量查询这些医生对应的BD信息  构造需要的Map数据
        Map<Long, List<WorkOrderInfoResp>> workOrderMap = workOrderInfoResps.stream().collect(Collectors.groupingBy(WorkOrderInfoResp::getId));
        List<Long> doctorIds = extractDoctorIds(workOrderInfoResps);
        Map<Long, BdInfo> doctorBindingBdMap = getDoctorBindingBdMap(doctorIds);


        // 循环修改 一次性修复数据接口  数量不多  直接修改 不处理批量
        for (WorkOrderExcellentCase caseEntity : cases) {
            WorkOrderInfoResp workOrderInfo = getWorkOrderInfo(caseEntity.getWorkOrderId(), workOrderMap);
            BdInfo bdInfo = getBdInfoByWorkOrderInfo(workOrderInfo, doctorBindingBdMap);

            this.update(Wrappers.<WorkOrderExcellentCase>lambdaUpdate()
                    .eq(WorkOrderExcellentCase::getWorkOrderId, caseEntity.getWorkOrderId())
                    .set(WorkOrderExcellentCase::getBdInfo, JSONObject.toJSONString(bdInfo)));
        }

        log.info("修复数据完成, 已处理数据={}, ids={}", cases.size(), cases.stream().map(WorkOrderExcellentCase::getId).collect(Collectors.toSet()));
    }


    private WorkOrderExcellentCase buildExcellentCase(ExcellentCaseUploadDTO caseDTO, Map<Long, List<WorkOrderInfoResp>> workOrderMap,
                                                      Map<String, List<DaDoctorAssistantVO>> daInfoMap,
                                                      Map<Long, BdInfo> doctorBindingBdMap, Date now, Long userId) {
        WorkOrderExcellentCase workOrderExcellentCase = new WorkOrderExcellentCase();
        WorkOrderInfoResp workOrderInfo = getWorkOrderInfo(Long.valueOf(caseDTO.getWorkOrderId()), workOrderMap);
        DaDoctorAssistantVO daInfo = getDaInfo(caseDTO.getDaErpId(), daInfoMap);
        BdInfo bdInfo = getBdInfoByWorkOrderInfo(workOrderInfo, doctorBindingBdMap);

        workOrderExcellentCase.setWorkOrderId(Long.valueOf(caseDTO.getWorkOrderId()));
        workOrderExcellentCase.setWorkOrderType(workOrderInfo.getBusinessType());

        workOrderExcellentCase.setExcellentUserId(daInfo.getUcUserId());
        workOrderExcellentCase.setExcellentUserRoleType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());

        workOrderExcellentCase.setCaseContent(caseDTO.getCaseContent());
        workOrderExcellentCase.setCaseBackground(caseDTO.getCaseBackground());
        workOrderExcellentCase.setCaseResult(caseDTO.getCaseResult());
        workOrderExcellentCase.setCaseValue(caseDTO.getCaseValue());
        workOrderExcellentCase.setBdInfo(JSONObject.toJSONString(bdInfo));

        workOrderExcellentCase.setAuditStatus(ExcellentAuditStatusEnum.AUDIT_PASS.getCode());
        workOrderExcellentCase.setAuditTime(now);
        workOrderExcellentCase.setAuditRemarks("自动审核通过");
        workOrderExcellentCase.setCreatedAt(now);
        workOrderExcellentCase.setChangedAt(now);
        workOrderExcellentCase.setCreatedBy(userId);
        workOrderExcellentCase.setChangedBy(0L);
        workOrderExcellentCase.setDelFlag(false);

        // 查询部门信息
        Long deptId = getCurrentDeptId(UserUtil.getUserId());
        workOrderExcellentCase.setDeptId(deptId);

        // 设置部门信息
        try {
            Result<StaffInfo> staffInfoResult = adAssistantFeignClient.getBaseInfoAndJurisdictionDeptIds(UserUtil.getUserId(), StrUtil.EMPTY);
            log.info("查询部门信息 getBaseInfoAndJurisdictionDeptIds, result={}", staffInfoResult);
            workOrderExcellentCase.setDeptId( staffInfoResult.getData().getDptId());
            workOrderExcellentCase.setDepartmentIds(StrUtil.join(",", staffInfoResult.getData().getDptIds()));
        } catch (Exception e) {
            workOrderExcellentCase.setDeptId(-1L);
            workOrderExcellentCase.setDepartmentIds("-1");
            log.error("查询部门信息失败", e);
        }

        return workOrderExcellentCase;
    }

    private BdInfo getBdInfoByWorkOrderInfo(WorkOrderInfoResp workOrderInfo, Map<Long, BdInfo> doctorBindingBdMap) {
        if (workOrderInfo != null) {
            HealthExtraInfo info = JSON.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
            Long doctorId = info.getDoctorId();
            if (doctorId != null) {
                return doctorBindingBdMap.get(doctorId);
            }
        }
        return new BdInfo();
    }

    private Map<Long, BdInfo> getDoctorBindingBdMap(List<Long> doctorIds) {

        // 获取医生对应的BD ucUserId
        Map<Long, Long> doctorIdToBdUserIdMap = getDoctorIdToBdUserIdMap(doctorIds);

        // 批量获取BD的基本信息
        List<BdInfo> bdInfos = getBdInfo(new HashSet<>(doctorIdToBdUserIdMap.values()));

        // 将其转为map
        return getBdInfoMap(doctorIdToBdUserIdMap, bdInfos);
    }

    private Map<Long, BdInfo> getBdInfoMap(Map<Long, Long> doctorIdToBdUserIdMap, List<BdInfo> bdInfos) {
        Map<Long, BdInfo> bdInfoMap = new HashMap<>();
        Map<Long, List<BdInfo>> bdInfosMap = new HashMap<>();

        // 只有当bdInfos非空时才进行流操作
        if (CollectionUtil.isNotEmpty(bdInfos)) {
            bdInfosMap = bdInfos.stream()
                    .collect(Collectors.groupingBy(BdInfo::getUserId));
        }

        for (Long doctorId : doctorIdToBdUserIdMap.keySet()) {
            Long ucUserId = doctorIdToBdUserIdMap.get(doctorId);
            if (ucUserId != null) {
                List<BdInfo> bdInfoList = bdInfosMap.get(ucUserId);
                if (CollectionUtil.isNotEmpty(bdInfoList)) {
                    bdInfoMap.put(doctorId, bdInfoList.get(0));
                }
            }
        }

        // 将没有找到对应BdInfo的医生ID映射为null
        for (Long doctorId : doctorIdToBdUserIdMap.keySet()) {
            if (!bdInfoMap.containsKey(doctorId)) {
                bdInfoMap.put(doctorId, new BdInfo());
            }
        }

        return bdInfoMap;
    }

    private List<BdInfo> getBdInfo(Set<Long> bdUserIdSet) {
        List<BdInfo> bdInfos = new ArrayList<>();
        BdInfosRequest request = new BdInfosRequest();
        request.setUcUserIds(bdUserIdSet);
        Result<List<BdInfo>> bdInfosResult = adAssistantFeignClient.getBdInfos(request);
        if (!bdInfosResult.isSuccess()) {
            throw new BusinessException("查询BD信息失败");
        }
        if (CollectionUtil.isNotEmpty(bdInfosResult.getData())) {
            bdInfos = bdInfosResult.getData();
        }
        log.info("根据BD的ucUserId获取BD信息，bdUserIdSet={}, bdInfos={}", bdUserIdSet, bdInfos);
        return bdInfos;
    }

    private Map<Long, Long> getDoctorIdToBdUserIdMap(List<Long> doctorIds) {
        Map<Long, Long> doctorBindingBdMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(doctorIds)) {
            doctorBindingBdMap = healthDoctorFeignClient.queryUcUserInfoId(doctorIds);
            if (CollectionUtil.isEmpty(doctorBindingBdMap)) {
                doctorBindingBdMap = new HashMap<>();
            }
        }
        log.info("根据医生ID获取BD信息，doctorIds={}, doctorBindingBdMap={}", doctorIds, doctorBindingBdMap);
        return doctorBindingBdMap;
    }

    /**
     * 从给定的 WorkOrderInfoResp 列表中提取所有非空的 doctorId，并返回一个包含这些 doctorId 的列表。
     *
     * @param WorkOrderInfos WorkOrderInfoResp 对象的列表
     * @return 包含非空 doctorId 的列表
     */
    public static List<Long> extractDoctorIds(List<WorkOrderInfoResp> WorkOrderInfos) {
        List<Long> doctorIds = WorkOrderInfos.stream()
                .map(WorkOrderInfoResp::getExtraInfo)
                .filter(extraInfo -> extraInfo != null && !extraInfo.isEmpty())
                .map(extraInfo -> JSON.parseObject(extraInfo, HealthExtraInfo.class))
                .filter(Objects::nonNull)
                .map(HealthExtraInfo::getDoctorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return CollectionUtil.isEmpty(doctorIds) ? Collections.emptyList() : doctorIds;
    }

    private DaDoctorAssistantVO getDaInfo(String daErpId, Map<String, List<DaDoctorAssistantVO>> daInfoMap) {
        List<DaDoctorAssistantVO> daInfoList = daInfoMap.get(daErpId);
        if (CollectionUtil.isEmpty(daInfoList) || daInfoList.size() > 1) {
            throw new BusinessException("健管信息异常");
        }
        return daInfoList.get(0);
    }

    private WorkOrderInfoResp getWorkOrderInfo(Long workOrderId, Map<Long, List<WorkOrderInfoResp>> workOrderMap) {
        List<WorkOrderInfoResp> workOrderInfos = workOrderMap.get(workOrderId);
        if (CollectionUtil.isEmpty(workOrderInfos) || workOrderInfos.size() > 1) {
            throw new BusinessException("工单数据异常");
        }
        return workOrderInfos.get(0);
    }

    private CheckExcellentCaseUploadVO checkCaseAndGetInfo(MultipartFile file, List<ExcellentCaseUploadDTO> cases,
                                                           List<WorkOrderInfoResp> workOrderInfoRespList,
                                                           List<DaDoctorAssistantVO> daDoctorAssistantVOList) {
        // 通过工具类去解析文件内容为对应的list对象 ExcellentCaseUploadDTO
        if (CollectionUtil.isEmpty(cases)) {
            try {
                Set<String> headers = EasyExcelUtils.readHeader(file);
                if (!headers.containsAll(ExcellentCaseUploadDTO.EXCEL_HEADER)) {
                    return CheckExcellentCaseUploadVO.checkFail("缺少字段");
                }
                cases = EasyExcelUtils.readExcel(file, ExcellentCaseUploadDTO.class);
            } catch (Exception e) {
                return CheckExcellentCaseUploadVO.checkFail(e.getMessage());
            }
            if (CollectionUtil.isEmpty(cases)) {
                return CheckExcellentCaseUploadVO.checkFail("至少上传1条数据");
            }
        }
        if (ExcellentCaseUploadDTO.EXCEL_MAX_NUM < cases.size()) {
            return CheckExcellentCaseUploadVO.checkFail("最多只能上传" + ExcellentCaseUploadDTO.EXCEL_MAX_NUM + "条数据");
        }

        // 开始校验具体内容
        if (checkParamFormat(cases)) {
            return CheckExcellentCaseUploadVO.checkFail("列表项不符合格式");
        }

        // 校验健管ID存在
        if (checkDaNotExist(cases, daDoctorAssistantVOList)) {
            return CheckExcellentCaseUploadVO.checkFail("健管ID不存在");
        }

        // 校验工单ID存在
        if (checkWorkOrderIdNotExist(cases, workOrderInfoRespList)) {
            return CheckExcellentCaseUploadVO.checkFail("工单ID不存在");
        }

        // 校验工单ID重复
        if (checkWorkOrderIdRepeat(cases)) {
            return CheckExcellentCaseUploadVO.checkFail("工单ID重复");
        }

        CheckExcellentCaseUploadVO vo = CheckExcellentCaseUploadVO.checkSuccess();
        vo.setCases(cases);
        return vo;
    }

    private boolean checkDaNotExist(List<ExcellentCaseUploadDTO> cases, List<DaDoctorAssistantVO> daDoctorAssistantVOList) {
        Set<String> daErpIds = cases.stream().map(ExcellentCaseUploadDTO::getDaErpId).collect(Collectors.toSet());

        List<DaDoctorAssistantVO> daDoctorAssistantVOS = daDoctorAssistantFeignPlus.batchSelectByErpIdList(new ArrayList<>(daErpIds));

        if (CollectionUtil.isNotEmpty(daDoctorAssistantVOS)) {
            daDoctorAssistantVOList.addAll(daDoctorAssistantVOS);
        }
        return CollectionUtil.isEmpty(daDoctorAssistantVOList) || daDoctorAssistantVOList.size() != daErpIds.size();
    }

    private boolean checkWorkOrderIdNotExist(List<ExcellentCaseUploadDTO> cases, List<WorkOrderInfoResp> workOrderInfoRespList) {
        // 查询工单信息
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        Set<Long> workOrderIds = cases.stream().map(i -> Long.valueOf(i.getWorkOrderId())).collect(Collectors.toSet());
        req.setIds(workOrderIds);
        List<WorkOrderInfoResp> workOrderInfoResps = workOrderCenterFeignPlus.queryWorkOrderList(req);
        if (CollectionUtil.isNotEmpty(workOrderInfoResps)) {
            workOrderInfoRespList.addAll(workOrderInfoResps);
        }
        return CollectionUtil.isEmpty(workOrderInfoRespList) || workOrderInfoRespList.size() != cases.size();
    }

    private boolean checkWorkOrderIdRepeat(List<ExcellentCaseUploadDTO> cases) {
        Set<Long> workOrderIds = cases.stream().map(i -> Long.valueOf(i.getWorkOrderId())).collect(Collectors.toSet());
        // 校验工单ID重复
        if (workOrderIds.size() != cases.size()) {
            log.info("工单ID重复, 表中有重复工单ID");
            return true;
        }
        int count = this.count(Wrappers.<WorkOrderExcellentCase>lambdaQuery().in(WorkOrderExcellentCase::getWorkOrderId, workOrderIds));
        if (count > 0) {
            log.info("工单ID重复, 数据库中已有该工单ID");
            return true;
        }
        return false;
    }

    private static boolean checkParamFormat(List<ExcellentCaseUploadDTO> caseDTOS) {
        for (ExcellentCaseUploadDTO caseDTO : caseDTOS) {
            if (checkExcellentCaseUploadDTO(caseDTO)) {
                return true;
            }
        }
        return false;
    }

    private static boolean checkExcellentCaseUploadDTO(ExcellentCaseUploadDTO caseDTO) {
        boolean isWorkOrderIdNotNumeric = !StrUtil.isNumeric(caseDTO.getWorkOrderId());
        boolean isDaErpIdNotNumeric = !StrUtil.isNumeric(caseDTO.getDaErpId());
        boolean isCaseBackgroundTooLong = StrUtil.isNotEmpty(caseDTO.getCaseBackground()) && caseDTO.getCaseBackground().length() > 1000;
        boolean isCaseContentTooLong = StrUtil.isNotEmpty(caseDTO.getCaseContent()) && caseDTO.getCaseContent().length() > 1000;
        boolean isCaseResultTooLong = StrUtil.isNotEmpty(caseDTO.getCaseResult()) && caseDTO.getCaseResult().length() > 1000;
        boolean isCaseValueTooLong = StrUtil.isNotEmpty(caseDTO.getCaseValue()) && caseDTO.getCaseValue().length() > 1000;

        return isWorkOrderIdNotNumeric || isDaErpIdNotNumeric || isCaseBackgroundTooLong || isCaseContentTooLong || isCaseResultTooLong || isCaseValueTooLong;
    }

}