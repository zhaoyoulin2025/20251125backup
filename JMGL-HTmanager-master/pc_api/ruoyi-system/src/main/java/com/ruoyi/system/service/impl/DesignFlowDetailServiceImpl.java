package com.ruoyi.system.service.impl;

import java.util.List;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.system.domain.Design;
import com.ruoyi.system.domain.Shop;
import com.ruoyi.system.mapper.DesignMapper;
import com.ruoyi.system.mapper.ShopMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.DesignFlowDetailMapper;
import com.ruoyi.system.domain.DesignFlowDetail;
import com.ruoyi.system.service.IDesignFlowDetailService;
import org.springframework.util.ObjectUtils;

/**
 * 设计流程详情（文件上传、提交审核、审核结果记录）Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
@Service
public class DesignFlowDetailServiceImpl implements IDesignFlowDetailService 
{
    @Autowired
    private DesignFlowDetailMapper designFlowDetailMapper;


    @Autowired
    private DesignMapper designMapper;


    @Autowired
    private ShopMapper shopMapper;


    @Autowired
    private ShopServiceImpl service;

    /**
     * 查询设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param id 设计流程详情（文件上传、提交审核、审核结果记录）主键
     * @return 设计流程详情（文件上传、提交审核、审核结果记录）
     */
    @Override
    public DesignFlowDetail selectDesignFlowDetailById(Long id)
    {
        return designFlowDetailMapper.selectDesignFlowDetailById(id);
    }

    /**
     * 查询设计流程详情（文件上传、提交审核、审核结果记录）列表
     * 
     * @param
     * @return 设计流程详情（文件上传、提交审核、审核结果记录）
     */
    @Override
    public List<DesignFlowDetail> selectDesignFlowDetailList(int id)
    {
        return designFlowDetailMapper.selectDesignFlowDetailList(id);
    }

    /**
     * 新增设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param designFlowDetail 设计流程详情（文件上传、提交审核、审核结果记录）
     * @return 结果
     */
    @Override
    public int insertDesignFlowDetail(DesignFlowDetail designFlowDetail)
    {
        return designFlowDetailMapper.insertDesignFlowDetail(designFlowDetail);
    }

    /**
     * 修改设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param designFlowDetail 设计流程详情（文件上传、提交审核、审核结果记录）
     * @return 结果
     */
    @Override
    public int updateDesignFlowDetail(DesignFlowDetail designFlowDetail)
    {
        int i = designFlowDetailMapper.updateDesignFlowDetail(designFlowDetail);
        Design design = designMapper.selectDesignById(designFlowDetail.getDesginId());
        Shop shop = shopMapper.selectShopById(design.getShopId());
        if(!ObjectUtils.isEmpty(designFlowDetail.getFinishTime())){
            design.setUpTime(designFlowDetail.getFinishTime());
            service.modify(shop,design,designFlowDetail.getDesignType());
        }

        if("1".equals(designFlowDetail.getDesignType())&&!ObjectUtils.isEmpty(designFlowDetail.getStartTime())){
            design.setStartTime(designFlowDetail.getStartTime());
            design.setUpTime(designFlowDetail.getStartTime());
            designMapper.updateDesign(design);
        }
        //开始时间，设置为 desgin的 uptime
        if(!ObjectUtils.isEmpty(designFlowDetail.getStartTime())&&ObjectUtils.isEmpty(designFlowDetail.getFinishTime())){
            design.setUpTime(designFlowDetail.getStartTime());
            designMapper.updateDesign(design);
        }



        return i;
    }

    /**
     * 批量删除设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param ids 需要删除的设计流程详情（文件上传、提交审核、审核结果记录）主键
     * @return 结果
     */
    @Override
    public int deleteDesignFlowDetailByIds(Long[] ids)
    {
        return designFlowDetailMapper.deleteDesignFlowDetailByIds(ids);
    }

    /**
     * 删除设计流程详情（文件上传、提交审核、审核结果记录）信息
     * 
     * @param id 设计流程详情（文件上传、提交审核、审核结果记录）主键
     * @return 结果
     */
    @Override
    public int deleteDesignFlowDetailById(Long id)
    {
        return designFlowDetailMapper.deleteDesignFlowDetailById(id);
    }
}
