package com.drstrong.health.assistant.bo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AddUserUnReadRequestBO {
    private List<LeTaoScheduleCountBO> userDayUnReadList;
}
