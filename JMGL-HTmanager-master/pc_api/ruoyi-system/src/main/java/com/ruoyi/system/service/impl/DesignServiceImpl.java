package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.ruoyi.system.domain.DesignFlowDetail;
import com.ruoyi.system.domain.vo.WxDesignDataVO;
import com.ruoyi.system.mapper.DesignFlowDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.DesignMapper;
import com.ruoyi.system.domain.Design;
import com.ruoyi.system.service.IDesignService;

/**
 * 设计管理Service业务层处理
 *
 * @author ruoyi
 * @date 2025-10-21
 */
@Service
public class DesignServiceImpl implements IDesignService {
    @Autowired
    private DesignMapper designMapper;

    @Autowired
    private DesignFlowDetailMapper designFlowDetailMapper;

    /**
     * 查询设计管理
     *
     * @param id 设计管理主键
     * @return 设计管理
     */
    @Override
    public Design selectDesignById(Long id) {
        return designMapper.selectDesignById(id);
    }

    /**
     * 查询设计管理列表
     *
     * @param design 设计管理
     * @return 设计管理
     */
    @Override
    public List<Design> selectDesignList(Design design) {
        return designMapper.selectDesignList(design);
    }

    /**
     * 新增设计管理
     *
     * @param design 设计管理
     * @return 结果
     */
    @Override
    public int insertDesign(Design design) {
        return designMapper.insertDesign(design);
    }

    /**
     * 修改设计管理
     *
     * @param design 设计管理
     * @return 结果
     */
    @Override
    public int updateDesign(Design design) {
        return designMapper.updateDesign(design);
    }

    /**
     * 批量删除设计管理
     *
     * @param ids 需要删除的设计管理主键
     * @return 结果
     */
    @Override
    public int deleteDesignByIds(Long[] ids) {
        return designMapper.deleteDesignByIds(ids);
    }

    /**
     * 删除设计管理信息
     *
     * @param id 设计管理主键
     * @return 结果
     */
    @Override
    public int deleteDesignById(Long id) {
        return designMapper.deleteDesignById(id);
    }

    @Override
    public List<WxDesignDataVO> wxDesignList() {
        return designMapper.wxDesignList();
    }

    @Override
    public List<DesignFlowDetail> designPhaseList(int designId) {
        List<DesignFlowDetail> designFlowDetails = designFlowDetailMapper.selectDesignFlowDetailList(designId);
        if (!designFlowDetails.isEmpty()) {
            for (DesignFlowDetail designFlowDetail : designFlowDetails) {
                // 2. 若无实际完成时间（未完成）
                if (null != designFlowDetail.getStartTime()) {
                    designFlowDetail.setStatus("start"); //进行中
                } else {
                    designFlowDetail.setStatus("unStart"); //未开始
                }
                if (null != designFlowDetail.getFinishTime() && null != designFlowDetail.getPlanTime()) {
                    // 纯年月日比较：直接用Date对象比较（因时间均为00:00:00，不会受时分秒影响）
                    if (designFlowDetail.getFinishTime().compareTo(designFlowDetail.getPlanTime()) > 0) {
                        designFlowDetail.setStatus("overFinish"); //已延期
                    } else {
                        designFlowDetail.setStatus("finish"); // 已完成
                    }
                }


            }
        }
        return designFlowDetails;
    }
}
