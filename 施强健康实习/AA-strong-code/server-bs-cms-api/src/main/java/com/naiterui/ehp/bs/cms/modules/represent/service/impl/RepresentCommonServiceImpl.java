package com.naiterui.ehp.bs.cms.modules.represent.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.Result;
import cn.hutool.json.JSONObject;
import cn.strong.crm.model.request.AddRelationRequest;
import cn.strong.letao.work.order.model.request.transfer.SaleChangeEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.constant.ScheduleConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.ScheduleHandleMqMsg;
import com.drstrong.health.common.request.prescription.BdModifyInvalidAgreementAuditReq;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.finance.model.enums.OrgBusinessTypeEnum;
import com.drstrong.health.finance.model.enums.OrgUserTypeEnum;
import com.drstrong.health.finance.model.request.OrgChangeChangeDataRequest;
import com.drstrong.health.finance.model.request.OrgChangeDetailRequest;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import com.drstrong.health.finance.remote.api.BaseSalesRemoteApi;
import com.drstrong.health.imapi.domain.dto.DoctorDaGroupDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.vo.DoctorDaGroupVO;
import com.drstrong.health.imapi.domain.vo.RemoveAssistantFailVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.ChangeAssistantDTO;
import com.naiterui.ehp.bp.bo.im.ListLongBO;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.feign.IMFeignClient;
import com.naiterui.ehp.bs.cms.common.utils.RedisKeysUtils;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.baseSales.utils.BaseSalesCalculationUtil;
import com.naiterui.ehp.bs.cms.modules.common.utils.ExcelUtil.InitDeptExcelListener;
import com.naiterui.ehp.bs.cms.modules.common.utils.ExcelUtil.InitDeptUserExcelListener;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.TimingCollectService;
import com.naiterui.ehp.bs.cms.modules.doctorList.dto.BatchDealSubTaskRequest;
import com.naiterui.ehp.bs.cms.modules.doctorList.feign.IDoctorAssistantFeignClient;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.dto.ClientInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchDeptDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchRepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IAssistantFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IBindingFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.ILetaoFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IUserFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.plus.DoctorFacadeApiPlus;
import com.naiterui.ehp.bs.cms.modules.represent.feign.plus.ImGroupApiPlus;
import com.naiterui.ehp.bs.cms.modules.represent.feign.plus.UcUserFacadeApiPlus;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.OrganizationMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.RepresentCommonMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.SalesManagerMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.UserInfoMapper;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserInfo;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserManageDeptPO;
import com.naiterui.ehp.bs.cms.modules.represent.po.RepresentDeptHistoryPO;
import com.naiterui.ehp.bs.cms.modules.represent.service.ApprovalProcessService;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.DeptUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.*;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDeptService;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/11/7
 * @Description:
 */
