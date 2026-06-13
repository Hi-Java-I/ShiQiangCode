package com.naiterui.ehp.bs.facade.stat;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import com.naiterui.ehp.bs.doctor.bo.DoctorConsultationBO;
import com.naiterui.ehp.bs.doctor.constants.BigDataInvokeConstants;
import com.naiterui.ehp.bs.doctor.dao.IBsUserInfoDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.fegin.plus.DpaCmsUserFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.bigData.BigDataDoctorConsultationResponse;
import com.naiterui.ehp.bs.doctor.reponse.workbench.DoctorConsultationResponse;
import com.naiterui.ehp.bs.doctor.request.workbench.DoctorConsultationCommonRequest;
import com.naiterui.ehp.bs.doctor.request.workbench.DoctorConsultationRequest;
import com.naiterui.ehp.bs.doctor.utils.HttpCommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author chengliangliang
 */
@Component
@Slf4j
public class DoctorConsultationFacade extends BdCommonFacade {

    @Resource
    private IBsUserInfoDao iBsUserInfoDao;

    @Resource
    private DpaCmsUserFeignPlus dpaCmsUserFeignPlus;

    @Resource
    private HttpServletRequest httpServletRequest;

    /**
     * 根据条件获取医生对应的分页数据
     *
     * @param doctorConsultationRequest 医生出诊请求参数
     * @return PageVO<DoctorConsultationResponse> 分页对象
     */
    public List<DoctorConsultationResponse> getDoctorConsultationPageList(DoctorConsultationRequest doctorConsultationRequest, Long ucUserId) {
        //检测请求的参数是否满足需求
        log.info("前端传参查询医生的出诊数据请求参数:{},当前用户ucUserId:{}", JsonUtils.toJSONString(doctorConsultationRequest), ucUserId);
        checkParams(doctorConsultationRequest);

        //设置查询的参数赋值
        setRequestCommonParams(doctorConsultationRequest);

        DoctorConsultationCommonRequest doctorConsultationCommonRequest = new DoctorConsultationCommonRequest();
        BeanUtil.copyProperties(doctorConsultationRequest, doctorConsultationCommonRequest);
        doctorConsultationCommonRequest.setLimit(doctorConsultationRequest.getSize());

        if(Objects.isNull(doctorConsultationRequest.getDeptId())){
            //如果未传部门id，查询当前人员的配置的部门id
            BsUserInfo bsUserInfo = iBsUserInfoDao.getBsUserInfoByUcId(ucUserId);
            Asserts.notNull(bsUserInfo,"健康用户表中查询不到当前人员的信息");

            List<Long> deptIdList = dpaCmsUserFeignPlus.getConfigDeptIdList(bsUserInfo.getErpId());
            if(CollectionUtils.isNotEmpty(deptIdList)) {
                doctorConsultationCommonRequest.setDeptIdList(deptIdList);
            }else{
                //查询当前登录人员的用户id
                doctorConsultationCommonRequest.setBusinessId(bsUserInfo.getId());
            }
        }else{
            //如果已选择部门就查询当前的部门
            doctorConsultationCommonRequest.setDeptIdList(Collections.singletonList(doctorConsultationRequest.getDeptId()));
        }

        //获取医生对应的出诊信息，调用大数据接口查询
        List<DoctorConsultationResponse> doctorConsultationResponseList = new ArrayList<>();

        String reqParams = JsonUtils.toJSONString(doctorConsultationCommonRequest);
        log.info("查询大数据BD对应的出诊数据,请求参数:{}", reqParams);
        String reqResult = HttpCommonUtil.sendPostRequest(reqDomain + BigDataInvokeConstants.STR_BD_CONSULT_DATA, reqParams, appId);

        List<DoctorConsultationBO> doctorConsultationBOList = getDoctorConsultationBOList(reqResult);
        if (CollectionUtils.isEmpty(doctorConsultationBOList)) {
            return doctorConsultationResponseList;
        }

        //转换对象
        return doctorConsultationBOList.stream().map(this::getDoctorConsultationResponse).collect(Collectors.toList());
    }

    /**
     * 设置参数信息赋值
     * @param doctorConsultationRequest 前端请求参数
     */
    private void setRequestCommonParams(DoctorConsultationRequest doctorConsultationRequest) {
        //判断是否传递了staffSn参数，如果已传，那么就根据这个档案号重新获取下用户的用户id(前端接口拿到的erp的档案号)
        if(StringUtils.isNotEmpty(doctorConsultationRequest.getStaffSn())){
            BsUserInfo selBsUserInfo = iBsUserInfoDao.getBsUserInfoByStaffSn(doctorConsultationRequest.getStaffSn());
            Asserts.notNull(selBsUserInfo,"健康用户表中查询不到当前人员的信息");
            doctorConsultationRequest.setBusinessId(selBsUserInfo.getId());
        }
    }



    /**
     * 检查请求的参数是否符合要求
     *
     * @param request 请求参数
     */
    private void checkParams(DoctorConsultationRequest request) {
        Asserts.notNull(request.getStartDate(), "开始时间不能为空");
        Asserts.notNull(request.getEndDate(), "结束时间不能为空");
    }

    /**
     * 将大数据的调用返回的对象转换为返回到前端的返回对象
     *
     * @param doctorConsultationBO 大数据接口返回对象
     * @return DoctorConsultationResponse
     */
    private DoctorConsultationResponse getDoctorConsultationResponse(DoctorConsultationBO doctorConsultationBO) {
        DoctorConsultationResponse doctorConsultationResponse = new DoctorConsultationResponse();
        doctorConsultationResponse.setConsultationCount(doctorConsultationBO.getConsult_cnt());
        doctorConsultationResponse.setConsultationCnt(doctorConsultationBO.getDate_cnt());
        doctorConsultationResponse.setConsultationScanCodeCount(doctorConsultationBO.getScan_cnt());
        doctorConsultationResponse.setConsultationValidScanCodeCount(doctorConsultationBO.getValid_scan_cnt());

        doctorConsultationResponse.setConsultationPrescriptionCount(doctorConsultationBO.getRecom_cnt());
        doctorConsultationResponse.setDoctorName(doctorConsultationBO.getDoctor_name());
        doctorConsultationResponse.setDoctorId(doctorConsultationBO.getDoctor_id());
        doctorConsultationResponse.setConsultationSales(doctorConsultationBO.getSales());
        return doctorConsultationResponse;
    }

    /**
     * 获取需要返回的数据列表
     *
     * @param strResult 返回结果
     * @return List<DoctorCockpitStatBO>
     */
    private List<DoctorConsultationBO> getDoctorConsultationBOList(String strResult) {
        if (StringUtils.isEmpty(strResult)) {
            return Collections.emptyList();
        }

        BigDataDoctorConsultationResponse resultResponse = JsonUtils.parseObject(strResult, BigDataDoctorConsultationResponse.class);
        if (resultResponse.success && CollectionUtils.isNotEmpty(resultResponse.getData())) {
            return resultResponse.getData();
        }
        return Collections.emptyList();
    }
}
