/**
 * Food Delivery Mini Program H5 Prototype - 1:1 High Fidelity Logic & Templates
 * All icons use FontAwesome 6
 */

// 全局状态
const state = {
  currentScreen: 1, // 1: 首页, 2: 点餐, 3: 详情, 4: 购物车, 5: 结算, 6: 成功, 7: 订单列表, 8: 我的
  viewMode: 'phone', // 'phone' | 'gallery'
  activeCategory: '套餐',
  detailSpec: '标准份',
  detailQty: 1,
  deliveryType: '外卖配送', // '外卖配送' | '到店自取'
  payMethod: 'wechat', // 'wechat' | 'alipay'
  orderFilter: '全部', // '全部' | '待付款' | '配送中' | '已完成'
  isFavorite: false,
  
  // 购物车数据 (与设计图 Screen 4 一致)
  cartItems: [
    {
      id: 1,
      name: '经典牛肉堡套餐',
      spec: '标准份',
      price: 28.9,
      count: 1,
      image: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80'
    },
    {
      id: 2,
      name: '香辣鸡腿堡',
      spec: '常规',
      price: 24.9,
      count: 1,
      image: 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=300&auto=format&fit=crop&q=80'
    },
    {
      id: 3,
      name: '冰爽柠檬茶 (大)',
      spec: '正常冰/微糖',
      price: 8.9,
      count: 1,
      image: 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=300&auto=format&fit=crop&q=80'
    }
  ],
  packingFee: 2.0,
  couponDiscount: 5.0,

  // 菜单数据
  categories: ['推荐', '套餐', '汉堡', '小吃', '饮品', '沙拉', '甜品', '其他'],
  dishes: [
    {
      id: 101,
      name: '经典牛肉堡套餐',
      price: 28.9,
      sales: 326,
      category: '套餐',
      image: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80'
    },
    {
      id: 102,
      name: '香辣鸡腿堡套餐',
      price: 26.9,
      sales: 298,
      category: '套餐',
      image: 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=300&auto=format&fit=crop&q=80'
    },
    {
      id: 103,
      name: '双层芝士堡套餐',
      price: 32.9,
      sales: 186,
      category: '套餐',
      image: 'https://images.unsplash.com/photo-1550547660-d9450f859349?w=300&auto=format&fit=crop&q=80'
    },
    {
      id: 104,
      name: '劲脆鸡排套餐',
      price: 24.9,
      sales: 152,
      category: '套餐',
      image: 'https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300&auto=format&fit=crop&q=80'
    },
    {
      id: 105,
      name: '儿童欢聚套餐',
      price: 21.9,
      sales: 96,
      category: '套餐',
      image: 'https://images.unsplash.com/photo-1561758033-d89a9ad46330?w=300&auto=format&fit=crop&q=80'
    }
  ]
};

// 计算购物车数量与总价
function getCartSummary() {
  const totalCount = state.cartItems.reduce((sum, item) => sum + item.count, 0);
  const itemsPrice = state.cartItems.reduce((sum, item) => sum + item.price * item.count, 0);
  const totalAmount = (itemsPrice > 0 ? (itemsPrice + state.packingFee - state.couponDiscount) : 0).toFixed(1);
  return {
    totalCount,
    itemsPrice: itemsPrice.toFixed(1),
    totalAmount: Math.max(0, totalAmount)
  };
}

// 轻提示 Toast
function showToast(msg) {
  let toast = document.getElementById('global-toast');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'global-toast';
    toast.className = 'toast-notice';
    document.body.appendChild(toast);
  }
  toast.innerText = msg;
  toast.classList.add('show');
  setTimeout(() => {
    toast.classList.remove('show');
  }, 1800);
}

// 切换视图模式：手机交互模式 / 8屏全景画板模式
function setViewMode(mode) {
  state.viewMode = mode;
  document.querySelectorAll('.view-mode-btn').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.mode === mode);
  });
  const phoneContainer = document.getElementById('phone-view-container');
  const galleryContainer = document.getElementById('gallery-view-container');
  const quickNav = document.getElementById('screen-quick-nav');

  if (mode === 'phone') {
    phoneContainer.style.display = 'flex';
    galleryContainer.classList.remove('active');
    quickNav.style.display = 'flex';
    renderCurrentPhoneScreen();
  } else {
    phoneContainer.style.display = 'none';
    galleryContainer.classList.add('active');
    quickNav.style.display = 'none';
    renderAllGalleryScreens();
  }
}

// 切换当前手机屏幕
function navigateTo(screenNum) {
  state.currentScreen = screenNum;
  // 更新快捷按钮高亮
  document.querySelectorAll('.quick-nav-btn').forEach(btn => {
    btn.classList.toggle('active', parseInt(btn.dataset.screen) === screenNum);
  });
  if (state.viewMode === 'phone') {
    renderCurrentPhoneScreen();
  }
}

// ==========================================================================
// 8个页面的 HTML 渲染模板生成器
// ==========================================================================

