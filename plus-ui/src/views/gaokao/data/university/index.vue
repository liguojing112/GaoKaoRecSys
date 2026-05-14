<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="院校代码" prop="universityCode">
              <el-input v-model="queryParams.universityCode" placeholder="请输入院校代码" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="院校名称" prop="universityName">
              <el-input v-model="queryParams.universityName" placeholder="请输入院校名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="所在省份" prop="province">
              <el-input v-model="queryParams.province" placeholder="请输入省份" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="院校层次" prop="level">
              <el-select v-model="queryParams.level" placeholder="请选择层次" clearable>
                <el-option
                  v-for="dict in gaokao_university_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="院校类型" prop="type">
              <el-select v-model="queryParams.type" placeholder="请选择类型" clearable>
                <el-option
                  v-for="dict in gaokao_university_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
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
            <el-button v-hasPermi="['gaokao:university:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:university:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:university:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:university:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="universityList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="院校代码" align="center" prop="universityCode" min-width="120" />
        <el-table-column label="院校名称" align="center" prop="universityName" min-width="200" show-overflow-tooltip />
        <el-table-column label="所在省份" align="center" prop="province" min-width="120" />
        <el-table-column label="所在城市" align="center" prop="city" min-width="120" />
        <el-table-column label="院校层次" align="center" prop="level" min-width="100">
          <template #default="scope">
            <dict-tag :options="gaokao_university_level" :value="scope.row.level" />
          </template>
        </el-table-column>
        <el-table-column label="院校类型" align="center" prop="type" min-width="100">
          <template #default="scope">
            <dict-tag :options="gaokao_university_type" :value="scope.row.type" />
          </template>
        </el-table-column>
        <el-table-column label="双一流" align="center" prop="isDoubleFirstClass" min-width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.isDoubleFirstClass" type="success">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="211" align="center" prop="is211" min-width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.is211" type="success">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="985" align="center" prop="is985" min-width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.is985" type="success">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="官网" align="center" prop="website" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:university:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:university:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改高校信息对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="700px" append-to-body>
      <el-form ref="universityFormRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="院校代码" prop="universityCode">
              <el-input v-model="form.universityCode" placeholder="请输入院校代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="院校名称" prop="universityName">
              <el-input v-model="form.universityName" placeholder="请输入院校名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="所在省份" prop="province">
              <el-input v-model="form.province" placeholder="请输入省份" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-input v-model="form.city" placeholder="请输入城市" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="院校层次" prop="level">
              <el-select v-model="form.level" placeholder="请选择层次">
                <el-option
                  v-for="dict in gaokao_university_level"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="院校类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择类型">
                <el-option
                  v-for="dict in gaokao_university_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="双一流" prop="isDoubleFirstClass">
              <el-switch v-model="form.isDoubleFirstClass" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="211工程" prop="is211">
              <el-switch v-model="form.is211" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="985工程" prop="is985">
              <el-switch v-model="form.is985" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="官网" prop="website">
          <el-input v-model="form.website" placeholder="请输入官网地址" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" type="textarea" placeholder="请输入地址" />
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

<script setup name="University" lang="ts">
import { listUniversity, getUniversity, delUniversity, addUniversity, updateUniversity } from '@/api/gaokao/university';
import { UniversityInfoVO, UniversityInfoQuery, UniversityInfoForm } from '@/api/gaokao/university/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { gaokao_university_level, gaokao_university_type } = toRefs<any>(proxy?.useDict('gaokao_university_level', 'gaokao_university_type'));

const universityList = ref<UniversityInfoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const universityFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: UniversityInfoForm = {
  id: undefined,
  universityCode: undefined,
  universityName: undefined,
  province: undefined,
  city: undefined,
  level: undefined,
  type: undefined,
  isDoubleFirstClass: false,
  is211: false,
  is985: false,
  website: undefined,
  address: undefined,
  remark: undefined
};
const data = reactive<PageData<UniversityInfoForm, UniversityInfoQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    universityCode: undefined,
    universityName: undefined,
    province: undefined,
    city: undefined,
    level: undefined,
    type: undefined
  },
  rules: {
    universityCode: [{ required: true, message: '院校代码不能为空', trigger: 'blur' }],
    universityName: [{ required: true, message: '院校名称不能为空', trigger: 'blur' }],
    level: [{ required: true, message: '院校层次不能为空', trigger: 'change' }],
    type: [{ required: true, message: '院校类型不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询高校信息列表 */
const getList = async () => {
  loading.value = true;
  const res = await listUniversity(queryParams.value);
  universityList.value = res.rows;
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
  universityFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: UniversityInfoVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加高校信息';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: UniversityInfoVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getUniversity(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改高校信息';
};

/** 提交按钮 */
const submitForm = () => {
  universityFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateUniversity(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addUniversity(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess('修改成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: UniversityInfoVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除高校信息编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delUniversity(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download(
    'gaokao/university/export',
    {
      ...queryParams.value
    },
    `university_${new Date().getTime()}.xlsx`
  );
};

onMounted(() => {
  getList();
});
</script>