@Slf4j
@Service
public class RepresentCommonServiceImpl implements RepresentCommonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RepresentCommonServiceImpl.class);

    @Autowired
    private RepresentCommonMapper representCommonMapper;
    @Autowired
    private DeptMapper deptMapper;
    @Autowired
    private CMSMapper cmsMapper;
    @Autowired
    private IDeptService deptService;
    @Autowired
    private OrganizationMapper organizationMapper;
    @Autowired
    private IMFeignClient imFeignClient;
    @Autowired
    private TimingCollectService timingCollectService;
    @Autowired
    private IBindingFeignClient bindingFeignClient;
    @Autowired
    private SalesManagerMapper salesManagerMapper;
    @Autowired
    private ApprovalProcessService approvalProcessService;

    @Resource
    private ImServiceApi imClient;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private ILetaoFeignClient letaoFeignClient;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private BaseSalesRemoteApi baseSalesRemoteApi;

    @Resource
    private ImGroupApiPlus imGroupApiPlus;

    @Resource
    private UcUserFacadeApiPlus userFacadeApiPlus;

    @Resource
    private DoctorFacadeApiPlus doctorFacadeApiPlus;

    @Resource
    private IDoctorAssistantFeignClient iDoctorAssistantFeignClient;

    @Value("${health.cms.rocketmq.topic.ad_schedule_theme}")
    private String adScheduleThemeTopic;

    @Value("${file.url.read-prefix.doctor}")
    private String prefixUrl;

    @Value("${crm.addDoctor.batchSize:400}")
    private Integer crmAddDoctorBatchSize;

    @Resource
    private IUserFeignClient iUserFeignClient;

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    @Resource
    private IAssistantFeignClient iAssistantFeignClient;

    @Resource
    RedisKeysUtils redisKeysUtils;

    @Override
    public MyAndManagementDepartmentDTO getManagementDept(String erpId, Integer type) {
        MyAndManagementDepartmentDTO myAndManagementDepartmentDTO = new MyAndManagementDepartmentDTO();
        //设置管辖部门信息
        setSelfMenagementDept(erpId, myAndManagementDepartmentDTO);
        if (type != null && type == 1) {
            myAndManagementDepartmentDTO.setAllDepartmentList(deptService.queryList());
            List<UserTitle> allUserTitle = getAllUserTitle();
            myAndManagementDepartmentDTO.setAllTitle(allUserTitle);
            BsUserInfoVO bsUserInfoVO = organizationMapper.selectBsUserInfo(erpId, null);
            if (bsUserInfoVO != null) {
                Long departmentId = bsUserInfoVO.getDepartmentId();
                if (departmentId != null) {
                    Dept dept = deptMapper.selectById(departmentId);
                    if (dept != null) {
                        myAndManagementDepartmentDTO.setMyBelongDeptName(dept.getName());
                    }
                }
                List<UserTitle> userTitleList = allUserTitle.stream().filter(a -> a.equals(bsUserInfoVO.getTitleId())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(userTitleList)) {
                    myAndManagementDepartmentDTO.setManagementFlag(userTitleList.get(0).getManagementFlag());
                }
            }
        }
        return myAndManagementDepartmentDTO;
    }

    @Override
    @Cacheable(value = CacheConstants.ADMIN_LIST, key = "#erpId")
    public Boolean getIsAdmin(String erpId) {
        return representCommonMapper.selectIsAdmin(erpId) != null;
    }

    @Override
    public List<Dept> getDeptDirectlyUnder(String erpId) {
        BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
        bsUserManageDeptPO.setErpId(erpId);
        bsUserManageDeptPO.setDeptDirectlyUnderStatus(OtherContants.YES);
        Set<Long> deptDirectlyIdSet = cmsMapper.selectManagementDeptIdSet(bsUserManageDeptPO);
        if (CollectionUtils.isNotEmpty(deptDirectlyIdSet)) {
            return deptMapper.getByIds(deptDirectlyIdSet);
        }
        return new ArrayList<>(0);
    }

    @Override
    public Page<ClientInfoDTO> getRepresentClient(Long representId, Integer pageNo, Integer pageSize) {
        //处理分页数据
        PageParamsVO pageParamsVO = new PageParamsVO();
        pageParamsVO.setPageNo(pageNo);
        pageParamsVO.setPageSize(pageSize);

        return representCommonMapper.getRepresentClient(pageParamsVO.getPage(), representId);
    }

    @Override
    public List<SearchRepresentInfoDTO> searchRepresentInfoList(String key) {
        key = StringUtils.trim(key);
        List<RepresentInfoDTO> representInfoDTOList = representCommonMapper.searchRepresentInfoList(key);
        List<SearchRepresentInfoDTO> representNameAndErpIdList = new ArrayList<>();
        representInfoDTOList.forEach(r -> representNameAndErpIdList.add(new SearchRepresentInfoDTO(r.getRepresentId(), r.getRepresentName() + "（" + r.getErpId() + "）")));
        return representNameAndErpIdList;
    }

    @Override
    public List<SearchDeptDTO> searchDeptInfoList(String key) {
        List<Dept> deptList = deptService.queryList();
        return DeptUtils.searchDeptList(deptList, key);

    }

    @Override
    public String checkBindIsApproval(ModifyClientVO modifyClient) {
        List<Long> clientIdList = new ArrayList<>(modifyClient.getClientIdList());
        Set<Long> approvalBindingDoctorSet = approvalProcessService.getApprovalBindingDoctorSet();
        for (int i = 0; i < clientIdList.size(); i++) {
            if (approvalBindingDoctorSet.contains(clientIdList.get(i))) {
                DoctorInfoDTO dto = doctorMapper.getDoctorInfoById(clientIdList.get(i));
                return dto.getDoctorName() + "医生为换绑审批状态暂时无法换绑";
            }
        }
        return null;
    }

    @Override
    @DS(DsName.EHP)
    @Transactional(rollbackFor = Exception.class)
    public void modifyClient(ModifyClientVO modifyClient) throws BusinessException {
        Long userId;
        if (Objects.isNull(modifyClient.getUcUserId())) {
            JwtUser user = UserUtils.getUser();
            userId = user.getId();
        } else {
            userId = modifyClient.getUcUserId();
            userId= Long.valueOf(StringUtils.join("999999"+ userId));
        }
        Long newRepresentId = modifyClient.getNewRepresentId();
        String erpId = modifyClient.getNewRepresentErpId();
        Set<Long> clientIdList = modifyClient.getClientIdList();
        int operatePreSize = clientIdList.size();
        if (CollectionUtils.isNotEmpty(clientIdList)) {
            // 2023-03-21 换绑停止更新operations_data_center_collect，employee_data_center_collect表
            /*CountDownLatch latch = new CountDownLatch(2);
            //换绑之前执行汇总定时任务(SQL待优化)
            AsynUtils.executor.execute(() -> {
                timingCollectService.operationSummary(null, null);
                latch.countDown();
            });
            AsynUtils.executor.execute(() -> {
                timingCollectService.salesSummary(null, null);
                latch.countDown();
            });
            try {
                latch.await();
            } catch (InterruptedException e) {
                e.printStackTrace();
                throw new BusinessException("运营定时汇总任务出错");
            }*/
            if (ModifyClientVO.NOT_SELECT_REPRESENT.equals(modifyClient.getBindCheck())) {
                //解除医生与原代表关系
                removeRelation(userId, clientIdList);
                //获取工单,处理子工单
                delSubTaskRecord(modifyClient);
                //bd 换绑工单失效
                letaoLose(modifyClient,null);
                if (Objects.isNull(modifyClient.getUcUserId())) {
                    callFinanceTocalculate(OrgBusinessTypeEnum.UNBIND.getValue(), modifyClient.getOldRepresentId(), userId, null, clientIdList);
                }
            } else if (ModifyClientVO.SELECT_REPRESENT.equals(modifyClient.getBindCheck()) && !"".equals(erpId) && newRepresentId != null) {
                //校验是否绑定的原来的账号
                Long oldRepresentId = organizationMapper.selectDoctorRepresent(clientIdList);
                if (oldRepresentId.equals(newRepresentId)) {
                    throw new BusinessException("不能换绑至同一员工");
                }
                //解除医生与原代表关系
                removeRelation(userId, clientIdList);
                //插入新的代表和医生的关系
                RepresentBindDoctorVO representBindDoctorVO = new RepresentBindDoctorVO();
                representBindDoctorVO.setBusinessId(newRepresentId);
                representBindDoctorVO.setOperationId(userId);
                clientIdList.forEach(l -> {
                    String lockKey = "bind_doctor_" + l.toString();
                    if (RedisUtil.keyOps().getSet(lockKey, RepresentBindDoctorVO.REDIS_LOCK_VALUE) != null) {
                        RedisUtil.keyOps().expire(lockKey, RepresentBindDoctorVO.REDIS_LOCK_SECOND);
                        clientIdList.remove(l);
                    } else {
                        RedisUtil.keyOps().expire(lockKey, RepresentBindDoctorVO.REDIS_LOCK_SECOND);
                        representBindDoctorVO.setDoctorId(l.toString());
                        salesManagerMapper.insertRepresentDoctorRelation(representBindDoctorVO);
                    }
                });

                if (Objects.isNull(modifyClient.getUcUserId())) {
                    callFinanceTocalculate(OrgBusinessTypeEnum.CHANGE_BINDING.getValue(), modifyClient.getOldRepresentId(), userId, erpId, clientIdList);
                }
                //调用CRM接口
                if (clientIdList.size() > 0) {
                    List<AddRelationRequest> addRelationRequests = new ArrayList<>();
                    Long finalUserId = userId;
                    clientIdList.forEach(l -> {
                        AddRelationRequest addRelationRequest = new AddRelationRequest();
                        addRelationRequest.setCreatedBy(finalUserId);
                        addRelationRequest.setBindUserId(l);
                        addRelationRequest.setStaffSn(erpId);
                        addRelationRequest.setOwnerId(newRepresentId);
                        addRelationRequests.add(addRelationRequest);
                    });
                    if (CollUtil.isNotEmpty(addRelationRequests)) {
                        List<List<AddRelationRequest>> addRelationList = CollUtil.split(addRelationRequests, crmAddDoctorBatchSize);
                        log.info("当前配置批次数量：{}", crmAddDoctorBatchSize);
                        addRelationList.forEach(x -> {
                            bindingFeignClient.batchAddDoctor(x);
                            log.info("当前成功过数量：{}", x.size());
                        });

                    }


                }
                if (operatePreSize != clientIdList.size()) {
                    throw new BusinessException("请勿同时换绑同一个医生");
                }
                //获取工单,处理子工单
                delSubTaskRecord(modifyClient);
                //乐淘工单失效
                //失效原来的工单。并且将新绑定的bd重新生成原有bd没有完成的工单(医生注册工单)
                com.drstrong.health.common.model.Result<UserVO> result = iUserFeignClient.getUserByIdAndType(newRepresentId, AccountTypeEnum.ASSISTANT.getValue());
                log.info("查询bd={},基本信息={}",newRepresentId,JSON.toJSONString(result.getData()));
                UserVO userVO=null;
                if (Objects.nonNull(result.getData())){
                    userVO =result.getData();
                }
                letaoLose(modifyClient,userVO);
            } else {
                throw new BusinessException("请选择绑定员工");
            }
            BdModifyInvalidAgreementAuditReq auditReq = BdModifyInvalidAgreementAuditReq.builder()
                    .doctorIdList(modifyClient.getClientIdList().stream().collect(Collectors.toList()))
                    .oldRepresentId(modifyClient.getOldRepresentId())
                    .newRepresentErpId(modifyClient.getNewRepresentErpId())
                    .bindFlag(modifyClient.getBindCheck().equals(ModifyClientVO.SELECT_REPRESENT))
                    .build();
            prescriptionFeignClient.bdModifyInvalidAgreementAudit(auditReq);
            bdScheduleHandleMqMsg(modifyClient);
        } else {
            throw new BusinessException("请选择需要换绑的医生");
        }
    }

    private void delSubTaskRecord(ModifyClientVO modifyClient) {
        try {
            BsUserInfo bsUserInfo = userInfoMapper.selectById(modifyClient.getOldRepresentId());
            Set<Long> doctorUcUserIds = doctorMapper.getDoctorUcUserIdsByList(modifyClient.getClientIdList());
            SaleChangeEventReq saleChangeEventReq = new SaleChangeEventReq();
            saleChangeEventReq.setDoctorIdList(new ArrayList<>(doctorUcUserIds));
            saleChangeEventReq.setBelongUserErpSn(bsUserInfo.getErpId());
            saleChangeEventReq.setRequestId(IdWorker.getId());
            saleChangeEventReq.setEventName("saleChangeEvent");
            saleChangeEventReq.setTenantId(1);
            saleChangeEventReq.setBelongUserId(bsUserInfo.getUcUserId());
            Result<List<WorkOrderInfoRespDto>> listResult = letaoFeignClient.queryWorkOrderByBD(saleChangeEventReq);
            log.info("获取工单信息listResult：{}",JSON.toJSONString(listResult));
            if (Objects.nonNull(listResult) && CollectionUtils.isNotEmpty(listResult.getData())) {
                //调用失效接口
                BatchDealSubTaskRequest batchDealSubTaskRequest = new BatchDealSubTaskRequest();
                List<WorkOrderInfoRespDto> data = listResult.getData();
                batchDealSubTaskRequest.setOrderList(data.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList()));
                batchDealSubTaskRequest.setStatus(OtherContants.THIRD_INTEGER);
                batchDealSubTaskRequest.setType(OtherContants.SEVEN_INTEGER);
                iDoctorAssistantFeignClient.dealSubTaskStatusByOrderId(batchDealSubTaskRequest);
            }
        } catch (Exception e) {
            log.info("处理子待办报错：e", JSON.toJSONString(e));
        }
    }

    /**
     * 换绑，解绑-调用财务服务生成数据
     *
     * @param eventCode
     * @param oldRepresentId
     * @param userId
     * @param erpId
     * @param clientIdList
     */
    private void callFinanceTocalculate(String eventCode, Long oldRepresentId, Long userId, String erpId, Set<Long> clientIdList) {
        OrgChangeRequest orgChangeRequest = new OrgChangeRequest();
        orgChangeRequest.setBusinessId(UUID.randomUUID().toString());
        orgChangeRequest.setEventCode(eventCode);
        orgChangeRequest.setBusinessType(eventCode);
        orgChangeRequest.setEventTime(new Date());
        orgChangeRequest.setOperatorUser(BaseSalesCalculationUtil.buildOperatorUser(userId));

        OrgChangeDetailRequest orgChangeDetailRequest = new OrgChangeDetailRequest();
        String doctorIds = BaseSalesCalculationUtil.longSetChangeToStr(clientIdList);
        orgChangeDetailRequest.setDoctorIds(doctorIds);
        if (Objects.equals(eventCode, OrgBusinessTypeEnum.CHANGE_BINDING.getValue())) {
            orgChangeDetailRequest.setUserId(erpId);
            orgChangeDetailRequest.setUserType(OrgUserTypeEnum.STAFF_SN.getValue());

            OrgChangeChangeDataRequest before = new OrgChangeChangeDataRequest();
            String beforeErpId = salesManagerMapper.getErpIdByBusinessId(oldRepresentId);
            before.setUserId(beforeErpId);
            orgChangeDetailRequest.setBefore(before);

            OrgChangeChangeDataRequest after = new OrgChangeChangeDataRequest();
            after.setUserId(erpId);
            orgChangeDetailRequest.setAfter(after);
        } else if (Objects.equals(eventCode, OrgBusinessTypeEnum.UNBIND.getValue())) {
            OrgChangeChangeDataRequest before = new OrgChangeChangeDataRequest();
            String beforeErpId = salesManagerMapper.getErpIdByBusinessId(oldRepresentId);
            before.setUserId(beforeErpId);
            orgChangeDetailRequest.setBefore(before);
        }
        orgChangeRequest.setEventData(orgChangeDetailRequest);
        baseSalesRemoteApi.preProcess(orgChangeRequest);
    }

    /**
     * 乐桃工单失效
     *
     * @param modifyClient
     */
    private void letaoLose(ModifyClientVO modifyClient,UserVO vo) {
        try {
            SaleChangeEventReq saleChangeEventReq = new SaleChangeEventReq();
            //获取旧的医助信息
            BsUserInfo bsUserInfo = userInfoMapper.selectById(modifyClient.getOldRepresentId());
            Set<Long> doctorUcUserIds = doctorMapper.getDoctorUcUserIdsByList(modifyClient.getClientIdList());
            saleChangeEventReq.setDoctorIdList(new ArrayList<>(doctorUcUserIds));
            saleChangeEventReq.setBelongUserErpSn(bsUserInfo.getErpId());
            saleChangeEventReq.setRequestId(IdWorker.getId());
            saleChangeEventReq.setEventName("saleChangeEvent");
            saleChangeEventReq.setTenantId(1);
            saleChangeEventReq.setBelongUserId(bsUserInfo.getUcUserId());
            if (Objects.nonNull(vo)){
                saleChangeEventReq.setNewBelongUserErpSn(vo.getErpId());
                saleChangeEventReq.setNewBelongUserId(vo.getUcUserId());
                saleChangeEventReq.setNewBelongUserName(vo.getName());
            }
            if (CollectionUtils.isNotEmpty(doctorUcUserIds)) {
                log.info("开始调用乐桃bd 换绑工单失效:{}", saleChangeEventReq);
                JSONObject response = letaoFeignClient.workOrderEvent(saleChangeEventReq);
                log.info("中台接口 response : {}", JSON.toJSONString(response));
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("销售 工单失效 失败 :{}", e);
        }
    }
    //解除医生与原代表关系
    private void removeRelation(Long userId, Set<Long> clientIdList) {
        log.info("代表换绑医生解绑,doctorIdSet:{},userId:{}", JSON.toJSONString(clientIdList), userId);
        //解除医生与原代表关系
        organizationMapper.removeRepresentDoctorRelation(userId, clientIdList);
        List<Long> doctorIdList = new ArrayList<>(clientIdList);
        bindingFeignClient.batchDeleteDoctor(doctorIdList);
    }


    @Override
    public void modifyIMGroup(String bindCheck, Long oldRepresentId, Long newRepresentId, Set<Long> doctorIdSet) throws BusinessException {
        //老医助
        BsUserInfo oldBsUserInfo = userInfoMapper.selectById(oldRepresentId);
        if (ModifyClientVO.SELECT_REPRESENT.equals(bindCheck)) {
            //新医助
            BsUserInfo newBsUserInfo = userInfoMapper.selectById(newRepresentId);
            if (CollectionUtils.isNotEmpty(doctorIdSet)) {
                //处理医药代表和医生聊天群组关系
                ListLongBO listLongBO = new ListLongBO();
                listLongBO.setLongs(new ArrayList<>(doctorIdSet));
                //去除过去的Im
                //imFeignClient.modifyGroup(listLongBO);
                for (Long doctorId : doctorIdSet) {
                    ChangeAssistantDTO changeAssistantDTO = new ChangeAssistantDTO();
                    changeAssistantDTO.setAssistantId(newBsUserInfo.getUcUserId());
                    changeAssistantDTO.setOriginalAssistantId(oldBsUserInfo.getUcUserId());
                    changeAssistantDTO.setIdentityType(6);
                    changeAssistantDTO.setUsername(newBsUserInfo.getUserName());
                    Long doctorUcUserId = doctorMapper.getDoctorUcUserIdById(doctorId);
                    changeAssistantDTO.setDoctorId(doctorUcUserId);
                    log.info("换绑医助发送im消息到:{}", JSON.toJSONString(changeAssistantDTO));
                    CommonResponse<Void> commonResponse = imClient.changeAssistant(changeAssistantDTO);
                    if (!commonResponse.isSuccess()) {
                        throw new BusinessException(commonResponse.getMsg());
                    }
                }
            }
        } else {
            Set<Long> doctorUcUserIds = doctorMapper.getDoctorUcUserIdsByList(doctorIdSet);
            for (Long doctorUcUserId : doctorUcUserIds) {
                CommonResponse<List<RemoveAssistantFailVO>> commonResponse = imClient.removeAssistantFromGroupAndPrivateGroup(doctorUcUserId, oldBsUserInfo.getUcUserId());
                if (!commonResponse.isSuccess()) {
                    throw new BusinessException(commonResponse.getMsg());
                }
            }

        }
    }

    @Override
    @Cacheable(value = CacheConstants.BS_USER_TITLE_LIST)
    public List<UserTitle> getAllUserTitle() {
        return this.cmsMapper.selectAllUserTitle();
    }

    @Override
//    @CacheEvict(value = CacheConstants.DEPT_LIST, allEntries = true)
    public void initDept() throws FileNotFoundException {
//        String readPath = "d://erp.xlsx";
        String readPath = "/tmp/erp.xlsx";
        try {
            EasyExcel.read(readPath, InitDeptVO.class, new InitDeptExcelListener()).sheet(0).doRead();
            EasyExcel.read(readPath, InitDeptUserVO.class, new InitDeptUserExcelListener()).sheet(1).doRead();
        } catch (Exception e) {
            log.error("initDept ERROR:", e);
        }
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.DEPT_LIST));
    }

    @Override
    public void saveRepresentDeptHistory(RepresentDeptHistoryPO po) {
        cmsMapper.saveRepresentDeptHistory(po);
    }

    /**
     * 设置管辖部门信息
     *
     * @param erpId
     * @return
     */
    private void setSelfMenagementDept(String erpId, MyAndManagementDepartmentDTO myAndManagementDepartmentDTO) {
        BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
        bsUserManageDeptPO.setErpId(erpId);
        //代表管辖部门
        List<Dept> managementDeptList;
        //超管
        if (getIsAdmin(erpId)) {
            managementDeptList = deptMapper.getAllSelect();
        } else {
            managementDeptList = cmsMapper.selectManagementDept(bsUserManageDeptPO);
        }

        if (CollectionUtils.isEmpty(managementDeptList)) {
            return;
        }
        Set<Long> managementDeptIdSet = managementDeptList.stream().map(Dept::getId).collect(Collectors.toSet());
        List<Dept> deptList = deptMapper.getAllSelect();
        deptList.forEach(a -> {
            if (managementDeptIdSet.contains(a.getId())) {
                a.setManagementDepartment(true);
            }
        });
        myAndManagementDepartmentDTO.setAllDepartmentList(BaseTree.listToTree(deptList));
        myAndManagementDepartmentDTO.setManagementDepartmentList(managementDeptList);
    }

    @Override
    public void exitGroup(ModifyClientVO modifyClientVO) throws BusinessException {
        BsUserInfo bsUserInfo = userInfoMapper.selectById(modifyClientVO.getOldRepresentId());
        List<Long> bdTeamIds = doctorFeignClient.getBdTeamIds(bsUserInfo.getUcUserId(), new ArrayList<>(modifyClientVO.getClientIdList()));
        LOGGER.error("医助换绑退团teamId:{}", bdTeamIds);
        if (bdTeamIds != null && bdTeamIds.size() > 0) {
            bdTeamIds.forEach(teamId -> {
                try {
                    doctorFeignClient.exitGroup(bsUserInfo.getUcUserId(), teamId, UserTypeEnum.ASSISTANT.getValue());
                } catch (BusinessException e) {
                    LOGGER.error("换绑退团异常：teamId:{},memberId:{},message:{}", teamId, modifyClientVO.getOldRepresentId(), e.getMsg());
                }
            });
        }

        //处理医生私聊群BD成员
        ThreadUtil.execAsync(() -> {
            handleDoctorDaGroupMember(modifyClientVO);
        });
    }

    private void handleDoctorDaGroupMember(ModifyClientVO modifyClientVO) {
        log.info("处理BD换绑医生私聊群,oldBdId:{},newBdId:{}, doctorIds:{}", modifyClientVO.getOldRepresentId(), modifyClientVO.getNewRepresentId(), modifyClientVO.getClientIdList());
        Set<Long> clientIdList = modifyClientVO.getClientIdList();
        if (CollUtil.isEmpty(clientIdList)) {
            log.warn("换绑医生ID为空,modifyClientVO:{}", modifyClientVO);
            return;
        }
        List<DoctorVO> doctorVOList = doctorFacadeApiPlus.selectByDoctorIdList(ListUtil.toList(clientIdList));
        if (CollUtil.isEmpty(doctorVOList)) {
            return;
        }

        List<Long> businessIds = new ArrayList<>();
        businessIds.add(modifyClientVO.getOldRepresentId());
        businessIds.add(modifyClientVO.getNewRepresentId());

        doctorVOList.forEach(doctorVO -> {
            String doctorDaGroupId = imGroupApiPlus.getDoctorDaGroupId(doctorVO.getUcUserId());
            Map<Long, com.drstrong.health.user.vo.BsUserInfoVO> userInfoVOMap = userFacadeApiPlus.selectBdByIds(businessIds);
            com.drstrong.health.user.vo.BsUserInfoVO newBd = userInfoVOMap.get(modifyClientVO.getNewRepresentId());
            if (StrUtil.isEmpty(doctorDaGroupId)) {
                //私聊群不存在，创建加入私聊群
                DoctorDaGroupDTO dto = new DoctorDaGroupDTO()
                        .setDaInfo(buildDoctorDaGroupMemberDTO(StrUtil.EMPTY, newBd.getUcUserId(), GroupMemberContant.ASSISTANT, newBd.getUserName(), StrUtil.EMPTY))
                        .setDoctorOwnerInfo(buildDoctorDaGroupMemberDTO(StrUtil.EMPTY, doctorVO.getUcUserId(), GroupMemberContant.DOCTOR, doctorVO.getName(), prefixUrl + doctorVO.getHeadUrl()));
                DoctorDaGroupVO doctorDaGroupVO = imGroupApiPlus.joinAndGetDoctorDaGroup(dto);
                log.info("换绑创建医生私聊群成功,doctorDaGroupId:{}", doctorDaGroupVO.getGroupId());
            } else {
                com.drstrong.health.user.vo.BsUserInfoVO oldBd = userInfoVOMap.get(modifyClientVO.getOldRepresentId());
                if (ObjectUtil.isNotNull(oldBd)) {
                    //移出老BD
                    imGroupApiPlus.removeGroupMember(doctorDaGroupId, oldBd.getUcUserId(), UserTypeEnum.ASSISTANT);
                    log.info("换绑老BD移出群聊成功,doctorDaGroupId:{}, oldBdUcId:{}", doctorDaGroupId, oldBd.getUcUserId());
                }
                if (ObjectUtil.isNotNull(newBd)) {
                    //加入新BD
                    imGroupApiPlus.addGroupMember(buildDoctorDaGroupMemberDTO(doctorDaGroupId, newBd.getUcUserId(), GroupMemberContant.ASSISTANT, newBd.getUserName(), StrUtil.EMPTY));
                    log.info("换绑新BD加入群聊成功,doctorDaGroupId:{}, newBdUcId:{}", doctorDaGroupId, newBd.getUcUserId());
                }
            }
        });
    }

    private void bdScheduleHandleMqMsg(ModifyClientVO modifyClient) {
        ScheduleHandleMqMsg mqMsg = BeanMapper.map(modifyClient, ScheduleHandleMqMsg.class);
        if (ModifyClientVO.NOT_SELECT_REPRESENT.equals(modifyClient.getBindCheck())) {
            mqMsg.setOperationType(ScheduleConstant.UN_BINDING);
        } else if (ModifyClientVO.SELECT_REPRESENT.equals(modifyClient.getBindCheck())) {
            mqMsg.setOperationType(ScheduleConstant.REBINDING);
        }
        mqMessageHandler.sendMsg(adScheduleThemeTopic, MqConstant.BD_SCHEDULE_HANDLE, mqMsg);
    }

    private GroupMemberDTO buildDoctorDaGroupMemberDTO(String groupId, Long ucUserId, Integer identityType, String userName, String headUrl){
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO().setGroupId(groupId)
                .setUserId(ucUserId).setIdentityType(identityType)
                .setUsername(userName).setHeadUrl(headUrl);
        return groupMemberDTO;
    }
}