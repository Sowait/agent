package com.smarthome.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smarthome.dto.DeviceDtos;
import com.smarthome.entity.Device;
import com.smarthome.entity.OperationLog;
import com.smarthome.mapper.DeviceMapper;
import com.smarthome.mapper.OperationLogMapper;
import com.smarthome.utils.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceMapper deviceMapper;
    private final OperationLogMapper operationLogMapper;

    @PostMapping
    public ApiResponse<Device> addDevice(@Valid @RequestBody DeviceDtos.CreateDeviceRequest req, Authentication auth) {
        String username = auth.getName();
        // 简化：未查询用户ID，示例中使用1
        Device d = new Device();
        d.setName(req.getName());
        d.setType(req.getType());
        d.setRoomId(req.getRoomId());
        d.setUserId(1L);
        d.setSnCode("SN" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        d.setImageUrl(req.getImageUrl());
        d.setStatus(1);
        d.setPowerStatus(0);
        d.setProperties("{}");
        deviceMapper.insert(d);
        return ApiResponse.success(d);
    }

    @GetMapping
    public ApiResponse<List<Device>> list(@RequestParam(required = false) Long roomId, Authentication auth) {
        var wrapper = new LambdaQueryWrapper<Device>().eq(Device::getUserId, 1L);
        if (roomId != null) wrapper.eq(Device::getRoomId, roomId);
        List<Device> list = deviceMapper.selectList(wrapper);
        return ApiResponse.success(list);
    }

    @PostMapping("/control")
    public ApiResponse<String> control(@Valid @RequestBody DeviceDtos.ControlDeviceRequest req, Authentication auth) {
        Device d = deviceMapper.selectById(req.getDeviceId());
        if (d == null) return ApiResponse.fail("设备不存在");
        String old = d.getProperties();
        switch (req.getAction()) {
            case "power_on" -> d.setPowerStatus(1);
            case "power_off" -> d.setPowerStatus(0);
            case "set_property" -> d.setProperties(req.getProperties());
        }
        deviceMapper.updateById(d);
        // 记录日志
        OperationLog log = new OperationLog();
        log.setUserId(1L);
        log.setDeviceId(d.getId());
        log.setOperationType("device_control");
        log.setOperationContent("设备控制:" + d.getName());
        log.setOldValue(old);
        log.setNewValue(d.getProperties());
        log.setResult(1);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
        return ApiResponse.success("操作成功");
    }
}