package com.smarthome.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarthome.dto.SceneDtos;
import com.smarthome.entity.Device;
import com.smarthome.entity.OperationLog;
import com.smarthome.entity.Scene;
import com.smarthome.mapper.DeviceMapper;
import com.smarthome.mapper.OperationLogMapper;
import com.smarthome.mapper.SceneMapper;
import com.smarthome.utils.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/scenes")
@RequiredArgsConstructor
public class SceneController {

    private final SceneMapper sceneMapper;
    private final DeviceMapper deviceMapper;
    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping
    public ApiResponse<List<Scene>> list() {
        List<Scene> list = sceneMapper.selectList(new LambdaQueryWrapper<Scene>().eq(Scene::getUserId, 1L));
        return ApiResponse.success(list);
    }

    @PostMapping
    public ApiResponse<Scene> create(@Valid @RequestBody SceneDtos.CreateSceneRequest req) {
        Scene s = new Scene();
        s.setName(req.getName());
        s.setDescription(req.getDescription());
        s.setIcon(req.getIcon());
        s.setUserId(1L);
        s.setActions(req.getActions());
        sceneMapper.insert(s);
        return ApiResponse.success(s);
    }

    @PostMapping("/execute")
    public ApiResponse<String> execute(@Valid @RequestBody SceneDtos.ExecuteSceneRequest req) throws Exception {
        Scene scene = sceneMapper.selectById(req.getSceneId());
        if (scene == null) return ApiResponse.fail("场景不存在");
        List<Map<String, Object>> actions = objectMapper.readValue(scene.getActions(), new TypeReference<>() {});
        for (Map<String, Object> act : actions) {
            Long deviceId = Long.valueOf(act.get("deviceId").toString());
            String action = act.get("action").toString();
            String properties = objectMapper.writeValueAsString(act.get("properties"));
            Device d = deviceMapper.selectById(deviceId);
            if (d == null) continue;
            String old = d.getProperties();
            if ("power_on".equals(action)) d.setPowerStatus(1);
            else if ("power_off".equals(action)) d.setPowerStatus(0);
            if (properties != null && !"null".equals(properties)) d.setProperties(properties);
            deviceMapper.updateById(d);
            OperationLog log = new OperationLog();
            log.setUserId(1L);
            log.setDeviceId(d.getId());
            log.setSceneId(scene.getId());
            log.setOperationType("scene_execute");
            log.setOperationContent("执行场景:" + scene.getName());
            log.setOldValue(old);
            log.setNewValue(d.getProperties());
            log.setResult(1);
            log.setCreateTime(LocalDateTime.now());
            operationLogMapper.insert(log);
        }
        return ApiResponse.success("场景执行完成");
    }
}