// 底部 TabBar HTML
function renderTabBar(activeTab, isPhone = true) {
  const cartSummary = getCartSummary();
  return `
    <div class="tab-bar">
      <div class="tab-item ${activeTab === 'home' ? 'active' : ''}" onclick="${isPhone ? 'navigateTo(1)' : ''}">
        <i class="fa-solid fa-house"></i>
        <span>首页</span>
      </div>
      <div class="tab-item ${activeTab === 'order' ? 'active' : ''}" onclick="${isPhone ? 'navigateTo(2)' : ''}">
        <i class="fa-solid fa-utensils"></i>
        <span>点餐</span>
      </div>
      <div class="tab-item ${activeTab === 'list' ? 'active' : ''}" onclick="${isPhone ? 'navigateTo(7)' : ''}">
        <i class="fa-solid fa-receipt"></i>
        <span>订单</span>
      </div>
      <div class="tab-item ${activeTab === 'my' ? 'active' : ''}" onclick="${isPhone ? 'navigateTo(8)' : ''}">
        <i class="fa-solid fa-user"></i>
        <span>我的</span>
      </div>
    </div>
  `;
}

// 屏幕 1: 首页
function renderScreen1Home(isPhone = true) {
  return `
    <div class="screen-viewport">
      <!-- 头部：定位、扫码、搜索 -->
      <div class="home-header">
        <div class="home-top-nav">
          <div class="location-selector" onclick="${isPhone ? "showToast('已切换至绿城广场店')" : ''}">
            <i class="fa-solid fa-location-dot location-pin"></i>
            <span>杭州市 · 绿城广场店</span>
            <i class="fa-solid fa-caret-down arrow-down"></i>
          </div>
          <div class="header-actions">
            <i class="fa-solid fa-qrcode" title="扫一扫" onclick="${isPhone ? "showToast('打开扫一扫')" : ''}"></i>
            <i class="fa-solid fa-sliders" title="筛选设置" onclick="${isPhone ? "showToast('偏好设置')" : ''}"></i>
          </div>
        </div>
        <div class="search-box" onclick="${isPhone ? 'navigateTo(2)' : ''}">
          <i class="fa-solid fa-magnifying-glass"></i>
          <span>搜索你想吃的美味</span>
        </div>
      </div>

      <!-- Banner 卡片 -->
      <div class="banner-section">
        <div class="hero-banner">
          <div class="banner-content">
            <div class="banner-title">美味汉堡<br>元气一整天</div>
            <div class="banner-sub">精选食材 · 新鲜现做</div>
            <button class="banner-btn" onclick="${isPhone ? 'navigateTo(2)' : ''}">
              立即点餐
              <i class="fa-solid fa-chevron-right" style="font-size: 10px;"></i>
            </button>
          </div>
          <img class="banner-img" src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&auto=format&fit=crop&q=80" alt="美味汉堡">
        </div>
      </div>

      <!-- 4大金刚区分类 -->
      <div class="category-grid">
        <div class="category-item" onclick="${isPhone ? 'navigateTo(2)' : ''}">
          <div class="category-icon-wrapper">
            <img class="category-icon-img" src="https://images.unsplash.com/photo-1594212699903-ec8a3eca50f5?w=100&auto=format&fit=crop&q=80" alt="套餐">
          </div>
          <span>套餐</span>
        </div>
        <div class="category-item" onclick="${isPhone ? 'navigateTo(2)' : ''}">
          <div class="category-icon-wrapper">
            <img class="category-icon-img" src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=100&auto=format&fit=crop&q=80" alt="汉堡">
          </div>
          <span>汉堡</span>
        </div>
        <div class="category-item" onclick="${isPhone ? 'navigateTo(2)' : ''}">
          <div class="category-icon-wrapper">
            <img class="category-icon-img" src="https://images.unsplash.com/photo-1576107232684-1279f3908594?w=100&auto=format&fit=crop&q=80" alt="小吃">
          </div>
          <span>小吃</span>
        </div>
        <div class="category-item" onclick="${isPhone ? 'navigateTo(2)' : ''}">
          <div class="category-icon-wrapper">
            <img class="category-icon-img" src="https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=100&auto=format&fit=crop&q=80" alt="饮品">
          </div>
          <span>饮品</span>
        </div>
      </div>

      <!-- 猜你喜欢 Section -->
      <div class="recommend-section">
        <div class="section-header">
          <div class="section-title">猜你喜欢</div>
          <div class="section-more" onclick="${isPhone ? 'navigateTo(2)' : ''}">
            查看更多 <i class="fa-solid fa-chevron-right" style="font-size: 10px;"></i>
          </div>
        </div>
        <div class="recommend-cards">
          <div class="recommend-card" onclick="${isPhone ? 'navigateTo(3)' : ''}">
            <img src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80" alt="经典牛肉堡套餐">
            <div class="title">经典牛肉堡套餐</div>
            <div class="price-row">
              <span class="price"><span class="price-symbol">¥</span>28.9</span>
              <span class="sales-count">月售 326</span>
            </div>
          </div>
          <div class="recommend-card" onclick="${isPhone ? 'navigateTo(3)' : ''}">
            <img src="https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=300&auto=format&fit=crop&q=80" alt="香辣鸡腿堡">
            <div class="title">香辣鸡腿堡</div>
            <div class="price-row">
              <span class="price"><span class="price-symbol">¥</span>24.9</span>
              <span class="sales-count">月售 218</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部 TabBar -->
      ${renderTabBar('home', isPhone)}
    </div>
  `;
}

