package com.smarthome.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smarthome.entity.DeviceUsageStat;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeviceUsageStatMapper extends BaseMapper<DeviceUsageStat> {
}