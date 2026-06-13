package com.drstrong.health.user.service.agency;

import com.drstrong.health.user.vo.AgencyVO;

import java.util.List;

/**
 * @ClassName: IAgencyService
 * @Author:fant
 * @Description: 机构服务接口
 * @Date:Create in 15:22 2022/9/20
 * @version: v1.0临税
 */
public interface IAgencyService {


    List<AgencyVO> selectAllAgency();

}