// 屏幕 2: 点餐分类页
function renderScreen2Order(isPhone = true) {
  return `
    <div class="screen-viewport" style="display: flex; flex-direction: column; height: 100%;">
      <!-- 导航栏 -->
      <div class="page-nav-bar">
        <div class="page-nav-left" onclick="${isPhone ? 'navigateTo(1)' : ''}">
          <i class="fa-solid fa-chevron-left" style="cursor: pointer;"></i>
        </div>
        <div class="page-nav-title">点餐</div>
        <div class="page-nav-right" onclick="${isPhone ? 'navigateTo(4)' : ''}">
          <i class="fa-solid fa-cart-shopping" style="cursor: pointer;"></i>
        </div>
      </div>

      <!-- 搜索框 -->
      <div class="order-search-bar">
        <div class="search-box">
          <i class="fa-solid fa-magnifying-glass"></i>
          <span>搜索菜品</span>
        </div>
      </div>

      <!-- 分类左右联动布局 -->
      <div class="menu-split-view">
        <!-- 左侧分类竖排 -->
        <div class="category-sidebar">
          ${state.categories.map(cat => `
            <div class="side-cat-item ${state.activeCategory === cat ? 'active' : ''}" onclick="${isPhone ? `selectCategory('${cat}')` : ''}">
              ${cat}
            </div>
          `).join('')}
        </div>

        <!-- 右侧菜品列表 -->
        <div class="menu-dish-list">
          ${state.dishes.map(dish => `
            <div class="dish-item-card">
              <img class="dish-thumb" src="${dish.image}" alt="${dish.name}" onclick="${isPhone ? 'navigateTo(3)' : ''}">
              <div class="dish-info">
                <div>
                  <div class="dish-name" onclick="${isPhone ? 'navigateTo(3)' : ''}">${dish.name}</div>
                  <div class="dish-sales">月售 ${dish.sales}</div>
                </div>
                <div class="dish-bottom-row">
                  <div class="price"><span class="price-symbol">¥</span>${dish.price.toFixed(1)}</div>
                  <button class="add-btn" onclick="${isPhone ? `addDishToCart(${dish.id})` : ''}">
                    <i class="fa-solid fa-plus"></i>
                  </button>
                </div>
              </div>
            </div>
          `).join('')}
        </div>
      </div>

      <!-- 底部 TabBar -->
      ${renderTabBar('order', isPhone)}
    </div>
  `;
}

// 屏幕 3: 商品详情页
function renderScreen3Detail(isPhone = true) {
  return `
    <div class="screen-viewport no-tab">
      <!-- 顶部浮层导航与大图 -->
      <div class="detail-hero">
        <div class="detail-nav-floating">
          <div class="float-circle-btn" onclick="${isPhone ? 'navigateTo(2)' : ''}">
            <i class="fa-solid fa-chevron-left"></i>
          </div>
          <div style="display: flex; gap: 8px;">
            <div class="float-circle-btn" onclick="${isPhone ? "showToast('已生成分享卡片')" : ''}">
              <i class="fa-solid fa-arrow-up-from-bracket"></i>
            </div>
            <div class="float-circle-btn" onclick="${isPhone ? "showToast('更多操作')" : ''}">
              <i class="fa-solid fa-ellipsis"></i>
            </div>
          </div>
        </div>
        <img class="detail-hero-img" src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80" alt="经典牛肉堡套餐">
      </div>

      <!-- 商品主体信息 -->
      <div class="detail-body">
        <div class="detail-title">经典牛肉堡套餐</div>
        <div class="detail-price-row">
          <span class="price" style="font-size: 20px;"><span class="price-symbol">¥</span>28.9</span>
          <span class="sales-count" style="font-size: 11px;">月售 326</span>
        </div>
        <div class="detail-desc">
          精选澳洲牛肉，搭配新鲜蔬菜，经典美味，口感丰富让你一口满足！
        </div>

        <!-- 套餐包含 -->
        <div class="detail-section-title">套餐包含</div>
        <div class="combo-includes-grid">
          <div class="combo-item-box">
            <img src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=80&auto=format&fit=crop&q=80" alt="牛肉堡">
            <span>牛肉堡 1份</span>
          </div>
          <div class="combo-item-box">
            <img src="https://images.unsplash.com/photo-1576107232684-1279f3908594?w=80&auto=format&fit=crop&q=80" alt="薯条">
            <span>薯条 1份</span>
          </div>
          <div class="combo-item-box">
            <img src="https://images.unsplash.com/photo-1554866585-cd94860890b7?w=80&auto=format&fit=crop&q=80" alt="可乐">
            <span>可乐(中) 1份</span>
          </div>
        </div>

        <!-- 规格选择 -->
        <div class="detail-section-title">规格选择</div>
        <div class="spec-selector-row">
          <div class="spec-pills">
            <div class="spec-pill ${state.detailSpec === '标准份' ? 'active' : ''}" onclick="${isPhone ? "selectSpec('标准份')" : ''}">
              标准份
            </div>
            <div class="spec-pill ${state.detailSpec === '大份' ? 'active' : ''}" onclick="${isPhone ? "selectSpec('大份')" : ''}">
              大份
            </div>
          </div>
        </div>

        <!-- 购买数量 -->
        <div class="spec-selector-row" style="margin-top: 14px;">
          <div class="detail-section-title" style="margin-bottom: 0;">购买数量</div>
          <div class="quantity-stepper">
            <div class="stepper-btn" onclick="${isPhone ? 'updateDetailQty(-1)' : ''}">
              <i class="fa-solid fa-minus"></i>
            </div>
            <div class="stepper-count">${state.detailQty}</div>
            <div class="stepper-btn primary" onclick="${isPhone ? 'updateDetailQty(1)' : ''}">
              <i class="fa-solid fa-plus"></i>
            </div>
          </div>
        </div>
      </div>

      <!-- 详情页底部操作栏 -->
      <div class="detail-bottom-bar">
        <div class="favorite-btn ${state.isFavorite ? 'active' : ''}" onclick="${isPhone ? 'toggleFavorite()' : ''}">
          <i class="${state.isFavorite ? 'fa-solid' : 'fa-regular'} fa-heart"></i>
          <span>${state.isFavorite ? '已收藏' : '收藏'}</span>
        </div>
        <button class="add-cart-large-btn" onclick="${isPhone ? 'addDetailToCart()' : ''}">
          加入购物车
        </button>
      </div>
    </div>
  `;
}

