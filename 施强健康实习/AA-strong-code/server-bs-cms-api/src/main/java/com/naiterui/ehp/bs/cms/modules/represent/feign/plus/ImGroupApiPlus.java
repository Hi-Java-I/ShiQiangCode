package com.naiterui.ehp.bs.cms.modules.represent.feign.plus;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.DoctorDaGroupDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.vo.DoctorDaGroupVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/13
 */
@Component
@Slf4j
public class ImGroupApiPlus {

    @Resource
    private ImGroupCommonApi imGroupCommonApi;

    @Resource
    private ImServiceApi imServiceApi;

    /**
     * 获取医生私聊群id
     *
     * @param ucDoctorId
     * @return
     */
    public String getDoctorDaGroupId(Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            log.error("查询医生私聊群Id参数不能为空");
            return StrUtil.EMPTY;
        }
        try {
            CommonResponse<String> response = imGroupCommonApi.getDoctorDaGroupId(ucDoctorId);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("invoke getDoctorDaGroupId an error occurred!", e);
        }
        log.info("医生私聊群不存在,ucDoctorId:{}", ucDoctorId);
        return StrUtil.EMPTY;
    }

    /**
     * 加入/获取医生私聊群信息
     *
     * @param dto
     * @return
     */
    public DoctorDaGroupVO joinAndGetDoctorDaGroup(DoctorDaGroupDTO dto) {
        if (Objects.isNull(dto)) {
            log.error("获取医生私聊群参数不能为空");
            return null;
        }
        CommonResponse<DoctorDaGroupVO> response = null;
        try {
            response = imGroupCommonApi.joinAndGetDoctorDaGroup(dto);
            if (response == null || !response.isSuccess()) {
                log.error("调用IM获取医生私聊群异常param：{} ,response:{}", JSONUtil.toJsonStr(dto), JSONUtil.toJsonStr(response));
            }
            return response.getData();
        } catch (Exception e) {
            log.error("调用IM获取医生私聊群异常param：{}", JSONUtil.toJsonStr(dto), e);
        }
        return null;
    }


    /**
     * 加入群聊
     *
     * @param dto
     * @return
     */
    public void addGroupMember(GroupMemberDTO dto) {
        if (ObjectUtil.isNull(dto)) {
            log.error("查询医生私聊群Id参数不能为空");
        }
        try {
            CommonResponse<Void> response = imServiceApi.addGroupMember(dto);
            if (response.isSuccess() && response.getData() != null) {
                log.error("加入群成员异常,response:{},param:{}", response, JSONUtil.toJsonStr(dto));
            }
        } catch (Exception e) {
            log.error("invoke addGroupMember an error occurred!", e);
        }
    }

    /**
     * 移除群成员
     *
     * @param groupId
     * @param userId
     * @param type
     */
    public void removeGroupMember(String groupId, Long userId, UserTypeEnum type) {
        if (ObjectUtil.hasNull(groupId, userId, type)) {
            log.error("移出群成员参数不能为空");
        }
        try {
            CommonResponse<Void> response = imServiceApi.removeGroupMember(groupId, userId, type);
            if (response.isSuccess() && response.getData() != null) {
                log.error("移出群成员异常,response:{},groupId:{},userId:{}", response, groupId);
            }
        } catch (Exception e) {
            log.error("invoke removeGroupMember an error occurred!", e);
        }
    }
}
