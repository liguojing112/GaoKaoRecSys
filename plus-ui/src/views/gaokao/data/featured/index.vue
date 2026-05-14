<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="院校名称" prop="universityName">
              <el-input v-model="queryParams.universityName" placeholder="请输入院校名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="专业名称" prop="majorName">
              <el-input v-model="queryParams.majorName" placeholder="请输入专业名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="国家特色" prop="isNationalFeature">
              <el-select v-model="queryParams.isNationalFeature" placeholder="请选择" clearable>
                <el-option label="是" value="true" />
                <el-option label="否" value="false" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
              <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </transition>

    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:featured:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:featured:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:featured:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:featured:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="featuredList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="院校名称" align="center" prop="universityName" min-width="200" show-overflow-tooltip />
        <el-table-column label="专业名称" align="center" prop="majorName" min-width="200" show-overflow-tooltip />
        <el-table-column label="国家特色" align="center" prop="isNationalFeature" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isNationalFeature ? 'success' : 'info'">
              {{ scope.row.isNationalFeature ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:featured:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:featured:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改特色专业对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="600px" append-to-body>
      <el-form ref="featuredFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="院校名称" prop="universityName">
          <el-input v-model="form.universityName" placeholder="请输入院校名称" />
        </el-form-item>
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="国家特色" prop="isNationalFeature">
          <el-switch v-model="form.isNationalFeature" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Featured" lang="ts">
import { listFeatured, getFeatured, delFeatured, addFeatured, updateFeatured } from '@/api/gaokao/featured';
import { FeaturedMajorVO, FeaturedMajorQuery, FeaturedMajorForm } from '@/api/gaokao/featured/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const featuredList = ref<FeaturedMajorVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const featuredFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: FeaturedMajorForm = {
  id: undefined,
  universityName: undefined,
  majorName: undefined,
  isNationalFeature: undefined,
  remark: undefined
};
const data = reactive<PageData<FeaturedMajorForm, FeaturedMajorQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    universityName: undefined,
    majorName: undefined,
    isNationalFeature: undefined
  },
  rules: {
    universityName: [{ required: true, message: '院校名称不能为空', trigger: 'blur' }],
    majorName: [{ required: true, message: '专业名称不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询特色专业列表 */
const getList = async () => {
  loading.value = true;
  const res = await listFeatured(queryParams.value);
  featuredList.value = res.rows;
  total.value = res.total;
  loading.value = false;
};

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
};

/** 表单重置 */
const reset = () => {
  form.value = { ...initFormData };
  featuredFormRef.value?.resetFields();
};

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

/** 多选框选中数据 */
const handleSelectionChange = (selection: FeaturedMajorVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加特色专业';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: FeaturedMajorVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getFeatured(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改特色专业';
};

/** 提交按钮 */
const submitForm = () => {
  featuredFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateFeatured(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addFeatured(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess('修改成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: FeaturedMajorVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除特色专业编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delFeatured(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download(
    'gaokao/featured/export',
    {
      ...queryParams.value
    },
    `featured_${new Date().getTime()}.xlsx`
  );
};

onMounted(() => {
  getList();
});
</script>