// 屏幕 4: 购物车页
function renderScreen4Cart(isPhone = true) {
  const summary = getCartSummary();
  return `
    <div class="screen-viewport no-tab">
      <!-- 顶部导航 -->
      <div class="page-nav-bar">
        <div class="page-nav-left" onclick="${isPhone ? 'navigateTo(2)' : ''}">
          <i class="fa-solid fa-chevron-left" style="cursor: pointer;"></i>
        </div>
        <div class="page-nav-title">购物车</div>
        <div class="page-nav-right" style="font-size: 13px; color: #9CA3AF; cursor: pointer;" onclick="${isPhone ? 'clearCart()' : ''}">
          清空
        </div>
      </div>

      <!-- 购物车列表项 -->
      <div class="cart-list-container">
        ${state.cartItems.map(item => `
          <div class="cart-item-card">
            <img src="${item.image}" alt="${item.name}">
            <div class="cart-item-details">
              <div class="cart-item-name">${item.name}</div>
              <div class="cart-item-spec">${item.spec}</div>
              <div class="cart-item-price-stepper">
                <div class="price"><span class="price-symbol">¥</span>${item.price.toFixed(1)}</div>
                <div class="quantity-stepper">
                  <div class="stepper-btn" onclick="${isPhone ? `changeCartQty(${item.id}, -1)` : ''}">
                    <i class="fa-solid fa-minus"></i>
                  </div>
                  <div class="stepper-count">${item.count}</div>
                  <div class="stepper-btn primary" onclick="${isPhone ? `changeCartQty(${item.id}, 1)` : ''}">
                    <i class="fa-solid fa-plus"></i>
                  </div>
                </div>
              </div>
            </div>
          </div>
        `).join('')}

        <!-- 优惠券卡片 -->
        <div class="coupon-card" onclick="${isPhone ? "showToast('已默认应用最高满减券')" : ''}">
          <div class="coupon-left">
            <i class="fa-solid fa-ticket"></i>
            <span>优惠券</span>
          </div>
          <div class="coupon-right">
            <span>-¥${state.couponDiscount}</span>
            <i class="fa-solid fa-chevron-right" style="font-size: 10px; color: #9CA3AF;"></i>
          </div>
        </div>

        <!-- 打包费 -->
        <div class="package-fee-row">
          <span>打包费 <i class="fa-regular fa-circle-question" style="font-size: 11px;"></i></span>
          <span>¥${state.packingFee.toFixed(1)}</span>
        </div>
      </div>

      <!-- 底部结算栏 -->
      <div class="cart-checkout-bar">
        <div class="cart-total-info">
          <span>合计:</span>
          <span class="amount"><span style="font-size: 13px;">¥</span>${summary.totalAmount}</span>
        </div>
        <button class="checkout-submit-btn" onclick="${isPhone ? 'navigateTo(5)' : ''}">
          去结算 (${summary.totalCount})
        </button>
      </div>
    </div>
  `;
}

