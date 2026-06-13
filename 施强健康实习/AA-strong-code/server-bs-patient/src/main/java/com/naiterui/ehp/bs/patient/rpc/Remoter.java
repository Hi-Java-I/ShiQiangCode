package com.naiterui.ehp.bs.patient.rpc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.cms.ConsultActivityBO;
import com.naiterui.ehp.bp.bo.cms.ConsultActivityDoctorBO;
import com.naiterui.ehp.bp.bo.consult.DoctorOrderTotalBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorBasicInfoBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorDetailInfoBO;
import com.naiterui.ehp.bp.bo.emr.consult.ConsultRoomOrderBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.serve.AreaBO;
import com.naiterui.ehp.bp.bo.serve.InquiryDoctorBO;
import com.naiterui.ehp.bp.bo.serve.MedicalChargeBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bp.utils.net.rpc.NaiteruiResultTransfer;
import com.naiterui.ehp.bp.utils.qr.WeixinResponseData;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;

/**
 * 远程服务调用
 *
 * @author lichaopi
 * @since 2.16.0
 */
@Service
public class Remoter extends BaseRemoter implements IRemoter {
    private static final Logger LOGGER = LoggerFactory.getLogger(Remoter.class);
    @Autowired
    protected NaiteruiResultTransfer commonResultTeansfer;

