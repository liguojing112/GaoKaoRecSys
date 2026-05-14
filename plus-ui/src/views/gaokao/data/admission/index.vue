<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="年份" prop="year">
              <el-select v-model="queryParams.year" placeholder="请选择年份" clearable>
                <el-option
                  v-for="dict in gaokao_year"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="批次" prop="batch">
              <el-select v-model="queryParams.batch" placeholder="请选择批次" clearable>
                <el-option
                  v-for="dict in gaokao_batch"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="科类" prop="category">
              <el-select v-model="queryParams.category" placeholder="请选择科类" clearable>
                <el-option
                  v-for="dict in gaokao_category"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="院校名称" prop="universityName">
              <el-input v-model="queryParams.universityName" placeholder="请输入院校名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="专业名称" prop="majorName">
              <el-input v-model="queryParams.majorName" placeholder="请输入专业名称" clearable @keyup.enter="handleQuery" />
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
            <el-button v-hasPermi="['gaokao:admission:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:admission:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:admission:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:admission:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="admissionList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="年份" align="center" prop="year" min-width="80" />
        <el-table-column label="批次" align="center" prop="batch" min-width="100" />
        <el-table-column label="科类" align="center" prop="category" min-width="100" />
        <el-table-column label="院校代码" align="center" prop="universityCode" min-width="120" />
        <el-table-column label="院校名称" align="center" prop="universityName" min-width="200" show-overflow-tooltip />
        <el-table-column label="专业代码" align="center" prop="majorCode" min-width="120" />
        <el-table-column label="专业名称" align="center" prop="majorName" min-width="200" show-overflow-tooltip />
        <el-table-column label="计划数" align="center" prop="planCount" min-width="80" />
        <el-table-column label="最低分" align="center" prop="minScore" min-width="80" />
        <el-table-column label="最高分" align="center" prop="maxScore" min-width="80" />
        <el-table-column label="平均分" align="center" prop="avgScore" min-width="80" />
        <el-table-column label="最低排名" align="center" prop="minRanking" min-width="100" />
        <el-table-column label="最高排名" align="center" prop="maxRanking" min-width="100" />
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:admission:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:admission:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改投档数据对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="800px" append-to-body>
      <el-form ref="admissionFormRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="年份" prop="year">
              <el-select v-model="form.year" placeholder="请选择年份">
                <el-option
                  v-for="dict in gaokao_year"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批次" prop="batch">
              <el-select v-model="form.batch" placeholder="请选择批次">
                <el-option
                  v-for="dict in gaokao_batch"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="科类" prop="category">
              <el-select v-model="form.category" placeholder="请选择科类">
                <el-option
                  v-for="dict in gaokao_category"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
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
            <el-form-item label="专业代码" prop="majorCode">
              <el-input v-model="form.majorCode" placeholder="请输入专业代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业名称" prop="majorName">
              <el-input v-model="form.majorName" placeholder="请输入专业名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="计划数" prop="planCount">
              <el-input-number v-model="form.planCount" :min="0" placeholder="请输入计划数" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最低分" prop="minScore">
              <el-input-number v-model="form.minScore" :min="0" :max="750" placeholder="请输入最低分" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最高分" prop="maxScore">
              <el-input-number v-model="form.maxScore" :min="0" :max="750" placeholder="请输入最高分" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="平均分" prop="avgScore">
              <el-input-number v-model="form.avgScore" :min="0" :max="750" :precision="2" placeholder="请输入平均分" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最低排名" prop="minRanking">
              <el-input-number v-model="form.minRanking" :min="0" placeholder="请输入最低排名" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最高排名" prop="maxRanking">
              <el-input-number v-model="form.maxRanking" :min="0" placeholder="请输入最高排名" />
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

<script setup name="Admission" lang="ts">
import { listAdmission, getAdmission, delAdmission, addAdmission, updateAdmission } from '@/api/gaokao/admission';
import { AdmissionDataVO, AdmissionDataQuery, AdmissionDataForm } from '@/api/gaokao/admission/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { gaokao_year, gaokao_batch, gaokao_category } = toRefs<any>(proxy?.useDict('gaokao_year', 'gaokao_batch', 'gaokao_category'));

const admissionList = ref<AdmissionDataVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const admissionFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: AdmissionDataForm = {
  id: undefined,
  year: undefined,
  batch: undefined,
  category: undefined,
  universityCode: undefined,
  universityName: undefined,
  majorCode: undefined,
  majorName: undefined,
  planCount: undefined,
  minScore: undefined,
  maxScore: undefined,
  avgScore: undefined,
  minRanking: undefined,
  maxRanking: undefined,
  remark: undefined
};
const data = reactive<PageData<AdmissionDataForm, AdmissionDataQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    year: undefined,
    batch: undefined,
    category: undefined,
    universityCode: undefined,
    universityName: undefined,
    majorCode: undefined,
    majorName: undefined
  },
  rules: {
    year: [{ required: true, message: '年份不能为空', trigger: 'change' }],
    batch: [{ required: true, message: '批次不能为空', trigger: 'change' }],
    category: [{ required: true, message: '科类不能为空', trigger: 'change' }],
    universityName: [{ required: true, message: '院校名称不能为空', trigger: 'blur' }],
    majorName: [{ required: true, message: '专业名称不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询投档数据列表 */
const getList = async () => {
  loading.value = true;
  const res = await listAdmission(queryParams.value);
  admissionList.value = res.rows;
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
  admissionFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: AdmissionDataVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加投档数据';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: AdmissionDataVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getAdmission(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改投档数据';
};

/** 提交按钮 */
const submitForm = () => {
  admissionFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateAdmission(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addAdmission(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess('修改成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: AdmissionDataVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除投档数据编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delAdmission(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download(
    'gaokao/admission/export',
    {
      ...queryParams.value
    },
    `admission_${new Date().getTime()}.xlsx`
  );
};

onMounted(() => {
  getList();
});
</script>
