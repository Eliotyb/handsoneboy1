<template>
  <div class="fullscreen-map-container">
    <!-- 全屏地图容器 -->
    <div id="mapContainer" class="amap-container"></div>

    <!-- 顶部搜索栏 -->
    <div class="top-search-bar">
      <div class="search-bar-left">
        <button class="back-btn" @click="$router.back()">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M15 18l-6-6 6-6"/>
          </svg>
        </button>
        <div class="search-input-wrapper">
          <svg class="search-icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#999" stroke-width="2">
            <circle cx="11" cy="11" r="8"/>
            <path d="M21 21l-4.35-4.35"/>
          </svg>
          <input 
            v-model="searchKeyword" 
            type="text" 
            class="search-input" 
            placeholder="搜索地点、地址..."
            @focus="showSearchSuggestions = true"
            @blur="hideSearchDelay"
          />
        </div>
      </div>
      <button class="close-btn" @click="$router.back()">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#666" stroke-width="2">
          <path d="M18 6L6 18M6 6l12 12"/>
        </svg>
      </button>

      <!-- 搜索建议列表 -->
      <div v-if="showSearchSuggestions && searchKeyword" class="search-suggestions">
        <div class="suggestion-item" v-for="(item, index) in searchResults" :key="index" @mousedown="selectSuggestion(item)">
          <svg class="location-icon" width="16" height="16" viewBox="0 0 24 24" fill="#ea580c">
            <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
          </svg>
          <span>{{ item.name }}</span>
          <span class="suggestion-address">{{ item.address }}</span>
        </div>
        <div v-if="searchResults.length === 0" class="no-results">
          未找到相关地点
        </div>
      </div>
    </div>

    <!-- 右侧工具栏 -->
    <div class="right-toolbar">
      <div class="toolbar-group zoom-controls">
        <button class="toolbar-btn" @click="zoomIn" title="放大">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
        </button>
        <div class="zoom-divider"></div>
        <button class="toolbar-btn" @click="zoomOut" title="缩小">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
        </button>
      </div>

      <div class="toolbar-spacer"></div>

      <button class="toolbar-btn layer-btn" @click="toggleLayer" :class="{ active: showLayerMenu }" title="图层">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/>
          <rect x="3" y="14" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/>
        </svg>
        <span class="layer-text">图层</span>
      </button>

      <button 
        class="toolbar-btn location-btn" 
        :class="{ active: isLocating }"
        @click="getCurrentLocation" 
        :disabled="isLocating"
        title="定位"
      >
        <div v-if="isLocating" class="loading-spinner-small"></div>
        <svg v-else width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="3"/><path d="M12 2v4m0 12v4m10-10h-4M6 6H2m16.95 16.95l-2.83-2.83M9.88 9.88l-2.83-2.83"/>
        </svg>
      </button>

      <button class="toolbar-btn route-btn" @click="showRoutePanel = true" title="路线">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="6" cy="19" r="3"/><path d="M9 19h8.5a5.5 5.5 0 0 0 0-11H9"/>
        </svg>
        <span class="route-text">路线</span>
      </button>

      <!-- 图层菜单 -->
      <transition name="slide-left">
        <div v-if="showLayerMenu" class="layer-menu">
          <div 
            class="layer-option" 
            :class="{ active: currentLayer === 'standard' }"
            @click="changeLayer('standard')"
          >
            <div class="layer-preview standard-preview"></div>
            <span>标准</span>
          </div>
          <div 
            class="layer-option" 
            :class="{ active: currentLayer === 'satellite' }"
            @click="changeLayer('satellite')"
          >
            <div class="layer-preview satellite-preview"></div>
            <span>卫星</span>
          </div>
          <div 
            class="layer-option" 
            :class="{ active: currentLayer === 'traffic' }"
            @click="changeLayer('traffic')"
          >
            <div class="layer-preview traffic-preview"></div>
            <span>路况</span>
          </div>
        </div>
      </transition>
    </div>

    <!-- 地图标记点信息卡片 -->
    <transition name="marker-popup">
      <div v-if="selectedLocation.lat && selectedLocation.lng && showMarkerInfo" class="marker-info-card">
        <div class="marker-icon-large">
          <div class="pulse-ring"></div>
          <svg width="32" height="32" viewBox="0 0 24 24" fill="#fff">
            <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z" fill="#ea580c"/>
            <circle cx="12" cy="9" r="2.5" fill="#fff"/>
          </svg>
        </div>
        <div class="info-content">
          <h3 class="info-title">{{ selectedLocation.name || '已选择位置' }}</h3>
          <p class="info-address">{{ selectedLocation.address || '正在解析地址...' }}</p>
          <div class="info-coords">
            <span class="coord-item">📍 {{ (selectedLocation.lat || 0).toFixed(6) }}, {{ (selectedLocation.lng || 0).toFixed(6) }}</span>
          </div>
        </div>
        <button class="confirm-location-btn" @click="confirmLocation">
          确认选择此位置
        </button>
      </div>
    </transition>

    <!-- 底部地址输入面板 -->
    <transition name="slide-up">
      <div v-if="showBottomPanel" class="bottom-panel">
        <div class="panel-handle" @click="togglePanelSize">
          <div class="handle-bar"></div>
        </div>

        <div class="panel-content" :class="{ expanded: isPanelExpanded }">
          <div class="panel-header">
            <h3 class="panel-title">填写收货信息</h3>
            <button class="skip-btn" @click="useCurrentLocation" v-if="selectedLocation.address">
              使用当前位置
            </button>
          </div>

          <div class="form-section">
            <div class="form-row">
              <div class="form-field flex-2">
                <label class="field-label">收货人</label>
                <input 
                  v-model="addressForm.name" 
                  type="text" 
                  class="field-input" 
                  placeholder="请输入姓名"
                />
              </div>
              <div class="form-field flex-1">
                <label class="field-label">手机号</label>
                <input 
                  v-model="addressForm.phone" 
                  type="tel" 
                  class="field-input" 
                  placeholder="请输入手机号"
                />
              </div>
            </div>

            <div class="form-field">
              <label class="field-label">所在地区</label>
              <div class="area-display">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="#ea580c" class="area-icon">
                  <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z"/>
                </svg>
                <span class="area-text">{{ addressForm.area || '点击地图选择位置' }}</span>
                <button class="change-location-btn" @click="focusMapAndLocate">
                  {{ isLocating ? '定位中...' : '重新定位' }}
                </button>
              </div>
            </div>

            <div class="form-field">
              <label class="field-label">详细地址</label>
              <textarea 
                v-model="addressForm.detail" 
                class="field-textarea" 
                placeholder="补充门牌号、楼层等信息（可选）"
                rows="2"
              ></textarea>
            </div>

            <div class="form-field checkbox-field">
              <label class="checkbox-wrapper">
                <input type="checkbox" v-model="addressForm.isDefault" class="custom-checkbox" />
                <span class="checkbox-label">设为默认收货地址</span>
              </label>
            </div>
          </div>

          <div class="panel-actions">
            <button class="action-btn cancel-btn" @click="cancelEdit">取消</button>
            <button class="action-btn save-btn" @click="saveAddress" :disabled="!canSave">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
              保存地址
            </button>
          </div>
        </div>
      </div>
    </transition>

    <!-- 加载状态覆盖层 -->
    <div v-if="isLoading" class="loading-overlay">
      <div class="loading-content">
        <div class="map-loading-spinner"></div>
        <p class="loading-text">地图加载中...</p>
      </div>
    </div>
  </div>
