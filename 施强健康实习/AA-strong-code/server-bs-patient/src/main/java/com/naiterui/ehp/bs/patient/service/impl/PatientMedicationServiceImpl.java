package com.naiterui.ehp.bs.patient.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientMedicationService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.vo.consult.PatientMedicationVO;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientBuyMedicineVo;

/**
 * 患者够药申请
 *
 * @version 2016年4月20日 下午2:45:20 by linhf
 */
@Service
public class PatientMedicationServiceImpl implements IPatientMedicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientMedicationServiceImpl.class);
    @Autowired
    private IPatientDao patientDao;

    /**
     * 根据患者id查询患者咨询够药列表
     * PatientMedicationServiceImpl.getBuyMedicationList()
     * <p>@Param : param</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年5月4日 上午11:22:34</p>
     *
     * @return :
     */
    @Override
    public PageVO<PatientMedicationVO> getBuyMedicationList(PatientBuyMedicineVo param, PageParamVO pageParamVO) throws BusinessException {
        Patient patient = this.patientDao.get(param.getPatientId());
        if (patient == null) {
            return new PageVO<>();
        }
        Map<String, String> params = new HashMap<>();
        params.put("patientId", param.getPatientId() + "");// 患者id
        params.put("unionId", patient.getUnionId());// 患者unionId

        // 咨询申请状态：0-全部，1-待回复，2-已回复
        if (null != param.getStatus()) {
            params.put("status", param.getStatus() + "");
        } else {
            params.put("status", "0");
        }
        params.put("page", pageParamVO.getPage() + "");// 页码
        params.put("num", pageParamVO.getNum() + "");// 每页数量

        String url = ConfigKeyUtil.getString(ConfigKeyUtil.PATIENT_MEDICATION_TO_RECOMMEND);
        // 调用推荐服务：患者申请够药列表接口
        //String result = HttpRequestUtils.doPost(url, params);
        String result = RpcHttpUtils.syncCallPost(url, params).getData();
        // 解析医生端返回的够药申请列表
        return this.getMedicationVo(result);
    }

    private PageVO<PatientMedicationVO> getMedicationVo(String result) {
        PageVO<PatientMedicationVO> page = new PageVO<>();
        List<PatientMedicationVO> resultList = new ArrayList<>();

        try {
            LOGGER.info("-----------patient buy medicine list request Doctor interface result content; analysis result json error");
            JsonNode responseVo = JacksonMapper.toNode(result);
            // 校验请求返回结果是否正确
            Integer code = responseVo.findValue("code").asInt();
            if (code != ExceptionCodes.SUCCESS) {
                LOGGER.warn("----------------- patient buy medicine list ERROR ; interface ERROR; interface msg:{}",
                        responseVo.findValue("msg").toString());
                throw new BusinessException(code);
            }

            // 解析包体内容
            String dataStr = responseVo.findValue("data").toString();
            JsonNode data = JacksonMapper.toNode(dataStr);
            // 分页信息
            int pageNo = data.findValue("pageNo").intValue();
            int pageSize = data.findValue("pageSize").intValue();
            int totalCount = data.findValue("totalCount").intValue();
            String orderBy = data.findValue("orderBy").toString();

            // 获取申请详情
            String contentStr = data.findValue("result").toString();
            JsonNode content = JacksonMapper.toNode(contentStr);
            if (content == null || content.size() <= 0) {// 如果没有申请记录那么直接返回
                page = CustomizedPageConvertor.buildPageVOWithCustom(pageNo, pageSize, resultList, totalCount, orderBy);
                return page;
            }

            List<PatientMedicationVO> listContent = JacksonMapper.toList(contentStr, PatientMedicationVO.class);
            page = CustomizedPageConvertor.buildPageVOWithCustom(pageNo, pageSize, listContent, totalCount, orderBy);
        } catch (Exception e) {
            LOGGER.error("-----------patient buy medicine list ERROR ; analysis result json error", e);
        }
        return page;
    }
}
