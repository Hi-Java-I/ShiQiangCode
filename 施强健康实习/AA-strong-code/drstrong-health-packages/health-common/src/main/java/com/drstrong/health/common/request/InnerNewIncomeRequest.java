package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @Author andy
 * @CDate 2025/4/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InnerNewIncomeRequest {

    private List<Long> doctorIds;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date statDate;
}