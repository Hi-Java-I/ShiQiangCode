package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2023/5/31
 */
@Data
public class JoinAndOutActivityGroupRecordVO {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date operateDate;

    private String operateStr;

}
