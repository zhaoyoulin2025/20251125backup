package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.BusinessDistrict;
import com.ruoyi.system.domain.ClientDistrict;

import java.util.List;


public interface ClientDistrictService extends IService<ClientDistrict> {

    void deleteRepeatData();

    List<BusinessDistrict> queryClientDistrict(ClientDistrict clientDistrict);

}
