package com.naiterui.ehp.bs.cms.modules.user.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.log.vo.HealthLogPageQueryVO;
import com.drstrong.health.log.vo.HealthLogQueryVO;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.mybatis.utils.DataDesensitizationUtils;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.service.IOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import com.naiterui.ehp.bs.cms.modules.user.entity.Patient;
import com.naiterui.ehp.bs.cms.modules.user.mapper.ConsultSessionMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.PatientMapper;
import com.naiterui.ehp.bs.cms.modules.user.service.IPatientService;
import com.naiterui.ehp.bs.cms.modules.user.vo.*;
import com.naiterui.ehp.bs.cms.modules.user.vo.patient.CancelPatientLogVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
//@AllArgsConstructor
public class PatientServiceImpl extends ServiceImpl<PatientMapper, Patient> implements IPatientService {

    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IOrderService orderService;
    @Autowired
    private ConsultSessionMapper consultSessionMapper;

    @Resource
    private LogFacade logFacade;

    @Autowired
    private IUserService iUserService;

    @Value("${mybatis-plugin.encrypt.encryptKey}")
    private String encryptKey;

    @Override
    public PageVO<PatientPageVO> queryPage(PageParamsVO pageParamsVO, PatientPageVO patientVO) {

        QueryWrapper<PatientPageVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, patientVO);

        Page<PatientPageVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);

        return PageVO.toPageVo(page);
    }

    @Override
    public PatientDetailsVO getPatientDetailsVO(Long patientId) {
        PatientDetailsVO patientDetailsVO = new PatientDetailsVO();

        //患者基本信息
        PatientBaseInfoVO patientBaseInfoVO = this.baseMapper.get(patientId);
        patientDetailsVO.setBaseInfo(patientBaseInfoVO);

        //患者私人医生
        List<DoctorBaseInfoVO> doctorVOS = this.doctorMapper.getByPatientId(patientId);
        patientDetailsVO.setFocusOnDoctors(doctorVOS);

        //会话列表
        List<ConsultSessionVO> consultSessionVOList = this.consultSessionMapper.getByPatient(patientId);
        patientDetailsVO.setConsultSessionList(consultSessionVOList);

        //订单
        List<OrderVO> orderList = this.orderService.getByPatientId(patientId);
        patientDetailsVO.setOrderList(orderList);

        return patientDetailsVO;
    }

    private QueryWrapper<PatientPageVO> buildEntityWrapper(PageParamsVO pageParamsVO, PatientPageVO patientVO) {
        QueryWrapper<PatientPageVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        Long id = patientVO.getId(),ucUserId = patientVO.getUcUserId();
        entityWrapper.eq(id != null,"t.id", id);
        entityWrapper.eq(ucUserId != null,"t.uc_user_id",ucUserId);
        String name = patientVO.getName();
        entityWrapper.like(StringUtils.isNotBlank(name), "t.name", name);
        String phone = patientVO.getPhone();
        entityWrapper.eq(StringUtils.isNotBlank(phone), "t.encrypt_mobile", DataDesensitizationUtils.encrypt(phone, encryptKey));
        return entityWrapper;
    }

    @Override
    public PageVO<CancelPatientLogVo> cancelPatientLogPage(String phone, Integer page, Integer pageSize) {
        // 1.查询log日志
        HealthLogPageQueryVO healthLogPageQueryVO = new HealthLogPageQueryVO();
        healthLogPageQueryVO.setPage(page)
                .setPageSize(pageSize)
                .setIsCount(Boolean.TRUE)
                .setSource(CancelPatientLogVo.LOG_SOURCE)
                .setUploaderType(6)
                .setCreatedAt(DateUtil.minusDays(new Date(), 30))
                .setOrder(HealthLogQueryVO.Sort.DESC);
        if (StringUtils.isNotBlank(phone)) {
            healthLogPageQueryVO.setBusinessId(phone);
        }
        log.info("调用log服务查询患者注销日志，参数为：{}", JSONUtil.toJsonStr(healthLogPageQueryVO));
        Result<PageResult<HealthLogVO>> pageResultResult = logFacade.queryLogListByObjectIdAndPage(healthLogPageQueryVO);
        if (Objects.isNull(pageResultResult) || !pageResultResult.isSuccess()) {
            log.error("调用log服务查询患者注销日志,接口返回失败，返回值为：{}", JSONUtil.toJsonStr(pageResultResult));
            return PageVO.toPageVo(Lists.newArrayList(), 0L, pageSize, page);
        }
        PageResult<HealthLogVO> pageResultResultData = pageResultResult.getData();
        if (Objects.isNull(pageResultResultData) || CollectionUtil.isEmpty(pageResultResultData.getList())) {
            return PageVO.toPageVo(Lists.newArrayList(), 0L, pageSize, page);
        }
        List<HealthLogVO> healthLogVOList = pageResultResultData.getList();
        // 2.查询操作人
        Set<Long> operatorIdList = healthLogVOList.stream().map(healthLogVO -> Long.valueOf(healthLogVO.getCreatedById())).collect(Collectors.toSet());
        Map<Long, String> operatorIdUserNameMap = iUserService.listByIds(operatorIdList).stream().collect(Collectors.toMap(User::getId, User::getUsername, (v1, v2) -> v1));
        // 3.转换返回值
        List<CancelPatientLogVo> cancelPatientLogVoList = healthLogVOList.stream().map(healthLogVO -> {
            String name = healthLogVO.getContentMaps().get("name");
            String nickName = healthLogVO.getContentMaps().get("nickName");
            String patientId = healthLogVO.getContentMaps().get("id");

            return CancelPatientLogVo.builder()
                    .cancelTime(healthLogVO.getCreatedAt())
                    .operatorName(operatorIdUserNameMap.get(Long.valueOf(healthLogVO.getCreatedById())))
                    .operatorId(healthLogVO.getCreatedById())
                    .patientPhone(healthLogVO.getBusinessId())
                    .patientName(StrUtil.isNotBlank(name) ? name : nickName)
                    .patientId(patientId)
                    .build();
        }).collect(Collectors.toList());
        return PageVO.toPageVo(cancelPatientLogVoList, (long) pageResultResultData.getTotalCount(), pageSize, page);
    }
}
