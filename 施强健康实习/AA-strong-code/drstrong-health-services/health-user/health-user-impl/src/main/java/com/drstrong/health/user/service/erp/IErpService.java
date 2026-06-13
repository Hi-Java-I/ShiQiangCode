package com.drstrong.health.user.service.erp;


import com.drstrong.health.user.domain.erp.ErpStaff;
import com.drstrong.health.user.dto.StaffInfoDTO;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;


import java.util.List;
import java.util.Map;

public interface IErpService {
   List<ErpDepartmentVO> getWholeDepartmentTree();

   ErpStaff getStaffBaseInfo(String erpId);


    Boolean getIsGrassrootsEmployee(String erpId);

    Map<String, StaffInfoDTO> baseInfoList(List<String> staffSnList);
}
