package com.smarthome.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smarthome.entity.OperationLog;
import com.smarthome.mapper.OperationLogMapper;
import com.smarthome.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
public class LogController {

    private final OperationLogMapper operationLogMapper;

    @GetMapping
    public ApiResponse<List<OperationLog>> list(@RequestParam(required = false) Long deviceId) {
        var wrapper = new LambdaQueryWrapper<OperationLog>().eq(OperationLog::getUserId, 1L)
                .orderByDesc(OperationLog::getCreateTime);
        if (deviceId != null) wrapper.eq(OperationLog::getDeviceId, deviceId);
        List<OperationLog> list = operationLogMapper.selectList(wrapper);
        return ApiResponse.success(list);
    }
}