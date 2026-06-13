package com.naiterui.ehp.bs.cms.modules.represent.service.impl;

import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.excel.EasyExcel;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.constant.ScheduleConstant;
import com.drstrong.health.common.mq.ScheduleHandleMqMsg;
import com.drstrong.health.finance.model.enums.OrgBusinessTypeEnum;
import com.drstrong.health.finance.model.enums.OrgUserTypeEnum;
import com.drstrong.health.finance.model.request.OrgChangeChangeDataRequest;
import com.drstrong.health.finance.model.request.OrgChangeDetailRequest;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import com.drstrong.health.finance.remote.api.BaseSalesRemoteApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.AssistantDTO;
import com.drstrong.health.imapi.domain.dto.DoctorDaGroupDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.vo.DoctorDaGroupVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.baseSales.utils.BaseSalesCalculationUtil;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentBindDoctorDTO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IBindingFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.plus.DoctorFacadeApiPlus;
import com.naiterui.ehp.bs.cms.modules.represent.feign.plus.ImGroupApiPlus;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.SalesManagerMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.UserInfoMapper;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserInfo;
import com.naiterui.ehp.bs.cms.modules.represent.service.ApprovalProcessService;
import com.naiterui.ehp.bs.cms.modules.represent.service.SalesManagerService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.MobileUtils;
import com.naiterui.ehp.bs.cms.modules.represent.utils.PageUtils;
import com.naiterui.ehp.bs.cms.modules.represent.utils.UploadFileUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.*;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.apache.commons.lang3.StringUtils.isNumeric;

@Service
@Slf4j
public class SalesManagerServiceImpl implements SalesManagerService {

    @Autowired
    private IBindingFeignClient bindingFeignClient;

    @Autowired
    private SalesManagerMapper salesManagerMapper;

    @Autowired
    private IStaffFeignClient staffFeignClient;

    @Resource
    private ImServiceApi imClient;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private ApprovalProcessService approvalProcessService;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private BaseSalesRemoteApi baseSalesRemoteApi;

    @Resource
    private ImGroupApiPlus imGroupApiPlus;

    @Resource
    private DoctorFacadeApiPlus doctorFacadeApiPlus;

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    @Value("${health.cms.rocketmq.topic.ad_schedule_theme}")
    private String adScheduleThemeTopic;