    @Override
    public ConsultActivityBO getConsultActivityById(Long consultActivityId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("activityId", consultActivityId.toString());
        String url = this.remoterConfig.getCmsConsultActivity();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        ConsultActivityBO bo = super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, ConsultActivityBO.class);
        return bo;
    }

    @SuppressWarnings("unchecked")
    @Override
    public PageVO<ConsultActivityDoctorBO> getConsultActivityDoctorByPage(Long consultActivityId, int page, int num) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("activityId", consultActivityId.toString());
        params.put("page", page + "");
        params.put("num", num + "");

        String url = this.remoterConfig.getCmsConsultActivityDoctor();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        List<ConsultActivityDoctorBO> doctorBOList = new ArrayList<ConsultActivityDoctorBO>();

        PageVO<HashMap<String, Object>> pageVOMap = super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, PageVO.class);
        List<HashMap<String, Object>> mapList = pageVOMap.getResult();
        if (mapList != null) {
            for (HashMap<String, Object> map : mapList) {
                if (map.get("doctorId") != null) {
                    ConsultActivityDoctorBO bo = new ConsultActivityDoctorBO();
                    // 当不超过Integer的限制会默认转成Integer,超过之后会转成long,所以应该不会
                    Long doctorId = ((Integer) map.get("doctorId")).longValue();
                    bo.setDoctorId(doctorId);
                    doctorBOList.add(bo);
                }

            }
        }
        PageVO<ConsultActivityDoctorBO> pageVO = CustomizedPageConvertor.buildPageVOWithCustom(pageVOMap.getPageNo(), pageVOMap.getPageSize(),
                doctorBOList, pageVOMap.getTotalCount());
        return pageVO;
    }

    @Override
    public ConsultActivityDoctorBO getConsultActivityDoctorCost(Long consultActivityId, Long doctorId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("activityId", consultActivityId.toString());
        params.put("doctorId", doctorId.toString());

        String url = this.remoterConfig.getCmsConsultActivityDoctorCost();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        ConsultActivityDoctorBO bo = super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, ConsultActivityDoctorBO.class);
        return bo;
    }

    @Override
    public String getNegativeComment(String sessionId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("sessionId", sessionId);
        String url = this.remoterConfig.getConsultRoomNegativeCommentUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        return super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, String.class);
    }

    @Override
    public ConsultRoomOrderBO getConsultRoomOrderBySessionId(String sessionId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("sessionId", sessionId);
        String url = this.remoterConfig.getConsultRoomOrderStatusUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        return super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, ConsultRoomOrderBO.class);
    }

    @Override
    public MedicalChargeBO getDoctorCharge(Long doctorId, Long patientId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("patientId", patientId.toString());
        params.put("doctorIds", doctorId.toString());

        String url = this.remoterConfig.getDoctorChargeUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        MedicalChargeBO bo = super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, MedicalChargeBO.class);
        return bo;
    }

    @Override
    public List<AreaBO> getDoctorCityList(Integer departmentId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        if (departmentId != null) {
            params.put("departmentId", departmentId.toString());
        }

        String url = this.remoterConfig.getDoctorCityListUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        List<AreaBO> boList = super.naiteruiResultTeansfer.transferHttpVO2List(url, params, resultVO, AreaBO.class);
        return boList;
    }

    @Override
    public PageVO<InquiryDoctorBO> getOptionalDoctorList(Integer departmentId, Integer cityId, Integer titleId, PageParamVO pageParamVO)
            throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        if (departmentId != null) {
            params.put("departmentId", departmentId.toString());
        }
        if (cityId != null) {
            params.put("provinceId", cityId.toString());
        }
        if (titleId != null) {
            params.put("titleId", titleId.toString());
        }
        if (pageParamVO != null) {
            params.put("page", pageParamVO.getPage() + "");
            params.put("num", pageParamVO.getNum() + "");
            params.put("offset", pageParamVO.getOffset() + "");
        }

        String url = this.remoterConfig.getDoctorOptionalListUrl();
        PageVO<InquiryDoctorBO> boList = (PageVO<InquiryDoctorBO>) this.commonResultTeansfer.post2Type(url, params, PageVO.class,
                                                                                                       InquiryDoctorBO.class);
        return boList;
    }

    @Override
    public List<DoctorOrderTotalBO> getDoctorOrderTotalList(Set<Long> doctorIdSet) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        String doctorIds = StringUtil.convertCollection(doctorIdSet);
        params.put("doctorIdSet", doctorIds);
        String url = this.remoterConfig.getConsultOrderTotalUrl();
        List<DoctorOrderTotalBO> boList = this.commonResultTeansfer.post2List(url, params, DoctorOrderTotalBO.class);
        return boList;
    }

    @Override
    public ConsultRoomOrderBO queryConsultRoomOrderBO(String sessionId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("sessionId", sessionId);
        String url = ConfigKeyUtil.getString(ConfigKeyUtil.CONSULTROOM_ORDER_QUERY);
        ConsultRoomOrderBO consultRoomOrderBO = this.commonResultTeansfer.post2Bean(url, params, ConsultRoomOrderBO.class);
        return consultRoomOrderBO;
    }

    @Override
    public void addDoctorDefaultMessageCharge(Long patientId, Long doctorId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("patientId", patientId.toString());
        params.put("doctorId", doctorId.toString());

        String url = this.remoterConfig.getAddDoctorMessageChargeUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, Void.class);
    }

    @Override
    public DoctorDetailInfoBO getDoctorDetailInfo(Long doctorId) throws BusinessException {
        Map<String, String> params = new HashMap<String, String>();
        params.put("doctorId", doctorId.toString());

        String url = this.remoterConfig.getDoctorDetailUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        DoctorDetailInfoBO detail = super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, DoctorDetailInfoBO.class);
        return detail;
    }

    @Override
    public WeixinResponseData createDoctorCustomQrcode(Long doctorId, Long qrcodeId) throws BusinessException {

        Map<String, String> params = new HashMap<String, String>();
        params.put("doctorId", doctorId.toString());
        params.put("activityId", qrcodeId.toString());

        String url = this.remoterConfig.getDoctorCustomQrcodeUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        WeixinResponseData detail = super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, WeixinResponseData.class);
        return detail;
    }

    @Override
    public List<DoctorBasicInfoBO> getDoctorBasicInfo(Set<Long> idSet) {
        Map<String, String> params = new HashMap<>();
        String drIds = "";
        try {
            drIds = JacksonMapper.toJson(idSet);
            params.put("doctorIds", drIds);
            String url = this.remoterConfig.getDoctorBasicInfoUrl();
            HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
            return super.naiteruiResultTeansfer.transferHttpVO2List(url, params, resultVO, DoctorBasicInfoBO.class);
        } catch (Exception e) {
            LOGGER.error("获取医生基本信息失败，ids:{}，idSize:{}", drIds, idSet.size());
            return new ArrayList<>();
        }

    }

    @Override
    public MedicationRecomBO getRecomDetail(Long recomId) {
        Map<String, String> params = new HashMap<>();
        params.put("recomId", recomId.toString());
        String url = this.remoterConfig.getRecomDetailUrl();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        try {
            return super.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, MedicationRecomBO.class);
        } catch (Exception e) {
            LOGGER.error("获取处方信息失败，recomId：{}", recomId);
            return null;
        }
    }
}
