<template>
  <div class="payment-success-container">
    <Header />
    
    <main class="main-content">
      <div class="container">
        <div class="success-card">
          <div class="success-icon">✓</div>
          <h1>支付成功！</h1>
          <p>您的订单已支付成功，可以在个人中心查看订单详情</p>
          
          <div class="order-info">
            <p><strong>订单号：</strong> {{ orderInfo.orderNo }}</p>
            <p><strong>支付金额：</strong> ¥{{ orderInfo.totalAmount }}</p>
            <p><strong>支付时间：</strong> {{ orderInfo.payTime }}</p>
          </div>
          
          <div class="action-buttons">
            <button class="view-orders-btn" @click="viewOrders">查看订单</button>
            <button class="back-home-btn" @click="backToHome">返回首页</button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import Header from '../components/Header.vue';

const route = useRoute();
const router = useRouter();

const orderInfo = ref({
  orderNo: route.query.out_trade_no || '',
  totalAmount: route.query.total_amount || '',
  payTime: new Date().toLocaleString()
});

onMounted(() => {
  // 通知父页面支付成功
  window.opener?.postMessage('payment_success', '*');
});

const viewOrders = () => {
  router.push('/personal/orders');
};

const backToHome = () => {
  router.push('/');
};
</script>

<style scoped>
.payment-success-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
}

.main-content {
  padding: 60px 0;
  display: flex;
  align-items: center;
  min-height: calc(100vh - 120px);
}

.container {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 20px;
}

.success-card {
  background: white;
  border-radius: 20px;
  padding: 40px;
  text-align: center;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.success-icon {
  width: 80px;
  height: 80px;
  background: #52c41a;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  margin: 0 auto 20px;
}

h1 {
  color: #1a1a2e;
  margin-bottom: 15px;
  font-size: 2rem;
}

p {
  color: #6b7280;
  margin-bottom: 30px;
  font-size: 1.1rem;
  line-height: 1.6;
}

.order-info {
  background: #f8fafc;
  padding: 20px;
  border-radius: 10px;
  margin-bottom: 30px;
  text-align: left;
}

.order-info p {
  margin: 10px 0;
  color: #4b5563;
}

.order-info strong {
  color: #1a1a2e;
  width: 100px;
  display: inline-block;
}

.action-buttons {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.view-orders-btn, .back-home-btn {
  padding: 12px 30px;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.view-orders-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.view-orders-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.3);
}

.back-home-btn {
  background: #f3f4f6;
  color: #4b5563;
}

.back-home-btn:hover {
  background: #e5e7eb;
  transform: translateY(-2px);
}
</style>