// 屏幕 5: 确认订单页
function renderScreen5Checkout(isPhone = true) {
  const summary = getCartSummary();
  return `
    <div class="screen-viewport no-tab">
      <!-- 导航栏 -->
      <div class="page-nav-bar">
        <div class="page-nav-left" onclick="${isPhone ? 'navigateTo(4)' : ''}">
          <i class="fa-solid fa-chevron-left" style="cursor: pointer;"></i>
        </div>
        <div class="page-nav-title">确认订单</div>
        <div class="page-nav-right"></div>
      </div>

      <!-- 配送方式切换 -->
      <div class="checkout-segmented-control">
        <div class="segmented-wrapper">
          <div class="segmented-item ${state.deliveryType === '外卖配送' ? 'active' : ''}" onclick="${isPhone ? "toggleDelivery('外卖配送')" : ''}">
            外卖配送
          </div>
          <div class="segmented-item ${state.deliveryType === '到店自取' ? 'active' : ''}" onclick="${isPhone ? "toggleDelivery('到店自取')" : ''}">
            到店自取
          </div>
        </div>
      </div>

      <div class="checkout-container">
        <!-- 地址卡片 -->
        <div class="checkout-card">
          <div class="address-row" onclick="${isPhone ? "showToast('更换收货地址')" : ''}">
            <i class="fa-solid fa-location-dot address-icon"></i>
            <div class="address-content">
              <div class="address-detail">浙江省杭州市西湖区文一路 绿城广场1号楼 1203室</div>
              <div class="address-contact">张先生 138 **** 8888</div>
            </div>
            <i class="fa-solid fa-chevron-right" style="color: #9CA3AF; font-size: 12px; margin-top: 4px;"></i>
          </div>
        </div>

        <!-- 配送信息卡片 -->
        <div class="checkout-card">
          <div class="form-info-row" onclick="${isPhone ? "showToast('选择送达时间')" : ''}">
            <span class="form-label">送达时间</span>
            <span class="form-val">
              预计 12:20 送达 <i class="fa-solid fa-chevron-right" style="font-size: 10px;"></i>
            </span>
          </div>
          <div class="form-info-row" onclick="${isPhone ? "showToast('填写订单备注')" : ''}">
            <span class="form-label">订单备注</span>
            <span class="form-val">
              口味、偏好等 <i class="fa-solid fa-chevron-right" style="font-size: 10px;"></i>
            </span>
          </div>
        </div>

        <!-- 支付方式 -->
        <div class="checkout-card">
          <div class="form-label" style="margin-bottom: 8px;">支付方式</div>
          <div class="payment-options">
            <div class="payment-item" onclick="${isPhone ? "selectPayment('wechat')" : ''}">
              <div class="payment-brand">
                <i class="fa-brands fa-weixin" style="color: #07C160; font-size: 20px;"></i>
                <span>微信支付</span>
              </div>
              <div class="radio-circle ${state.payMethod === 'wechat' ? 'checked' : ''}">
                ${state.payMethod === 'wechat' ? '<i class="fa-solid fa-check"></i>' : ''}
              </div>
            </div>
            <div class="payment-item" onclick="${isPhone ? "selectPayment('alipay')" : ''}">
              <div class="payment-brand">
                <i class="fa-brands fa-alipay" style="color: #1677FF; font-size: 20px;"></i>
                <span>支付宝支付</span>
              </div>
              <div class="radio-circle ${state.payMethod === 'alipay' ? 'checked' : ''}">
                ${state.payMethod === 'alipay' ? '<i class="fa-solid fa-check"></i>' : ''}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部结算栏 -->
      <div class="cart-checkout-bar">
        <div class="cart-total-info">
          <span>实付:</span>
          <span class="amount"><span style="font-size: 13px;">¥</span>${summary.totalAmount}</span>
        </div>
        <button class="checkout-submit-btn" onclick="${isPhone ? 'submitOrder()' : ''}">
          提交订单
        </button>
      </div>
    </div>
  `;
}