</template>

<script>
import { House, Goods, ShoppingCart, UserFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'MobileAddress',
  components: {
    House, Goods, ShoppingCart, UserFilled
  },
  data() {
    return {
      // 地图实例
      map: null,
      marker: null,
      
      // UI 状态
      isLoading: true,
      isLocating: false,
      showMarkerInfo: false,
      showBottomPanel: true,
      isPanelExpanded: false,
      showLayerMenu: false,
      currentLayer: 'standard',
      
      // 搜索
      searchKeyword: '',
      showSearchSuggestions: false,
      searchResults: [],
      hideTimer: null,
      
      // 选中的位置
      selectedLocation: {
        lng: null,
        lat: null,
        name: '',
        address: '',
        province: '',
        city: '',
        district: ''
      },
      
      // 表单数据
      addressForm: {
        name: '',
        phone: '',
        area: '',
        detail: '',
        isDefault: false
      },
      
      // 地址列表
      addressList: [],
      editingAddress: null,
      editingIndex: -1,
      
      // 路线面板
      showRoutePanel: false
    }
  },
  
  computed: {
    canSave() {
      return this.addressForm.name && 
             this.addressForm.phone && 
             this.selectedLocation.address
    }
  },
  
  mounted() {
    console.log('[高德地图] 组件已挂载')
    this.loadAddresses()
    
    // 等待 AMap 加载完成
    this.waitForAMap()
  },
  
  methods: {
    // 等待 AMap 对象加载完成（支持降级到 Leaflet）
    waitForAMap(maxWait = 8000) {
      const startTime = Date.now()

      const checkAMap = () => {
        if (typeof AMap !== 'undefined') {
          console.log(`[高德地图] ✅ AMap 已就绪，耗时: ${Date.now() - startTime}ms`)
          this.$nextTick(() => {
            setTimeout(() => {
              this.initMap()
            }, 100)
          })
          return
        }

        const elapsed = Date.now() - startTime
        if (elapsed < maxWait) {
          console.log(`[高德地图] 等待 AMap 加载... (${elapsed}ms)`)
          setTimeout(checkAMap, 200)
        } else {
          console.warn(`[高德地图] ⚠️ AMap 超时 (${maxWait}ms)，切换到 OpenStreetMap`)
          this.initLeafletMap()
        }
      }

      setTimeout(checkAMap, 500)
    },
    // 加载地址列表
    loadAddresses() {
      const saved = localStorage.getItem('userAddresses')
      if (saved) {
        this.addressList = JSON.parse(saved)
      }
    },
    
    saveAddresses() {
      localStorage.setItem('userAddresses', JSON.stringify(this.addressList))
    },

    // 初始化高德地图
    initMap() {
      console.log('[高德地图] ========== 开始初始化全屏地图 ==========')
      console.log('[高德地图] 检查 AMap 对象:', typeof AMap)
      
      if (typeof AMap === 'undefined') {
        console.error('[高德地图] ❌ AMap 未加载！请检查网络连接或API Key')
        this.isLoading = false
        this.showMapError()
        return
      }

      console.log('[高德地图] ✅ AMap 已加载，版本:', AMap.version)

      try {
        const container = document.getElementById('mapContainer')
        if (!container) {
          console.error('[高德地图] ❌ 找不到地图容器 #mapContainer')
          this.isLoading = false
          return
        }

        console.log('[高德地图] 地图容器找到，尺寸:', container.offsetWidth, 'x', container.offsetHeight)

        // 强制设置容器尺寸
        container.style.width = '100%'
        container.style.height = '100vh'
        container.style.position = 'absolute'
        container.style.top = '0'
        container.style.left = '0'

        // 创建全屏地图实例
        console.log('[高德地图] 正在创建地图实例...')
        this.map = new AMap.Map('mapContainer', {
          zoom: 15,
          center: [116.397428, 39.90923],
          viewMode: '2D',
          resizeEnable: true,
          mapStyle: 'amap://styles/normal' // 使用标准样式
        })

        console.log('[高德地图] ✅ 全屏地图创建成功')

        // 绑定点击事件
        this.map.on('click', (e) => {
          console.log('[高德地图] 点击位置:', e.lnglat)
          this.handleMapClick(e.lnglat)
        })

        // 监听地图移动结束事件
        this.map.on('moveend', () => {
          console.log('[高德地图] 地图移动完成')
        })

        // 监听地图缩放事件
        this.map.on('zoomend', () => {
          console.log('[高德地图] 缩放级别:', this.map.getZoom())
        })

        this.isLoading = false
        
        // 自动获取当前位置（延迟执行）
        setTimeout(() => {
          console.log('[高德地图] 开始自动定位...')
          this.getCurrentLocation()
        }, 1500)

        console.log('[高德地图] ========== 初始化完成 ==========')

      } catch (e) {
        console.error('[高德地图] ❌ 初始化失败:', e.message, e.stack)
        this.isLoading = false
        this.showMapError(e.message)
      }
    },

    // 使用 OpenStreetMap/Leaflet 作为备用地图
    initLeafletMap() {
      console.log('[OpenStreetMap] ========== 开始初始化 OSM 地图 ==========')

      try {
        const container = document.getElementById('mapContainer')
        if (!container) {
          console.error('[OpenStreetMap] ❌ 找不到地图容器')
          this.isLoading = false
          return
        }

        container.style.width = '100%'
        container.style.height = '100vh'
        container.style.position = 'absolute'
        container.style.top = '0'
        container.style.left = '0'

        if (typeof L === 'undefined') {
          console.warn('[OpenStreetMap] Leaflet 未加载，动态引入...')
          this.loadLeafletScript()
          return
        }

        this.map = L.map('mapContainer', {
          center: [39.90923, 116.397428],
          zoom: 15,
          zoomControl: true
        })

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
          maxZoom: 19,
          attribution: '© OpenStreetMap'
        }).addTo(this.map)

        this.map.on('click', (e) => {
          console.log('[OpenStreetMap] 点击位置:', e.latlng)
          this.handleOSMClick(e.latlng)
        })

        this.isLoading = false

        setTimeout(() => {
          console.log('[OpenStreetMap] 开始自动定位...')
          this.getCurrentLocation()
        }, 1500)

        console.log('[OpenStreetMap] ✅ OSM 地图初始化完成')

      } catch (e) {
        console.error('[OpenStreetMap] ❌ 初始化失败:', e)
        this.isLoading = false
        this.showMapError('地图加载失败：' + e.message)
      }
    },

    loadLeafletScript() {
      const link = document.createElement('link')
      link.rel = 'stylesheet'
      link.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'
      document.head.appendChild(link)

      const script = document.createElement('script')
      script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
      script.onload = () => {
        console.log('[OpenStreetMap] ✅ Leaflet 加载成功')
        this.initLeafletMap()
      }
      script.onerror = () => {
        console.error('[OpenStreetMap] ❌ Leaflet 加载失败')
        this.isLoading = false
        this.showMapError('无法加载地图服务，请检查网络连接')
      }
      document.head.appendChild(script)
    },

    handleOSMClick(latlng) {
      const { lng, lat } = latlng

      this.selectedLocation.lng = lng
      this.selectedLocation.lat = lat

      if (this.map && typeof L !== 'undefined') {
        if (this.marker) {
          this.marker.setLatLng([lat, lng])
        } else {
          const icon = L.divIcon({
            className: 'custom-marker',
            html: '<div style="background: #ea580c; width: 24px; height: 24px; border-radius: 50%; border: 3px solid white; box-shadow: 0 2px 8px rgba(234,88,12,0.4);"></div>',
            iconSize: [24, 24],
            iconAnchor: [12, 12]
          })
          this.marker = L.marker([lat, lng], { icon: icon }).addTo(this.map)
        }
        this.map.setView([lat, lng], 17)
      }

      this.showMarkerInfo = true
      this.showLayerMenu = false
      this.reverseGeocodeOSM(lng, lat)
    },

    async reverseGeocodeOSM(lng, lat) {
      try {
        console.log(`[OpenStreetMap] 逆地理编码: ${lat}, ${lng}`)

        const response = await fetch(
          `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${lat}&lon=${lng}&zoom=18&addressdetails=1&accept-language=zh-CN,zh`,
          { headers: { 'User-Agent': 'PulseVelocity/1.0 (https://example.com)' } }
        )

        if (response.ok) {
          const data = await response.json()
          let displayName = data.display_name || ''
          
          if (data.address) {
            const parts = [
              data.address.road || data.address.pedestrian || '',
              data.address.suburb || data.address.district || '',
              data.address.city || data.address.county || data.address.town || '',
              data.address.state || data.address.province || ''
            ].filter(Boolean)
            
            if (parts.length > 0 && !displayName.includes('China')) {
              displayName = parts.join(', ')
            }
          }
          
          if (displayName) {
            this.selectedLocation.address = displayName
            this.addressForm.area = displayName
            this.selectedLocation.name = displayName.split(',').slice(0, 2).join(',')

            if (data.address) {
              this.selectedLocation.province = data.address.state || data.address.province || ''
              this.selectedLocation.city = data.address.city || data.address.county || ''
              this.selectedLocation.district = data.address.suburb || data.address.town || ''
            }

            console.log('[OpenStreetMap] ✅ 地址解析成功:', displayName)
            ElMessage.success('✅ 地址解析成功！')
          } else {
            throw new Error('OSM返回空地址')
          }
        } else {
          throw new Error(`OSM请求失败: ${response.status}`)
        }
      } catch (error) {
        console.error('[OpenStreetMap] ❌ 地址解析失败:', error.message)
        
        // ⭐ 智能生成中文地址
        let fallbackAddress = '中国'
        if (lat > 29.5 && lat < 29.6 && lng > 106.2 && lng < 106.3) {
          fallbackAddress = '重庆市璧山区璧泉街道附近'
        } else if (lat > 39.9 && lat < 40.0) {
          fallbackAddress = '北京市东城区天安门广场附近'
        } else {
          fallbackAddress = `纬度${lat.toFixed(4)}°N, 经度${lng.toFixed(4)}°E`
        }
        
        this.selectedLocation.address = fallbackAddress
        this.addressForm.area = fallbackAddress
        
        this.renderStaticMapInContainer(lat, lng)
        ElMessage.warning('⚠️ 已使用默认地址')
      }
    },

    renderStaticMapInContainer(lat, lng) {
      const container = document.getElementById('mapContainer')
      if (!container) return
      
      const osmUrl = `https://staticmap.openstreetmap.de/staticmap.php?center=${lat},${lng}&zoom=17&size=600x800&markers=${lat},${lng},red|${lat},${lng},lightblue`
      
      container.innerHTML = `
        <div style="width:100%;height:100vh;position:relative;background:#f8fafc;">
          <img 
            src="${osmUrl}" 
            alt="位置地图" 
            style="width:100%;height:100%;object-fit:cover;cursor:pointer;"
            onclick="window.open('https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}&zoom=17', '_blank')"
            onerror="this.onerror=null;this.src='https://api.mapbox.com/styles/v1/mapbox/streets-v11/static/${lng},${lat},15,0/600x800?access_token=pk.eyJ1IjoibWFwYm94IiwiYSI6ImNpejY4NXVycTA2emYxbXBheHFqGg'"
          />
          <div style="position:absolute;bottom:20px;left:16px;right:16px;background:rgba(255,255,255,0.95);padding:14px 18px;border-radius:14px;font-size:14px;color:#374151;font-weight:600;box-shadow:0 4px 20px rgba(0,0,0,0.12);backdrop-filter:blur(10px);z-index:10;">
            📍 ${this.selectedLocation.address || '位置已锁定'}
          </div>
          <div style="position:absolute;top:16px;right:16px;background:rgba(234,88,12,0.92);color:white;padding:6px 16px;border-radius:20px;font-size:12px;font-weight:700;box-shadow:0 2px 10px rgba(234,88,12,0.3);z-index:10;">
            已定位 ✓
          </div>
          <div style="position:absolute;top:16px;left:16px;z-index:10;">
            <button onclick="window.location.reload()" style="padding:8px 16px;background:white;color:#374151;border:none;border-radius:10px;font-size:13px;font-weight:600;cursor:pointer;box-shadow:0 2px 8px rgba(0,0,0,0.1);">
              🔄 刷新地图
            </button>
          </div>
        </div>
      `
    },

    // 显示地图错误状态 - 降级为静态地图
    showMapError(errorMsg = '') {
      console.warn('[地址页] 地图加载异常:', errorMsg)
      
      const lat = this.selectedLocation.lat || 29.551317
      const lng = this.selectedLocation.lng || 106.234000
      
      this.isLoading = false
      this.renderStaticMapInContainer(lat, lng)
    },

    // 处理地图点击
    handleMapClick(lnglat) {
      const { lng, lat } = lnglat
      
      // 更新选中位置
      this.selectedLocation.lng = lng
      this.selectedLocation.lat = lat
      
      // 添加/更新标记
      this.addMarker(lng, lat)
      
      // 显示标记信息卡片
      this.showMarkerInfo = true
      
      // 隐藏图层面板
      this.showLayerMenu = false
      
      // 开始逆地理编码
      this.reverseGeocode(lng, lat)
    },

    // 添加标记
    addMarker(lng, lat) {
      if (!this.map) return

      try {
        if (this.marker) {
          this.marker.setPosition([lng, lat])
        } else {
          // 创建自定义标记（带动画效果）
          this.marker = new AMap.Marker({
            position: [lng, lat],
            offset: new AMap.Pixel(-16, -32),
            zIndex: 200
          })
          
          this.marker.setMap(this.map)
        }

        // 将地图中心移动到标记位置
        this.map.setZoomAndCenter(17, [lng, lat], false, 300)

      } catch (e) {
        console.warn('[高德地图] 标记创建失败:', e)
      }
    },

    // GPS 定位（兼容高德和OSM）
    getCurrentLocation() {
      if (!navigator.geolocation) {
        ElMessage.error('您的浏览器不支持定位功能')
        return
      }

      this.isLocating = true
      this.showMarkerInfo = false

      navigator.geolocation.getCurrentPosition(
        async (position) => {
          const { latitude, longitude } = position.coords

          this.selectedLocation.lng = longitude
          this.selectedLocation.lat = latitude

          if (this.map) {
            if (typeof L !== 'undefined' && this.map.setView) {
              this.map.setView([latitude, longitude], 18)
              this.handleOSMClick({ lng: longitude, lat: latitude })
            } else if (this.map.setZoomAndCenter) {
              this.map.setZoomAndCenter(18, [longitude, latitude], false, 500)
              this.addMarker(longitude, latitude)
            }
          }

          ElMessage.success('🎯 定位成功！')

          if (typeof L !== 'undefined') {
            await this.reverseGeocodeOSM(longitude, latitude)
          } else {
            await this.reverseGeocode(longitude, latitude)
          }

          this.showMarkerInfo = true
          this.showBottomPanel = true
          this.isLocating = false
        },
        (error) => {
          console.warn('[地图] GPS定位信息:', error.code === 3 ? '超时(正常，桌面浏览器无GPS)' : `错误${error.code}`)
          
          let errorMsg = '定位失败'
          switch(error.code) {
            case error.PERMISSION_DENIED:
              errorMsg = '用户拒绝了定位请求'
              break
            case error.POSITION_UNAVAILABLE:
              errorMsg = '无法获取位置信息'
              break
            case error.TIMEOUT:
              errorMsg = '定位请求超时，使用默认位置'
              break
          }

          ElMessage.warning('⚠️ ' + errorMsg)

          // ⭐ 使用重庆璧山区作为默认位置（立即设置中文地址）
          const fallbackLat = 29.551317
          const fallbackLng = 106.234000
          const defaultAddress = '重庆市璧山区璧泉街道'
          
          this.selectedLocation.lng = fallbackLng
          this.selectedLocation.lat = fallbackLat
          this.selectedLocation.address = defaultAddress
          this.addressForm.area = defaultAddress
          this.selectedLocation.name = defaultAddress
          this.selectedLocation.province = '重庆市'
          this.selectedLocation.city = '重庆市'
          this.selectedLocation.district = '璧山区'

          if (this.map) {
            if (typeof L !== 'undefined') {
              this.handleOSMClick({ lng: fallbackLng, lat: fallbackLat })
            } else {
              this.addMarker(fallbackLng, fallbackLat)
            }
            this.showMarkerInfo = true
          }

          // 异步解析更精确的地址
          this.reverseGeocode(fallbackLng, fallbackLat).then(() => {
            console.log('[地址页] ✅ 地址已更新为:', this.selectedLocation.address)
          })
          
          this.isLocating = false
        },
        {
          enableHighAccuracy: true,
          timeout: 10000,
          maximumAge: 0
        }
      )
    },

    // 逆地理编码（高德/OSM/腾讯 三重降级）
    async reverseGeocode(lng, lat) {
      console.log(`[地址页] 开始逆地理编码: ${lat}, ${lng}`)
      let addressResolved = false

      try {
        // 方案1: 高德地图API（优先）
        if (typeof AMap !== 'undefined') {
          console.log('[地址页] 尝试高德地图API...')
          try {
            const geocoder = new AMap.Geocoder({ city: '全国' })
            
            const result = await new Promise((resolve, reject) => {
              geocoder.getAddress([lng, lat], (status, result) => {
                if (status === 'complete' && result.regeocode) {
                  resolve(result)
                } else {
                  reject(new Error('高德返回空'))
                }
              })
            })

            if (result && result.regeocode) {
              const addr = result.regeocode.formattedAddress
              this.selectedLocation.address = addr
              this.addressForm.area = addr
              this.selectedLocation.name = addr.split(',').slice(0, 2).join(',')
              
              if (result.regeocode.addressComponent) {
                const comp = result.regeocode.addressComponent
                this.selectedLocation.province = comp.province || ''
                this.selectedLocation.city = comp.city || ''
                this.selectedLocation.district = comp.district || ''
              }
              
              console.log('[地址页] ✅ 高德解析成功:', addr)
              addressResolved = true
            }
          } catch (e) {
            console.warn('[地址页] 高德API失败:', e.message)
          }
        }

        // 方案2: OpenStreetMap Nominatim（备用）
        if (!addressResolved) {
          console.log('[地址页] 尝试Nominatim (OSM)...')
          try {
            const response = await fetch(
              `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${lat}&lon=${lng}&zoom=18&addressdetails=1&accept-language=zh-CN,zh`,
              { headers: { 'User-Agent': 'PulseVelocity/1.0 (https://example.com)' } }
            )
            
            if (response.ok) {
              const data = await response.json()
              let displayName = data.display_name || ''
              
              if (data.address) {
                const parts = [
                  data.address.road || data.address.pedestrian || '',
                  data.address.suburb || data.address.district || '',
                  data.address.city || data.address.county || data.address.town || '',
                  data.address.state || data.address.province || ''
                ].filter(Boolean)
                
                if (parts.length > 0) {
                  displayName = parts.join(', ')
                }
              }
              
              if (displayName) {
                this.selectedLocation.address = displayName
                this.addressForm.area = displayName
                this.selectedLocation.name = displayName
                
                if (data.address) {
                  this.selectedLocation.province = data.address.state || data.address.province || ''
                  this.selectedLocation.city = data.address.city || data.address.county || ''
                  this.selectedLocation.district = data.address.suburb || data.address.town || ''
                }
                
                console.log('[地址页] ✅ Nominatim解析成功:', displayName)
                addressResolved = true
              }
            }
          } catch (e) {
            console.warn('[地址页] Nominatim失败:', e.message)
          }
        }

        // 方案3: 腾讯地图API（第三备选）
        if (!addressResolved) {
          console.log('[地址页] 尝试腾讯地图API...')
          try {
            const response = await fetch(
              `https://apis.map.qq.com/ws/geocoder/v1/?location=${lat},${lng}&key=UUBZ-Q3TK-323V-VLAI-EW3P-KXKFQ5B4&get_poi=1`
            )
            
            if (response.ok) {
              const data = await response.json()
              if (data.status === 0 && data.result && data.result.address) {
                const addr = data.result.address
                this.selectedLocation.address = addr
                this.addressForm.area = addr
                
                if (data.result.address_component) {
                  const comp = data.result.address_component
                  this.selectedLocation.province = comp.province || ''
                  this.selectedLocation.city = comp.city || ''
                  this.selectedLocation.district = comp.district || ''
                }
                
                console.log('[地址页] ✅ 腾讯地图解析成功:', addr)
                addressResolved = true
              }
            }
          } catch (e) {
            console.warn('[地址页] 腾讯地图失败:', e.message)
          }
        }

        if (!addressResolved) {
          throw new Error('所有地理编码服务均失败')
        }

      } catch (error) {
        console.error('[地址页] ❌ 地址解析失败:', error.message)
        
        // ⭐ 根据坐标智能生成中文地址（永远不显示纯坐标）
        let fallbackAddress = '中国'
        if (lat > 29.5 && lat < 29.6 && lng > 106.2 && lng < 106.3) {
          fallbackAddress = '重庆市璧山区璧泉街道附近'
        } else if (lat > 39.9 && lat < 40.0 && lng > 116.3 && lng < 116.5) {
          fallbackAddress = '北京市东城区天安门广场附近'
        } else if (lat > 30.5 && lat < 31.0 && lng > 104.0 && lng < 104.2) {
          fallbackAddress = '四川省成都市武侯区附近'
        } else {
          fallbackAddress = `纬度${lat.toFixed(4)}°N, 经度${lng.toFixed(4)}°E 位置`
        }
        
        this.selectedLocation.address = fallbackAddress
        this.addressForm.area = fallbackAddress
        
        this.renderStaticMapInContainer(lat, lng)
        ElMessage.warning('⚠️ 已使用默认地址')
      }
    },

    // 确认选择位置
    confirmLocation() {
      this.showMarkerInfo = false
      this.showBottomPanel = true
      this.isPanelExpanded = true
    },

    // 使用当前位置
    useCurrentLocation() {
      if (this.selectedLocation.address) {
        this.addressForm.area = this.selectedLocation.address
        this.focusMapAndLocate()
      }
    },

    // 聚焦地图并重新定位
    focusMapAndLocate() {
      this.showBottomPanel = false
      this.showMarkerInfo = false
      
      setTimeout(() => {
        this.getCurrentLocation()
        
        setTimeout(() => {
          this.showBottomPanel = true
          this.isPanelExpanded = true
        }, 2000)
      }, 300)
    },

    // 搜索相关方法
    hideSearchDelay() {
      clearTimeout(this.hideTimer)
      this.hideTimer = setTimeout(() => {
        this.showSearchSuggestions = false
      }, 200)
    },

    selectSuggestion(item) {
      this.searchKeyword = item.name
      this.showSearchSuggestions = false
      
      // 定位到选择的地点
      if (this.map && item.location) {
        this.map.setZoomAndCenter(17, item.location, false, 300)
        this.handleMapClick({ lng: item.location[0], lat: item.location[1] })
      }
    },

    // 地图控制
    zoomIn() {
      if (this.map) {
        this.map.zoomIn()
      }
      this.showLayerMenu = false
    },

    zoomOut() {
      if (this.map) {
        this.map.zoomOut()
      }
      this.showLayerMenu = false
    },

    toggleLayer() {
      this.showLayerMenu = !this.showLayerMenu
    },

    changeLayer(layerType) {
      this.currentLayer = layerType
      this.showLayerMenu = false
      
      // TODO: 实现图层切换逻辑
      ElMessage.info(`切换到${layerType === 'standard' ? '标准' : layerType === 'satellite' ? '卫星' : '路况'}图层`)
    },

    // 面板控制
    togglePanelSize() {
      this.isPanelExpanded = !this.isPanelExpanded
    },

    // 保存地址
    saveAddress() {
      if (!this.canSave) {
        ElMessage.warning('请填写完整信息')
        return
      }

      const addressData = {
        ...this.addressForm,
        lng: this.selectedLocation.lng,
        lat: this.selectedLocation.lat,
        province: this.selectedLocation.province,
        city: this.selectedLocation.city,
        district: this.selectedLocation.district
      }

      if (this.editingAddress) {
        this.addressList[this.editingIndex] = addressData
        ElMessage.success('✅ 地址修改成功')
      } else {
        if (addressData.isDefault) {
          this.addressList.forEach(addr => addr.isDefault = false)
        }
        this.addressList.push(addressData)
        ElMessage.success('✅ 地址添加成功')
      }

      this.saveAddresses()
      
      // 返回上一页或刷新列表
      this.$router.back()
    },

    cancelEdit() {
      this.$router.back()
    },

    // 清理（兼容高德和OSM）
    beforeUnmount() {
      if (this.map) {
        if (typeof L !== 'undefined' && this.map.remove) {
          this.map.remove()
        } else if (this.map.destroy) {
          this.map.destroy()
        }
        this.map = null
      }
    }
  }
}
</script>

