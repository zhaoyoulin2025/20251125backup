package com.ruoyi.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.service.SendMessage;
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
import com.ruoyi.system.domain.Design;
import com.ruoyi.system.service.IDesignService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 设计管理Controller
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
@RestController
@RequestMapping("/system/design")
public class DesignController extends BaseController
{
    @Autowired
    private IDesignService designService;
    @Autowired
    private SendMessage sendMessage;

    @GetMapping("/readMessage/{id}")
    public AjaxResult readMessage(@PathVariable Long id)
    {
        return toAjax(sendMessage.readMessage(id));
    }

    /**
     * 查询设计管理列表
     */
//    @PreAuthorize("@ss.hasPermi('system:design:list')")
    @GetMapping("/list")
    public TableDataInfo list(Design design)
    {

        startPage();
        List<Design> list = designService.selectDesignList(design);
        return getDataTable(list);
    }


    private boolean isNotAdmin(List<SysRole> roles) {

        for (SysRole role : roles) {

            if(role.getRoleName().contains("总监")||
                    role.getRoleName().contains("")||role.getRoleName().contains("管理员")){
                return true;
            }
        }

        return false;

    }
    /**
     * 导出设计管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:design:export')")
    @Log(title = "设计管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Design design)
    {
        List<Design> list = designService.selectDesignList(design);

        list = getDesgin(list);
        ExcelUtil<Design> util = new ExcelUtil<Design>(Design.class);
        util.exportExcel(response, list, "设计管理数据");
    }

    private List<Design> getDesgin(List<Design> list) {

        for (Design design : list) {
            design.setStatusName(getStatusName(design.getNowType()+""));
        }
        return list;
    }

    private String getStatusName(String runStatus) {
        if("1".equals(runStatus)){
            return "合同签约";
        }else if("2".equals(runStatus)){
            return "店铺测量";
        }else if("3".equals(runStatus)){
            return "平面图设计";
        }else if("4".equals(runStatus)){
            return "施工图/效果图";
        }else if("5".equals(runStatus)){
            return "项目对接会议";
        }else if("6".equals(runStatus)){
            return "门店装修";
        }else if("7".equals(runStatus)){
            return "财务收款";
        }else if("8".equals(runStatus)){
            return "采购物料";
        }else if("9".equals(runStatus)){
            return "设备进场";
        }else if("10".equals(runStatus)){
            return "营建验收";
        }else if("11".equals(runStatus)){
            return "营运验收";
        }else if("12".equals(runStatus)){
            return "开业筹备";
        }else if("13".equals(runStatus)){
            return "门店试运营";
        }
        return "";
    }

    /**
     * 获取设计管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:design:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(designService.selectDesignById(id));
    }

    /**
     * 新增设计管理
     */
    @PreAuthorize("@ss.hasPermi('system:design:add')")
    @Log(title = "设计管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Design design)
    {
        return toAjax(designService.insertDesign(design));
    }

    /**
     * 修改设计管理
     */
    @PreAuthorize("@ss.hasPermi('system:design:edit')")
    @Log(title = "设计管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Design design)
    {
        return toAjax(designService.updateDesign(design));
    }

    /**
     * 删除设计管理
     */
    @PreAuthorize("@ss.hasPermi('system:design:remove')")
    @Log(title = "设计管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(designService.deleteDesignByIds(ids));
    }
}