// 屏幕 6: 订单成功页
function renderScreen6Success(isPhone = true) {
  return `
    <div class="screen-viewport no-tab" style="background: #F8F9FA;">
      <!-- 成功状态指示 -->
      <div class="success-banner">
        <div class="success-icon-wrap">
          <i class="fa-solid fa-check"></i>
        </div>
        <div class="success-title">下单成功</div>
        <div class="success-subtitle">感谢您的支持，期待再次光临！</div>
      </div>

      <!-- 订单核心信息卡片 -->
      <div class="order-detail-card">
        <div class="order-num-row">
          <span>订单编号 2024041809305688</span>
          <button class="copy-btn" onclick="${isPhone ? "copyOrderNum('2024041809305688')" : ''}">复制</button>
        </div>

        <div class="delivery-estimate-card">
          <div>
            <div class="estimate-time-title">预计送达时间</div>
            <div class="estimate-time">12:20 <small>(约 30 分钟)</small></div>
          </div>
          <div class="scooter-illustration">
            <i class="fa-solid fa-motorcycle"></i>
          </div>
        </div>

        <!-- 步骤条 -->
        <div class="progress-stepper">
          <div class="progress-step-item active">
            <div class="step-bullet"></div>
            <div class="step-label">已下单</div>
          </div>
          <div class="progress-step-item active">
            <div class="step-bullet"></div>
            <div class="step-label">商家接单</div>
          </div>
          <div class="progress-step-item active">
            <div class="step-bullet"></div>
            <div class="step-label">制作中</div>
          </div>
          <div class="progress-step-item active">
            <div class="step-bullet" style="background: var(--primary-color);"></div>
            <div class="step-label" style="color: var(--primary-color);">配送中</div>
          </div>
          <div class="progress-step-item">
            <div class="step-bullet"></div>
            <div class="step-label">预计送达</div>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="success-actions">
        <button class="contact-merchant-btn" onclick="${isPhone ? "showToast('正在联系绿城广场店...')" : ''}">
          <i class="fa-solid fa-phone"></i>
          联系商家
        </button>
        <button class="view-order-btn" onclick="${isPhone ? 'navigateTo(7)' : ''}">
          查看订单
        </button>
      </div>
    </div>
  `;
}

// 屏幕 7: 我的订单页
function renderScreen7Orders(isPhone = true) {
  return `
    <div class="screen-viewport">
      <!-- 顶部导航 -->
      <div class="page-nav-bar">
        <div class="page-nav-left" onclick="${isPhone ? 'navigateTo(1)' : ''}">
          <i class="fa-solid fa-chevron-left" style="cursor: pointer;"></i>
        </div>
        <div class="page-nav-title">我的订单</div>
        <div class="page-nav-right"></div>
      </div>

      <!-- 订单筛选 Tabs -->
      <div class="order-filter-tabs">
        ${['全部', '待付款', '配送中', '已完成'].map(tab => `
          <div class="filter-tab-item ${state.orderFilter === tab ? 'active' : ''}" onclick="${isPhone ? `selectOrderFilter('${tab}')` : ''}">
            ${tab}
          </div>
        `).join('')}
      </div>

      <!-- 订单卡片列表 -->
      <div class="order-cards-list">
        <!-- 订单 1: 配送中 -->
        <div class="order-history-card">
          <div class="order-card-header">
            <div class="store-name">
              <span>绿城广场店</span>
              <i class="fa-solid fa-chevron-right" style="font-size: 10px; color: #9CA3AF;"></i>
            </div>
            <div class="order-status-badge status-delivering">配送中</div>
          </div>
          <div class="order-card-thumbs" onclick="${isPhone ? 'navigateTo(6)' : ''}">
            <div class="thumbs-group">
              <img src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=100&auto=format&fit=crop&q=80" alt="汉堡">
              <img src="https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=100&auto=format&fit=crop&q=80" alt="汉堡">
              <img src="https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=100&auto=format&fit=crop&q=80" alt="饮品">
            </div>
            <div class="order-summary-right">
              <div class="order-price-bold">共3件 ¥59.7</div>
              <div class="order-status-tip">
                <i class="fa-regular fa-clock"></i> 预计 12:20 送达
              </div>
            </div>
          </div>
          <div class="order-card-actions">
            <button class="action-pill-btn default" onclick="${isPhone ? 'navigateTo(6)' : ''}">查看详情</button>
            <button class="action-pill-btn orange" onclick="${isPhone ? 'reOrder()' : ''}">再来一单</button>
          </div>
        </div>

        <!-- 订单 2: 已完成 -->
        <div class="order-history-card">
          <div class="order-card-header">
            <div class="store-name">
              <span>绿城广场店</span>
              <i class="fa-solid fa-chevron-right" style="font-size: 10px; color: #9CA3AF;"></i>
            </div>
            <div class="order-status-badge status-completed">已完成</div>
          </div>
          <div class="order-card-thumbs" onclick="${isPhone ? 'navigateTo(6)' : ''}">
            <div class="thumbs-group">
              <img src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=100&auto=format&fit=crop&q=80" alt="汉堡">
              <img src="https://images.unsplash.com/photo-1576107232684-1279f3908594?w=100&auto=format&fit=crop&q=80" alt="薯条">
              <img src="https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=100&auto=format&fit=crop&q=80" alt="饮品">
            </div>
            <div class="order-summary-right">
              <div class="order-price-bold">共2件 ¥46.8</div>
              <div class="order-time-tip">下单时间: 2024-04-16 18:32</div>
            </div>
          </div>
          <div class="order-card-actions">
            <button class="action-pill-btn default" onclick="${isPhone ? "showToast('订单已删除')" : ''}">删除订单</button>
            <button class="action-pill-btn orange" onclick="${isPhone ? 'reOrder()' : ''}">再来一单</button>
          </div>
        </div>
      </div>

      <!-- 底部 TabBar -->
      ${renderTabBar('list', isPhone)}
    </div>
  `;
}

