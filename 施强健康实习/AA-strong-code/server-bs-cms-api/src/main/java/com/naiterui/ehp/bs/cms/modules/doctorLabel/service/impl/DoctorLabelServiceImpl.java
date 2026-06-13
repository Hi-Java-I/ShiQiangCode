package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.common.base.Result;
import com.alibaba.excel.EasyExcel;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.imapi.domain.dto.AssistantDTO;
import com.drstrong.health.message.model.request.QueryOrgInfoRequest;
import com.drstrong.health.message.model.request.QueryOrgUserRequest;
import com.drstrong.health.message.model.request.QueryUserInfoRequest;
import com.drstrong.health.message.model.response.middleground.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.constants.LabelConstant;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorLabelDeleteDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.LabelDetailDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.LabelInfoDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelHistoryEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelImportEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlLabelInfoEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.enums.LabelTypeEnum;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.*;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.*;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.ILabelService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.LabelServiceFactory;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.SendMessageService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.utils.ExcelExportUtil;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.*;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentBindDoctorDTO;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.SalesManagerMapper;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserInfo;
import com.naiterui.ehp.bs.cms.modules.represent.utils.MobileUtils;
import com.naiterui.ehp.bs.cms.modules.represent.utils.UploadFileUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorExcelVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorVO;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.UserMapper;
import com.naiterui.ehp.bs.cms.modules.template.vo.LabelDoctorBO;
import com.naiterui.ehp.bs.cms.modules.template.vo.LabelImportExcelVO;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.hutool.core.bean.BeanUtil.toBean;
import static org.apache.commons.lang3.StringUtils.isNumeric;

/**
 * @author liping
 * @since 2022/1/11
 */
@Service
@DS(DsName.EHP)
@Slf4j
public class DoctorLabelServiceImpl implements DoctorLabelService {

    @Autowired
    private DlLabelInfoMapper dlLabelInfoMapper;

    @Autowired
    private DlDoctorLabelResultMapper dlDoctorLabelResultMapper;

    @Autowired
    private DlDoctorLabelHistoryMapper dlDoctorLabelHistoryMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private LabelAnalysisMapper labelAnalysisMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SendMessageService sendMessageService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private SalesManagerMapper salesManagerMapper;

    @Resource
    private DlDoctorLabelImportMapper dlDoctorLabelImportMapper;

    @Autowired
    private DoctorLabelService doctorLabelService;

    @Value("${notice.limit:20}")
    private Integer noticeLimit;

    private final String[] GENDER = new String[]{"女","男",""};

    @Override
    public PageVO<LabelVO> queryLabelPage(QueryLabelPageRequest request) {
        //处理分页数据
        PageParamsVO pageParam = new PageParamsVO();
        pageParam.setPageNo(request.getPageNo());
        pageParam.setPageSize(request.getPageSize());
        LabelInfoDTO labelInfo = new LabelInfoDTO();
        BeanUtils.copyProperties(request, labelInfo);
        labelInfo.setLabelStatus(LabelConstant.LABEL_STATUS_NORMAL);
        Page<LabelVO> doctorInfoPage = dlLabelInfoMapper.selectLabelByCondition(pageParam.getPage(), labelInfo);
        doctorInfoPage.setRecords(doctorInfoPage.getRecords().stream().map(l -> {
            l.setLabelVisibleList(visibleStrToList(l.getLabelVisible()));
            return l;
        }).collect(Collectors.toList()));
        return PageVO.toPageVo(doctorInfoPage);
    }