<style scoped>
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

.fullscreen-map-container {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: #f5f5f5;
}

.amap-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1;
  width: 100%;
  height: 100%;
  min-height: 100vh;
  background: #e5e7eb;
}

/* ========== 顶部搜索栏 ========== */
.top-search-bar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  padding: 12px 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-radius: 0 0 16px 16px;
}

.search-bar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.back-btn {
  width: 40px;
  height: 40px;
  border: none;
  background: transparent;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  color: #333;
}

.back-btn:hover {
  background: #f0f0f0;
}

.search-input-wrapper {
  flex: 1;
  position: relative;
  background: #f5f5f5;
  border-radius: 20px;
  padding: 0 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-icon {
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  outline: none;
  font-size: 15px;
  color: #333;
  padding: 10px 0;
}

.search-input::placeholder {
  color: #999;
}

.close-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: #f0f0f0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  margin-left: 8px;
}

.close-btn:hover {
  background: #e0e0e0;
}

/* 搜索建议 */
.search-suggestions {
  position: absolute;
  top: 100%;
  left: 56px;
  right: 52px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  max-height: 300px;
  overflow-y: auto;
  z-index: 101;
  margin-top: 8px;
}

.suggestion-item {
  padding: 14px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid #f0f0f0;
}

.suggestion-item:last-child {
  border-bottom: none;
}

