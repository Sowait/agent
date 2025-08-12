package com.smarthome.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smarthome.entity.DeviceUsageStat;
import com.smarthome.mapper.DeviceUsageStatMapper;
import com.smarthome.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final DeviceUsageStatMapper deviceUsageStatMapper;

    @GetMapping("/week")
    public ApiResponse<List<DeviceUsageStat>> week() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(7);
        List<DeviceUsageStat> list = deviceUsageStatMapper.selectList(new LambdaQueryWrapper<DeviceUsageStat>()
                .eq(DeviceUsageStat::getUserId, 1L)
                .between(DeviceUsageStat::getDate, start, end));
        return ApiResponse.success(list);
    }
}