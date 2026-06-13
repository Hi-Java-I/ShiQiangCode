package com.naiterui.ehp.bs.patient.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpStatus;
import org.slf4j.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.vo.search.ExpertVO;

public class SearchUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(SearchUtil.class);
    /** 医生搜索服务地址 */
    private static final String PA_DOCTOR_SEARCH_URL = ConfigKeyUtil.getString("pa_doctor_search_url");
    private static final String PA_DOCTOR_SEARCH_RESEVE_URL = ConfigKeyUtil.getString("pa_doctor_search_reseve_url");
    private static final String PA_DOCTOR_SEARCH_RESEVE_TIMES_URL = ConfigKeyUtil.getString("pa_doctor_search_reseve_times_url");
    /** 默认城市id-全国 */
    private static final Integer CITY_ID = -1;
    private static final Integer TITLE_ID = -1;
    private static final Integer SERVING_TYPE = -1;
    private static final Integer DEFAULT_DEPARTMENT = -1;

    /**
     * 搜医生
     * @Author fanjiandong
     * @Date 2016年7月27日
     * @since 1.0.0
     * @param keyword 关键字
     * @param departmentId 科室id
     * @param title 职称
     * @param servingType 服务类型
     * @param sortType 排序方式
     * @param pageVo
     * @return
     * @throws BusinessException
     */
    // TODO 后续优化
    public static Page<ExpertVO> getReserveDoctorExpertPage(String keyword, Integer departmentId, Integer cityId, Integer servingType,
            PageParamVO pageVo) throws BusinessException {
        Map<String, String> params = new HashMap<>();
        // 服务类型如果查全部
        cityId = cityId != null ? cityId : CITY_ID; // 默认为全国 changby 2016/08/19
        departmentId = departmentId != null ? departmentId : DEFAULT_DEPARTMENT;
        servingType = servingType != null ? servingType : SERVING_TYPE;
        params.put("keyword", keyword == null ? "" : keyword);
        params.put("departmentId", departmentId + "");
        params.put("titleId", TITLE_ID + "");
        params.put("chargeType", servingType + "");
        params.put("cityId", cityId + "");
        params.put("page", pageVo.getPage() + "");
        params.put("num", pageVo.getNum() + "");
        return getPage(PA_DOCTOR_SEARCH_URL, params);
    }

    public static Page<ExpertVO> getReserveExpertPage(Long reserveTime, Integer departmentId, Integer cityId, Integer servingType, PageParamVO pageVo)
            throws BusinessException {
        Map<String, String> params = new HashMap<>();
        // 服务类型如果查全部
        cityId = cityId != null ? cityId : CITY_ID; // 默认为全国 changby 2016/08/19
        departmentId = departmentId != null ? departmentId : DEFAULT_DEPARTMENT;
        servingType = servingType != null ? servingType : SERVING_TYPE;
        params.put("reserveTime", reserveTime == null ? "0" : Long.toString(reserveTime));
        params.put("departmentId", departmentId + "");
        params.put("titleId", TITLE_ID + "");
        params.put("chargeType", servingType + "");
        params.put("cityId", cityId + "");
        params.put("page", pageVo.getPage() + "");
        params.put("num", pageVo.getNum() + "");
        return getPage(PA_DOCTOR_SEARCH_RESEVE_URL, params);
    }

    /**
     * 将时间按照小时分组
     * SearchUtil.groupBytime()
     * @Author fanjiandong
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param list
     * @return
     */
    private static List<List<String>> groupBytime(List<String> list) {
        Map<String, List<String>> timeArrmap = new LinkedHashMap<>();
        for (String str : list) {
            String key = str.substring(0, str.indexOf(":"));
            if (timeArrmap.get(key) == null) {
                List<String> timeList = new ArrayList<>();
                timeList.add(str);
                timeArrmap.put(key, timeList);
            } else {
                List<String> strrr = timeArrmap.get(key);
                strrr.add(str);
                timeArrmap.put(key, strrr);
            }

        }
        Iterator<String> iterator = timeArrmap.keySet().iterator();
        List<String> hourKey = new ArrayList<>();
        while (iterator.hasNext()) {
            hourKey.add(iterator.next());
        }
        List<List<String>> hourArrList = new ArrayList<>();
        for (String key : hourKey) {
            hourArrList.add(timeArrmap.get(key));
        }

        return hourArrList;
    }

    /**
     * 获取医生的数据
     * @Author fanjiandong
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param params
     * @param url
     * @return
     * @throws BusinessException
     */
    private static Page<ExpertVO> getPage(String url, Map<String, String> params) throws BusinessException {
        Page<ExpertVO> pageVO = new Page<>();
        try {
            HttpClientUtil.HttpVO vo = HttpClientUtil.doMapParamPost(url, params);
            if (vo != null) {
                if (vo.getStatus() != HttpStatus.SC_OK) {
                    LOGGER.error("服务不可用httpStatus:" + params);
                    throw new BusinessException(ExceptionCodes.HTTP_ERR);
                } else {
                    JsonNode nodeData = JacksonMapper.toNode(vo.getData());
                    LOGGER.info("搜索医生参数：:request=[" + params + "]");
                    if ("0".equals(nodeData.get("code").toString())) {
                        JsonNode data = nodeData.get("data").get(0);
                        if (data != null) {
                            int pageNo = data.get("pageNo").asInt();
                            int pageSize = data.get("pageSize").asInt();
                            int totalCount = data.get("totalCount").asInt();
                            pageVO.setPageNo(pageNo);
                            pageVO.setPageSize(pageSize);
                            pageVO.setTotalCount(totalCount);
                            JsonNode result = data.get("result");
                            List<ExpertVO> experList = new ArrayList<>();
                            for (JsonNode node : result) {
                                Long doctorId = node.get("id").asLong(); // 医生id
                                String doctorName = node.get("name").asText();// 医生姓名
                                String titleName = node.get("title").asText();// 医生职称
                                String headerImageUrl = ImgUtil.getFilePath(node.get("headUrl").asText()); // 图像地址
                                String hospital = node.get("hospitalName").asText();// 医院名称
                                String department = node.get("departmentName").asText();// 科室名称
                                String expertise = node.get("expertise").asText();// 擅长
                                // boolean openChat = node.get("openChat").asBoolean();// 能否在线咨询
                                boolean openVedio = node.get("openVedio").asBoolean();// 能否视频
                                // Integer canConsultative = openChat == true ? 0 : 1;
                                Integer canReserve = openVedio ? 0 : 1;
                                Integer status = node.get("status").asInt();
                                ExpertVO expert = new ExpertVO(doctorId, doctorName, titleName, headerImageUrl, hospital, department, expertise,
                                        status);
                                expert.setCanConsultative(1);// 默认不能在线咨询
                                expert.setCanReserve(canReserve);
                                experList.add(expert);
                            }
                            pageVO.setResult(experList);
                        } else {
                            LOGGER.error("服务不可用:request=[" + params + "]");
                            throw new BusinessException(ExceptionCodes.FAILED);
                        }
                    } else {
                        LOGGER.error("服务不可用:request=[" + params + "]");
                        throw new BusinessException(ExceptionCodes.FAILED);
                    }

                }
            } else {
                LOGGER.error("服务不可用:request=[" + params + "]");
                throw new BusinessException(ExceptionCodes.HTTP_ERR);
            }
        } catch (BusinessException e) {
            LOGGER.error("服务不可用:request=[" + params + "]",e);
            throw new BusinessException(ExceptionCodes.HTTP_ERR,e);
        } catch (Exception e) {
            LOGGER.error("系统异常:request=[" + params + "]", e);
        }
        return pageVO;
    }
}