    @Override
    public LabelDefInfoVO queryLabel(LabelBaseRequest request) {
        Wrapper<DlLabelInfoEntity> ew = Wrappers.<DlLabelInfoEntity>lambdaUpdate()
                .eq(DlLabelInfoEntity::getLabelId, request.getLabelId())
                .eq(DlLabelInfoEntity::getLabelStatus, LabelConstant.LABEL_STATUS_NORMAL);
        DlLabelInfoEntity dlLabelInfoEntity = dlLabelInfoMapper.selectOne(ew);
        LabelDefInfoVO labelDefInfo = new LabelDefInfoVO();
        if (dlLabelInfoEntity != null) {
            BeanUtils.copyProperties(dlLabelInfoEntity, labelDefInfo);
            labelDefInfo.setLabelVisibleList(visibleStrToList(dlLabelInfoEntity.getLabelVisible()));
        }
        return labelDefInfo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addLabel(LabelAddRequest request) throws BusinessException {
        Integer labelType = request.getLabelType();
        String labelName = request.getLabelName().trim();
        String labelDefinition = request.getLabelDefinition().trim();
        //校验标签内容
        checkLabel(LabelConstant.OPERATE_TYPE_ADD, labelType, null, labelName, labelDefinition);
        DlLabelInfoEntity dlLabelInfoEntity = new DlLabelInfoEntity();
        dlLabelInfoEntity.setLabelType(labelType);
        dlLabelInfoEntity.setLabelTemplate(0);
        dlLabelInfoEntity.setLabelName(labelName);
        dlLabelInfoEntity.setLabelStatus(LabelConstant.LABEL_STATUS_NORMAL);
        dlLabelInfoEntity.setLabelDefinition(labelDefinition);
        dlLabelInfoEntity.setLabelVisible(visibleListToStr(request.getLabelVisibleList()));
        dlLabelInfoEntity.setCreatedBy(getUserName());
        generateLabel(labelType, dlLabelInfoEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addSystemLabel(LabelAddRequest request) {
        Integer labelType = request.getLabelType();
        DlLabelInfoEntity dlLabelInfoEntity = new DlLabelInfoEntity();
        dlLabelInfoEntity.setLabelType(labelType);
        dlLabelInfoEntity.setLabelTemplate(request.getLabelTemplate());
        dlLabelInfoEntity.setLabelName(request.getLabelName().trim());
        dlLabelInfoEntity.setLabelStatus(LabelConstant.LABEL_STATUS_NORMAL);
        dlLabelInfoEntity.setLabelDefinition(request.getLabelDefinition().trim());
        dlLabelInfoEntity.setLabelVisible(visibleListToStr(request.getLabelVisibleList()));
        dlLabelInfoEntity.setCreatedBy("system");
        return generateLabel(labelType, dlLabelInfoEntity);
    }

    /**
     * 生成标签
     * @param labelType
     * @param dlLabelInfoEntity
     */
    private String generateLabel(Integer labelType, DlLabelInfoEntity dlLabelInfoEntity) {
        dlLabelInfoMapper.insertLabel(dlLabelInfoEntity);
        String labelId = labelType + "-" + dlLabelInfoEntity.getId();
        Wrapper<DlLabelInfoEntity> wrapper = Wrappers.<DlLabelInfoEntity>lambdaUpdate()
                .eq(DlLabelInfoEntity::getId, dlLabelInfoEntity.getId())
                .set(DlLabelInfoEntity::getLabelId, labelId);
        dlLabelInfoMapper.update(null, wrapper);
        return labelId;
    }

    @Override
    public void editLabel(LabelEditRequest request) throws BusinessException {
        Integer labelType = request.getLabelType();
        String labelId = request.getLabelId();
        String labelName = request.getLabelName().trim();
        String labelDefinition = request.getLabelDefinition().trim();
        checkLabel(LabelConstant.OPERATE_TYPE_UPDATE, labelType, labelId, labelName, labelDefinition);

        Wrapper<DlLabelInfoEntity> ew;
        if (Objects.equals(request.getLabelType(), LabelConstant.LABEL_TYPE_SYSTEM)) {
            ew = Wrappers.<DlLabelInfoEntity>lambdaUpdate()
                    .eq(DlLabelInfoEntity::getLabelId, labelId)
                    .set(DlLabelInfoEntity::getChangedBy, getUserName())
                    .set(DlLabelInfoEntity::getLabelVisible, visibleListToStr(request.getLabelVisibleList()));
        } else {
            ew = Wrappers.<DlLabelInfoEntity>lambdaUpdate()
                    .eq(DlLabelInfoEntity::getLabelId, labelId)
                    .set(DlLabelInfoEntity::getChangedBy, getUserName())
                    .set(request.getLabelName() != null, DlLabelInfoEntity::getLabelName, labelName)
                    .set(request.getLabelDefinition() != null, DlLabelInfoEntity::getLabelDefinition, labelDefinition)
                    .set(labelDefinition != null, DlLabelInfoEntity::getLabelVisible, visibleListToStr(request.getLabelVisibleList()));
        }
        dlLabelInfoMapper.update(null, ew);
    }

    @Override
    public void delLabel(LabelBaseRequest request) throws BusinessException {
        String labelId = request.getLabelId();
        delLabelCheckCount(labelId);
        Wrapper<DlLabelInfoEntity> ew = Wrappers.<DlLabelInfoEntity>lambdaUpdate()
                .eq(DlLabelInfoEntity::getLabelId, request.getLabelId())
                .set(DlLabelInfoEntity::getChangedBy, getUserName())
                .set(DlLabelInfoEntity::getLabelStatus, LabelConstant.LABEL_STATUS_FORBIDDON);
        dlLabelInfoMapper.update(null, ew);
    }

    @Override
    public LabelVO labelDetail(LabelBaseRequest request) {
        LabelDetailDTO query = new LabelDetailDTO();
        query.setLabelId(request.getLabelId());
        query.setLabelStatus(LabelConstant.LABEL_STATUS_NORMAL);
        LabelVO returnVo = dlLabelInfoMapper.selectLabelVOByLabelId(query);
        if (returnVo != null) {
            if (returnVo.getCreatedBy() != null && StringUtils.isNumeric(returnVo.getCreatedBy())) {
                Long createdId = Long.parseLong(returnVo.getCreatedBy());
                returnVo.setCreatedBy(userMapper.getNameById(createdId));
            }
            returnVo.setLabelVisibleList(visibleStrToList(returnVo.getLabelVisible()));
        }
        return returnVo;
    }

    @Override
    public PageVO<DoctorInfoVO> queryDoctorLabelPage(QueryDoctorLabelPageRequest request) {
        //处理分页数据
        PageParamsVO pageParam = new PageParamsVO();
        pageParam.setPageNo(request.getPageNo());
        pageParam.setPageSize(request.getPageSize());
        Page<DoctorInfoVO> doctorInfoPage = dlDoctorLabelResultMapper.queryDoctorLabelPage(pageParam.getPage(), request);
        return PageVO.toPageVo(doctorInfoPage);
    }

    @Override
    public PageVO<LabelRecordVO> queryDoctorLabelHistoryPage(QueryDoctorLabelHistoryRequest request) {
        //处理分页数据
        PageParamsVO pageParam = new PageParamsVO();
        pageParam.setPageNo(request.getPageNo());
        pageParam.setPageSize(request.getPageSize());

        Page<LabelRecordVO> labelRecordPage = dlDoctorLabelHistoryMapper.queryDoctorLabelHistoryPage(pageParam.getPage(), request.getLabelId());
        labelRecordPage.setRecords(labelRecordPage.getRecords().stream().map(l ->{
            l.setOperationName(operationTypeToName(l.getOperation()));
            return l;
        }).collect(Collectors.toList()));
        return PageVO.toPageVo(labelRecordPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddDoctor(DoctorLabelRequest request) {
        String labelId = request.getLabelId();
        List<Long> doctorIdList = request.getDoctorIdList();
        if (doctorIdList != null && !doctorIdList.isEmpty()) {
            List<DoctorInfoDTO> doctorInfoList = doctorMapper.getDoctorInfoByIdList(doctorIdList);
            if (!doctorInfoList.isEmpty()) {
                DlDoctorLabelResultEntity dlDoctorLabelResultEntity = new DlDoctorLabelResultEntity();
                dlDoctorLabelResultEntity.setLabelId(labelId);
                dlDoctorLabelResultEntity.setLabelType(LabelConstant.LABEL_TYPE_CUSTOM);
                dlDoctorLabelResultEntity.setCreatedBy(getUserName());
                dlDoctorLabelResultEntity.setChangedBy(StringUtils.EMPTY);
                dlDoctorLabelResultEntity.setLabelDate(new Date());

                DlDoctorLabelHistoryEntity dlDoctorLabelHistoryEntity = new DlDoctorLabelHistoryEntity();
                dlDoctorLabelHistoryEntity.setLabelId(labelId);
                dlDoctorLabelHistoryEntity.setOperation(LabelConstant.OPERATE_TYPE_ADD);
                dlDoctorLabelHistoryEntity.setOperatedById(getUserId());
                dlDoctorLabelHistoryEntity.setOperatedByName(getUserName());
                dlDoctorLabelHistoryEntity.setOperatedAt(new Date());

                List<DlDoctorLabelResultEntity> dlDoctorLabelResultEntityList = new ArrayList<>();
                List<DlDoctorLabelHistoryEntity> dlDoctorLabelHistoryEntityList = new ArrayList<>();
                doctorInfoList.forEach(l -> {
                    Integer checkCount = doctorLabelCheckCount(labelId, l.getDoctorId());
                    if (checkCount == 0) {
                        DlDoctorLabelResultEntity doctorLabelResultEntity = BeanUtil.toBean(dlDoctorLabelResultEntity, DlDoctorLabelResultEntity.class);
                        doctorLabelResultEntity.setDoctorId(l.getDoctorId());
                        doctorLabelResultEntity.setUcDoctorId(l.getUcDoctorId());
                        doctorLabelResultEntity.setDoctorName(l.getDoctorName());
                        doctorLabelResultEntity.setDoctorPhone(l.getDoctorPhone());
                        dlDoctorLabelResultEntityList.add(doctorLabelResultEntity);

                        DlDoctorLabelHistoryEntity doctorLabelHistoryEntity = BeanUtil.toBean(dlDoctorLabelHistoryEntity, DlDoctorLabelHistoryEntity.class);
                        doctorLabelHistoryEntity.setDoctorId(l.getDoctorId());
                        doctorLabelHistoryEntity.setDoctorName(l.getDoctorName());
                        dlDoctorLabelHistoryEntityList.add(doctorLabelHistoryEntity);
                    }
                });
                if (CollectionUtil.isNotEmpty(dlDoctorLabelResultEntityList)) {
                    dlDoctorLabelResultMapper.batchInsertList(dlDoctorLabelResultEntityList);
                }
                if (CollectionUtil.isNotEmpty(dlDoctorLabelHistoryEntityList)) {
                    dlDoctorLabelHistoryMapper.batchInsertList(dlDoctorLabelHistoryEntityList);
                }
            }
        }
    }

    @Override
    public DoctorInfoVO queryDoctorById(QueryDoctorRequest request) {
        DoctorInfoDTO doctorInfo = doctorMapper.getDoctorInfoById(request.getDoctorId());
        DoctorInfoVO doctorInfoVO = new DoctorInfoVO();
        if (doctorInfo != null) {
            BeanUtils.copyProperties(doctorInfo, doctorInfoVO);
        }
        return doctorInfoVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelDoctor(DoctorLabelRequest request) {
        String labelId = request.getLabelId();
        DoctorLabelDeleteDTO dto = new DoctorLabelDeleteDTO();
        dto.setOperation(LabelConstant.OPERATE_TYPE_DEL);
        dto.setOperatedById(getUserId());
        dto.setOperatedByName(getUserName());
        dto.setOperatedAt(new Date());
        dto.setLabelId(labelId);
        List<Long> doctorIdList = request.getDoctorIdList();
        if (!doctorIdList.isEmpty()) {
            DlDoctorLabelHistoryEntity dlDoctorLabelHistoryEntity = new DlDoctorLabelHistoryEntity();
            dlDoctorLabelHistoryEntity.setLabelId(labelId);
            dlDoctorLabelHistoryEntity.setOperation(LabelConstant.OPERATE_TYPE_DEL);
            dlDoctorLabelHistoryEntity.setOperatedById(getUserId());
            dlDoctorLabelHistoryEntity.setOperatedByName(getUserName());
            dlDoctorLabelHistoryEntity.setOperatedAt(new Date());
            List<DoctorInfoDTO> doctorInfoList = doctorMapper.getDoctorInfoByIdList(doctorIdList);
            if (!doctorInfoList.isEmpty()) {
                doctorInfoList.forEach(l -> {
                    Integer checkCount = doctorLabelCheckCount(labelId, l.getDoctorId());
                    if (checkCount > 0) {
                        dlDoctorLabelHistoryEntity.setDoctorId(l.getDoctorId());
                        dlDoctorLabelHistoryEntity.setDoctorName(l.getDoctorName());
                        dlDoctorLabelHistoryMapper.insert(dlDoctorLabelHistoryEntity);
                    }
                });
            }

            dto.setDoctorIdList(doctorIdList);
            dlDoctorLabelResultMapper.batchDelete(dto);
        }
    }

    @Override
    public List<FieldInfoVO> getFieldList(String query) {
        List<FieldInfoVO> labelInfoVOS = new ArrayList<>();
        Field[] fields = LabelAnalysisVO.class.getDeclaredFields();
        for (Field field : fields) {
            String fieldName = field.getName();
            ApiModelProperty apiModelProperty =
                    field.getAnnotation(ApiModelProperty.class);
            if (apiModelProperty != null && !apiModelProperty.hidden()) {
                FieldInfoVO labelInfoVO = new FieldInfoVO(fieldName,apiModelProperty.value());
                labelInfoVOS.add(labelInfoVO);
            }
        }
        if (query != null){
            labelInfoVOS = labelInfoVOS.stream().filter(item -> item.getFieldName().contains(query.trim())).collect(Collectors.toList());
        }
        return labelInfoVOS;
    }

    @Override
    public PageVO<LabelAnalysisVO> getAnalysisVOPage(LabelQueryVO labelQueryVO) throws BusinessException {
        if (labelQueryVO.getLabels() == null || labelQueryVO.getDateGte() == null || labelQueryVO.getDateLte() == null
                || labelQueryVO.getFields() == null) {
            return new PageVO(Lists.newArrayList(), 0l, 0, 0);
        }
        List<String> labels = labelQueryVO.getLabels().stream().map(LabelInfoVO::getLabelId).collect(Collectors.toList());
        //1.根据标签筛选，筛选出标签下有哪些医生，
        List<Long> doctorIds = dlDoctorLabelResultMapper.getByLabelId(labels, labelQueryVO.getLabels().size());
        if (doctorIds == null || doctorIds.size() <= 0) {
            return new PageVO(Lists.newArrayList(), 0l, 0, 0);
        }
        //2.根据医生，与日期，去大数据的表中查询出对应的汇总数据
        Long count = labelAnalysisMapper.findCountAnalysis(doctorIds);
        if (count == 0) {
            return new PageVO(Lists.newArrayList(), count, labelQueryVO.getPageSize(), labelQueryVO.getPageNo());
        }
        Integer pageStart = (labelQueryVO.getPageNo() - 1) * labelQueryVO.getPageSize();
        List<LabelAnalysisVO> analysisVOList = labelAnalysisMapper.findSummaryData(
                pageStart, labelQueryVO.getPageSize(), doctorIds);
        analysisVOList = formatDate(analysisVOList, labelQueryVO, doctorIds);
        return new PageVO(analysisVOList, count, labelQueryVO.getPageSize(), labelQueryVO.getPageNo());
    }


    private List<LabelAnalysisVO> formatDate(List<LabelAnalysisVO> analysisVOList, LabelQueryVO labelQueryVO, List<Long> doctorIds) {
        List<LabelAnalysisVO> interview = labelAnalysisMapper.findCmsInterview(labelQueryVO.getDateGte(), DateUtils.addDate(labelQueryVO.getDateLte()), doctorIds);
        List<LabelAnalysisVO> patient = labelAnalysisMapper.findCmsPatient(labelQueryVO.getDateGte(), DateUtils.addDate(labelQueryVO.getDateLte()), doctorIds);
        List<LabelAnalysisVO> recom = labelAnalysisMapper.findCmsRecom(labelQueryVO.getDateGte(), DateUtils.addDate(labelQueryVO.getDateLte()), doctorIds);
        List<LabelAnalysisVO> sales = labelAnalysisMapper.findCmsSales(labelQueryVO.getDateGte(), DateUtils.addDate(labelQueryVO.getDateLte()), doctorIds);
        analysisVOList.stream().forEach(e -> {
            List<LabelAnalysisVO> interviewList = interview.stream().filter(x -> x.getDoctorId().equals(e.getDoctorId())).collect(Collectors.toList());
            if (interviewList != null && interviewList.size() > 0) {
                e.setInterviewCnt(interviewList.get(0).getInterviewCnt());
                e.setInterviewSales(interviewList.get(0).getInterviewSales().divide(new BigDecimal(100)));
            }
            List<LabelAnalysisVO> patientList = patient.stream().filter(x -> x.getDoctorId().equals(e.getDoctorId())).collect(Collectors.toList());
            if (patientList != null && patientList.size() > 0) {
                e.setPatientCnt(patientList.get(0).getPatientCnt());
            }
            List<LabelAnalysisVO> recomList = recom.stream().filter(x -> x.getDoctorId().equals(e.getDoctorId())).collect(Collectors.toList());
            if (recomList != null && recomList.size() > 0) {
                e.setRecomCnt(recomList.get(0).getRecomCnt());
                e.setBuyRecomCnt(recomList.get(0).getBuyRecomCnt());
                e.setUnitPrice(recomList.get(0).getUnitPrice().divide(new BigDecimal(100)));
                e.setBuyUnitPrice(recomList.get(0).getBuyUnitPrice().divide(new BigDecimal(100)));
                e.setCancelCnt(recomList.get(0).getCancelCnt());
                e.setConRate(recomList.get(0).getConRate());
                e.setPartCancelCnt(recomList.get(0).getPartCancelCnt());
            }
            List<LabelAnalysisVO> salesList = sales.stream().filter(x -> x.getDoctorId().equals(e.getDoctorId())).collect(Collectors.toList());
            if (salesList != null && salesList.size() > 0) {
                e.setCnSales(salesList.get(0).getCnSales().divide(new BigDecimal(100)));
                e.setSpSales(salesList.get(0).getSpSales().divide(new BigDecimal(100)));
                e.setHlSales(salesList.get(0).getHlSales().divide(new BigDecimal(100)));
                e.setUsSales(salesList.get(0).getUsSales().divide(new BigDecimal(100)));
            }
            e.setGender(GENDER[Integer.parseInt(e.getGender())]);
        });
        return analysisVOList;
    }

    @Override
    public void startProcessLabel(LabelJobRequest request) {
        Assert.notNull(request, "标签任务参数不能为空");
        Assert.hasText(request.getTableNameType(), "统计表名不能为空");
        ILabelService labelService = LabelServiceFactory.getMessage(request.getTableNameType());

        // 控制同一任务同一时间不能同时进行
        String key = RedisKeyGenerator.genCmsJobLabelKey(request.getTableNameType());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "dealing");
        if (absent == null || !absent) {
            log.error("当前存在正在处理的该业务：request:{}", request);
            throw new RuntimeException("当前存在正在处理的该业务：request:" + request.toString());
        }
        // 设置过期时间5分钟：当前redis版本比较低，升级版本后可直接用setIfAbsent(x,x,x,x)方法直接设置过期时间
        redisTemplate.expire(key, 5, TimeUnit.MINUTES);
        try {
            labelService.processStat(request);
        } catch (Exception e) {
            // 1 记录错误日志  2 发送mq企业微信预警  3 抛异常出去，触发xxlJob的重试机制
            log.error("标签任务执行异常, request={}", request);
            sendMessageService.send(request.getLabelName(), e.getMessage());
            throw new RuntimeException("标签任务执行异常, request=" + request.toString(), e);
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public List<LabelInfoVO> getLabels(Integer systemType, String labelName) {
        List<LabelInfoVO> labelInfoVOS = dlLabelInfoMapper.getLabelList(systemType,labelName);
        return labelInfoVOS;
    }

    @Override
    public void export(LabelQueryVO labelQueryVO, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        //1.根据标签筛选，筛选出标签下有哪些医生，
        List<String> labels = labelQueryVO.getLabels().stream().map(LabelInfoVO::getLabelId).collect(Collectors.toList());
        List<Long> doctorIds =  dlDoctorLabelResultMapper.getByLabelId(labels,labelQueryVO.getLabels().size());
        if (doctorIds == null || doctorIds.size() <= 0){
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        List<LabelAnalysisVO> analysisVOList= labelAnalysisMapper.exportSummaryData(labelQueryVO.getDateGte(),labelQueryVO.getDateLte(),doctorIds);
        List<Map> maps = new ArrayList<>();
        labelQueryVO.getFields().add(0,new FieldInfoVO("doctorId","医生Id"));
        labelQueryVO.getFields().add(1,new FieldInfoVO("ucUserId","用户中心Id"));
        labelQueryVO.getFields().add(2,new FieldInfoVO("doctorName","医生姓名"));
        if(analysisVOList!=null && analysisVOList.size()>0){
            analysisVOList = formatDate(analysisVOList, labelQueryVO, doctorIds);
            String sheetTitle = "医生标签-标签分析";
            String [] title = new String[labelQueryVO.getFields().size()];   //设置表格表头字段
            String [] properties = new String[labelQueryVO.getFields().size()];
            int i = 0;
           for ( FieldInfoVO  fieldInfoVO :  labelQueryVO.getFields() ){
               title[i] = fieldInfoVO.getFieldName();
               properties[i++]= fieldInfoVO.getFieldAttribute() ;

            }
           for (LabelAnalysisVO analysisVO : analysisVOList){
               Map<String,Objects> map =    ConvertObjToMap(analysisVO);
               maps.add(map);
           }
            ExcelExportUtil excelExport2 = new ExcelExportUtil();
            excelExport2.setData(maps);
            excelExport2.setHeardKey(properties);
            excelExport2.setFontSize(12);
            excelExport2.setSheetName(sheetTitle);
            excelExport2.setTitle(sheetTitle);
            excelExport2.setHeardList(title);
            excelExport2.exportExport(request, response);
        }

    }

    @Override
    public OrgAndUserResponse userAndOrgAndCount(Integer orgId) {
        OrgAndUserResponse orgAndUserResponse = new OrgAndUserResponse();
        Ensure.that(orgId).isNotNull().orThrowBusinessException("标签id 不能为空");
        if (orgId == 0) {
            //查询父标签(系统，自定义)
            OrgCountResponse system = getCountByLabelType(LabelTypeEnum.getSystemResponse());
            OrgCountResponse custom = getCountByLabelType(LabelTypeEnum.getCustomResponse());
            orgAndUserResponse.setOrgList(Arrays.asList(system, custom));
        } else if (LabelTypeEnum.CUSTOM_TO_MIDDLE_GROUND.getCode().equals(orgId) || LabelTypeEnum.SYSTEM_TO_MIDDLE_GROUND.getCode().equals(orgId)) {
            //查询标签结构
            List<OrgCountResponse> orgList = new ArrayList<>();
            LambdaQueryWrapper<DlLabelInfoEntity> queryWrapper = Wrappers.<DlLabelInfoEntity>lambdaQuery()
                    .eq(DlLabelInfoEntity::getLabelType, LabelTypeEnum.getDataCode(orgId)).eq(DlLabelInfoEntity::getLabelStatus, YesNoEnum.NO.getValue());
            List<DlLabelInfoEntity> dlLabelInfoEntities = dlLabelInfoMapper.selectList(queryWrapper);
            for (DlLabelInfoEntity dlLabelInfoEntity : dlLabelInfoEntities) {
                OrgCountResponse orgCountResponse = getCountByLabelInfo(dlLabelInfoEntity);
                orgList.add(orgCountResponse);
            }
            orgAndUserResponse.setOrgList(orgList);
        } else {
            //医生人数及总和
            DlLabelInfoEntity dlLabelInfoEntity = dlLabelInfoMapper.selectById(orgId);
            List<DlDoctorLabelResultEntity> dlDoctorLabelResultEntities = dlDoctorLabelResultMapper.selectByLabelId(dlLabelInfoEntity.getLabelId());
            List<UserResponse> userList = buildUserResponse(dlDoctorLabelResultEntities);
            orgAndUserResponse.setUserList(userList);
        }
        return orgAndUserResponse;
    }

    @Override
    public OrgAndUserInfoResponse queryOrgUserInfo(QueryOrgUserRequest queryOrgUserRequest) {
        OrgAndUserInfoResponse orgAndUserInfoResponse = new OrgAndUserInfoResponse();
        List<OrgResponse> orgList = new ArrayList<>();
        //父类标签
        if (LabelTypeEnum.SYSTEM.getDescription().contains(queryOrgUserRequest.getName())) {
            orgList.add(LabelTypeEnum.getSystemResponse());
        }
        if (LabelTypeEnum.CUSTOM.getDescription().contains(queryOrgUserRequest.getName())) {
            orgList.add(LabelTypeEnum.getCustomResponse());
        }
        //标签模糊查询
        LambdaQueryWrapper<DlLabelInfoEntity> labelQueryWrapper = Wrappers.<DlLabelInfoEntity>lambdaQuery()
                .eq(DlLabelInfoEntity::getLabelStatus, YesNoEnum.NO.getValue())
                .like(DlLabelInfoEntity::getLabelName, queryOrgUserRequest.getName())
                .last("limit " + noticeLimit);
        List<DlLabelInfoEntity> dlLabelInfoEntities = dlLabelInfoMapper.selectList(labelQueryWrapper);
        for (DlLabelInfoEntity dlLabelInfoEntity : dlLabelInfoEntities) {
            OrgResponse orgResponse = getCountByLabelInfo(dlLabelInfoEntity);
            orgList.add(orgResponse);
        }
        orgAndUserInfoResponse.setOrgList(orgList);
        //姓名模糊查询
        LambdaQueryWrapper<DlDoctorLabelResultEntity> doctorQueryWrapper = Wrappers.<DlDoctorLabelResultEntity>lambdaQuery()
                .like(DlDoctorLabelResultEntity::getDoctorName, queryOrgUserRequest.getName())
                .last("limit " + noticeLimit);
        List<DlDoctorLabelResultEntity> dlDoctorLabelResultEntities = dlDoctorLabelResultMapper.selectList(doctorQueryWrapper);
        List<UserResponse> userResponses = buildUserResponse(dlDoctorLabelResultEntities);
        orgAndUserInfoResponse.setUserList(userResponses);
        return orgAndUserInfoResponse;
    }

    @Override
    public List<Long> listUserIdsByOrgSonIds(QueryOrgInfoRequest queryOrgInfoRequest) {
        List<Integer> orgIds = queryOrgInfoRequest.getOrgIds();
        LambdaQueryWrapper<DlLabelInfoEntity> queryWrapper = new LambdaQueryWrapper<>();
        //父类标签
        if(orgIds.contains(LabelTypeEnum.SYSTEM_TO_MIDDLE_GROUND.getCode()) || orgIds.contains(LabelTypeEnum.CUSTOM_TO_MIDDLE_GROUND.getCode())) {
            queryWrapper = Wrappers.<DlLabelInfoEntity>lambdaQuery()
                    .in(DlLabelInfoEntity::getLabelType, LabelTypeEnum.getDataCode(orgIds)).eq(DlLabelInfoEntity::getLabelStatus, YesNoEnum.NO.getValue());
        } else {
            queryWrapper = Wrappers.<DlLabelInfoEntity>lambdaQuery()
                    .in(DlLabelInfoEntity::getId, orgIds).eq(DlLabelInfoEntity::getLabelStatus, YesNoEnum.NO.getValue());
        }
        List<DlLabelInfoEntity> dlLabelInfoEntities = dlLabelInfoMapper.selectList(queryWrapper);
        List<String> labels = dlLabelInfoEntities.stream().map(DlLabelInfoEntity::getLabelId).collect(Collectors.toList());
        return dlDoctorLabelResultMapper.getUcDoctorIdsByLabelId(labels);
    }

    @Override
    public List<OrgResponse> orgListByIds(QueryOrgInfoRequest queryOrgInfoRequest) {
        List<OrgResponse> orgList = new ArrayList<>();
        List<Integer> orgIds = queryOrgInfoRequest.getOrgIds();
        if (orgIds.contains(LabelTypeEnum.SYSTEM_TO_MIDDLE_GROUND.getCode())) {
            orgList.add(LabelTypeEnum.getSystemResponse());
        }
        if (orgIds.contains(LabelTypeEnum.CUSTOM_TO_MIDDLE_GROUND.getCode())) {
            orgList.add(LabelTypeEnum.getCustomResponse());
        }
        List<OrgResponse> orgResponses = dlLabelInfoMapper.selectByIds(orgIds);
        orgList.addAll(orgResponses);
        return orgList;
    }

    @Override
    public List<UserQueryResponse> userListByIds(QueryUserInfoRequest queryUserInfoRequest) {
        return doctorMapper.selectByUcUserIds(queryUserInfoRequest.getUserIds());
    }


    @Value("${template.label.size:500}")
    private Long labelTemplateSize;

    @Value("${template.label.max.size:2}")
    private Integer labelTemplateMaxSize;

    @Value("${template.label.max.unit:M}")
    private String labelTemplateMaxUnit;

    @Override
    public List<LabelImportVO> checkLabelExcel(MultipartFile file, String labelId) throws BusinessException {
        //1.文件校验
        List<LabelImportExcelVO> list;
        try {
            list = EasyExcel.read(file.getInputStream()).head(LabelImportExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写");
        }
        if (!UploadFileUtils.checkFileSize(file.getSize(), labelTemplateMaxSize, labelTemplateMaxUnit)) {
            throw new BusinessException(String.format("文件大小最多%s%s", labelTemplateMaxSize, labelTemplateMaxUnit));
        } else if (labelTemplateSize < list.size()) {
            throw new BusinessException(String.format("最多只能上传%s条数据", labelTemplateSize));
        } else if (list.size() <= 0) {
            throw new BusinessException("至少上传1条数据");
        }
        List<LabelImportVO> reList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(list)) {
            Long operationUserId = UserUtils.getUser().getId();
            String excelBatchId = DateUtils.parseDateToString(new Date(), DateUtils.DATE_TIME_FORMAT_MIN) + operationUserId;
            Set<Long> doctorIdSet = Sets.newHashSet();

            List<DlDoctorLabelResultEntity> dlDoctorLabelResultEntities = dlDoctorLabelResultMapper.selectByLabelId(labelId);
            List<Long> doctorIdInDb = dlDoctorLabelResultEntities.stream().map(DlDoctorLabelResultEntity::getDoctorId).collect(Collectors.toList());
            for (int i = 0; i < list.size(); i++) {

                LabelImportVO labelImportVO = new LabelImportVO();
                BeanUtils.copyProperties(list.get(i), labelImportVO);
                labelImportVO.setExcelBatchId(excelBatchId);
                labelImportVO.setOperationId(operationUserId);
                labelImportVO.setLineId(i);
                labelImportVO.setDoctorName(dataStrLengthDeal(list.get(i).getDoctorName(), RepresentBindDoctorVO.CHAR_LEN_TWENTY));
                labelImportVO.setDoctorId(list.get(i).getDoctorId());
                labelImportVO.setLabelId(labelId);
                //根据要求，医生信息正常即返回展示
                LabelDoctorBO checkDoctorInfo = salesManagerMapper.getDoctorInfoById(labelImportVO.getDoctorId());
                if (checkDoctorInfo != null) {
                    labelImportVO.setDoctorId(checkDoctorInfo.getDoctorId());
                    labelImportVO.setHospitalName(CharSequenceUtil.isEmpty(checkDoctorInfo.getHospitalName()) ? CharSequenceUtil.EMPTY : checkDoctorInfo.getHospitalName());
                    labelImportVO.setDoctorPhone(CharSequenceUtil.isEmpty(checkDoctorInfo.getDoctorPhone()) ? CharSequenceUtil.EMPTY : checkDoctorInfo.getDoctorPhone());
                } else {
                    labelImportVO.setHospitalName(CharSequenceUtil.EMPTY);
                    labelImportVO.setDoctorPhone(CharSequenceUtil.EMPTY);
                    labelImportVO.setDoctorId(list.get(i).getDoctorId());
                }
                if (null == list.get(i).getDoctorId() || !isNumeric(String.valueOf(list.get(i).getDoctorId()))) {
                    labelImportVO.setCheckResult("医生id不能为空");
                } else if (CharSequenceUtil.isEmpty(list.get(i).getDoctorName())) {
                    labelImportVO.setCheckResult("医生姓名不能为空");
                } else if (null == checkDoctorInfo) {
                    labelImportVO.setCheckResult("医生ID不存在");
                } else if (!String.format("%s%s", list.get(i).getDoctorId(), list.get(i).getDoctorName()).equalsIgnoreCase(String.format("%s%s", checkDoctorInfo.getDoctorId(), checkDoctorInfo.getDoctorName()))) {
                    labelImportVO.setCheckResult("医生ID和医生姓名不匹配");
                } else if (doctorIdSet.contains(list.get(i).getDoctorId())) {
                    labelImportVO.setCheckResult("数据重复");
                } else if (doctorIdInDb.contains(list.get(i).getDoctorId())) {
                    labelImportVO.setCheckResult("医生已被添加");
                } else {
                    labelImportVO.setCheckType(1);
                    List<String> tipsList = Lists.newArrayList();
                    Integer isCancel = checkDoctorInfo.getIsCancel();
                    if (YesNoEnum.isYes(isCancel)) {
                        tipsList.add("注销");
                    }

                    if (YesNoEnum.isYes(checkDoctorInfo.getAccountStatus())) {
                        tipsList.add("停用");
                    }

                    if (!YesNoEnum.isYes(checkDoctorInfo.getStatus())) {
                        tipsList.add("未认证");
                    }

                    if (2 != checkDoctorInfo.getRecordStatus()) {
                        tipsList.add("未备案");
                    }

                    if (CollUtil.isNotEmpty(tipsList)) {
                        labelImportVO.setCheckResult(String.format("通过(%s)", tipsList.stream().collect(Collectors.joining("/"))));
                    } else {
                        labelImportVO.setCheckResult("通过");
                    }
                }
                doctorIdSet.add(list.get(i).getDoctorId());
                reList.add(labelImportVO);
            }
        }
        dlDoctorLabelImportMapper.insertImportList(reList);
        return reList;
    }

    @Override
    @Transactional
    public List<DlDoctorLabelImportEntity> importLabelResult(String excelBatchId, String labelId) {
        List<DlDoctorLabelImportEntity> importList = dlDoctorLabelImportMapper.getImportList(excelBatchId);

        importList.forEach(x -> {
            if (YesNoEnum.isYes(x.getCheckType())) {
                x.setImportResult(YesNoEnum.YES.getValue());
                x.setErrorResult("已导入");
            } else {
                x.setImportResult(YesNoEnum.NO.getValue());
                x.setErrorResult(x.getCheckResult());
            }
        });

        List<DlDoctorLabelImportEntity> successList = importList.stream().filter(x -> YesNoEnum.isYes(x.getCheckType())).collect(Collectors.toList());

        successList.forEach(x -> x.setImportResult(YesNoEnum.YES.getValue()));


        successList.forEach(x -> dlDoctorLabelImportMapper.updateById(x));


        DoctorLabelRequest doctorLabelRequest = new DoctorLabelRequest();
        doctorLabelRequest.setLabelId(labelId);
        doctorLabelRequest.setDoctorIdList(successList.stream().map(DlDoctorLabelImportEntity::getDoctorId).collect(Collectors.toList()));
        doctorLabelService.batchAddDoctor(doctorLabelRequest);
        return importList;
    }

    private String dataStrLengthDeal(String str, Integer len) {
        if (str == null) {
            return "";
        } else if (str.length() > len) {
            str = str.substring(0, len);
        }
        return str;
    }

    private List<UserResponse> buildUserResponse(List<DlDoctorLabelResultEntity> dlDoctorLabelResultEntities){
        List<UserResponse> userList = new ArrayList<>();
        for (DlDoctorLabelResultEntity dlDoctorLabelResultEntity : dlDoctorLabelResultEntities) {
            UserResponse userResponse = new UserResponse();
            userResponse.setUserId(dlDoctorLabelResultEntity.getUcDoctorId().intValue());
            userResponse.setUserName(dlDoctorLabelResultEntity.getDoctorName());
            userList.add(userResponse);
        }
        return userList.stream().distinct().collect(Collectors.toList());
    }

    public OrgCountResponse getCountByLabelType(OrgCountResponse orgCountResponse) {
        orgCountResponse.setCount(dlDoctorLabelResultMapper.getCountByLabelType(LabelTypeEnum.getDataCode(orgCountResponse.getId())));
        return orgCountResponse;
    }

    public OrgCountResponse getCountByLabelInfo(DlLabelInfoEntity DlLabelInfoEntity) {
        OrgCountResponse orgCountResponse = new OrgCountResponse();
        orgCountResponse.setId(DlLabelInfoEntity.getId().intValue());
        orgCountResponse.setOrgName(DlLabelInfoEntity.getLabelName());
        orgCountResponse.setCount(dlDoctorLabelResultMapper.getCountByLabelId(DlLabelInfoEntity.getLabelId()));
        return orgCountResponse;
    }

    public static Map ConvertObjToMap(LabelAnalysisVO obj){
        Map<String,Object> reMap = new HashMap<String,Object>();
        if (obj == null)
            return null;
        Field[] fields = obj.getClass().getDeclaredFields();
        try {
            for(int i=0;i<fields.length;i++){
                try {
                    Field f = obj.getClass().getDeclaredField(fields[i].getName());
                    f.setAccessible(true);
                    Object o = f.get(obj);
                    if(o == null){
                        o = "";
                    }else{
                        o = String.valueOf(o);
                    }
                    reMap.put(fields[i].getName(), String.valueOf(o));
                } catch (NoSuchFieldException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } catch (IllegalArgumentException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } catch (IllegalAccessException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        } catch (SecurityException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return reMap;
    }
    private List<Integer> visibleStrToList(String visibleStr) {
        List<Integer> visibleList = new ArrayList<>();
        if (!Objects.equals("", visibleStr)) {
            visibleList = Arrays.stream(visibleStr.split(",")).map(l -> Integer.parseInt(l.trim())).collect(Collectors.toList());
        }
        return visibleList;
    }

    private String visibleListToStr(List<Integer> visibleList) {
        StringBuilder visibleStr = new StringBuilder("");
        if (visibleList!= null && !visibleList.isEmpty()) {
            visibleList.forEach(l -> visibleStr.append(l.toString()).append(","));
        }
        return visibleStr.toString();
    }

    private String getUserId() {
        JwtUser user = UserUtils.getUser();
        return user.getId().toString();
    }

    private String getUserName() {
        JwtUser user = UserUtils.getUser();
        return user.getUsername();
    }

    /**
     * 新增/编辑标签校验标签内容
     * @param operateType
     * @param labelType
     * @param labelName
     * @param labelDefinition
     * @throws BusinessException
     */
    private void checkLabel(Integer operateType,
                            Integer labelType,
                            String labelId,
                            String labelName,
                            String labelDefinition) throws BusinessException {
        if (Objects.equals(operateType, LabelConstant.OPERATE_TYPE_ADD)) {
            //系统标签不能手动新增
            if (Objects.equals(labelType, LabelConstant.LABEL_TYPE_SYSTEM)) {
                throw new BusinessException("系统标签不能手动新增");
            } else {
                checkLabelNameAndDef(labelName, labelDefinition);
                addLabelCheckCount(labelName);
            }
        } else if (Objects.equals(operateType, LabelConstant.OPERATE_TYPE_UPDATE)) {
            checkLabelNameAndDef(labelName, labelDefinition);
            editLabelCheckCount(labelName, labelId);
        }
    }

    /**
     * 标签名称及标签定义校验
     * 标签名（10字以内且不能有空格、不能重复）
     * 标签定义（20字以内且不能有空格）
     * @param labelName
     * @param labelDefinition
     * @throws BusinessException
     */
    private void checkLabelNameAndDef(String labelName, String labelDefinition) throws BusinessException {
        log.info("name长度{}，内容长度{}",labelName.length(),labelDefinition.length());
        if (labelName.length() > LabelConstant.LABEL_NAME_CHINESE_NUM
                || labelDefinition.length() > LabelConstant.LABEL_DEFINITION_CHINESE_NUM){
            throw new BusinessException("请检查标签名和标签定义");
        }
    }

    /**
     * 新增标签校验是否存在同名标签
     * @param labelName
     * @throws BusinessException
     */
    private void addLabelCheckCount(String labelName) throws BusinessException {
        Integer labelCount = dlLabelInfoMapper.selectLabelCountByName(labelName);
        if (labelCount > LabelConstant.LABEL_COUNT_THRESHOLD) {
            throw new BusinessException("已存在同名标签");
        }
    }

    /**
     * 修改标签校验是否存在同名标签
     * @param labelName
     * @param labelId
     * @throws BusinessException
     */
    private void editLabelCheckCount(String labelName, String labelId) throws BusinessException {
        Integer labelExistCount = dlLabelInfoMapper.selectLabelCountById(labelId);
        if (Objects.equals(labelExistCount, LabelConstant.LABEL_COUNT_THRESHOLD)) {
            throw new BusinessException("标签不存在");
        }
        Integer labelCount = dlLabelInfoMapper.selectLabelCountByIdName(labelName, labelId);
        if (labelCount > LabelConstant.LABEL_COUNT_THRESHOLD) {
            throw new BusinessException("已存在同名标签");
        }
    }

    /**
     * 删除标签校验标签是否存在
     * @param labelId
     * @throws BusinessException
     */
    private void delLabelCheckCount(String labelId) throws BusinessException {
        Integer labelExistCount = dlLabelInfoMapper.selectLabelCountById(labelId);
        if (Objects.equals(labelExistCount, LabelConstant.LABEL_COUNT_THRESHOLD)) {
            throw new BusinessException("标签不存在");
        }
    }

    /**
     * 校验医生标签是否重复添加
     * @param labelId
     * @param doctorId
     * @return
     */
    private Integer doctorLabelCheckCount(String labelId, Long doctorId) {
        return dlDoctorLabelResultMapper.selectDoctorLabelCount(labelId, doctorId);
    }

    /**
     * 操作id转名称
     * @param operation
     * @return
     */
    private String operationTypeToName(Integer operation) {
        String name;
        switch (operation) {
            case 1:
                name = "添加";
                break;
            case 2:
                name = "修改";
                break;
            case 3:
                name = "删除";
                break;
            default:
                name = "";
                break;
        }
        return name;
    }

}
