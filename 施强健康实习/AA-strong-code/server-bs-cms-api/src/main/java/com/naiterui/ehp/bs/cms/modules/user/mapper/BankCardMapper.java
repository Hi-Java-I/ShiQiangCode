package com.naiterui.ehp.bs.cms.modules.user.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.bankCard.dto.BankCardDTO;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardRequest;
import com.naiterui.ehp.bs.cms.modules.user.entity.BankCard;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface BankCardMapper extends BaseMapper<BankCard> {
    @Transactional(readOnly = true)
    List<BankCard> getByDoctorId(@Param("userId") Long userId);

    List<BankCardDTO> getBankcardList(@Param("bankCardRequest") BankCardRequest bankCardRequest);

    Long getBankcardCount(@Param("bankCardRequest") BankCardRequest bankCardRequest);

    List<BankCardDTO> getBankcardExportList(@Param("bankCardRequest") BankCardRequest bankCardRequest);

    BankCardDTO getBankcardById(@Param("bankCardId") Long bankCardId);

    List<BankCard> getBankCardInfoByDoctorIds(@Param("doctorIds") List<Long> doctorIds);
}
