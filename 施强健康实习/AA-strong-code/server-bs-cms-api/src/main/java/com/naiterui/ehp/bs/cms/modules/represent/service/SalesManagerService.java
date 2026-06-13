package com.naiterui.ehp.bs.cms.modules.represent.service;

import cn.strong.common.base.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchRepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchRepresentInfoNewDTO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentLeaveVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @Auther: liping
 * @Date: 2021/8/24
 * @Description:
 */
public interface SalesManagerService {

    /**
     * 校验导入文件
     * @param file
     */
    List<RepresentBindDoctorVO> checkRepresentDoctorExcel(MultipartFile file) throws IOException, BusinessException;

    /**
     * 导入校验通过记录
     * @param excelBatchId
     * @return
     */
    List<RepresentBindDoctorVO> importCheckRepresentDoctor(String excelBatchId);

    /**
     * 获取离职换绑页面信息
     * @param pageNo
     * @param pageSize
     * @param searchKey
     * @return
     */
    Page<RepresentLeaveVO> getLeaveRepresentInfoList(Integer pageNo, Integer pageSize, String searchKey);

    /**
     * 根据代表姓名或编号搜索代表
     * @param key
     */
    ResponseEntity searchRepresentInfoList(String key);

    /**
     * 绑定销售 医生
     * @param list
     */
    void bdImportCheckRepresentDoctor(List<RepresentBindDoctorVO> list);
}
