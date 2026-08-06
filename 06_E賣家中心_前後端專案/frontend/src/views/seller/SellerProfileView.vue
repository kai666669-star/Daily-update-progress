<template>
  <section class="seller-profile-page">
    <header class="page-header profile-header">
      <div>
        <h2>商家資料</h2>
        <p>維護商店介紹、聯絡資訊、營業設定與通知偏好。</p>
      </div>
    </header>

    <form class="profile-form" @submit.prevent="saveProfile">
      <section class="profile-section">
        <div class="section-title">
          <h3>基本資料</h3>
          <span>顯示在商店首頁</span>
        </div>
        <div class="profile-basic-grid">
          <label class="logo-field">
            <span>LOGO</span>
            <div class="logo-preview">
              <img
                v-if="form.logoUrl"
                :src="form.logoUrl"
                alt="商店 LOGO 預覽"
              />
              <strong v-else>{{ logoInitial }}</strong>
            </div>
            <input v-model.trim="form.logoUrl" placeholder="貼上圖片網址" />
          </label>
          <div class="profile-fields">
            <label>
              商店名稱
              <input v-model.trim="form.storeName" required />
            </label>
            <label>
              商店介紹
              <textarea
                v-model.trim="form.storeDescription"
                rows="5"
                required
              />
            </label>
          </div>
        </div>
      </section>

      <section class="profile-section">
        <div class="section-title">
          <h3>聯絡資訊</h3>
          <span>提供買家與平台聯繫</span>
        </div>
        <div class="profile-grid">
          <label>
            Email
            <input v-model.trim="form.email" type="email" required />
          </label>
          <label>
            電話
            <input v-model.trim="form.phone" required />
          </label>
          <label class="wide-field">
            地址
            <input v-model.trim="form.address" required />
          </label>
        </div>
      </section>

      <section class="profile-section">
        <div class="section-title">
          <h3>營業資訊</h3>
          <span>讓買家了解服務時間</span>
        </div>
        <div class="profile-grid">
          <label>
            營業時間
            <input v-model.trim="form.businessHours" required />
          </label>
          <label>
            配送方式
            <select v-model="form.deliveryMethod">
              <option>宅配</option>
              <option>超商取貨</option>
              <option>宅配、超商取貨</option>
            </select>
          </label>
        </div>
      </section>

      <section class="profile-section">
        <div class="section-title">
          <h3>銀行資訊</h3>
          <span>平台撥款使用</span>
        </div>
        <div class="profile-grid">
          <label>
            銀行
            <input v-model.trim="form.bankName" required />
          </label>
          <label>
            帳號
            <input v-model.trim="form.bankAccount" required />
          </label>
        </div>
      </section>

      <section class="profile-section">
        <div class="section-title">
          <h3>通知設定</h3>
          <span>選擇要接收的提醒</span>
        </div>
        <div class="notification-options">
          <label>
            <input v-model="form.emailNotification" type="checkbox" />
            Email
          </label>
          <label>
            <input v-model="form.orderNotification" type="checkbox" />
            訂單通知
          </label>
        </div>
      </section>

      <div class="profile-actions">
        <button class="secondary-button" type="button" @click="resetProfile">
          取消
        </button>
        <button type="submit">儲存</button>
      </div>
    </form>

    <p v-if="message" class="message">{{ message }}</p>
  </section>
</template>

<script setup>
import { computed, reactive, ref } from "vue";

const initialProfile = {
  logoUrl: "",
  storeName: "森林選物",
  storeDescription:
    "精選日常生活用品、居家小物與實用商品，提供穩定品質與快速出貨服務。",
  email: "seller01@example.com",
  phone: "0923-456-789",
  address: "台北市中正區專題路 100 號",
  businessHours: "週一至週五 09:00 - 18:00",
  deliveryMethod: "宅配、超商取貨",
  bankName: "DINO 商業銀行",
  bankAccount: "012345678901",
  emailNotification: true,
  orderNotification: true,
};

const form = reactive({ ...initialProfile });
const message = ref("");

const logoInitial = computed(() => form.storeName.slice(0, 1) || "D");

function resetProfile() {
  Object.assign(form, initialProfile);
  message.value = "已取消變更";
}

function saveProfile() {
  Object.assign(initialProfile, form);
  message.value = "商家資料已儲存（第一階段僅保存在前端畫面）";
}
</script>
