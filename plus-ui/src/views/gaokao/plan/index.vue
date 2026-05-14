<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="用户" prop="userId">
              <el-select v-model="queryParams.userId" placeholder="请选择用户" clearable filterable>
                <el-option
                  v-for="user in userList"
                  :key="user.userId"
                  :label="user.nickName + '(' + user.userName + ')'"
                  :value="user.userId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="方案名称" prop="planName">
              <el-input v-model="queryParams.planName" placeholder="请输入方案名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="批次" prop="batch">
              <el-select v-model="queryParams.batch" placeholder="请选择批次" clearable>
                <el-option label="本科" value="本科" />
                <el-option label="专科" value="专科" />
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
            <el-button v-hasPermi="['gaokao:plan:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:plan:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['gaokao:plan:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              >删除</el-button
            >
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="planList" @selection-change="handleSelectionChange">
        <template #empty>
          <div class="py-8">
            <el-empty description="">
              <p class="text-gray-500">暂无志愿方案数据，请点击<strong>"新增"</strong>按钮创建</p>
            </el-empty>
          </div>
        </template>
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="用户" align="center" prop="userId" min-width="150">
          <template #default="scope">
            {{ getUserName(scope.row.userId) }}
          </template>
        </el-table-column>
        <el-table-column label="方案名称" align="center" prop="planName" min-width="180" show-overflow-tooltip />
        <el-table-column label="批次" align="center" prop="batch" min-width="100" />
        <el-table-column label="科类" align="center" prop="category" min-width="100" />
        <el-table-column label="高考分数" align="center" prop="score" min-width="100" />
        <el-table-column label="志愿数量" align="center" prop="volunteerCount" min-width="100" />
        <el-table-column label="创建时间" align="center" prop="createTime" min-width="180" />
        <el-table-column label="操作" align="center" min-width="120">
          <template #default="scope">
            <el-tooltip content="查看详情" placement="top">
              <el-button link type="primary" icon="View" @click="handleViewDetail(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['gaokao:plan:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['gaokao:plan:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改志愿方案对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="700px" append-to-body>
      <el-form ref="planFormRef" :model="form" :rules="rules" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="用户" prop="userId">
              <el-select v-model="form.userId" placeholder="请选择用户" filterable>
                <el-option
                  v-for="user in userList"
                  :key="user.userId"
                  :label="user.nickName + '(' + user.userName + ')'"
                  :value="user.userId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="方案名称" prop="planName">
              <el-input v-model="form.planName" placeholder="请输入方案名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="批次" prop="batch">
              <el-select v-model="form.batch" placeholder="请选择批次">
                <el-option label="本科" value="本科" />
                <el-option label="专科" value="专科" />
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
            <el-form-item label="高考分数" prop="score">
              <el-input-number v-model="form.score" :min="0" :max="750" placeholder="请输入高考分数" />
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

<script setup name="Plan" lang="ts">
import { listPlan, getPlan, delPlan, addPlan, updatePlan, listUser, UserVO } from '@/api/gaokao/plan';
import { VolunteerPlanVO, VolunteerPlanQuery, VolunteerPlanForm } from '@/api/gaokao/plan/types';
import { useRouter } from 'vue-router';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const router = useRouter();

const planList = ref<VolunteerPlanVO[]>([]);
const userList = ref<UserVO[]>([]);
const userMap = ref<Map<number, UserVO>>(new Map());
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const planFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: VolunteerPlanForm = {
  id: undefined,
  userId: undefined,
  planName: undefined,
  batch: undefined,
  category: undefined,
  score: undefined,
  remark: undefined
};
const data = reactive<PageData<VolunteerPlanForm, VolunteerPlanQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    userId: undefined,
    planName: undefined,
    batch: undefined
  },
  rules: {
    userId: [{ required: true, message: '用户不能为空', trigger: 'change' }],
    planName: [{ required: true, message: '方案名称不能为空', trigger: 'blur' }],
    batch: [{ required: true, message: '批次不能为空', trigger: 'change' }],
    category: [{ required: true, message: '科类不能为空', trigger: 'change' }],
    score: [{ required: true, message: '高考分数不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询志愿方案列表 */
const getList = async () => {
  loading.value = true;
  const res = await listPlan(queryParams.value);
  planList.value = res.rows;
  total.value = res.total;
  loading.value = false;
};

/** 查询用户列表 */
const getUserList = async () => {
  const res = await listUser({ pageNum: 1, pageSize: 1000 });
  userList.value = res.rows;
  userMap.value.clear();
  userList.value.forEach((user) => {
    userMap.value.set(user.userId, user);
  });
};

/** 根据用户ID获取用户名称 */
const getUserName = (userId: number) => {
  const user = userMap.value.get(userId);
  if (user) {
    return user.nickName + '(' + user.userName + ')';
  }
  return userId;
};

/** 查看详情 */
const handleViewDetail = (row: VolunteerPlanVO) => {
  router.push({
    path: '/gaokao/detail',
    query: { planId: row.id }
  });
};

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
};

/** 表单重置 */
const reset = () => {
  form.value = { ...initFormData };
  planFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: VolunteerPlanVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加志愿方案';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: VolunteerPlanVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getPlan(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改志愿方案';
};

/** 提交按钮 */
const submitForm = () => {
  planFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      const isEdit = !!form.value.id;
      if (isEdit) {
        await updatePlan(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addPlan(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess(isEdit ? '修改成功' : '新增成功');
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: VolunteerPlanVO) => {
  const _ids = row?.id || ids.value;
  const confirm = await proxy?.$modal.confirm('是否确认删除所选志愿方案？');
  if (!confirm) return;
  await delPlan(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(() => {
  getUserList();
  getList();
});
</script>
