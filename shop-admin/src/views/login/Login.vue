<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Form, FormInput, Button, Toast } from '@kousum/semi-ui-vue'
import { adminLogin } from '@/api/index'
import LoginIllustration from '@/components/LoginIllustration.vue'
import { useUserStore } from '@/stores/user'
import { homeOf } from '@/utils/roles'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const captchaCode = ref(generateCaptcha())

function generateCaptcha() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  return Array.from({ length: 4 }, () => chars[Math.floor(Math.random() * chars.length)]).join('')
}

function refreshCaptcha() {
  captchaCode.value = generateCaptcha()
}

async function handleSubmit(values: Record<string, string>) {
  if (!values.captcha || values.captcha.toUpperCase() !== captchaCode.value) {
    Toast.warning('验证码错误')
    refreshCaptcha()
    return
  }
  loading.value = true
  try {
    const res = await adminLogin({
      account: values.account,
      password: values.password,
      captcha: values.captcha,
    })
    userStore.setLogin(res.token, res.userInfo)
    Toast.success('登录成功')
    router.push(homeOf(res.userInfo?.role))
  } catch {
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-left">
      <LoginIllustration />
      <p class="credit">
        插画风格参考
        <a href="https://storyset.com/food" target="_blank" rel="noopener">Storyset</a>
      </p>
    </div>
    <div class="login-right">
      <div class="login-card">
        <img class="login-logo" src="/logo.webp" alt="餐饮点餐管理后台" />
        <h1>在线点餐与外卖配送</h1>
        <p class="subtitle">平台、商家、后厨、骑手使用不同账号登录</p>
        <Form
          :init-values="{ account: 'admin', password: 'admin123' }"
          @submit="handleSubmit"
        >
          <FormInput
            field="account"
            label="管理员账号"
            placeholder="请输入账号"
            :rules="[{ required: true, message: '请输入账号' }]"
          />
          <FormInput
            field="password"
            label="密码"
            type="password"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请输入密码' }]"
          />
          <div class="captcha-row">
            <FormInput
              field="captcha"
              label="验证码"
              placeholder="请输入验证码"
              :rules="[{ required: true, message: '请输入验证码' }]"
              style="flex: 1"
            />
            <div class="captcha-box" @click="refreshCaptcha" title="点击刷新">
              {{ captchaCode }}
            </div>
          </div>
          <Button
            html-type="submit"
            theme="solid"
            block
            :loading="loading"
            class="login-btn"
          >
            登录
          </Button>
        </Form>
        <div class="demo-accounts">
          <p>演示账号密码都是 admin123</p>
          <p>admin 平台管理员 · merchant 商家 · kitchen 后厨 · rider 骑手</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.login-page {
  display: flex;
  min-height: 100vh;
  background: #fff;
}

.login-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #fff5f2 0%, #ffe8e0 100%);
  padding: 40px;

  .credit {
    margin-top: 16px;
    font-size: 12px;
    color: #9ca3af;

    a {
      color: #ff5722;
      text-decoration: none;
    }
  }
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.login-card {
  width: 100%;
  max-width: 400px;

  .login-logo {
    width: 48px;
    height: 48px;
    object-fit: contain;
    margin-bottom: 16px;
  }

  h1 {
    font-size: 24px;
    font-weight: 700;
    margin-bottom: 8px;
    color: #1f2937;
  }

  .subtitle {
    color: #6b7280;
    margin-bottom: 32px;
    font-size: 14px;
  }
}

.captcha-row {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.captcha-box {
  width: 100px;
  height: 32px;
  margin-top: 30px;
  margin-bottom: 24px;
  background: linear-gradient(135deg, #ff5722, #ff8a65);
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  cursor: pointer;
  user-select: none;
  flex-shrink: 0;
}

.login-btn {
  background: #ff5722 !important;
  border-color: #ff5722 !important;
  height: 40px;
  font-size: 15px;
}

.demo-accounts {
  margin-top: 20px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.7;
}

</style>
