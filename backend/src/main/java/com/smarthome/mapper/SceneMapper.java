package com.smarthome.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smarthome.entity.Scene;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SceneMapper extends BaseMapper<Scene> {
}