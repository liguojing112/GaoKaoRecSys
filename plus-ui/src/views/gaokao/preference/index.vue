<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="用户ID" prop="userId">
              <el-input v-model="queryParams.userId" placeholder="请输入用户ID" clearable @keyup.enter="handleQuery" />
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
            <el-button v-hasPermi="['gaokao:preference:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:preference:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:preference:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="preferenceList" @selection-change="handleSelectionChange">
        <template #empty>
          <div class="py-8">
            <el-empty description="">
              <p class="text-gray-500">暂无用户偏好数据，请点击<strong>"新增"</strong>按钮添加</p>
            </el-empty>
          </div>
        </template>
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="用户ID" align="center" prop="userId" min-width="120" />
        <el-table-column label="科类" align="center" prop="category" min-width="100" />
        <el-table-column label="高考分数" align="center" prop="score" min-width="100" />
        <el-table-column label="偏好省份" align="center" prop="preferProvince" min-width="150" show-overflow-tooltip />
        <el-table-column label="偏好高校" align="center" prop="preferUniversity" min-width="200" show-overflow-tooltip />
        <el-table-column label="偏好专业" align="center" prop="preferMajor" min-width="200" show-overflow-tooltip />
        <el-table-column label="偏好985" align="center" prop="prefer985" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.prefer985 ? 'success' : 'info'">
              {{ scope.row.prefer985 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="偏好211" align="center" prop="prefer211" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.prefer211 ? 'success' : 'info'">
              {{ scope.row.prefer211 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="偏好双一流" align="center" prop="preferDoubleFirstClass" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.preferDoubleFirstClass ? 'success' : 'info'">
              {{ scope.row.preferDoubleFirstClass ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:preference:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:preference:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改用户偏好对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="700px" append-to-body>
      <el-form ref="preferenceFormRef" :model="form" :rules="rules" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="用户ID" prop="userId">
              <el-input v-model="form.userId" placeholder="请输入用户ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="科类" prop="category">
              <el-select v-model="form.category" placeholder="请选择科类">
                <el-option label="历史类" value="历史" />
                <el-option label="物理类" value="物理" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="高考分数" prop="score">
              <el-input-number v-model="form.score" :min="0" :max="750" placeholder="请输入高考分数" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="偏好省份" prop="preferProvince">
          <el-input v-model="form.preferProvince" type="textarea" placeholder="请输入偏好省份，多个用逗号分隔" />
        </el-form-item>
        <el-form-item label="偏好高校" prop="preferUniversity">
          <el-input v-model="form.preferUniversity" type="textarea" placeholder="请输入偏好高校，多个用逗号分隔" />
        </el-form-item>
        <el-form-item label="偏好专业" prop="preferMajor">
          <el-input v-model="form.preferMajor" type="textarea" placeholder="请输入偏好专业，多个用逗号分隔" />
        </el-form-item>
        <el-row>
          <el-col :span="8">
            <el-form-item label="偏好985" prop="prefer985">
              <el-switch v-model="form.prefer985" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="偏好211" prop="prefer211">
              <el-switch v-model="form.prefer211" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="偏好双一流" prop="preferDoubleFirstClass">
              <el-switch v-model="form.preferDoubleFirstClass" />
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

<script setup name="Preference" lang="ts">
import { listPreference, getPreference, delPreference, addPreference, updatePreference } from '@/api/gaokao/preference';
import { UserPreferenceVO, UserPreferenceQuery, UserPreferenceForm } from '@/api/gaokao/preference/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const preferenceList = ref<UserPreferenceVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const preferenceFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: UserPreferenceForm = {
  id: undefined,
  userId: undefined,
  category: undefined,
  score: undefined,
  preferProvince: undefined,
  preferUniversity: undefined,
  preferMajor: undefined,
  prefer985: undefined,
  prefer211: undefined,
  preferDoubleFirstClass: undefined,
  remark: undefined
};
const data = reactive<PageData<UserPreferenceForm, UserPreferenceQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    userId: undefined
  },
  rules: {
    userId: [{ required: true, message: '用户ID不能为空', trigger: 'blur' }],
    category: [{ required: true, message: '科类不能为空', trigger: 'change' }],
    score: [{ required: true, message: '高考分数不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询用户偏好列表 */
const getList = async () => {
  loading.value = true;
  const res = await listPreference(queryParams.value);
  preferenceList.value = res.rows;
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
  preferenceFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: UserPreferenceVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加用户偏好';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: UserPreferenceVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getPreference(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改用户偏好';
};

/** 提交按钮 */
const submitForm = () => {
  preferenceFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      const isEdit = !!form.value.id;
      if (isEdit) {
        await updatePreference(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addPreference(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess(isEdit ? '修改成功' : '新增成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: UserPreferenceVO) => {
  const _ids = row?.id || ids.value;
  const confirm = await proxy?.$modal.confirm('是否确认删除所选用户偏好？');
  if (!confirm) return;
  await delPreference(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(() => {
  getList();
});
</script>
