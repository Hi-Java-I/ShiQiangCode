package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.naiterui.ehp.bs.cms.common.constants.OperationPrescriptionTypeEnum;
import com.naiterui.ehp.bs.cms.common.enums.OperateTypeEnum;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.prescription.service.IPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionOperationLog;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.PrescriptionOperationLogMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.request.OperationLogListRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionOperationLogService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.OperationLogListVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionOperationLogDetailVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PrescriptionOperationLogServiceImpl extends ServiceImpl<PrescriptionOperationLogMapper, PrescriptionOperationLog> implements IPrescriptionOperationLogService {

    @Lazy
    @Resource
    private IPrescriptionRecomService prescriptionRecomService;

    @Lazy
    @Resource
    private IPrescriptionService prescriptionService;

    @Override
    public PageVO<OperationLogListVO> operationLogList(OperationLogListRequest operationLogListRequest) {

        Page<PrescriptionOperationLog> page = baseMapper.selectPage(new Page<>(operationLogListRequest.getCurrent(), operationLogListRequest.getPages()),
                Wrappers.<PrescriptionOperationLog>lambdaQuery().eq(PrescriptionOperationLog::getBusinessId, operationLogListRequest.getBusinessId())
                        .eq(PrescriptionOperationLog::getBusinessType, operationLogListRequest.getBusinessType()).orderByDesc(PrescriptionOperationLog::getCreatedAt));
        List<OperationLogListVO> operationLogListVOS = page.getRecords().stream().map(o -> BeanUtil.toBean(o, OperationLogListVO.class)).collect(Collectors.toList());
        return PageVO.toPageVo(operationLogListVOS, page.getTotal(), operationLogListRequest.getPages(), operationLogListRequest.getCurrent());
    }

    @Override
    public PrescriptionOperationLogDetailVO operationLog(Long operationId) {
        PrescriptionOperationLogDetailVO prescriptionOperationLogDetailVO = new PrescriptionOperationLogDetailVO();
        PrescriptionOperationLog prescriptionOperationLog = baseMapper.selectById(operationId);
        if (StrUtil.isEmpty(prescriptionOperationLog.getOperateContent())) {
            return prescriptionOperationLogDetailVO;
        }

        return buildOperationLogDetail(prescriptionOperationLogDetailVO, prescriptionOperationLog);
    }

    @Async("asyncServiceExecutor")
    @Override
    public void addOperationLogAsync(String businessId, Integer businessType, String username, Long safeSleep, Integer operateType) {
        if (safeSleep != null) {
            ThreadUtil.safeSleep(safeSleep);
        }

        log.info("开始异步存储操作日志, businessId:{}", businessId);
        addOperationLog(businessId, businessType, username, operateType);
    }

    @Async("asyncServiceExecutor")
    @Override
    public void addOperationLogAsync(String businessId, Integer businessType, String username, Integer operateType, String operateAction, Long safeSleep) {
        if (safeSleep != null) {
            ThreadUtil.safeSleep(safeSleep);
        }

        log.info("addOperationLogAsync 开始异步存储操作日志, businessId:{}", businessId);
        addOperationLog(businessId, businessType, username, operateType, operateAction);
    }

    @Override
    public void addOperationLog(String businessId, Integer businessType, String username, Integer operateType) {
        PrescriptionOperationLog prescriptionOperationLog = new PrescriptionOperationLog();
        prescriptionOperationLog.setBusinessId(businessId);
        prescriptionOperationLog.setBusinessType(businessType);
        prescriptionOperationLog.setOperateType(operateType);
        prescriptionOperationLog.setOperateContent(OperateTypeEnum.DELETE.getCode() == operateType ? StrUtil.EMPTY : buildOperationContent(businessId, businessType));
        prescriptionOperationLog.setCreatedBy(username);
        prescriptionOperationLog.setCreatedAt(new Date());
        baseMapper.insert(prescriptionOperationLog);
    }

    @Override
    public void addOperationLog(String businessId, Integer businessType, String username, Integer operateType, String operateAction) {
        PrescriptionOperationLog prescriptionOperationLog = new PrescriptionOperationLog();
        prescriptionOperationLog.setBusinessId(businessId);
        prescriptionOperationLog.setBusinessType(businessType);
        prescriptionOperationLog.setOperateType(operateType);
        prescriptionOperationLog.setOperateContent(OperateTypeEnum.DELETE.getCode() == operateType ? StrUtil.EMPTY : buildOperationContent(businessId, businessType));
        prescriptionOperationLog.setCreatedBy(username);
        prescriptionOperationLog.setCreatedAt(new Date());
        prescriptionOperationLog.setOperateAction(StrUtil.isEmpty(operateAction) ? StrUtil.EMPTY : operateAction);
        baseMapper.insert(prescriptionOperationLog);
    }

    private String buildOperationContent(String businessId, Integer businessType) {
        try {
            if (OperationPrescriptionTypeEnum.isRecommend(businessType)) {
                PrescriptionRecomDetailVO detail = prescriptionRecomService.detail(Long.valueOf(businessId));
                return JSONUtil.toJsonStr(detail);
            } else {
                PrescriptionVO prescriptionVO = prescriptionService.queryPrescriptionDetailInfo(businessId, Boolean.FALSE);
                return JSONUtil.toJsonStr(prescriptionVO);
            }
        } catch (Exception e) {
            log.error("业务ID:{}, 业务类型:{}", businessId, OperationPrescriptionTypeEnum.getNameByCode(businessType), e);
        }
        return StrUtil.EMPTY;
    }

    private PrescriptionOperationLogDetailVO buildOperationLogDetail(PrescriptionOperationLogDetailVO prescriptionOperationLogDetailVO, PrescriptionOperationLog prescriptionOperationLog) {
        if (OperationPrescriptionTypeEnum.RECOMMEND.getCode().equals(prescriptionOperationLog.getBusinessType())) {
            PrescriptionRecomDetailVO prescriptionRecomDetailVO = JSONUtil.toBean(prescriptionOperationLog.getOperateContent(), PrescriptionRecomDetailVO.class);
            prescriptionOperationLogDetailVO.setPrescriptionRecomDetailVO(prescriptionRecomDetailVO);
        } else if (OperationPrescriptionTypeEnum.PRESCRIPTION.getCode().equals(prescriptionOperationLog.getBusinessType())) {
            PrescriptionVO prescriptionVO = JSONUtil.toBean(prescriptionOperationLog.getOperateContent(), PrescriptionVO.class);
            prescriptionOperationLogDetailVO.setPrescriptionVO(prescriptionVO);
        }
        return prescriptionOperationLogDetailVO;
    }

}
