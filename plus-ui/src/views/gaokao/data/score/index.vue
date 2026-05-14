<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="年份" prop="year">
              <el-select v-model="queryParams.year" placeholder="请选择年份" clearable>
                <el-option label="2021年" :value="2021" />
                <el-option label="2022年" :value="2022" />
                <el-option label="2023年" :value="2023" />
                <el-option label="2024年" :value="2024" />
              </el-select>
            </el-form-item>
            <el-form-item label="科类" prop="category">
              <el-select v-model="queryParams.category" placeholder="请选择科类" clearable>
                <el-option label="历史类" value="历史" />
                <el-option label="物理类" value="物理" />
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
            <el-button v-hasPermi="['gaokao:score:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:score:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:score:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:score:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="scoreList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="年份" align="center" prop="year" min-width="100" />
        <el-table-column label="科类" align="center" prop="category" min-width="100" />
        <el-table-column label="分数" align="center" prop="score" min-width="100" sortable />
        <el-table-column label="本科人数" align="center" prop="bachelorCount" min-width="120" />
        <el-table-column label="本科累计" align="center" prop="bachelorCumulative" min-width="120" />
        <el-table-column label="专科人数" align="center" prop="collegeCount" min-width="120" />
        <el-table-column label="专科累计" align="center" prop="collegeCumulative" min-width="120" />
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:score:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:score:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改一分一段表对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="600px" append-to-body>
      <el-form ref="scoreFormRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="年份" prop="year">
              <el-select v-model="form.year" placeholder="请选择年份">
                <el-option label="2021年" :value="2021" />
                <el-option label="2022年" :value="2022" />
                <el-option label="2023年" :value="2023" />
                <el-option label="2024年" :value="2024" />
              </el-select>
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
            <el-form-item label="分数" prop="score">
              <el-input-number v-model="form.score" :min="0" :max="750" placeholder="请输入分数" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="本科人数" prop="bachelorCount">
              <el-input-number v-model="form.bachelorCount" :min="0" placeholder="请输入本科人数" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="本科累计" prop="bachelorCumulative">
              <el-input-number v-model="form.bachelorCumulative" :min="0" placeholder="请输入本科累计" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="专科人数" prop="collegeCount">
              <el-input-number v-model="form.collegeCount" :min="0" placeholder="请输入专科人数" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专科累计" prop="collegeCumulative">
              <el-input-number v-model="form.collegeCumulative" :min="0" placeholder="请输入专科累计" />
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

<script setup name="Score" lang="ts">
import { listScore, getScore, delScore, addScore, updateScore } from '@/api/gaokao/score';
import { ScoreDistributionVO, ScoreDistributionQuery, ScoreDistributionForm } from '@/api/gaokao/score/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const scoreList = ref<ScoreDistributionVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const scoreFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ScoreDistributionForm = {
  id: undefined,
  year: undefined,
  category: undefined,
  score: undefined,
  bachelorCount: undefined,
  bachelorCumulative: undefined,
  collegeCount: undefined,
  collegeCumulative: undefined,
  remark: undefined
};
const data = reactive<PageData<ScoreDistributionForm, ScoreDistributionQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    year: undefined,
    category: undefined
  },
  rules: {
    year: [{ required: true, message: '年份不能为空', trigger: 'change' }],
    category: [{ required: true, message: '科类不能为空', trigger: 'change' }],
    score: [{ required: true, message: '分数不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询一分一段表列表 */
const getList = async () => {
  loading.value = true;
  const res = await listScore(queryParams.value);
  scoreList.value = res.rows;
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
  scoreFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: ScoreDistributionVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加一分一段表';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: ScoreDistributionVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getScore(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改一分一段表';
};

/** 提交按钮 */
const submitForm = () => {
  scoreFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateScore(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addScore(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess('修改成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: ScoreDistributionVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除一分一段表编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delScore(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download(
    'gaokao/score/export',
    {
      ...queryParams.value
    },
    `score_${new Date().getTime()}.xlsx`
  );
};

onMounted(() => {
  getList();
});
</script>
