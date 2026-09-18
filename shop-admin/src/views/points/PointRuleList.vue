<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Button, Form, FormInput, FormInputNumber, FormSelect, Toast } from '@kousum/semi-ui-vue'
import { getPointRules, updatePointRule } from '@/api/index'

const loading = ref(false)
const rules = ref<any[]>([])

async function loadData() {
  loading.value = true
  try {
    rules.value = await getPointRules()
  }
  finally {
    loading.value = false
  }
}

async function handleSave(record: any, values: Record<string, any>) {
  try {
    await updatePointRule(record.id, {
      ruleName: values.ruleName,
      ruleValue: values.ruleValue,
      status: values.status,
    })
    Toast.success('已保存')
    loadData()
  }
  catch { /* interceptor */ }
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>积分规则</h2>
      <p class="desc">实付金额（元）× 规则值 = 获得积分（向下取整），在订单支付成功后发放</p>
    </div>
    <div v-if="loading" class="empty">加载中...</div>
    <div v-else-if="!rules.length" class="empty">暂无规则，请执行 sql/points-system.sql</div>
    <div v-for="rule in rules" :key="rule.id" class="rule-card">
      <div class="rule-type">{{ rule.ruleType }}</div>
      <Form :init-values="rule" @submit="(v: any) => handleSave(rule, v)">
        <FormInput field="ruleName" label="规则名称" />
        <FormInputNumber field="ruleValue" label="每 1 元获得积分" :min="0" :step="0.1" />
        <FormSelect field="status" label="状态">
          <FormSelect.Option :value="1" label="启用" />
          <FormSelect.Option :value="0" label="禁用" />
        </FormSelect>
        <Button theme="solid" html-type="submit" style="background:#FF5722;border-color:#FF5722;margin-top:12px">
          保存
        </Button>
      </Form>
    </div>
  </div>
</template>

<style scoped>
.desc { color: #6b7280; font-size: 13px; margin-top: 8px; }
.empty { padding: 40px; text-align: center; color: #9ca3af; }
.rule-card {
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
  max-width: 480px;
}
.rule-type { font-weight: 600; margin-bottom: 12px; color: #374151; }
</style>