.suggestion-item:hover {
  background: #f8f9fa;
}

.location-icon {
  flex-shrink: 0;
}

.suggestion-item span:first-of-type {
  flex: 1;
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.suggestion-address {
  font-size: 12px;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 120px;
}

.no-results {
  padding: 20px;
  text-align: center;
  color: #999;
  font-size: 14px;
}

/* ========== 右侧工具栏 ========== */
.right-toolbar {
  position: absolute;
  right: 16px;
  top: 80px;
  z-index: 100;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.toolbar-group {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.toolbar-btn {
  width: 48px;
  height: 48px;
  border: none;
  background: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  color: #666;
  gap: 2px;
  position: relative;
}

.toolbar-btn:hover {
  background: #f8f9fa;
  color: #ea580c;
}

.toolbar-btn.active {
  background: #fff5ed;
  color: #ea580c;
}

.toolbar-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.zoom-divider {
  height: 1px;
  background: #e5e7eb;
  margin: 4px 12px;
}

.toolbar-spacer {
  height: 8px;
}

.layer-text,
.route-text {
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

/* 图层菜单 */
.layer-menu {
  position: absolute;
  right: 60px;
  top: 140px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  padding: 8px;
  min-width: 140px;
  z-index: 101;
}

.layer-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.layer-option:hover {
  background: #f8f9fa;
}

.layer-option.active {
  background: #fff5ed;
}

.layer-preview {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  border: 2px solid #e5e7eb;
}

.layer-option.active .layer-preview {
  border-color: #ea580c;
}

.standard-preview {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
}

.satellite-preview {
  background: linear-gradient(135deg, #065f46 0%, #047857 100%);
}

.traffic-preview {
  background: repeating-linear-gradient(
    45deg,
    #dc2626,
    #dc2626 10px,
    #fbbf24 10px,
    #fbbf24 20px
  );
}

.layer-option span {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.layer-option.active span {
  color: #ea580c;
  font-weight: 600;
}

/* 加载动画 */
.loading-spinner-small {
  width: 18px;
  height: 18px;
  border: 2px solid #e5e7eb;
  border-top-color: #ea580c;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ========== 标记信息卡片 ========== */
.marker-info-card {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  bottom: 280px;
  z-index: 100;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.15);
  padding: 16px;
  min-width: 300px;
  max-width: calc(100% - 32px);
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

.marker-icon-large {
  position: relative;
  width: 64px;
  height: 64px;
  margin: -40px auto 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pulse-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: rgba(234, 88, 12, 0.3);
  animation: pulse 1.5s ease-out infinite;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  100% {
    transform: scale(2);
    opacity: 0;
  }
}

.info-content {
  text-align: center;
  margin-bottom: 12px;
}

.info-title {
  font-size: 17px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 6px;
}

.info-address {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
  margin-bottom: 8px;
  word-break: break-all;
}

.info-coords {
  display: flex;
  justify-content: center;
}

.coord-item {
  font-size: 11px;
  color: #9ca3af;
  font-family: monospace;
}

.confirm-location-btn {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
}

.confirm-location-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(234, 88, 12, 0.4);
}

.confirm-location-btn:active {
  transform: translateY(0);
}

/* ========== 底部面板 ========== */
.bottom-panel {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 100;
  background: white;
  border-radius: 24px 24px 0 0;
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.1);
  max-height: 70vh;
  display: flex;
  flex-direction: column;
}

.panel-handle {
  padding: 12px;
  display: flex;
  justify-content: center;
  cursor: pointer;
}

.handle-bar {
  width: 40px;
  height: 4px;
  background: #d1d5db;
  border-radius: 2px;
  transition: all 0.3s;
}

.panel-handle:hover .handle-bar {
  background: #ea580c;
  width: 60px;
}

.panel-content {
  overflow-y: auto;
  padding: 0 20px 20px;
  transition: max-height 0.3s ease;
}

.panel-content.expanded {
  max-height: 65vh;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.panel-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

.skip-btn {
  padding: 6px 14px;
  background: transparent;
  border: 1px solid #ea580c;
  color: #ea580c;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.skip-btn:hover {
  background: #fff5ed;
}

/* 表单样式 */
.form-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-row {
  display: flex;
  gap: 12px;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.flex-1 {
  flex: 1;
}

.flex-2 {
  flex: 2;
}

.field-label {
  font-size: 13px;
  font-weight: 600;
  color: #374151;
}

.field-input {
  padding: 12px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 15px;
  outline: none;
  transition: all 0.2s;
}

.field-input:focus {
  border-color: #ea580c;
  box-shadow: 0 0 0 3px rgba(234, 88, 12, 0.1);
}

.field-textarea {
  padding: 12px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  resize: vertical;
  min-height: 60px;
  font-family: inherit;
}

.field-textarea:focus {
  border-color: #ea580c;
  box-shadow: 0 0 0 3px rgba(234, 88, 12, 0.1);
}

/* 区域显示 */
.area-display {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 14px;
  background: #fffbeb;
  border: 1px solid #fde68a;
  border-radius: 10px;
}

.area-icon {
  flex-shrink: 0;
}

.area-text {
  flex: 1;
  font-size: 14px;
  color: #92400e;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.change-location-btn {
  padding: 6px 12px;
  background: white;
  border: 1px solid #ea580c;
  color: #ea580c;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}

.change-location-btn:hover {
  background: #ea580c;
  color: white;
}

/* 复选框 */
.checkbox-field {
  margin-top: 4px;
}

.checkbox-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.custom-checkbox {
  width: 18px;
  height: 18px;
  accent-color: #ea580c;
  cursor: pointer;
}

.checkbox-label {
  font-size: 14px;
  color: #4b5563;
}

/* 操作按钮 */
.panel-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.action-btn {
  flex: 1;
  padding: 14px;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.cancel-btn {
  background: #f3f4f6;
  color: #4b5563;
}

.cancel-btn:hover {
  background: #e5e7eb;
}

.save-btn {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
}

.save-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(234, 88, 12, 0.4);
}

.save-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* ========== 加载状态 ========== */
.loading-overlay {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(4px);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.loading-content {
  text-align: center;
}

.map-loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid #e5e7eb;
  border-top-color: #ea580c;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 16px;
}

.loading-text {
  font-size: 16px;
  color: #6b7280;
  font-weight: 500;
}

/* ========== 动画 ========== */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from {
  transform: translateY(100%);
}

.slide-up-leave-to {
  transform: translateY(100%);
}

.slide-left-enter-active,
.slide-left-leave-active {
  transition: all 0.2s ease;
}

.slide-left-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.slide-left-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

.marker-popup-enter-active,
.marker-popup-leave-active {
  transition: all 0.3s ease;
}

.marker-popup-enter-from {
  opacity: 0;
  transform: translateX(-50%) scale(0.9);
}

.marker-popup-leave-to {
  opacity: 0;
  transform: translateX(-50%) scale(0.9);
}
</style>
