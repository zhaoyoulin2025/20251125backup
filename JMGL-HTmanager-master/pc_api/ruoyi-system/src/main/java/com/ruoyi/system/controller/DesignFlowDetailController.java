package com.ruoyi.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.domain.entity.SysUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.DesignFlowDetail;
import com.ruoyi.system.service.IDesignFlowDetailService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 设计流程详情（文件上传、提交审核、审核结果记录）Controller
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
@RestController
@RequestMapping("/system/detail")
public class DesignFlowDetailController extends BaseController
{
    @Autowired
    private IDesignFlowDetailService designFlowDetailService;

    /**
     * 查询设计流程详情（文件上传、提交审核、审核结果记录）列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping("/list/{id}")
    public AjaxResult list(@PathVariable("id") int id)
    {

        List<DesignFlowDetail> list = designFlowDetailService.selectDesignFlowDetailList(id);
        return AjaxResult.success("success",list);
    }

    /**
     * 导出设计流程详情（文件上传、提交审核、审核结果记录）列表
     */
//    @PreAuthorize("@ss.hasPermi('system:detail:export')")
//    @Log(title = "设计流程详情（文件上传、提交审核、审核结果记录）", businessType = BusinessType.EXPORT)
//    @PostMapping("/export")
//    public void export(HttpServletResponse response, DesignFlowDetail designFlowDetail)
//    {
//        List<DesignFlowDetail> list = designFlowDetailService.selectDesignFlowDetailList(designFlowDetail);
//        ExcelUtil<DesignFlowDetail> util = new ExcelUtil<DesignFlowDetail>(DesignFlowDetail.class);
//        util.exportExcel(response, list, "设计流程详情（文件上传、提交审核、审核结果记录）数据");
//    }

    /**
     * 获取设计流程详情（文件上传、提交审核、审核结果记录）详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:detail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(designFlowDetailService.selectDesignFlowDetailById(id));
    }

    /**
     * 新增设计流程详情（文件上传、提交审核、审核结果记录）
     */
    @PreAuthorize("@ss.hasPermi('system:detail:add')")
    @Log(title = "设计流程详情（文件上传、提交审核、审核结果记录）", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DesignFlowDetail designFlowDetail)
    {
        return toAjax(designFlowDetailService.insertDesignFlowDetail(designFlowDetail));
    }

    /**
     * 修改设计流程详情（文件上传、提交审核、审核结果记录）
     */
    @PreAuthorize("@ss.hasPermi('system:detail:edit')")
    @Log(title = "设计流程详情（文件上传、提交审核、审核结果记录）", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DesignFlowDetail designFlowDetail)
    {

        SysUser currentUser = getLoginUser().getUser();
        designFlowDetail.setUpdateId(currentUser.getUserId());
        return toAjax(designFlowDetailService.updateDesignFlowDetail(designFlowDetail));
    }

    /**
     * 删除设计流程详情（文件上传、提交审核、审核结果记录）
     */
    @PreAuthorize("@ss.hasPermi('system:detail:remove')")
    @Log(title = "设计流程详情（文件上传、提交审核、审核结果记录）", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(designFlowDetailService.deleteDesignFlowDetailByIds(ids));
    }
}