// 屏幕 8: 我的页面
function renderScreen8Profile(isPhone = true) {
  return `
    <div class="screen-viewport">
      <!-- 渐变头部与个人资料 -->
      <div class="profile-header-gradient">
        <div class="profile-settings-btn" onclick="${isPhone ? "showToast('打开系统设置')" : ''}">
          <i class="fa-solid fa-gear"></i>
        </div>
        <div class="profile-user-info">
          <img class="profile-avatar" src="https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80" alt="头像">
          <div class="profile-name-box">
            <div class="profile-username">吃货小丸子</div>
            <div class="profile-badge">
              <i class="fa-solid fa-crown" style="color: #FFD700; margin-right: 2px;"></i>
              Lv.3 美食达人
            </div>
          </div>
        </div>
      </div>

      <!-- 资产浮动卡片 -->
      <div class="profile-stats-card">
        <div class="stat-item" onclick="${isPhone ? "showToast('查看可用优惠券 12 张')" : ''}">
          <div class="stat-num">12</div>
          <div class="stat-label">优惠券</div>
        </div>
        <div class="stat-item" onclick="${isPhone ? "showToast('当前积分 860 分')" : ''}">
          <div class="stat-num">860</div>
          <div class="stat-label">积分</div>
        </div>
        <div class="stat-item" onclick="${isPhone ? "showToast('我的收藏 8 个')" : ''}">
          <div class="stat-num">8</div>
          <div class="stat-label">收藏</div>
        </div>
        <div class="stat-item" onclick="${isPhone ? "showToast('收货地址 3 个')" : ''}">
          <div class="stat-num">3</div>
          <div class="stat-label">我的地址</div>
        </div>
      </div>

      <!-- 功能菜单列表 -->
      <div class="profile-menu-card">
        <div class="profile-menu-item" onclick="${isPhone ? 'navigateTo(7)' : ''}">
          <div class="menu-item-left">
            <i class="fa-solid fa-receipt"></i>
            <span>我的订单</span>
          </div>
          <i class="fa-solid fa-chevron-right menu-item-arrow"></i>
        </div>
        <div class="profile-menu-item" onclick="${isPhone ? "showToast('打开我的收藏')" : ''}">
          <div class="menu-item-left">
            <i class="fa-solid fa-heart"></i>
            <span>我的收藏</span>
          </div>
          <i class="fa-solid fa-chevron-right menu-item-arrow"></i>
        </div>
        <div class="profile-menu-item" onclick="${isPhone ? "showToast('打开收货地址管理')" : ''}">
          <div class="menu-item-left">
            <i class="fa-solid fa-location-dot"></i>
            <span>收货地址</span>
          </div>
          <i class="fa-solid fa-chevron-right menu-item-arrow"></i>
        </div>
        <div class="profile-menu-item" onclick="${isPhone ? "showToast('打开积分商城')" : ''}">
          <div class="menu-item-left">
            <i class="fa-solid fa-gift"></i>
            <span>积分商城</span>
          </div>
          <i class="fa-solid fa-chevron-right menu-item-arrow"></i>
        </div>
        <div class="profile-menu-item" onclick="${isPhone ? "showToast('在线客服已连线')" : ''}">
          <div class="menu-item-left">
            <i class="fa-solid fa-headset"></i>
            <span>联系客服</span>
          </div>
          <i class="fa-solid fa-chevron-right menu-item-arrow"></i>
        </div>
        <div class="profile-menu-item" onclick="${isPhone ? "showToast('意见反馈')" : ''}">
          <div class="menu-item-left">
            <i class="fa-solid fa-comment-dots"></i>
            <span>意见反馈</span>
          </div>
          <i class="fa-solid fa-chevron-right menu-item-arrow"></i>
        </div>
        <div class="profile-menu-item" onclick="${isPhone ? "showToast('打开系统设置')" : ''}">
          <div class="menu-item-left">
            <i class="fa-solid fa-gear"></i>
            <span>设置</span>
          </div>
          <i class="fa-solid fa-chevron-right menu-item-arrow"></i>
        </div>
      </div>

      <!-- 底部 TabBar -->
      ${renderTabBar('my', isPhone)}
    </div>
  `;
}

// ==========================================================================
// 交互响应方法
// ==========================================================================

function selectCategory(cat) {
  state.activeCategory = cat;
  renderCurrentPhoneScreen();
}

function selectSpec(spec) {
  state.detailSpec = spec;
  renderCurrentPhoneScreen();
}

function updateDetailQty(delta) {
  state.detailQty = Math.max(1, state.detailQty + delta);
  renderCurrentPhoneScreen();
}

function toggleFavorite() {
  state.isFavorite = !state.isFavorite;
  showToast(state.isFavorite ? '已加入收藏' : '已取消收藏');
  renderCurrentPhoneScreen();
}

function addDishToCart(dishId) {
  const dish = state.dishes.find(d => d.id === dishId);
  if (!dish) return;
  const existing = state.cartItems.find(item => item.id === dish.id);
  if (existing) {
    existing.count += 1;
  } else {
    state.cartItems.push({
      id: dish.id,
      name: dish.name,
      spec: '标准份',
      price: dish.price,
      count: 1,
      image: dish.image
    });
  }
  showToast(`已添加「${dish.name}」到购物车`);
}

