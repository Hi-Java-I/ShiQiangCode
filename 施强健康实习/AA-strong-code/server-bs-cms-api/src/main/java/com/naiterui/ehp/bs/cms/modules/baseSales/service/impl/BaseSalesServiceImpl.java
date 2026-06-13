package com.naiterui.ehp.bs.cms.modules.baseSales.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.finance.model.enums.OrgBusinessTypeEnum;
import com.drstrong.health.finance.model.enums.OrgUserTypeEnum;
import com.drstrong.health.finance.model.enums.SalesTypeEnum;
import com.drstrong.health.finance.model.request.OrgChangeDetailRequest;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import com.drstrong.health.finance.remote.api.BaseSalesRemoteApi;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.feign.ErpFeignClientPlus;
import com.naiterui.ehp.bs.cms.common.feign.StaffFeignClientPlus;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.modules.baseSales.constants.BaseSalesConstant;
import com.naiterui.ehp.bs.cms.modules.baseSales.dto.QueryBaseSalesDTO;
import com.naiterui.ehp.bs.cms.modules.baseSales.dto.QueryEventTimeDTO;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.AdsHuihuiBaseSalesCalculationDetailDayStatEntity;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.BaseSalesCalculationDetailEntity;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.BaseSalesImportEntity;
import com.naiterui.ehp.bs.cms.modules.baseSales.enums.LockStatusEnum;
import com.naiterui.ehp.bs.cms.modules.baseSales.mapper.AdsHuihuiBaseSalesCalculationDetailDayStatMapper;
import com.naiterui.ehp.bs.cms.modules.baseSales.mapper.AdsHuihuiBaseSalesDayStatMapper;
import com.naiterui.ehp.bs.cms.modules.baseSales.mapper.BaseSalesCalculationDetailMapper;
import com.naiterui.ehp.bs.cms.modules.baseSales.mapper.BaseSalesImportMapper;
import com.naiterui.ehp.bs.cms.modules.baseSales.request.*;
import com.naiterui.ehp.bs.cms.modules.baseSales.service.BaseSalesService;
import com.naiterui.ehp.bs.cms.modules.baseSales.utils.BaseSalesCalculationUtil;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.*;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2023/2/6
 */
@Service
@Slf4j
public class BaseSalesServiceImpl extends ServiceImpl<BaseSalesImportMapper, BaseSalesImportEntity> implements BaseSalesService {

    @Resource
    private BaseSalesRemoteApi baseSalesRemoteApi;
    @Resource
    private BaseSalesImportMapper baseSalesImportMapper;
    @Resource
    private BaseSalesCalculationDetailMapper baseSalesCalculationDetailMapper;
    @Resource
    private AdsHuihuiBaseSalesDayStatMapper adsHuihuiBaseSalesDayStatMapper;
    @Resource
    private AdsHuihuiBaseSalesCalculationDetailDayStatMapper adsHuihuiBaseSalesCalculationDetailDayStatMapper;
    @Resource
    private StaffFeignClientPlus staffFeignClientPlus;
    @Resource
    private ErpFeignClientPlus erpFeignClientPlus;

    @Value("${basesales.excel.maxSize}")
    private Integer excelMaxSize;

    /**
     * 查询月份锁定状态
     *
     * @param dateStr   查询日期 YYYY-MM格式
     * @param salesType 基础销售额类型：0-个人，1-部门
     * @return
     */
    @Override
    public String queryDateLockStatus(String dateStr, Integer salesType) {
        //当年当月返回即时
        if (Boolean.TRUE.equals(DateUtils.checkIsNowMonth(dateStr))) {
            return LockStatusEnum.NOW_DATA.getName();
        } else {
            BaseSalesMonthLockStatusVO vo = adsHuihuiBaseSalesDayStatMapper.queryDateLockStatus(salesType, dateStr);
            //查询数据，有数据返回快照，没有数据返回无数据
            if (vo != null && vo.getDateNum() > 0) {
                return LockStatusEnum.HISTORY_DATA.getName();
            } else {
                return LockStatusEnum.NO_DATA.getName();
            }
        }
    }

