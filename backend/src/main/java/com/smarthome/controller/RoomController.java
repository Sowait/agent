package com.smarthome.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smarthome.entity.Room;
import com.smarthome.mapper.RoomMapper;
import com.smarthome.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomMapper roomMapper;

    @GetMapping
    public ApiResponse<List<Room>> list() {
        List<Room> list = roomMapper.selectList(new LambdaQueryWrapper<Room>().eq(Room::getUserId, 1L));
        return ApiResponse.success(list);
    }
}