    @Override
    public List<RepresentBindDoctorVO> checkRepresentDoctorExcel(MultipartFile file) throws BusinessException {
        //1.文件校验
        List<RepresentBindDoctorExcelVO> list;
        try {
            list = EasyExcel.read(file.getInputStream()).head(RepresentBindDoctorExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写");
        }
        if (!UploadFileUtils.checkFileSize(file.getSize(), RepresentBindDoctorVO.FILE_MAX_SIZE, RepresentBindDoctorVO.FILE_CHECK_UNIT)) {
            throw new BusinessException("文件大小最多2M");
        } else if (RepresentBindDoctorVO.EXCEL_MAX_NUM < list.size()) {
            throw new BusinessException("最多只能上传50条数据");
        } else if (list.size() <= 0) {
            throw new BusinessException("至少上传1条数据");
        }
        Set<Long> approvalBindingDoctorSet = approvalProcessService.getApprovalBindingDoctorSet();
        List<RepresentBindDoctorVO> reList = new ArrayList<>(34);
        if (!CollectionUtils.isEmpty(list)) {
            Long operationUserId = UserUtils.getUser().getId();
            String excelBatchId = DateUtils.parseDateToString(new Date(), DateUtils.DATE_TIME_FORMAT_MIN) + operationUserId;
            for (int i = 0; i < list.size(); i++) {
                RepresentBindDoctorVO representBindDoctorVO = new RepresentBindDoctorVO();
                BeanUtils.copyProperties(list.get(i), representBindDoctorVO);
                representBindDoctorVO.setExcelBatchId(excelBatchId);
                representBindDoctorVO.setOperationId(operationUserId);
                representBindDoctorVO.setLineId(i);
                representBindDoctorVO.setErpId(dataStrLengthDeal(representBindDoctorVO.getErpId(), RepresentBindDoctorVO.CHAR_LEN_TWENTY));
                representBindDoctorVO.setRepresentName(dataStrLengthDeal(representBindDoctorVO.getRepresentName(), RepresentBindDoctorVO.CHAR_LEN_FIFTY));
                representBindDoctorVO.setDeptName(dataStrLengthDeal(representBindDoctorVO.getDeptName(), RepresentBindDoctorVO.CHAR_LEN_FIFTY));
                representBindDoctorVO.setDoctorName(dataStrLengthDeal(representBindDoctorVO.getDoctorName(), RepresentBindDoctorVO.CHAR_LEN_TWENTY));
                representBindDoctorVO.setDoctorPhone(dataStrLengthDeal(representBindDoctorVO.getDoctorPhone(), RepresentBindDoctorVO.CHAR_LEN_ELEVEN));
                //根据要求，医生信息正常即返回展示
                RepresentBindDoctorDTO checkDoctorInfo = salesManagerMapper.getDoctorInfoByPhone(representBindDoctorVO.getDoctorPhone());
                if (checkDoctorInfo != null) {
                    representBindDoctorVO.setDoctorId(checkDoctorInfo.getDoctorId());
                    representBindDoctorVO.setHospitalName(checkDoctorInfo.getHospitalName() == null ? "" : checkDoctorInfo.getHospitalName());
                    representBindDoctorVO.setDoctorCreatedAt(checkDoctorInfo.getCreatedAt());
                }
                //1、ERP编号校验：
                //（1）ERP编号为空：ERP编号不能为空
                //（2）ERP格式不为数字：ERP编号格式有误
                //（3）ERP编号不存在：ERP编号不存在
                //（4）ERP编号对应的员工姓名与表格不符：ERP编号和员工姓名不符
                //（5）ERP编号对应的ERP中员工状态为离职：该员工已离职，无法操作绑定
                //2、员工姓名：
                //（1）员工姓名为空：员工姓名不能为空
                //3、医生姓名：
                //（1）医生姓名为空：医生姓名不能为空
                //（2）医生姓名对应的的手机号与系统中不符：医生姓名和医生手机号不符
                //4、医生手机号
                //（1）手机号为空：医生手机号不能为空
                //（2）手机号格式不为11位数字：医生手机号格式有误
                //（3）手机号对应的茴茴ID不存在：医生手机号未注册
                //（4）手机号对应的茴茴ID已有绑定BD：该医生已绑定销售，无法再操作绑定
                //（5）医生有审核中的绑定状态：该医生为换绑审批状态暂时无法换绑 2023-02-20 by liping
                if (StringUtils.isEmpty(list.get(i).getErpId())) {
                    representBindDoctorVO.setCheckResult("ERP编号不能为空");
                } else if (!isNumeric(list.get(i).getErpId())) {
                    representBindDoctorVO.setCheckResult("ERP编号格式有误");
                } else if (StringUtils.isEmpty(list.get(i).getRepresentName())) {
                    representBindDoctorVO.setCheckResult("员工姓名不能为空");
                } else if (StringUtils.isEmpty(list.get(i).getDoctorName())) {
                    representBindDoctorVO.setCheckResult("医生姓名不能为空");
                } else if (StringUtils.isEmpty(representBindDoctorVO.getDoctorPhone())) {
                    representBindDoctorVO.setCheckResult("医生手机号不能为空");
                //医生手机号过长需要先截取后判断
                } else if (!MobileUtils.CheckMobilePhoneNum(representBindDoctorVO.getDoctorPhone())) {
                    representBindDoctorVO.setCheckResult("医生手机号格式有误");
                } else {
                    cn.strong.common.base.Result<cn.strong.erp.query.model.StaffVo> result = staffFeignClient.staffBaseInfo(list.get(i).getErpId());
                    if (RepresentBindDoctorVO.CLIENT_SUCCESS_CODE == result.getCode()) {
                        if (result.getData() == null) {
                            representBindDoctorVO.setCheckResult("ERP编号不存在");
                        } else if (!result.getData().getTrueName().equals(list.get(i).getRepresentName())) {
                            representBindDoctorVO.setCheckResult("ERP编号和员工姓名不符");
                        } else if (RepresentBindDoctorDTO.REPRESENT_LEAVE == result.getData().getStuffState()) {
                            representBindDoctorVO.setCheckResult("该员工已离职，无法操作绑定");
                        } else {
                            Long businessId = salesManagerMapper.getBusinessIdByErpId(list.get(i).getErpId());
                            if (businessId == null) {
                                representBindDoctorVO.setCheckResult("该员工未注册销售端账号");
                            } else if (checkDoctorInfo == null) {
                                representBindDoctorVO.setCheckResult("医生手机号未注册");
                            } else if (!checkDoctorInfo.getDoctorName().equals(list.get(i).getDoctorName())) {
                                representBindDoctorVO.setCheckResult("医生姓名和医生手机号不符");
                            } else if (checkDoctorInfo.getBusinessId() != null) {
                                representBindDoctorVO.setCheckResult("该医生已绑定销售，无法再操作绑定");
                            } else if (approvalBindingDoctorSet.contains(Long.parseLong(checkDoctorInfo.getDoctorId()))) {
                                representBindDoctorVO.setCheckResult("该医生为换绑审批状态暂时无法换绑");
                            } else {
                                representBindDoctorVO.setCheckResult("通过");
                                representBindDoctorVO.setBusinessId(businessId);
                                representBindDoctorVO.setCheckType(RepresentBindDoctorVO.SUCCESS_FLAG);
                            }
                        }
                    } else {
                        representBindDoctorVO.setCheckResult("调用ERP接口失败");
                    }
                }
                reList.add(representBindDoctorVO);
            }
        }
        salesManagerMapper.insertImportList(reList);
        return reList;
    }

    /**
     * 判断excel单元格内的字符长度并截取
     * @param str
     * @param len
     * @return
     */
    private String dataStrLengthDeal(String str, Integer len) {
        if (str == null) {
            return "";
        } else if (str.length() > len) {
            str = str.substring(0, len);
        }
        return str;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @DS(DsName.EHP)
    public List<RepresentBindDoctorVO> importCheckRepresentDoctor(String excelBatchId) {
        Long operationId = UserUtils.getUser().getId();
        List<RepresentBindDoctorVO> operateList = salesManagerMapper.getImportList(excelBatchId);
        Set<Long> approvalBindingDoctorSet = approvalProcessService.getApprovalBindingDoctorSet();
        if (operateList.size() > 0) {
            operateList.forEach(r -> {
                String lockKey = "bind_doctor_" + r.getDoctorId();
                if (RedisUtil.keyOps().getSet(lockKey, RepresentBindDoctorVO.REDIS_LOCK_VALUE) != null){
                    RedisUtil.keyOps().expire(lockKey, RepresentBindDoctorVO.REDIS_LOCK_SECOND);
                    r.setImportResult(RepresentBindDoctorVO.FAIL_FLAG);
                    r.setErrorResult("该医生已绑定销售，无法再操作绑定");
                } else {
                    RedisUtil.keyOps().expire(lockKey, RepresentBindDoctorVO.REDIS_LOCK_SECOND);
                    if (approvalBindingDoctorSet.contains(Long.parseLong(r.getDoctorId()))) {
                        r.setImportResult(RepresentBindDoctorVO.FAIL_FLAG);
                        r.setErrorResult("该医生为换绑审批状态暂时无法换绑");
                    } else if (salesManagerMapper.checkRepresentDoctorRelation(Long.parseLong(r.getDoctorId())) == 0) {
                        r.setOperationId(operationId);
                        salesManagerMapper.insertRepresentDoctorRelation(r);

                        AssistantDTO assistant = new AssistantDTO();
                        BsUserInfo bsUserInfo = userInfoMapper.selectById(r.getBusinessId());
                        assistant.setAssistantId(bsUserInfo.getUcUserId());
                        assistant.setUsername(bsUserInfo.getUserName());
                        Long doctorUcUserId = doctorMapper.getDoctorUcUserIdById(Long.parseLong(r.getDoctorId()));
                        assistant.setDoctorId(doctorUcUserId);
                        assistant.setIdentityType(6);
                        imClient.addAssistantOn(assistant);
                        callFinanceTocalculate(operationId, r.getErpId(), r.getDoctorId());

                        Result result = bindingFeignClient.addDoctor(Integer.parseInt(r.getDoctorId()),
                                operationId.intValue(),
                                r.getBusinessId().intValue(),
                                r.getErpId());
                        if (RepresentBindDoctorVO.CLIENT_SUCCESS_CODE != result.getCode()) {
                            r.setImportResult(RepresentBindDoctorVO.FAIL_FLAG);
                            r.setErrorResult(result.getMessage().length() > 255 ? result.getMessage().substring(0, 254) : result.getMessage());
                        } else {
                            r.setImportResult(RepresentBindDoctorVO.SUCCESS_FLAG);
                            bdScheduleHandleMqMsg(r);
                            //空白绑定，创建医生BD私聊群
                            ThreadUtil.execAsync(() -> {
                                log.info("异步处理医生空白绑定创建/加入私聊,doctorUcUserId:{}", doctorUcUserId);
                                handleDoctorDaGroup(doctorUcUserId, bsUserInfo);
                            });
                        }
                        prescriptionFeignClient.bdBindCreateAgreementAudit(Long.valueOf(r.getDoctorId()), r.getErpId());
                    } else {
                        r.setImportResult(RepresentBindDoctorVO.FAIL_FLAG);
                        r.setErrorResult("该医生已绑定销售，无法再操作绑定");
                    }
                }
            });
            salesManagerMapper.updateImportResult(operateList);
        }
        operateList = salesManagerMapper.getReturnList(excelBatchId);
        return operateList;
    }

    @Override
    public Page<RepresentLeaveVO> getLeaveRepresentInfoList(Integer pageNo, Integer pageSize, String searchKey) {
        searchKey = StringUtils.trim(searchKey);
        String staffSn = "";
        String trueName = "";
        if (StringUtils.isNumeric(searchKey)) {
            staffSn = searchKey;
        } else {
            trueName = searchKey;
        }
        Page<RepresentLeaveVO> representLeaveVoPage = new Page<>();
        List<RepresentLeaveVO> staffList = salesManagerMapper.getLeaveRepresentList(searchKey);
        if (staffList.size() > 0) {
            cn.strong.common.base.Result<cn.strong.common.base.Page<cn.strong.erp.query.model.StaffVo>> result = staffFeignClient.getLeavingStaffByQuery(99999, 1, trueName, staffSn, null);
            if (result.getCode() == 200 && result.getData().getDataList().size() > 0) {
                List<StaffVo> leaveStaffVoList = result.getData().getDataList();
                staffList = staffList.stream().map(m -> {
                    leaveStaffVoList.stream().filter(m2 -> Objects.equals(m.getErpId(), m2.getStaffSn())).forEach(m2 -> {
                        m.setJobName(m2.getJobName());
                        m.setDptName(m2.getDptName());
                        m.setStuffState(m2.getStuffState());
                        m.setLeaveDate(m2.getLeaveDate());
                    });
                    return m;
                }).filter(l -> l.getStuffState() != null)
                        .sorted(Comparator.comparing(RepresentLeaveVO::getLeaveDate, Comparator.nullsLast(LocalDateTime::compareTo)))
                        .collect(Collectors.toList());
            } else {
                staffList = new ArrayList<>();
            }
        }
        representLeaveVoPage.setRecords(PageUtils.startPage(staffList, pageNo, pageSize));
        representLeaveVoPage.setTotal(staffList.size());
        return representLeaveVoPage;
    }

    @Override
    public ResponseEntity searchRepresentInfoList(String searchKey) {
        searchKey = StringUtils.trim(searchKey);
        String staffSn = "";
        String trueName = "";
        //实习生，带训期，试用期，已转正，兼职，外包
        List<String> stuffStateList = Arrays.asList("01","02","03","04","07","10");
        if (StringUtils.isNumeric(searchKey) || Objects.equals("W", searchKey.substring(0,1))) {
            staffSn = searchKey;
        } else {
            trueName = searchKey;
        }
        List<SearchRepresentInfoVO> searchRepresentInfoList = salesManagerMapper.searchRepresentInfoList(searchKey);
        if (!searchRepresentInfoList.isEmpty()) {
            cn.strong.common.base.Result<cn.strong.common.base.Page<ErpStaffVo>> result = staffFeignClient.staffInfoQuery(99999, 1, staffSn, trueName, stuffStateList);
            List<ErpStaffVo> staffVoList = result.getData().getDataList();
            List<String> staffSns = staffVoList.stream().map(ErpStaffVo::getStaffSn).collect(Collectors.toList());
            searchRepresentInfoList.removeIf(l -> !staffSns.contains(l.getErpId()));
            searchRepresentInfoList = searchRepresentInfoList.stream().map(m -> {
                staffVoList.stream().filter(m2 -> Objects.equals(m.getErpId(), m2.getStaffSn())).forEach(m2 -> m.setDeptName(m2.getDptName()));
                return m;
            }).collect(Collectors.toList());
        } else {
            searchRepresentInfoList = new ArrayList<>();
        }
        return ResponseEntity.ok(searchRepresentInfoList);
    }

    @Override
    public void bdImportCheckRepresentDoctor(List<RepresentBindDoctorVO> operateList) {
        if (operateList.size() > 0) {
            operateList.forEach(r -> {
                String lockKey = "bind_doctor_" + r.getDoctorId();
                if (RedisUtil.keyOps().getSet(lockKey, RepresentBindDoctorVO.REDIS_LOCK_VALUE) != null){
                    RedisUtil.keyOps().expire(lockKey, RepresentBindDoctorVO.REDIS_LOCK_SECOND);
                    r.setImportResult(RepresentBindDoctorVO.FAIL_FLAG);
                    r.setErrorResult("该医生已绑定销售，无法再操作绑定");
                } else {
                    RedisUtil.keyOps().expire(lockKey, RepresentBindDoctorVO.REDIS_LOCK_SECOND);
                    if (salesManagerMapper.checkRepresentDoctorRelation(Long.parseLong(r.getDoctorId())) == 0) {
                        Long operationId = r.getOperationId();
                        r.setOperationId(operationId);
                        salesManagerMapper.insertRepresentDoctorRelation(r);

                        AssistantDTO assistant = new AssistantDTO();
                        BsUserInfo bsUserInfo = userInfoMapper.selectById(r.getBusinessId());
                        assistant.setAssistantId(bsUserInfo.getUcUserId());
                        assistant.setUsername(bsUserInfo.getUserName());
                        Long doctorUcUserId = doctorMapper.getDoctorUcUserIdById(Long.parseLong(r.getDoctorId()));
                        assistant.setDoctorId(doctorUcUserId);
                        assistant.setIdentityType(6);
                        imClient.addAssistantOn(assistant);

                        Result result = bindingFeignClient.addDoctor(Integer.parseInt(r.getDoctorId()),
                                operationId.intValue(),
                                r.getBusinessId().intValue(),
                                r.getErpId());
                        if (RepresentBindDoctorVO.CLIENT_SUCCESS_CODE != result.getCode()) {
                            r.setImportResult(RepresentBindDoctorVO.FAIL_FLAG);
                            r.setErrorResult(result.getMessage().length() > 255 ? result.getMessage().substring(0, 254) : result.getMessage());
                        } else {
                            r.setImportResult(RepresentBindDoctorVO.SUCCESS_FLAG);
                            bdScheduleHandleMqMsg(r);
                        }

                        //处理医生私聊群BD成员
                        ThreadUtil.execAsync(() -> {
                            log.info("异步处理医生空白绑定创建/加入私聊,医生ucId:{}", doctorUcUserId);
                            handleDoctorDaGroup(doctorUcUserId, bsUserInfo);
                        });
                    } else {
                        r.setImportResult(RepresentBindDoctorVO.FAIL_FLAG);
                        r.setErrorResult("该医生已绑定销售，无法再操作绑定");
                    }
                }
            });
        }
    }

    private void handleDoctorDaGroup(Long ucDoctorId, BsUserInfo bsUserInfo) {
        String doctorDaGroupId = imGroupApiPlus.getDoctorDaGroupId(ucDoctorId);
        if (StrUtil.isEmpty(doctorDaGroupId)) {
            //私聊群不存在，创建加入私聊群
            log.info("医生私聊群不存在,创建私聊群，ucDoctorId：{}", ucDoctorId);
            DoctorVO doctorVO = doctorFacadeApiPlus.selectByUcUserId(ucDoctorId);
            if (ObjectUtil.isNull(doctorVO)) {
                log.warn("医生空白绑定查询医生信息为空,ucDoctorId:{}", ucDoctorId);
                return;
            }
            DoctorDaGroupDTO dto = new DoctorDaGroupDTO()
                    .setDaInfo(buildDoctorDaGroupMemberDTO(bsUserInfo.getUcUserId(), GroupMemberContant.ASSISTANT, StrUtil.EMPTY, bsUserInfo.getUserName(), StrUtil.EMPTY))
                    .setDoctorOwnerInfo(buildDoctorDaGroupMemberDTO(bsUserInfo.getUcUserId(), GroupMemberContant.DOCTOR, StrUtil.EMPTY, doctorVO.getName(), ConfigUtil.getString("img.file.url") + doctorVO.getHeadUrl()));
            DoctorDaGroupVO doctorDaGroupVO = imGroupApiPlus.joinAndGetDoctorDaGroup(dto);
            log.info("医生空白绑定建私聊群成功,doctorDaGroupId:{}", doctorDaGroupVO.getGroupId());
        } else {
            if (ObjectUtil.isNotNull(bsUserInfo)) {
                //加入新BD
                imGroupApiPlus.addGroupMember(buildDoctorDaGroupMemberDTO(bsUserInfo.getUcUserId(), GroupMemberContant.ASSISTANT, doctorDaGroupId, bsUserInfo.getUserName(), StrUtil.EMPTY));
                log.info("医生空白绑定BD加入群聊成功,doctorDaGroupId:{}, bdUcId:{}", doctorDaGroupId, bsUserInfo.getUcUserId());
            }
        }
    }

    private GroupMemberDTO buildDoctorDaGroupMemberDTO(Long ucUserId, Integer identityType, String groupId, String userName, String headUrl){
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO()
                .setUserId(ucUserId).setIdentityType(identityType)
                .setGroupId(groupId).setUsername(userName).setHeadUrl(headUrl);
        return groupMemberDTO;
    }

    /**
     * 空白绑定-调用财务服务生成数据
     * @param userId
     * @param erpId
     * @param doctorId
     */
    private void callFinanceTocalculate(Long userId, String erpId, String doctorId) {
        OrgChangeRequest orgChangeRequest = new OrgChangeRequest();
        orgChangeRequest.setBusinessId(UUID.randomUUID().toString());
        orgChangeRequest.setEventCode(OrgBusinessTypeEnum.BLANK_BINDING.getValue());
        orgChangeRequest.setBusinessType(OrgBusinessTypeEnum.BLANK_BINDING.getValue());
        orgChangeRequest.setEventTime(new Date());
        orgChangeRequest.setOperatorUser(BaseSalesCalculationUtil.buildOperatorUser(userId));

        OrgChangeDetailRequest orgChangeDetailRequest = new OrgChangeDetailRequest();
        orgChangeDetailRequest.setDoctorIds(doctorId);

        orgChangeDetailRequest.setUserId(erpId);
        orgChangeDetailRequest.setUserType(OrgUserTypeEnum.STAFF_SN.getValue());

        OrgChangeChangeDataRequest after = new OrgChangeChangeDataRequest();
        after.setUserId(erpId);
        orgChangeDetailRequest.setAfter(after);

        orgChangeRequest.setEventData(orgChangeDetailRequest);
        baseSalesRemoteApi.preProcess(orgChangeRequest);
    }

    private void bdScheduleHandleMqMsg(RepresentBindDoctorVO bindDoctor){
        ScheduleHandleMqMsg mqMsg = new ScheduleHandleMqMsg();
        mqMsg.setOperationType(ScheduleConstant.NEW_BINDING);
        mqMsg.setNewRepresentId(bindDoctor.getBusinessId());
        mqMsg.setNewRepresentErpId(bindDoctor.getErpId());
        mqMsg.setClientIdList(Sets.newHashSet(Long.valueOf(bindDoctor.getDoctorId())));
        mqMessageHandler.sendMsg(adScheduleThemeTopic, MqConstant.BD_SCHEDULE_HANDLE, mqMsg);
    }
}
