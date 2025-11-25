package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.DesignFlowDetail;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * 设计流程详情（文件上传、提交审核、审核结果记录）Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
public interface DesignFlowDetailMapper 
{
    /**
     * 查询设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param id 设计流程详情（文件上传、提交审核、审核结果记录）主键
     * @return 设计流程详情（文件上传、提交审核、审核结果记录）
     */
    public DesignFlowDetail selectDesignFlowDetailById(Long id);

    /**
     * 查询设计流程详情（文件上传、提交审核、审核结果记录）列表
     * 
     * @param designFlowDetail 设计流程详情（文件上传、提交审核、审核结果记录）
     * @return 设计流程详情（文件上传、提交审核、审核结果记录）集合
     */
    public List<DesignFlowDetail> selectDesignFlowDetailList(@Param("designId") int designId);

    /**
     * 新增设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param designFlowDetail 设计流程详情（文件上传、提交审核、审核结果记录）
     * @return 结果
     */
    public int insertDesignFlowDetail(DesignFlowDetail designFlowDetail);

    /**
     * 修改设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param designFlowDetail 设计流程详情（文件上传、提交审核、审核结果记录）
     * @return 结果
     */
    public int updateDesignFlowDetail(DesignFlowDetail designFlowDetail);

    /**
     * 删除设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param id 设计流程详情（文件上传、提交审核、审核结果记录）主键
     * @return 结果
     */
    public int deleteDesignFlowDetailById(Long id);

    /**
     * 批量删除设计流程详情（文件上传、提交审核、审核结果记录）
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDesignFlowDetailByIds(Long[] ids);
}
