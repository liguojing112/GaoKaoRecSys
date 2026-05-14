<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="专业代码" prop="majorCode">
              <el-input v-model="queryParams.majorCode" placeholder="请输入专业代码" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="专业名称" prop="majorName">
              <el-input v-model="queryParams.majorName" placeholder="请输入专业名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="门类" prop="category">
              <el-select v-model="queryParams.category" placeholder="请选择门类" clearable>
                <el-option label="哲学" value="哲学" />
                <el-option label="经济学" value="经济学" />
                <el-option label="法学" value="法学" />
                <el-option label="教育学" value="教育学" />
                <el-option label="文学" value="文学" />
                <el-option label="历史学" value="历史学" />
                <el-option label="理学" value="理学" />
                <el-option label="工学" value="工学" />
                <el-option label="农学" value="农学" />
                <el-option label="医学" value="医学" />
                <el-option label="管理学" value="管理学" />
                <el-option label="艺术学" value="艺术学" />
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
            <el-button v-hasPermi="['gaokao:major:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:major:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:major:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:major:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="majorList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="专业代码" align="center" prop="majorCode" min-width="120" />
        <el-table-column label="专业名称" align="center" prop="majorName" min-width="200" show-overflow-tooltip />
        <el-table-column label="门类" align="center" prop="category" min-width="100" />
        <el-table-column label="专业类" align="center" prop="majorClass" min-width="150" />
        <el-table-column label="学制(年)" align="center" prop="duration" min-width="100" />
        <el-table-column label="授予学位" align="center" prop="degreeType" min-width="120" />
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:major:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:major:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改专业信息对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="600px" append-to-body>
      <el-form ref="majorFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="专业代码" prop="majorCode">
          <el-input v-model="form.majorCode" placeholder="请输入专业代码" />
        </el-form-item>
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" placeholder="请输入专业名称" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="门类" prop="category">
              <el-select v-model="form.category" placeholder="请选择门类">
                <el-option label="哲学" value="哲学" />
                <el-option label="经济学" value="经济学" />
                <el-option label="法学" value="法学" />
                <el-option label="教育学" value="教育学" />
                <el-option label="文学" value="文学" />
                <el-option label="历史学" value="历史学" />
                <el-option label="理学" value="理学" />
                <el-option label="工学" value="工学" />
                <el-option label="农学" value="农学" />
                <el-option label="医学" value="医学" />
                <el-option label="管理学" value="管理学" />
                <el-option label="艺术学" value="艺术学" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业类" prop="majorClass">
              <el-input v-model="form.majorClass" placeholder="请输入专业类" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="学制" prop="duration">
              <el-input-number v-model="form.duration" :min="1" :max="10" placeholder="请输入学制" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="授予学位" prop="degreeType">
              <el-select v-model="form.degreeType" placeholder="请选择授予学位">
                <el-option label="哲学学士" value="哲学学士" />
                <el-option label="经济学学士" value="经济学学士" />
                <el-option label="法学学士" value="法学学士" />
                <el-option label="教育学学士" value="教育学学士" />
                <el-option label="文学学士" value="文学学士" />
                <el-option label="历史学学士" value="历史学学士" />
                <el-option label="理学学士" value="理学学士" />
                <el-option label="工学学士" value="工学学士" />
                <el-option label="农学学士" value="农学学士" />
                <el-option label="医学学士" value="医学学士" />
                <el-option label="管理学学士" value="管理学学士" />
                <el-option label="艺术学学士" value="艺术学学士" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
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

<script setup name="Major" lang="ts">
import { listMajor, getMajor, delMajor, addMajor, updateMajor } from '@/api/gaokao/major';
import { MajorInfoVO, MajorInfoQuery, MajorInfoForm } from '@/api/gaokao/major/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const majorList = ref<MajorInfoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const majorFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: MajorInfoForm = {
  id: undefined,
  majorCode: undefined,
  majorName: undefined,
  category: undefined,
  majorClass: undefined,
  duration: undefined,
  degreeType: undefined,
  remark: undefined
};
const data = reactive<PageData<MajorInfoForm, MajorInfoQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    majorCode: undefined,
    majorName: undefined,
    category: undefined
  },
  rules: {
    majorCode: [{ required: true, message: '专业代码不能为空', trigger: 'blur' }],
    majorName: [{ required: true, message: '专业名称不能为空', trigger: 'blur' }],
    category: [{ required: true, message: '门类不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询专业信息列表 */
const getList = async () => {
  loading.value = true;
  const res = await listMajor(queryParams.value);
  majorList.value = res.rows;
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
  majorFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: MajorInfoVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加专业信息';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: MajorInfoVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getMajor(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改专业信息';
};

/** 提交按钮 */
const submitForm = () => {
  majorFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateMajor(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addMajor(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess('修改成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: MajorInfoVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除专业信息编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delMajor(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download(
    'gaokao/major/export',
    {
      ...queryParams.value
    },
    `major_${new Date().getTime()}.xlsx`
  );
};

onMounted(() => {
  getList();
});
</script>
