package org.dromara.gaokao.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.core.validate.QueryGroup;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.gaokao.domain.bo.GaokaoAdmissionDataBo;
import org.dromara.gaokao.domain.vo.GaokaoAdmissionDataVo;
import org.dromara.gaokao.service.GaokaoAdmissionDataService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 投档数据Controller
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/admission")
public class GaokaoAdmissionDataController extends BaseController {

    private final GaokaoAdmissionDataService gaokaoAdmissionDataService;

    /**
     * 查询投档数据列表
     */
    @SaCheckPermission("gaokao:admission:list")
    @GetMapping("/list")
    public TableDataInfo<GaokaoAdmissionDataVo> list(@Validated(QueryGroup.class) GaokaoAdmissionDataBo bo, PageQuery pageQuery) {
        return gaokaoAdmissionDataService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出投档数据列表
     */
    @SaCheckPermission("gaokao:admission:export")
    @Log(title = "投档数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated GaokaoAdmissionDataBo bo, HttpServletResponse response) {
        List<GaokaoAdmissionDataVo> list = gaokaoAdmissionDataService.queryList(bo);
        ExcelUtil.exportExcel(list, "投档数据", GaokaoAdmissionDataVo.class, response);
    }

    /**
     * 获取投档数据详细信息
     *
     * @param id 投档数据ID
     */
    @SaCheckPermission("gaokao:admission:query")
    @GetMapping("/{id}")
    public R<GaokaoAdmissionDataVo> getInfo(@NotNull(message = "主键不能为空")
                                              @PathVariable("id") Long id) {
        return R.ok(gaokaoAdmissionDataService.queryById(id));
    }

    /**
     * 新增投档数据
     */
    @SaCheckPermission("gaokao:admission:add")
    @Log(title = "投档数据", businessType = BusinessType.INSERT)
    @RepeatSubmit(interval = 2, timeUnit = TimeUnit.SECONDS, message = "{repeat.submit.message}")
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GaokaoAdmissionDataBo bo) {
        return toAjax(gaokaoAdmissionDataService.insertByBo(bo));
    }

    /**
     * 修改投档数据
     */
    @SaCheckPermission("gaokao:admission:edit")
    @Log(title = "投档数据", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GaokaoAdmissionDataBo bo) {
        return toAjax(gaokaoAdmissionDataService.updateByBo(bo));
    }

    /**
     * 删除投档数据
     *
     * @param ids 投档数据ID串
     */
    @SaCheckPermission("gaokao:admission:remove")
    @Log(title = "投档数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(gaokaoAdmissionDataService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