    @Override
    public List<CheckBaseSalesVO> checkPersonalBaseSalesExcel(MultipartFile file) throws BusinessException {
        //1.文件校验
        List<PersonalBaseSalesExcelVO> list;
        try {
            list = EasyExcel.read(file.getInputStream()).head(PersonalBaseSalesExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException(BaseSalesConstant.NOT_ACCORDING_TO_TEMPLATE_EXCRPTION);
        }

        //校验excel是否符合要求
        if (list.isEmpty()) {
            throw new BusinessException(BaseSalesConstant.NO_DATA_EXCRPTION);
        } else if (list.size() > excelMaxSize) {
            throw new BusinessException(BaseSalesConstant.TOO_MANY_DATA_EXCRPTION);
        }

        Long operationUserId = UserUtils.getUser().getId();
        String excelBatchId = generateExcelBatchId(operationUserId);
        //获取导入的erp编号集合
        List<String> erpIdList = list.stream().map(PersonalBaseSalesExcelVO::getErpId).collect(Collectors.toList());
        erpIdList.removeAll(Collections.singleton(null));
        if (erpIdList.isEmpty()) {
            throw new BusinessException(BaseSalesConstant.INCORRECT_ERP_EXCRPTION);
        }
        List<StaffVo> staffList = staffFeignClientPlus.getStaffByErpIdList(erpIdList);
        List<CheckBaseSalesVO> reList = new ArrayList<>();
        List<String> alreadyCheckerpId = new ArrayList<>(erpIdList.size());
        if (CollUtil.isNotEmpty(staffList)) {
            List<String> resultErpIdList = staffList.stream().map(StaffVo::getStaffSn).collect(Collectors.toList());
            for (int i = 0; i < list.size(); i++) {
                CheckBaseSalesVO vo = new CheckBaseSalesVO();
                BeanUtils.copyProperties(list.get(i), vo);
                vo.setBaseSalesType(BaseSalesConstant.BASE_SALES_TYPE_PERSONAL);
                vo.setExcelBatchId(excelBatchId);
                vo.setOperationId(operationUserId);
                vo.setLineId(i);
                if (StringUtils.isEmpty(list.get(i).getErpId())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_ERP_ERROR);
                } else if (alreadyCheckerpId.contains(list.get(i).getErpId())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_ERP_REPEAT);
                } else if (StringUtils.isEmpty(list.get(i).getBaseSales())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_LACK_BASE_SALES);
                } else if (list.get(i).getBaseSales().length() > BaseSalesConstant.BASE_SALES_MAX_SIZE) {
                    vo.setBaseSales(list.get(i).getBaseSales().substring(list.get(i).getBaseSales().length() - BaseSalesConstant.BASE_SALES_MAX_SIZE));
                    vo.setCheckResult(BaseSalesConstant.CHECK_BASE_SALES_TOO_LONG);
                } else if (!BaseSalesCalculationUtil.isNumeric(list.get(i).getBaseSales())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_BASE_SALES_NOT_NUMBER);
                } else if (!resultErpIdList.contains(list.get(i).getErpId())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_ERP_NOT_EXIST);
                } else {
                    String erpId = list.get(i).getErpId();
                    staffList.stream().filter(m2 -> Objects.equals(erpId, m2.getStaffSn())).forEach(s -> vo.setStaffName(s.getTrueName()));
                    vo.setCheckResult(BaseSalesConstant.CHECK_SUCCESS);
                    vo.setCheckType(BaseSalesConstant.CHECK_TYPE_SUCCESS);
                    alreadyCheckerpId.add(erpId);
                }
                reList.add(vo);
            }
        } else {
            throw new BusinessException(BaseSalesConstant.INCORRECT_ERP_EXCRPTION);
        }
        baseSalesImportMapper.insertImportList(reList);
        return reList;
    }

    /**
     * 生成批次号
     * 规则：导入时间+操作人id
     *
     * @param operationUserId
     * @return
     */
    private String generateExcelBatchId(Long operationUserId) {
        return DateUtils.parseDateToString(new Date(), DateUtils.DATE_TIME_FORMAT_MIN) + operationUserId;
    }

    @Override
    public void importPersonalBaseSalesExcel(ImportBaseSalesExcelRequest request) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        List<CheckBaseSalesVO> operateList = baseSalesImportMapper.getImportList(request.getExcelBatchId());
        if (operateList.isEmpty()) {
            throw new BusinessException(BaseSalesConstant.INPORT_EXCRPTION);
        } else {
            Integer checkSuccessNum = operateList.stream().filter(item -> Objects.equals(item.getCheckType(), BaseSalesConstant.CHECK_TYPE_SUCCESS)).collect(Collectors.toList()).size();
            if (Objects.equals(checkSuccessNum, operateList.size())) {
                OrgChangeRequest orgChangeRequest = buildOrgChangeRequest(userId);
                List<OrgChangeDetailRequest> eventDataList = new ArrayList<>();
                //导入逻辑
                operateList.forEach(l -> {
                    l.setImportResultType(BaseSalesConstant.IMPORT_TYPE_SUCCESS);
                    l.setImportResult(BaseSalesConstant.IMPORT_SUCCESS);
                    l.setOperationId(userId);
                    OrgChangeDetailRequest orgChangeDetailRequest = new OrgChangeDetailRequest();
                    orgChangeDetailRequest.setUserId(l.getErpId());
                    orgChangeDetailRequest.setUserType(OrgUserTypeEnum.STAFF_SN.getValue());
                    orgChangeDetailRequest.setSalesType(SalesTypeEnum.INDIVIDUAL_BASIC_SALES.getValue());
                    orgChangeDetailRequest.setImportMonth(DateUtils.parseMonthStrToDate(request.getDate()));
                    orgChangeDetailRequest.setDeptId(BaseSalesConstant.DEFAULT_DEPT_ID);
                    orgChangeDetailRequest.setBaseSalesNumber(buildBaseSalesNumber(l.getBaseSales()));
                    eventDataList.add(orgChangeDetailRequest);
                });
                orgChangeRequest.setEventDataList(eventDataList);
                com.drstrong.health.common.model.Result<Void> result = baseSalesRemoteApi.preProcess(orgChangeRequest);
                if (Objects.equals(result.getCode(), "0")) {
                    baseSalesImportMapper.updateImportResult(operateList);
                } else {
                    throw new BusinessException(BaseSalesConstant.INPORT_EXCRPTION);
                }
            } else {
                throw new BusinessException(BaseSalesConstant.PART_DATA_CHECK_EXCRPTION);
            }
        }
    }

    @Override
    public PageResult<BaseSalesVO> queryPersonalBaseSales(QueryPersonalBaseSalesRequest request) {
        List<String> erpIdList = new ArrayList<>();
        if (StringUtils.isNotEmpty(request.getErpId()) || StringUtils.isNotEmpty(request.getStaffName())) {
            erpIdList = staffFeignClientPlus.baseSalesQueryStaffInfoByErpIdOrName(request.getErpId(), request.getStaffName());
            if (CollUtil.isEmpty(erpIdList)) {
                return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
            }
        }

        Map<String, String> dateMap = DateUtils.getMonthDate(request.getQueryDate());
        QueryBaseSalesDTO queryBaseSalesDto = buildQueryBaseSalesDto(BaseSalesConstant.BASE_SALES_TYPE_PERSONAL, dateMap, erpIdList);
        Page<BaseSalesVO> page = adsHuihuiBaseSalesDayStatMapper.selectPersonalBaseSalesPage(new Page<>(request.getPageNo(), request.getPageSize()), queryBaseSalesDto);

        List<BaseSalesVO> salesList = page.getRecords();
        if (salesList.isEmpty()) {
            return new PageResult<>(salesList, (int) page.getTotal(), request.getPageSize(), request.getPageNo());
        }
        erpIdList = salesList.stream().map(BaseSalesVO::getErpId).collect(Collectors.toList());

        QueryEventTimeDTO queryEventTimeDto = buildQueryEventTimeDto(BaseSalesConstant.BASE_SALES_TYPE_PERSONAL, erpIdList, null, dateMap);
        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> eventTimeList = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectPersonalEventTime(queryEventTimeDto);

        //调用ERP接口查询账号展示信息
        List<StaffVo> staffList = staffFeignClientPlus.getStaffByErpIdList(erpIdList);
        if (CollUtil.isNotEmpty(staffList)) {
            salesList = salesList.stream().map(m -> {
                m.setBaseSales(BaseSalesCalculationUtil.salesDeal(m.getBaseSales()));
                staffList.stream().filter(m2 -> Objects.equals(m.getErpId(), m2.getStaffSn())).forEach(s -> {
                    m.setStaffName(s.getTrueName());
                    m.setDeptName(s.getDptName());
                    m.setJobName(s.getJobName());
                    m.setState(getStateStrByStuffState(s.getStuffState()));
                });
                eventTimeList.stream().filter(m3 -> Objects.equals(m.getErpId(), m3.getUserId())).forEach(s -> m.setChangeDate(DateUtils.parseDateToString(s.getEventTime(), DateUtils.DATE_TIME_FORMAT)));
                return m;
            }).collect(Collectors.toList());
        }
        return new PageResult<>(salesList, (int) page.getTotal(), request.getPageSize(), request.getPageNo());
    }

    /**
     * 构建QueryEventTimeDto
     *
     * @param salesType
     * @param erpIdList
     * @param deptIdList
     * @param dateMap
     * @return
     */
    private QueryEventTimeDTO buildQueryEventTimeDto(Integer salesType,
                                                     List<String> erpIdList,
                                                     List<Long> deptIdList,
                                                     Map<String, String> dateMap) {
        QueryEventTimeDTO queryEventTimeDto = new QueryEventTimeDTO();
        queryEventTimeDto.setErpIdList(erpIdList);
        queryEventTimeDto.setDeptIdList(deptIdList);
        queryEventTimeDto.setSalesType(salesType);
        queryEventTimeDto.setStartDate(dateMap.get(DateUtils.START_DATE));
        queryEventTimeDto.setEndDate(dateMap.get(DateUtils.END_DATE));
        return queryEventTimeDto;
    }

    /**
     * 构建QueryBaseSalesDto
     *
     * @param salesType
     * @param dateMap
     * @param erpIdList
     * @return
     */
    private QueryBaseSalesDTO buildQueryBaseSalesDto(Integer salesType, Map<String, String> dateMap, List<String> erpIdList) {
        QueryBaseSalesDTO queryBaseSalesDto = new QueryBaseSalesDTO();
        queryBaseSalesDto.setSalesType(salesType);
        queryBaseSalesDto.setStartDate(dateMap.get(DateUtils.START_DATE));
        queryBaseSalesDto.setEndDate(dateMap.get(DateUtils.END_DATE));
        queryBaseSalesDto.setErpIdList(erpIdList);
        return queryBaseSalesDto;
    }

    /**
     * 在职状态转换
     *
     * @param stuffState
     * @return
     */
    private String getStateStrByStuffState(Integer stuffState) {
        String stateStr;
        //1:实习生,2:带训期,3:试用期,4:已转正,7:兼职,10:外包,98:拟离职,99:离职
        switch (stuffState) {
            case 1:
                stateStr = "实习生";
                break;
            case 2:
                stateStr = "带训期";
                break;
            case 3:
                stateStr = "试用期";
                break;
            case 4:
                stateStr = "已转正";
                break;
            case 7:
                stateStr = "兼职";
                break;
            case 10:
                stateStr = "外包";
                break;
            case 98:
                stateStr = "拟离职";
                break;
            case 99:
                stateStr = "离职";
                break;
            default:
                stateStr = "无数据";
                break;
        }
        return stateStr;
    }

    @Override
    public PageResult<ChangeRecordVO> queryPersonalBaseSalesChangeRecord(QueryPersonalBaseSalesChangeRecordRequest request) {
        Map<String, String> dateMap = DateUtils.getMonthDate(request.getQueryDate());
        QueryEventTimeDTO queryEventTimeDto = buildQueryEventTimeDto(BaseSalesConstant.BASE_SALES_TYPE_PERSONAL, Collections.singletonList(request.getErpId()), null, dateMap);

        Page<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> page = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectPersonalDetailPage(new Page<>(request.getPageNo(), request.getPageSize()), queryEventTimeDto);
        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> salesList = page.getRecords();
        if (salesList.isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
        }

        List<Long> detailIdList = salesList.stream().map(AdsHuihuiBaseSalesCalculationDetailDayStatEntity::getDetailId).collect(Collectors.toList());

        QueryWrapper<BaseSalesCalculationDetailEntity> entityWrapper = buildBaseSalesCalculationDetailEntityQueryWrapper(detailIdList);
        List<BaseSalesCalculationDetailEntity> calculationDetailList = baseSalesCalculationDetailMapper.selectList(entityWrapper);

        List<ChangeRecordVO> list = getChangeRecordVoList(salesList, calculationDetailList);
        list = list.stream().sorted(Comparator.comparing(ChangeRecordVO::getChangeDate).reversed()).collect(Collectors.toList());
        return new PageResult<>(list, (int) page.getTotal(), request.getPageSize(), request.getPageNo());
    }

    /**
     * 根据salesList和calculationDetailList整合返回
     *
     * @param salesList
     * @param calculationDetailList
     * @return
     */
    private List<ChangeRecordVO> getChangeRecordVoList(List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> salesList, List<BaseSalesCalculationDetailEntity> calculationDetailList) {
        List<ChangeRecordVO> list = new ArrayList<>(calculationDetailList.size());
        calculationDetailList.forEach(l -> {
            ChangeRecordVO vo = new ChangeRecordVO();
            vo.setChangeDate(DateUtils.parseDateToString(l.getEventTime(), DateUtils.DATE_TIME_FORMAT));
            vo.setChangeCause(l.getChangeCause());
            vo.setChangeOperator(l.getCreatedBy());
            vo.setChangeType(OrgBusinessTypeEnum.getDescriptionByValue(l.getBusinessType()));
            AdsHuihuiBaseSalesCalculationDetailDayStatEntity salesEntity = salesList.stream().filter(entity -> Objects.equals(entity.getDetailId(), l.getId())).collect(Collectors.toList()).get(0);
            vo.setChangeDetail(buildChangeDetail(l.getOperator(), salesEntity.getModifySales()));
            list.add(vo);
        });
        return list;
    }

    /**
     * 构建BaseSalesCalculationDetailEntityQueryWrapper
     *
     * @param detailIdList
     * @return
     */
    private QueryWrapper<BaseSalesCalculationDetailEntity> buildBaseSalesCalculationDetailEntityQueryWrapper(List<Long> detailIdList) {
        QueryWrapper<BaseSalesCalculationDetailEntity> entityWrapper = new QueryWrapper<>();
        entityWrapper.in("id", detailIdList);
        entityWrapper.eq("del_flag", BaseSalesConstant.NOT_DEL_FLAG);
        entityWrapper.orderByDesc("created_at");
        return entityWrapper;
    }

    /**
     * 构建变更详情
     *
     * @param operator
     * @param modifySales
     * @return
     */
    private String buildChangeDetail(Integer operator, BigDecimal modifySales) {
        String result = "";
        BigDecimal modifySalesNum = BaseSalesCalculationUtil.salesDeal(modifySales);
        //0 不处理 1 加 2 减 3 覆盖
        switch (operator) {
            case 0:
                result = String.format(BaseSalesConstant.CHANGE_DETAIL, BaseSalesConstant.NOT_DEAL, "");
                break;
            case 1:
                result = String.format(BaseSalesConstant.CHANGE_DETAIL, BaseSalesConstant.ADD, modifySalesNum);
                break;
            case 2:
                result = String.format(BaseSalesConstant.CHANGE_DETAIL, BaseSalesConstant.REDUCE, modifySalesNum);
                break;
            case 3:
                result = String.format(BaseSalesConstant.CHANGE_DETAIL, BaseSalesConstant.COVER, modifySalesNum);
                break;
        }
        return result;
    }

    @Override
    public void exportPersonalBaseSales(ExportPersonalBaseSalesRequest exportRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<String> erpIdList = new ArrayList<>();
        if (StringUtils.isNotEmpty(exportRequest.getErpId()) || StringUtils.isNotEmpty(exportRequest.getStaffName())) {
            erpIdList = staffFeignClientPlus.baseSalesQueryStaffInfoByErpIdOrName(exportRequest.getErpId(), exportRequest.getStaffName());
            if (CollUtil.isEmpty(erpIdList)) {
                return ;
            }
        }

        Map<String, String> dateMap = DateUtils.getMonthDate(exportRequest.getQueryDate());
        QueryBaseSalesDTO queryBaseSalesDto = buildQueryBaseSalesDto(BaseSalesConstant.BASE_SALES_TYPE_PERSONAL, dateMap, erpIdList);
        List<BaseSalesVO> salesList = adsHuihuiBaseSalesDayStatMapper.selectPersonalBaseSalesList(queryBaseSalesDto);

        if (salesList.isEmpty()) {
            return;
        }
        erpIdList = salesList.stream().map(BaseSalesVO::getErpId).collect(Collectors.toList());
        QueryEventTimeDTO queryEventTimeDto = buildQueryEventTimeDto(BaseSalesConstant.BASE_SALES_TYPE_PERSONAL, erpIdList, null, dateMap);
        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> eventTimeList = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectPersonalEventTime(queryEventTimeDto);

        //调用ERP接口查询账号展示信息
        List<StaffVo> staffList = staffFeignClientPlus.getStaffByErpIdList(erpIdList);
        if (CollUtil.isNotEmpty(staffList)) {
            salesList = salesList.stream().map(m -> {
                m.setBaseSales(BaseSalesCalculationUtil.salesDeal(m.getBaseSales()));
                staffList.stream().filter(m2 -> Objects.equals(m.getErpId(), m2.getStaffSn())).forEach(s -> {
                    m.setStaffName(s.getTrueName());
                    m.setDeptName(s.getDptName());
                    m.setJobName(s.getJobName());
                    m.setState(getStateStrByStuffState(s.getStuffState()));
                });
                eventTimeList.stream().filter(m3 -> Objects.equals(m.getErpId(), m3.getUserId())).forEach(s -> m.setChangeDate(DateUtils.parseDateToString(s.getEventTime(), DateUtils.DATE_TIME_FORMAT)));
                return m;
            }).collect(Collectors.toList());
        }

        List<ExportPersonalBaseSalesVO> exportVo = buildPersonalBaseSalesExport(salesList);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("个人基础销售额", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ExportPersonalBaseSalesVO.class).sheet("个人基础销售额").doWrite(exportVo);
    }

    /**
     * 构建导出信息
     *
     * @param voList
     * @return
     */
    private List<ExportPersonalBaseSalesVO> buildPersonalBaseSalesExport(List<BaseSalesVO> voList) {
        List<ExportPersonalBaseSalesVO> list = new ArrayList<>(voList.size());
        voList.forEach(l -> {
            ExportPersonalBaseSalesVO vo = BeanUtil.toBean(l, ExportPersonalBaseSalesVO.class);
            list.add(vo);
        });
        return list;
    }

    @Override
    public void exportPersonalBaseSalesChangeRecord(ExportPersonalBaseSalesChangeRecordRequest queryRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        Map<String, String> dateMap = DateUtils.getMonthDate(queryRequest.getQueryDate());
        QueryEventTimeDTO queryEventTimeDto = buildQueryEventTimeDto(BaseSalesConstant.BASE_SALES_TYPE_PERSONAL, Collections.singletonList(queryRequest.getErpId()), null, dateMap);

        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> salesList = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectPersonalDetailList(queryEventTimeDto);
        if (salesList.isEmpty()) {
            return;
        }

        List<Long> detailIdList = salesList.stream().map(AdsHuihuiBaseSalesCalculationDetailDayStatEntity::getDetailId).collect(Collectors.toList());

        QueryWrapper<BaseSalesCalculationDetailEntity> entityWrapper = buildBaseSalesCalculationDetailEntityQueryWrapper(detailIdList);
        List<BaseSalesCalculationDetailEntity> calculationDetailList = baseSalesCalculationDetailMapper.selectList(entityWrapper);

        List<ChangeRecordVO> voList = getChangeRecordVoList(salesList, calculationDetailList);
        List<ExportPersonalBaseSalesChangeRecordVO> exportVo = buildPersonalBaseSalesChangeRecordExport(voList);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("个人基础销售额变更记录", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ExportPersonalBaseSalesChangeRecordVO.class).sheet("个人基础销售额变更记录").doWrite(exportVo);
    }

    /**
     * 构建导出信息
     *
     * @param voList
     * @return
     */
    private List<ExportPersonalBaseSalesChangeRecordVO> buildPersonalBaseSalesChangeRecordExport(List<ChangeRecordVO> voList) {
        List<ExportPersonalBaseSalesChangeRecordVO> list = new ArrayList<>(voList.size());
        voList.forEach(l -> {
            ExportPersonalBaseSalesChangeRecordVO vo = BeanUtil.toBean(l, ExportPersonalBaseSalesChangeRecordVO.class);
            list.add(vo);
        });
        return list;
    }

    @Override
    public List<CheckBaseSalesVO> checkLeaderBaseSalesExcel(MultipartFile file) throws BusinessException {
        //1.文件校验
        List<LeaderBaseSalesExcelVO> list;
        try {
            list = EasyExcel.read(file.getInputStream()).head(LeaderBaseSalesExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException(BaseSalesConstant.NOT_ACCORDING_TO_TEMPLATE_EXCRPTION);
        }

        if (list.isEmpty()) {
            throw new BusinessException(BaseSalesConstant.NO_DATA_EXCRPTION);
        } else if (list.size() > excelMaxSize) {
            throw new BusinessException(BaseSalesConstant.TOO_MANY_DATA_EXCRPTION);
        }

        Long operationUserId = UserUtils.getUser().getId();
        String excelBatchId = generateExcelBatchId(operationUserId);
        //获取excel的erpId集合
        List<String> erpIdList = list.stream().map(LeaderBaseSalesExcelVO::getErpId).collect(Collectors.toList());
        erpIdList.removeAll(Collections.singleton(null));
        if (erpIdList.isEmpty()) {
            throw new BusinessException(BaseSalesConstant.INCORRECT_ERP_EXCRPTION);
        }
        List<StaffVo> staffList = staffFeignClientPlus.getStaffByErpIdList(erpIdList);

        //获取excel的部门编号集合
        List<String> deptCodeList = list.stream().map(LeaderBaseSalesExcelVO::getDeptCode).collect(Collectors.toList());

        List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptCode(deptCodeList);

        List<CheckBaseSalesVO> reList = new ArrayList<>();
        if (CollUtil.isNotEmpty(staffList)) {
            List<String> resultErpIdList = staffList.stream().map(StaffVo::getStaffSn).collect(Collectors.toList());
            List<String> resultDeptCodeList = deptList.stream().map(DeptVO::getDptCode).collect(Collectors.toList());
            List<String> alreadyCheckErpDeptId = new ArrayList<>(erpIdList.size());
            for (int i = 0; i < list.size(); i++) {
                CheckBaseSalesVO vo = new CheckBaseSalesVO();
                BeanUtils.copyProperties(list.get(i), vo);
                vo.setBaseSalesType(BaseSalesConstant.BASE_SALES_TYPE_DEPT);
                vo.setExcelBatchId(excelBatchId);
                vo.setOperationId(operationUserId);
                vo.setLineId(i);
                if (StringUtils.isEmpty(list.get(i).getErpId())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_ERP_ERROR);
                } else if (StringUtils.isEmpty(list.get(i).getBaseSales())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_LACK_BASE_SALES);
                } else if (list.get(i).getBaseSales().length() > BaseSalesConstant.BASE_SALES_MAX_SIZE) {
                    vo.setBaseSales(list.get(i).getBaseSales().substring(list.get(i).getBaseSales().length() - BaseSalesConstant.BASE_SALES_MAX_SIZE));
                    vo.setCheckResult(BaseSalesConstant.CHECK_BASE_SALES_TOO_LONG);
                } else if (!BaseSalesCalculationUtil.isNumeric(list.get(i).getBaseSales())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_BASE_SALES_NOT_NUMBER);
                } else if (!resultErpIdList.contains(list.get(i).getErpId())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_ERP_NOT_EXIST);
                } else if (!BaseSalesCalculationUtil.isDeptCode(list.get(i).getDeptCode())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_DEPT_ERROR);
                } else if (!resultDeptCodeList.contains(list.get(i).getDeptCode())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_DEPT_NOT_EXIST);
                } else if (alreadyCheckErpDeptId.contains(list.get(i).getErpId() + list.get(i).getDeptCode())) {
                    vo.setCheckResult(BaseSalesConstant.CHECK_ERP_DEPT_REPEAT);
                } else {
                    String erpId = list.get(i).getErpId();
                    String deptCode = list.get(i).getDeptCode();
                    staffList.stream().filter(m2 -> Objects.equals(erpId, m2.getStaffSn())).forEach(s -> vo.setStaffName(s.getTrueName()));
                    deptList.stream().filter(m2 -> Objects.equals(deptCode, m2.getDptCode())).forEach(s -> {
                        vo.setDeptCode(s.getDptCode());
                        vo.setDeptName(s.getDptName());
                    });
                    vo.setCheckResult(BaseSalesConstant.CHECK_SUCCESS);
                    vo.setCheckType(BaseSalesConstant.CHECK_TYPE_SUCCESS);
                    alreadyCheckErpDeptId.add(erpId + deptCode);
                }
                reList.add(vo);
            }
        } else {
            throw new BusinessException(BaseSalesConstant.INCORRECT_ERP_EXCRPTION);
        }
        baseSalesImportMapper.insertImportList(reList);
        return reList;
    }

    @Override
    public void importLeaderBaseSalesExcel(ImportBaseSalesExcelRequest request) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        List<CheckBaseSalesVO> operateList = baseSalesImportMapper.getImportList(request.getExcelBatchId());
        if (operateList.isEmpty()) {
            throw new BusinessException(BaseSalesConstant.INPORT_EXCRPTION);
        } else {
            Integer checkSuccessNum = operateList.stream().filter(item -> Objects.equals(item.getCheckType(), BaseSalesConstant.CHECK_TYPE_SUCCESS)).collect(Collectors.toList()).size();
            if (Objects.equals(checkSuccessNum, operateList.size())) {
                List<String> deptCodeList = operateList.stream().map(CheckBaseSalesVO::getDeptCode).collect(Collectors.toList());
                List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptCode(deptCodeList);
                OrgChangeRequest orgChangeRequest = buildOrgChangeRequest(userId);
                List<OrgChangeDetailRequest> eventDataList = new ArrayList<>();
                //导入逻辑
                operateList.forEach(l -> {
                    l.setImportResultType(BaseSalesConstant.IMPORT_TYPE_SUCCESS);
                    l.setImportResult(BaseSalesConstant.IMPORT_SUCCESS);
                    l.setOperationId(userId);
                    OrgChangeDetailRequest orgChangeDetailRequest = new OrgChangeDetailRequest();
                    orgChangeDetailRequest.setUserId(l.getErpId());
                    orgChangeDetailRequest.setUserType(OrgUserTypeEnum.DEPARTMENT.getValue());
                    orgChangeDetailRequest.setSalesType(SalesTypeEnum.DEPARTMENT_BASE_SALES.getValue());
                    orgChangeDetailRequest.setImportMonth(DateUtils.parseMonthStrToDate(request.getDate()));
                    orgChangeDetailRequest.setDeptId(deptList.stream().filter(entity -> Objects.equals(entity.getDptCode(), l.getDeptCode())).collect(Collectors.toList()).get(0).getId().intValue());
                    orgChangeDetailRequest.setBaseSalesNumber(buildBaseSalesNumber(l.getBaseSales()));
                    eventDataList.add(orgChangeDetailRequest);
                });
                orgChangeRequest.setEventDataList(eventDataList);
                com.drstrong.health.common.model.Result<Void> result = baseSalesRemoteApi.preProcess(orgChangeRequest);
                if (Objects.equals(result.getCode(), "0")) {
                    baseSalesImportMapper.updateImportResult(operateList);
                } else {
                    throw new BusinessException(BaseSalesConstant.INPORT_EXCRPTION);
                }
            } else {
                throw new BusinessException(BaseSalesConstant.PART_DATA_CHECK_EXCRPTION);
            }
        }
    }

    /**
     * 单位转换为分
     *
     * @param baseSales
     * @return
     */
    private BigDecimal buildBaseSalesNumber(String baseSales) {
        return new BigDecimal(baseSales).multiply(BaseSalesConstant.MULTIPLY_NUM);
    }

    /**
     * 构建OrgChangeRequest
     *
     * @param userId
     * @return
     */
    private OrgChangeRequest buildOrgChangeRequest(Long userId) {
        OrgChangeRequest orgChangeRequest = new OrgChangeRequest();
        orgChangeRequest.setBusinessId(UUID.randomUUID().toString());
        orgChangeRequest.setEventCode(OrgBusinessTypeEnum.IMPORT.getValue());
        orgChangeRequest.setBusinessType(OrgBusinessTypeEnum.IMPORT.getValue());
        orgChangeRequest.setEventTime(new Date());
        orgChangeRequest.setOperatorUser(BaseSalesCalculationUtil.buildOperatorUser(userId));
        return orgChangeRequest;
    }

    @Override
    public PageResult<BaseSalesVO> queryLeaderBaseSales(QueryLeaderBaseSalesRequest request) {
        List<Long> deptIdList = new ArrayList<>();
        if (StringUtils.isNotEmpty(request.getDeptCode())) {
            List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptCode(Collections.singletonList(request.getDeptCode()));
            if (CollUtil.isNotEmpty(deptList)) {
                deptIdList = deptList.stream().map(DeptVO::getId).collect(Collectors.toList());
            } else {
                return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
            }
        }

        if (StringUtils.isNotEmpty(request.getDeptName())) {
            List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptName(request.getDeptName());
            if (CollUtil.isNotEmpty(deptList)) {
                deptIdList = deptList.stream().map(DeptVO::getId).collect(Collectors.toList());
            } else {
                return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
            }
        }

        List<String> erpIdList = new ArrayList<>();
        if (StringUtils.isNotEmpty(request.getErpId()) || StringUtils.isNotEmpty(request.getStaffName())) {
            erpIdList = staffFeignClientPlus.baseSalesQueryStaffInfoByErpIdOrName(request.getErpId(), request.getStaffName());
            if (CollUtil.isEmpty(erpIdList)) {
                return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
            }
        }

        Map<String, String> dateMap = DateUtils.getMonthDate(request.getQueryDate());
        QueryBaseSalesDTO queryBaseSalesDto = buildQueryBaseSalesDto(BaseSalesConstant.BASE_SALES_TYPE_DEPT, dateMap, erpIdList);
        queryBaseSalesDto.setDeptIdList(deptIdList);
        Page<BaseSalesVO> page = adsHuihuiBaseSalesDayStatMapper.selectLeaderBaseSalesPage(new Page<>(request.getPageNo(), request.getPageSize()), queryBaseSalesDto);

        List<BaseSalesVO> salesList = page.getRecords();
        if (salesList.isEmpty()) {
            return new PageResult<>(salesList, (int) page.getTotal(), request.getPageSize(), request.getPageNo());
        }
        erpIdList = salesList.stream().map(BaseSalesVO::getErpId).collect(Collectors.toList());
        deptIdList = salesList.stream().map(BaseSalesVO::getDeptId).collect(Collectors.toList());

        QueryEventTimeDTO queryEventTimeDto = buildQueryEventTimeDto(BaseSalesConstant.BASE_SALES_TYPE_DEPT, erpIdList, deptIdList, dateMap);
        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> eventTimeList = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectLeaderEventTime(queryEventTimeDto);

        List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptId(deptIdList);

        //调用ERP接口查询账号展示信息
        List<StaffVo> staffList = staffFeignClientPlus.getStaffByErpIdList(erpIdList);
        if (CollUtil.isNotEmpty(staffList)) {
            salesList = salesList.stream().map(m -> {
                m.setBaseSales(BaseSalesCalculationUtil.salesDeal(m.getBaseSales()));
                staffList.stream().filter(m2 -> Objects.equals(m.getErpId(), m2.getStaffSn())).forEach(s -> {
                    m.setStaffName(s.getTrueName());
                    m.setState(getStateStrByStuffState(s.getStuffState()));
                });
                eventTimeList.stream().filter(m3 -> Objects.equals(m.getErpId(), m3.getUserId())).forEach(s -> m.setChangeDate(DateUtils.parseDateToString(s.getEventTime(), DateUtils.DATE_TIME_FORMAT)));
                deptList.stream().filter(m4 -> Objects.equals(m.getDeptId(), m4.getId())).forEach(s -> {
                    m.setDeptCode(s.getDptCode());
                    m.setDeptName(s.getDptName());
                });
                return m;
            }).collect(Collectors.toList());
        }
        return new PageResult<>(salesList, (int) page.getTotal(), request.getPageSize(), request.getPageNo());
    }

    @Override
    public PageResult<ChangeRecordVO> queryLeaderBaseSalesChangeRecord(QueryLeaderBaseSalesChangeRecordRequest request) {
        QueryEventTimeDTO queryEventTimeDto = new QueryEventTimeDTO();
        if (StringUtils.isNotEmpty(request.getDeptCode())) {
            List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptCode(Collections.singletonList(request.getDeptCode()));
            if (CollUtil.isNotEmpty(deptList)) {
                queryEventTimeDto.setDeptIdList(Collections.singletonList(deptList.get(0).getId()));
            } else {
                return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
            }
        }

        queryEventTimeDto.setErpIdList(Collections.singletonList(request.getErpId()));
        queryEventTimeDto.setSalesType(BaseSalesConstant.BASE_SALES_TYPE_DEPT);
        Map<String, String> dateMap = DateUtils.getMonthDate(request.getQueryDate());
        queryEventTimeDto.setStartDate(dateMap.get(DateUtils.START_DATE));
        queryEventTimeDto.setEndDate(dateMap.get(DateUtils.END_DATE));

        Page<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> page = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectLeaderDetailPage(new Page<>(request.getPageNo(), request.getPageSize()), queryEventTimeDto);
        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> salesList = page.getRecords();
        if (salesList.isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
        }

        List<Long> detailIdList = salesList.stream().map(AdsHuihuiBaseSalesCalculationDetailDayStatEntity::getDetailId).collect(Collectors.toList());

        QueryWrapper<BaseSalesCalculationDetailEntity> entityWrapper = buildBaseSalesCalculationDetailEntityQueryWrapper(detailIdList);
        List<BaseSalesCalculationDetailEntity> calculationDetailList = baseSalesCalculationDetailMapper.selectList(entityWrapper);

        List<ChangeRecordVO> list = getChangeRecordVoList(salesList, calculationDetailList);
        list = list.stream().sorted(Comparator.comparing(ChangeRecordVO::getChangeDate).reversed()).collect(Collectors.toList());
        return new PageResult<>(list, (int) page.getTotal(), request.getPageSize(), request.getPageNo());
    }

    @Override
    public void exportLeaderBaseSales(ExportLeaderBaseSalesRequest exportRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Long> deptIdList = new ArrayList<>();
        if (StringUtils.isNotEmpty(exportRequest.getDeptCode())) {
            List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptCode(Collections.singletonList(exportRequest.getDeptCode()));
            if (CollUtil.isNotEmpty(deptList)) {
                deptIdList = deptList.stream().map(DeptVO::getId).collect(Collectors.toList());
            } else {
                return;
            }
        }

        if (StringUtils.isNotEmpty(exportRequest.getDeptName())) {
            List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptName(exportRequest.getDeptName());
            if (CollUtil.isNotEmpty(deptList)) {
                deptIdList = deptList.stream().map(DeptVO::getId).collect(Collectors.toList());
            } else {
                return;
            }
        }

        List<String> erpIdList = new ArrayList<>();
        if (StringUtils.isNotEmpty(exportRequest.getErpId()) || StringUtils.isNotEmpty(exportRequest.getStaffName())) {
            erpIdList = staffFeignClientPlus.baseSalesQueryStaffInfoByErpIdOrName(exportRequest.getErpId(), exportRequest.getStaffName());
            if (CollUtil.isEmpty(erpIdList)) {
                return ;
            }
        }

        Map<String, String> dateMap = DateUtils.getMonthDate(exportRequest.getQueryDate());
        QueryBaseSalesDTO queryBaseSalesDto = buildQueryBaseSalesDto(BaseSalesConstant.BASE_SALES_TYPE_DEPT, dateMap, erpIdList);
        queryBaseSalesDto.setDeptIdList(deptIdList);
        List<BaseSalesVO> salesList = adsHuihuiBaseSalesDayStatMapper.selectLeaderBaseSalesList(queryBaseSalesDto);

        if (salesList.isEmpty()) {
            return;
        }
        erpIdList = salesList.stream().map(BaseSalesVO::getErpId).collect(Collectors.toList());
        deptIdList = salesList.stream().map(BaseSalesVO::getDeptId).collect(Collectors.toList());

        QueryEventTimeDTO queryEventTimeDto = buildQueryEventTimeDto(BaseSalesConstant.BASE_SALES_TYPE_DEPT, erpIdList, deptIdList, dateMap);
        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> eventTimeList = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectLeaderEventTime(queryEventTimeDto);

        List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptId(deptIdList);

        //调用ERP接口查询账号展示信息
        List<StaffVo> staffList = staffFeignClientPlus.getStaffByErpIdList(erpIdList);
        if (CollUtil.isNotEmpty(staffList)) {
            salesList = salesList.stream().map(m -> {
                m.setBaseSales(BaseSalesCalculationUtil.salesDeal(m.getBaseSales()));
                staffList.stream().filter(m2 -> Objects.equals(m.getErpId(), m2.getStaffSn())).forEach(s -> {
                    m.setStaffName(s.getTrueName());
                    m.setState(getStateStrByStuffState(s.getStuffState()));
                });
                eventTimeList.stream().filter(m3 -> Objects.equals(m.getErpId(), m3.getUserId())).forEach(s -> m.setChangeDate(DateUtils.parseDateToString(s.getEventTime(), DateUtils.DATE_TIME_FORMAT)));
                deptList.stream().filter(m4 -> Objects.equals(m.getDeptId(), m4.getId())).forEach(s -> {
                    m.setDeptCode(s.getDptCode());
                    m.setDeptName(s.getDptName());
                });
                return m;
            }).collect(Collectors.toList());
        }

        List<ExportLeaderBaseSalesVO> exportVo = buildLeaderBaseSalesExport(salesList);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("部门负责人基础销售额", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ExportLeaderBaseSalesVO.class).sheet("部门负责人基础销售额").doWrite(exportVo);
    }

    /**
     * 构建导出信息
     *
     * @param voList
     * @return
     */
    private List<ExportLeaderBaseSalesVO> buildLeaderBaseSalesExport(List<BaseSalesVO> voList) {
        List<ExportLeaderBaseSalesVO> list = new ArrayList<>(voList.size());
        voList.forEach(l -> {
            ExportLeaderBaseSalesVO vo = BeanUtil.toBean(l, ExportLeaderBaseSalesVO.class);
            list.add(vo);
        });
        return list;
    }

    @Override
    public void exportLeaderBaseSalesChangeRecord(ExportLeaderBaseSalesChangeRecordRequest queryRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        QueryEventTimeDTO queryEventTimeDto = new QueryEventTimeDTO();
        if (StringUtils.isNotEmpty(queryRequest.getDeptCode())) {
            List<DeptVO> deptList = erpFeignClientPlus.getDeptInfoByDeptCode(Collections.singletonList(queryRequest.getDeptCode()));
            if (CollUtil.isNotEmpty(deptList)) {
                queryEventTimeDto.setDeptIdList(Collections.singletonList(deptList.get(0).getId()));
            } else {
                return;
            }
        }
        queryEventTimeDto.setErpIdList(Collections.singletonList(queryRequest.getErpId()));
        queryEventTimeDto.setSalesType(BaseSalesConstant.BASE_SALES_TYPE_DEPT);
        Map<String, String> dateMap = DateUtils.getMonthDate(queryRequest.getQueryDate());
        queryEventTimeDto.setStartDate(dateMap.get(DateUtils.START_DATE));
        queryEventTimeDto.setEndDate(dateMap.get(DateUtils.END_DATE));

        List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> salesList = adsHuihuiBaseSalesCalculationDetailDayStatMapper.selectLeaderDetailList(queryEventTimeDto);
        if (salesList.isEmpty()) {
            return;
        }

        List<Long> detailIdList = salesList.stream().map(AdsHuihuiBaseSalesCalculationDetailDayStatEntity::getDetailId).collect(Collectors.toList());

        QueryWrapper<BaseSalesCalculationDetailEntity> entityWrapper = buildBaseSalesCalculationDetailEntityQueryWrapper(detailIdList);
        List<BaseSalesCalculationDetailEntity> calculationDetailList = baseSalesCalculationDetailMapper.selectList(entityWrapper);

        List<ChangeRecordVO> voList = getChangeRecordVoList(salesList, calculationDetailList);
        List<ExportLeaderBaseSalesChangeRecordVO> exportVo = buildLeaderBaseSalesChangeRecordExport(voList);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("部门负责人基础销售额变更记录", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ExportLeaderBaseSalesChangeRecordVO.class).sheet("部门负责人基础销售额变更记录").doWrite(exportVo);
    }

    /**
     * 构建导出信息
     *
     * @param voList
     * @return
     */
    private List<ExportLeaderBaseSalesChangeRecordVO> buildLeaderBaseSalesChangeRecordExport(List<ChangeRecordVO> voList) {
        List<ExportLeaderBaseSalesChangeRecordVO> list = new ArrayList<>(voList.size());
        voList.forEach(l -> {
            ExportLeaderBaseSalesChangeRecordVO vo = BeanUtil.toBean(l, ExportLeaderBaseSalesChangeRecordVO.class);
            list.add(vo);
        });
        return list;
    }

}
