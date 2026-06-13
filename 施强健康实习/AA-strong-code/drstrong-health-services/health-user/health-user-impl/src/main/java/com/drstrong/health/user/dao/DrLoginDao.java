package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.controller.dataInitialization.DrLoginDTO;
import com.drstrong.health.user.entity.DrLoginEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:11:14
 */
@Mapper
public interface DrLoginDao extends BaseMapper<DrLoginEntity> {

    void resetUcUserData();

    void updateUcUserIdByUcUser();

    List<String> getPhoneList();

    List<String> getInitUcUserIdPendingPhone();

    List<DrLoginDTO> getList();
}
