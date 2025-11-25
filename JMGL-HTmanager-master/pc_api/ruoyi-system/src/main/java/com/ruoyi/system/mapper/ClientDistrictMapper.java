package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.BusinessDistrict;
import com.ruoyi.system.domain.ClientDistrict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClientDistrictMapper extends BaseMapper<ClientDistrict> {

    void deleteRepeatData();

    List<BusinessDistrict> queryClientDistrict(@Param("district") ClientDistrict clientDistrict);



}
