<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="方案ID" prop="planId">
              <el-input v-model="queryParams.planId" placeholder="请输入方案ID" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="志愿序号" prop="volunteerOrder">
              <el-input-number v-model="queryParams.volunteerOrder" :min="1" placeholder="请输入志愿序号" clearable />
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
            <el-button v-hasPermi="['gaokao:detail:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:detail:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:detail:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="detailList" @selection-change="handleSelectionChange">
        <template #empty>
          <div class="py-8">
            <el-empty description="">
              <p class="text-gray-500">暂无志愿详情数据，请先在<strong>志愿方案</strong>页面创建方案并添加志愿</p>
            </el-empty>
          </div>
        </template>
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="方案ID" align="center" prop="planId" min-width="100" />
        <el-table-column label="志愿序号" align="center" prop="volunteerOrder" min-width="100" sortable />
        <el-table-column label="策略类型" align="center" prop="strategyType" min-width="120">
          <template #default="scope">
            <el-tag :type="getStrategyTagType(scope.row.strategyType)">
              {{ scope.row.strategyType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="院校代码" align="center" prop="universityCode" min-width="120" />
        <el-table-column label="院校名称" align="center" prop="universityName" min-width="200" show-overflow-tooltip />
        <el-table-column label="专业组代码" align="center" prop="majorGroupCode" min-width="120" />
        <el-table-column label="专业名称" align="center" prop="majorName" min-width="200" show-overflow-tooltip />
        <el-table-column label="往年分数" align="center" prop="lastYearScore" min-width="100" />
        <el-table-column label="往年排名" align="center" prop="lastYearRank" min-width="120" />
        <el-table-column label="录取概率" align="center" prop="admissionProbability" min-width="120">
          <template #default="scope">
            <el-progress :percentage="scope.row.admissionProbability || 0" :color="getProbabilityColor(scope.row.admissionProbability)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:detail:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:detail:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改志愿详情对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="700px" append-to-body>
      <el-form ref="detailFormRef" :model="form" :rules="rules" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="方案ID" prop="planId">
              <el-input-number v-model="form.planId" :min="1" placeholder="请输入方案ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="志愿序号" prop="volunteerOrder">
              <el-input-number v-model="form.volunteerOrder" :min="1" :max="45" placeholder="请输入志愿序号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="策略类型" prop="strategyType">
              <el-select v-model="form.strategyType" placeholder="请选择策略类型">
                <el-option label="冲" value="冲" />
                <el-option label="稳" value="稳" />
                <el-option label="保" value="保" />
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
            <el-form-item label="专业组代码" prop="majorGroupCode">
              <el-input v-model="form.majorGroupCode" placeholder="请输入专业组代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业名称" prop="majorName">
              <el-input v-model="form.majorName" placeholder="请输入专业名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="往年分数" prop="lastYearScore">
              <el-input-number v-model="form.lastYearScore" :min="0" :max="750" placeholder="请输入往年分数" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="往年排名" prop="lastYearRank">
              <el-input-number v-model="form.lastYearRank" :min="0" placeholder="请输入往年排名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="录取概率" prop="admissionProbability">
              <el-input-number v-model="form.admissionProbability" :min="0" :max="100" placeholder="请输入录取概率" />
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

<script setup name="Detail" lang="ts">
import { listDetail, getDetail, delDetail, addDetail, updateDetail } from '@/api/gaokao/detail';
import { VolunteerDetailVO, VolunteerDetailQuery, VolunteerDetailForm } from '@/api/gaokao/detail/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const detailList = ref<VolunteerDetailVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const detailFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: VolunteerDetailForm = {
  id: undefined,
  planId: undefined,
  volunteerOrder: undefined,
  strategyType: undefined,
  universityCode: undefined,
  universityName: undefined,
  majorGroupCode: undefined,
  majorName: undefined,
  lastYearScore: undefined,
  lastYearRank: undefined,
  admissionProbability: undefined,
  remark: undefined
};
const data = reactive<PageData<VolunteerDetailForm, VolunteerDetailQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    planId: undefined,
    volunteerOrder: undefined
  },
  rules: {
    planId: [{ required: true, message: '方案ID不能为空', trigger: 'change' }],
    volunteerOrder: [{ required: true, message: '志愿序号不能为空', trigger: 'change' }],
    strategyType: [{ required: true, message: '策略类型不能为空', trigger: 'change' }],
    universityName: [{ required: true, message: '院校名称不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 获取策略类型标签颜色 */
const getStrategyTagType = (type: string) => {
  switch (type) {
    case '冲':
      return 'warning';
    case '稳':
      return 'success';
    case '保':
      return 'info';
    default:
      return '';
  }
};

/** 获取录取概率颜色 */
const getProbabilityColor = (percentage: number) => {
  if (percentage >= 80) return '#67C23A';
  if (percentage >= 50) return '#E6A23C';
  return '#F56C6C';
};

/** 查询志愿详情列表 */
const getList = async () => {
  loading.value = true;
  const res = await listDetail(queryParams.value);
  detailList.value = res.rows;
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
  detailFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: VolunteerDetailVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加志愿详情';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: VolunteerDetailVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getDetail(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改志愿详情';
};

/** 提交按钮 */
const submitForm = () => {
  detailFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      const isEdit = !!form.value.id;
      if (isEdit) {
        await updateDetail(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addDetail(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess(isEdit ? '修改成功' : '新增成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: VolunteerDetailVO) => {
  const _ids = row?.id || ids.value;
  const confirm = await proxy?.$modal.confirm('是否确认删除所选志愿详情数据？');
  if (!confirm) return;
  await delDetail(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

const route = useRoute();

onMounted(() => {
  if (route.query.planId) {
    queryParams.value.planId = Number(route.query.planId);
  }
  getList();
});
</script>