function addDetailToCart() {
  const existing = state.cartItems.find(item => item.name === '经典牛肉堡套餐' && item.spec === state.detailSpec);
  if (existing) {
    existing.count += state.detailQty;
  } else {
    state.cartItems.push({
      id: Date.now(),
      name: '经典牛肉堡套餐',
      spec: state.detailSpec,
      price: 28.9,
      count: state.detailQty,
      image: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80'
    });
  }
  showToast(`已成功加入购物车 (${state.detailQty}份)`);
  setTimeout(() => {
    navigateTo(4); // 自动跳到购物车
  }, 400);
}

function changeCartQty(id, delta) {
  const itemIndex = state.cartItems.findIndex(i => i.id === id);
  if (itemIndex > -1) {
    state.cartItems[itemIndex].count += delta;
    if (state.cartItems[itemIndex].count <= 0) {
      state.cartItems.splice(itemIndex, 1);
      showToast('商品已从购物车移除');
    }
  }
  renderCurrentPhoneScreen();
}

function clearCart() {
  state.cartItems = [];
  showToast('购物车已清空');
  renderCurrentPhoneScreen();
}

function toggleDelivery(type) {
  state.deliveryType = type;
  renderCurrentPhoneScreen();
}

function selectPayment(method) {
  state.payMethod = method;
  renderCurrentPhoneScreen();
}

function submitOrder() {
  showToast('支付中...');
  setTimeout(() => {
    showToast('支付成功！');
    navigateTo(6);
  }, 600);
}

function copyOrderNum(num) {
  navigator.clipboard ? navigator.clipboard.writeText(num) : null;
  showToast('单号已复制：' + num);
}

function selectOrderFilter(filter) {
  state.orderFilter = filter;
  renderCurrentPhoneScreen();
}

function reOrder() {
  showToast('已为您将菜品重新加入购物车！');
  setTimeout(() => {
    navigateTo(2);
  }, 400);
}

// ==========================================================================
// 手机与画板视图渲染装载
// ==========================================================================

function getScreenHTML(screenNum, isPhone = true) {
  switch (screenNum) {
    case 1: return renderScreen1Home(isPhone);
    case 2: return renderScreen2Order(isPhone);
    case 3: return renderScreen3Detail(isPhone);
    case 4: return renderScreen4Cart(isPhone);
    case 5: return renderScreen5Checkout(isPhone);
    case 6: return renderScreen6Success(isPhone);
    case 7: return renderScreen7Orders(isPhone);
    case 8: return renderScreen8Profile(isPhone);
    default: return renderScreen1Home(isPhone);
  }
}

function renderCurrentPhoneScreen() {
  const contentWrap = document.getElementById('phone-content');
  if (!contentWrap) return;
  contentWrap.innerHTML = getScreenHTML(state.currentScreen, true);
  
  // 状态栏根据屏幕改变文字颜色 (屏幕8为橘红渐变，白色文字状态栏)
  const statusBar = document.getElementById('phone-status-bar');
  const homeIndicator = document.getElementById('phone-home-indicator');
  if (state.currentScreen === 8) {
    statusBar.classList.add('dark-theme');
    homeIndicator.classList.remove('white');
  } else {
    statusBar.classList.remove('dark-theme');
    homeIndicator.classList.remove('white');
  }
}

function renderAllGalleryScreens() {
  const galleryGrid = document.getElementById('gallery-grid');
  if (!galleryGrid) return;
  
  const screens = [
    { num: 1, title: '1. 首页' },
    { num: 2, title: '2. 点餐分类页' },
    { num: 3, title: '3. 商品详情页' },
    { num: 4, title: '4. 购物车页' },
    { num: 5, title: '5. 确认订单页' },
    { num: 6, title: '6. 订单成功页' },
    { num: 7, title: '7. 订单列表页' },
    { num: 8, title: '8. 我的页面' }
  ];

  galleryGrid.innerHTML = screens.map(s => `
    <div class="gallery-card">
      <div class="iphone-frame" style="transform: scale(0.92); transform-origin: top center; margin-bottom: -50px;">
        <div class="notch">
          <div class="notch-camera"></div>
        </div>
        <div class="status-bar ${s.num === 8 ? 'dark-theme' : ''}">
          <span>9:41</span>
          <div class="status-icons">
            <i class="fa-solid fa-signal"></i>
            <i class="fa-solid fa-wifi"></i>
            <i class="fa-solid fa-battery-full"></i>
          </div>
        </div>
        ${getScreenHTML(s.num, false)}
        <div class="home-indicator"></div>
      </div>
      <div class="gallery-card-title">
        <span>●</span> ${s.title}
      </div>
    </div>
  `).join('');
}

// 页面加载完成后初始化
window.addEventListener('DOMContentLoaded', () => {
  renderCurrentPhoneScreen();
});
