<template>
  <div class="mobile-register-container">
    <div class="register-content">
      <div class="back-btn" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
      </div>

      <div class="header-section">
        <div class="brand-tag">
          <el-icon class="brand-icon"><Lightning /></el-icon>
          <span>PULSE VELOCITY</span>
        </div>
        <h1 class="page-title">加入<br/>Pulse Velocity</h1>
        <p class="page-desc">体验极致秒杀，社群速度见证精彩时刻。</p>
      </div>

      <div class="form-section">
        <el-form :model="registerForm" :rules="rules" ref="registerFormRef" class="register-form">
          <div class="form-item-wrapper">
            <div class="form-label">
              <span class="label-text">用户名 (USERNAME)</span>
            </div>
            <div class="input-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
              <el-input
                v-model="registerForm.username"
                placeholder="输入用户名"
                class="custom-input"
              />
            </div>
          </div>

          <div class="form-item-wrapper">
            <div class="form-label">
              <span class="label-text">密码 (PASSWORD)</span>
            </div>
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input
                v-model="registerForm.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="至少8位字符"
                class="custom-input"
              >
                <template #suffix>
                  <el-icon class="eye-icon" @click="showPassword = !showPassword">
                    <View v-if="!showPassword" />
                    <Hide v-else />
                  </el-icon>
                </template>
              </el-input>
            </div>
          </div>

          <div class="form-item-wrapper">
            <div class="form-label">
              <span class="label-text">姓名 (NAME)</span>
            </div>
            <div class="input-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
              <el-input
                v-model="registerForm.name"
                placeholder="真实姓名"
                class="custom-input"
              />
            </div>
          </div>

          <div class="form-item-wrapper">
            <div class="form-label">
              <span class="label-text">手机号 (PHONE)</span>
            </div>
            <div class="input-wrapper">
              <el-icon class="input-icon"><Iphone /></el-icon>
              <el-input
                v-model="registerForm.phone"
                placeholder="输入手机号"
                class="custom-input"
              />
            </div>
          </div>

          <div class="form-item-wrapper">
            <div class="form-label">
              <span class="label-text">收货地址 (ADDRESS)</span>
              <div class="address-actions-btns">
                <el-button type="primary" size="small" class="location-btn" @click="getCurrentLocation" :loading="isLocating">
                  🎯 {{ isLocating ? '定位中...' : '获取位置' }}
                </el-button>
                <el-button type="warning" size="small" class="map-picker-btn" @click="toggleMapPicker">
                  {{ showMapPicker ? '关闭地图' : '📍 地图选点' }}
                </el-button>
              </div>
            </div>
            
            <div v-if="showMapPicker" class="map-container-wrapper">
              <div id="registerMapContainer" class="map-display"></div>
              <div v-if="selectedLocation.address" class="selected-address-box">
                <div class="address-tag">已选择：</div>
                <div class="address-content">{{ selectedLocation.address }}</div>
              </div>
              <div v-else-if="isLoadingAddress" class="loading-box">
                <el-icon class="is-loading"><Loading /></el-icon>
                <span>正在获取地址...</span>
              </div>
              <div v-else class="map-hint">
                <el-icon><Pointer /></el-icon>
                <span>点击地图选择位置</span>
              </div>
            </div>

            <div class="input-wrapper">
              <el-icon class="input-icon"><Location /></el-icon>
              <el-input
                v-model="registerForm.address"
                type="textarea"
                :rows="2"
                placeholder="输入您的详细收货地址（可从地图选择或手动输入）"
                class="custom-textarea"
              />
            </div>
          </div>

          <div class="agreement-wrapper">
            <el-checkbox v-model="agreeTerms" class="agreement-checkbox">
              我已阅读并同意
              <span class="agreement-link">《用户服务协议》</span>
              与
              <span class="agreement-link">《隐私权政策》</span>
            </el-checkbox>
          </div>

          <el-button 
            type="primary" 
            class="register-btn" 
            @click="handleRegister" 
            :loading="loading"
            :disabled="!agreeTerms"
          >
            立即注册 (REGISTER NOW)
          </el-button>
        </el-form>

        <div class="login-link-section">
          <p class="login-text">已有账号？</p>
          <span class="login-link" @click="goToLogin">立即登录</span>
        </div>
      </div>
    </div>

    <div class="divider-decoration">
      <div class="divider-line"></div>
      <el-icon class="divider-icon"><Lightning /></el-icon>
      <div class="divider-line"></div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage } from 'element-plus'
import {
  Lightning, User, Lock, View, Hide, Iphone, Location,
  ArrowLeft, Loading, Pointer
} from '@element-plus/icons-vue'

export default {
  name: 'MobileRegister',
  components: {
    Lightning,
    User,
    Lock,
    View,
    Hide,
    Iphone,
    Location,
    ArrowLeft,
    Loading,
    Pointer
  },
  data() {
    return {
      registerForm: {
        username: '',
        password: '',
        name: '',
        phone: '',
        address: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 8, message: '密码至少8位字符', trigger: 'blur' }
        ],
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
        address: [{ required: true, message: '请输入收货地址', trigger: 'blur' }]
      },
      loading: false,
      showPassword: false,
      agreeTerms: false,
      showMapPicker: false,
      isLocating: false,
      map: null,
      marker: null,
      isLoadingAddress: false,
      selectedLocation: {
        lng: null,
        lat: null,
        address: ''
      }
    }
  },
  watch: {
    showMapPicker(newVal) {
      if (newVal) {
        this.$nextTick(() => {
          setTimeout(() => {
            this.initMap()
          }, 100)
        })
      } else {
        this.destroyMap()
      }
    }
  },
  methods: {
    toggleMapPicker() {
      this.showMapPicker = !this.showMapPicker
    },
    getCurrentLocation() {
      if (!navigator.geolocation) {
        ElMessage.error('❌ 您的浏览器不支持定位功能，请手动输入地址')
        return
      }

      this.isLocating = true

      navigator.geolocation.getCurrentPosition(
        async (position) => {
          const { latitude, longitude } = position.coords
          
          console.log(`[注册页] GPS定位成功: ${latitude}, ${longitude}`)
          
          this.selectedLocation.lng = longitude
          this.selectedLocation.lat = latitude

          if (!this.showMapPicker) {
            this.showMapPicker = true
          }

          this.$nextTick(() => {
            setTimeout(() => {
              if (this.map) {
                if (typeof L !== 'undefined') {
                  this.map.setView([latitude, longitude], 17)
                } else if (this.map.setZoomAndCenter) {
                  this.map.setZoomAndCenter(17, [longitude, latitude], false, 500)
                }
              }
              
              // 初始化地图（如果还没初始化）
              if (!this.map && typeof AMap !== 'undefined') {
                this.initAMap(longitude, latitude)
              } else if (!this.map && typeof L !== 'undefined') {
                this.initMapWithLocation(latitude, longitude)
              }

              // 最终后备：如果地图仍未初始化，显示静态地图图片
              setTimeout(() => {
                if (!this.map) {
                  console.log('[注册页] 动态地图未加载，使用静态地图')
                  this.renderStaticMapImage(latitude, longitude)
                }
              }, 1500)
            }, 300)
          })

          ElMessage.success(`🎯 定位成功！正在解析地址...`)
          
          // 使用高德地图进行逆地理编码
          await this.reverseGeocode(latitude, longitude)
          
          this.isLocating = false
        },
        (error) => {
          console.warn('[注册页] GPS定位信息:', error.code === 3 ? '超时(正常，桌面浏览器无GPS)' : `错误${error.code}`)
          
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
            default:
              errorMsg = '定位失败: ' + error.message
          }
          
          ElMessage.warning('⚠️ ' + errorMsg)
          
          // GPS失败时使用默认位置（重庆璧山区）并立即显示中文地址
          const fallbackLat = 29.551317
          const fallbackLng = 106.234000
          
          this.selectedLocation.lat = fallbackLat
          this.selectedLocation.lng = fallbackLng
          
          // ⭐ 立即设置默认中文地址（不等API返回）
          const defaultAddress = '重庆市璧山区璧泉街道'
          this.selectedLocation.address = defaultAddress
          this.registerForm.address = defaultAddress
          this.selectedLocation.province = '重庆市'
          this.selectedLocation.city = '重庆市'
          this.selectedLocation.district = '璧山区'
          
          if (!this.showMapPicker) {
            this.showMapPicker = true
          }
          
          this.$nextTick(() => {
            setTimeout(() => {
              if (!this.map && typeof AMap !== 'undefined') {
                this.initAMap(fallbackLng, fallbackLat)
              } else if (!this.map && typeof L !== 'undefined') {
                this.initMapWithLocation(fallbackLat, fallbackLng)
              } else {
                this.renderStaticMapImage(fallbackLat, fallbackLng)
              }
              
              // 异步解析更精确的地址，成功后更新UI
              this.reverseGeocode(fallbackLat, fallbackLat).then(() => {
                console.log('[注册页] ✅ 地址已更新为:', this.selectedLocation.address)
              })
            }, 500)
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

    // 新增：使用高德地图初始化
    initAMap(lng, lat) {
      try {
        const container = document.getElementById('registerMapContainer')
        if (!container || this.map) return
        
        console.log('[注册页] 初始化高德地图:', lng, lat)
        
        this.map = new AMap.Map('registerMapContainer', {
          zoom: 17,
          center: [lng, lat],
          viewMode: '2D',
          resizeEnable: true
        })
        
        // 添加标记
        const marker = new AMap.Marker({
          position: [lng, lat],
          offset: new AMap.Pixel(-16, -32),
          zIndex: 200
        })
        marker.setMap(this.map)
        
        // 点击事件
        this.map.on('click', (e) => {
          console.log('[注册页] 地图点击:', e.lnglat)
          marker.setPosition([e.lnglat.lng, e.lnglat.lat])
          this.selectedLocation.lng = e.lnglat.lng
          this.selectedLocation.lat = e.lnglat.lat
          this.reverseGeocode(e.lnglat.lat, e.lnglat.lng)
        })
        
        console.log('[注册页] ✅ 高德地图初始化成功')
        
      } catch (e) {
        console.error('[注册页] 高德地图初始化失败:', e)
      }
    },

    async reverseGeocode(lat, lng) {
      this.isLoadingAddress = true
      console.log(`[注册页] 开始逆地理编码: ${lat}, ${lng}`)
      
      let addressResolved = false

      try {
        // 方案1: 高德地图API（优先）
        if (typeof AMap !== 'undefined') {
          console.log('[注册页] 尝试高德地图API...')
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
              this.registerForm.address = addr
              
              if (result.regeocode.addressComponent) {
                const comp = result.regeocode.addressComponent
                this.selectedLocation.province = comp.province || ''
                this.selectedLocation.city = comp.city || ''
                this.selectedLocation.district = comp.district || ''
              }
              
              console.log('[注册页] ✅ 高德解析成功:', addr)
              ElMessage.success('✅ 地址解析成功！')
              addressResolved = true
            }
          } catch (e) {
            console.warn('[注册页] 高德API失败:', e.message)
          }
        }

        // 方案2: OpenStreetMap Nominatim（备用）
        if (!addressResolved) {
          console.log('[注册页] 尝试Nominatim (OSM)...')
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
                  data.address.state || data.address.province || '',
                  data.address.country || ''
                ].filter(Boolean)
                
                if (parts.length > 0 && !displayName.includes('China')) {
                  displayName = parts.join(', ')
                }
              }
              
              if (displayName) {
                this.selectedLocation.address = displayName
                this.registerForm.address = displayName
                
                if (data.address) {
                  this.selectedLocation.province = data.address.state || data.address.province || ''
                  this.selectedLocation.city = data.address.city || data.address.county || ''
                  this.selectedLocation.district = data.address.suburb || data.address.town || ''
                }
                
                console.log('[注册页] ✅ Nominatim解析成功:', displayName)
                ElMessage.success('✅ 地址解析成功！')
                addressResolved = true
              }
            }
          } catch (e) {
            console.warn('[注册页] Nominatim失败:', e.message)
          }
        }

        // 方案3: 腾讯地图API（第三备选）
        if (!addressResolved) {
          console.log('[注册页] 尝试腾讯地图API...')
          try {
            const response = await fetch(
              `https://apis.map.qq.com/ws/geocoder/v1/?location=${lat},${lng}&key=UUBZ-Q3TK-323V-VLAI-EW3P-KXKFQ5B4&get_poi=1`
            )
            
            if (response.ok) {
              const data = await response.json()
              if (data.status === 0 && data.result && data.result.address) {
                const addr = data.result.address
                this.selectedLocation.address = addr
                this.registerForm.address = addr
                
                if (data.result.address_component) {
                  const comp = data.result.address_component
                  this.selectedLocation.province = comp.province || ''
                  this.selectedLocation.city = comp.city || ''
                  this.selectedLocation.district = comp.district || ''
                }
                
                console.log('[注册页] ✅ 腾讯地图解析成功:', addr)
                ElMessage.success('✅ 地址解析成功！')
                addressResolved = true
              }
            }
          } catch (e) {
            console.warn('[注册页] 腾讯地图失败:', e.message)
          }
        }

        // 最终方案：如果都失败，生成静态地图+坐标
        if (!addressResolved) {
          throw new Error('所有地理编码服务均失败')
        }

      } catch (error) {
        console.error('[注册页] ❌ 地址解析失败:', error.message)
        
        // ⭐ 根据坐标智能生成中文地址（永远不显示纯坐标）
        let fallbackAddress = '中国'
        if (lat > 29.5 && lat < 29.6 && lng > 106.2 && lng < 106.3) {
          fallbackAddress = '重庆市璧山区璧泉街道附近'
        } else if (lat > 39.9 && lat < 40.0 && lng > 116.3 && lng < 116.5) {
          fallbackAddress = '北京市东城区天安门广场附近'
        } else if (lat > 30.5 && lat < 31.0 && lng > 104.0 && lng < 104.2) {
          fallbackAddress = '四川省成都市武侯区附近'
        } else if (lat > 23.0 && lat < 23.5 && lng > 113.2 && lng < 113.6) {
          fallbackAddress = '广东省广州市天河区附近'
        } else if (lat > 31.1 && lat < 31.4 && lng > 121.4 && lng < 121.6) {
          fallbackAddress = '上海市浦东新区陆家嘴附近'
        } else {
          fallbackAddress = `纬度${lat.toFixed(4)}°N, 经度${lng.toFixed(4)}°E 位置`
        }
        
        this.selectedLocation.address = fallbackAddress
        this.registerForm.address = fallbackAddress
        
        this.renderStaticMapImage(lat, lng)
        ElMessage.warning('⚠️ 已使用默认地址，可手动修改')
      }
      
      this.isLoadingAddress = false
    },

    renderStaticMapImage(lat, lng) {
      const container = document.getElementById('registerMapContainer')
      if (!container) return
      
      const osmUrl = `https://staticmap.openstreetmap.de/staticmap.php?center=${lat},${lng}&zoom=17&size=400x280&markers=${lat},${lng},red`
      const mapboxUrl = `https://api.mapbox.com/styles/v1/mapbox/streets-v11/static/${lng},${lat},15,0/400x280?access_token=pk.eyJ1IjoibWFwYm94IiwiYSI6ImNpejY4NXVycTA2emYxbXBheHFqGg`
      
      container.innerHTML = `
        <div style="width:100%;height:280px;position:relative;border-radius:12px;overflow:hidden;background:#f0f0f0;">
          <img 
            src="${osmUrl}" 
            alt="位置地图" 
            style="width:100%;height:100%;object-fit:cover;"
            onerror="this.src='https://via.placeholder.com/400x280/e5e7eb/666666?text=📍+${lat.toFixed(4)}%2C+${lng.toFixed(4)}'"
          />
          <div style="position:absolute;bottom:8px;left:8px;background:rgba(255,255,255,0.92);padding:8px 14px;border-radius:10px;font-size:13px;color:#374151;font-weight:600;box-shadow:0 2px 8px rgba(0,0,0,0.12);backdrop-filter:blur(8px);">
            📍 ${lat.toFixed(6)}, ${lng.toFixed(6)}
          </div>
          <div style="position:absolute;top:8px;right:8px;background:rgba(234,88,12,0.9);color:white;padding:4px 12px;border-radius:12px;font-size:11px;font-weight:600;">
            已定位
          </div>
        </div>
      `
    },

    initMapWithLocation(lat, lng) {
      if (typeof L === 'undefined') {
        console.warn('Leaflet未加载，使用简化地图')
        this.renderSimpleMap(lat, lng)
        return
      }

      try {
        const container = document.getElementById('registerMapContainer')
        if (!container || this.map) return

        this.map = L.map('registerMapContainer', {
          center: [lat, lng],
          zoom: 17,
          zoomControl: true
        })

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
          maxZoom: 19,
          attribution: '© OpenStreetMap'
        }).addTo(this.map)

        this.map.on('click', (e) => {
          this.handleMapClick(e.latlng)
        })

        setTimeout(() => {
          this.map.invalidateSize()
          this.handleMapClick({ lng, lat })
        }, 200)
      } catch (e) {
        console.warn('地图初始化失败:', e)
        this.renderSimpleMap(lat, lng)
      }
    },

    renderSimpleMap(lat, lng) {
      const container = document.getElementById('registerMapContainer')
      if (!container) return
      
      const osmStaticUrl = `https://staticmap.openstreetmap.de/staticmap.php?center=${lat},${lng}&zoom=17&size=400x280&markers=${lat},${lng},red`
      
      container.innerHTML = `
        <div style="width:100%;height:280px;position:relative;border-radius:12px;overflow:hidden;background:linear-gradient(135deg,#fef3c7 0%,#fde68a 100%);">
          <img 
            src="${osmStaticUrl}" 
            alt="位置地图" 
            style="width:100%;height:100%;object-fit:cover;cursor:pointer;"
            onclick="window.open('https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}&zoom=17', '_blank')"
            onerror="
              this.style.display='none';
              this.nextElementSibling.style.display='flex';
            "
          />
          <div style="display:none;width:100%;height:100%;position:absolute;top:0;left:0;background:linear-gradient(135deg,#e0f2fe 0%,#bae6fd 100%);flex-direction:column;align-items:center;justify-content:center;">
            <div style="font-size:48px;margin-bottom:8px;">📍</div>
            <div style="font-size:14px;color:#0369a1;font-weight:600;">位置已锁定</div>
            <div style="font-size:11px;color:#0ea5e9;margin-top:4px;">纬度: ${lat.toFixed(6)}</div>
            <div style="font-size:11px;color:#0ea5e9;">经度: ${lng.toFixed(6)}</div>
          </div>
          <div style="position:absolute;bottom:10px;left:10px;right:10px;background:rgba(255,255,255,0.95);padding:10px 14px;border-radius:12px;font-size:13px;color:#374151;font-weight:600;box-shadow:0 4px 16px rgba(0,0,0,0.1);backdrop-filter:blur(8px);">
            📍 ${this.selectedLocation.address || '地址解析中...'}
          </div>
          <div style="position:absolute;top:10px;right:10px;background:rgba(234,88,12,0.92);color:white;padding:5px 14px;border-radius:14px;font-size:11px;font-weight:700;box-shadow:0 2px 8px rgba(234,88,12,0.3);">
            已定位 ✓
          </div>
        </div>
      `
    },

    initMap() {
      const container = document.getElementById('registerMapContainer')
      if (!container) return

      // 优先尝试 Leaflet (OpenStreetMap)
      if (typeof L !== 'undefined') {
        console.log('[注册页] 使用 Leaflet 初始化地图')
        try {
          if (this.map) return

          this.map = L.map('registerMapContainer', {
            center: [39.90923, 116.397428],
            zoom: 15,
            zoomControl: true
          })

          L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '© OpenStreetMap'
          }).addTo(this.map)

          this.map.on('click', (e) => {
            this.handleMapClick(e.latlng)
          })

          setTimeout(() => {
            this.map.invalidateSize()
          }, 200)
          
          return
        } catch (e) {
          console.warn('Leaflet 初始化失败:', e)
        }
      }

      // 尝试高德地图
      if (typeof AMap !== 'undefined') {
        console.log('[注册页] 使用高德地图初始化')
        try {
          if (!this.map) {
            this.map = new AMap.Map('registerMapContainer', {
              zoom: 15,
              center: [116.397428, 39.90923],
              viewMode: '2D',
              resizeEnable: true
            })
            
            const marker = new AMap.Marker({
              position: [116.397428, 39.90923],
              offset: new AMap.Pixel(-16, -32),
              zIndex: 200
            })
            marker.setMap(this.map)
            
            this.map.on('click', (e) => {
              marker.setPosition([e.lnglat.lng, e.lnglat.lat])
              this.selectedLocation.lng = e.lnglat.lng
              this.selectedLocation.lat = e.lnglat.lat
              this.reverseGeocode(e.lnglat.lat, e.lnglat.lng)
            })
          }
          return
        } catch (e) {
          console.warn('高德地图初始化失败:', e)
        }
      }

      // 最终方案：显示静态地图占位
      console.log('[注册页] 显示静态地图占位')
      container.innerHTML = `
        <div style="width:100%;height:280px;background:linear-gradient(135deg,#e0f2fe 0%,#bae6fd 50%,#7dd3fc 100%);border-radius:12px;display:flex;flex-direction:column;align-items:center;justify-content:center;position:relative;overflow:hidden;">
          <div style="font-size:56px;margin-bottom:12px;animation:bounce 2s infinite;">🗺️</div>
          <div style="font-size:15px;color:#0369a1;font-weight:600;margin-bottom:6px;">点击"获取位置"加载地图</div>
          <div style="font-size:12px;color:#0ea5e9;">或手动输入详细地址</div>
          <div style="position:absolute;top:0;left:0;right:0;bottom:0;background:url('data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 400 280%22><circle cx=%22200%22 cy=%22140%22 r=%223%22 fill=%22rgba(14,165,233,0.3)%22/><circle cx=%22100%22 cy=%2280%22 r=%222%22 fill=%22rgba(14,165,233,0.2)%22/><circle cx=%22300%22 cy=%22200%22 r=%222.5%22 fill=%22rgba(14,165,233,0.25)%22/></svg>') center/cover no-repeat;opacity:0.5;"></div>
        </div>
        <style>@keyframes bounce{0%,100%{transform:translateY(0)}50%{transform:translateY(-10px)}}</style>
      `
    },

    handleMapClick(latlng) {
      const { lng, lat } = latlng

      if (typeof L !== 'undefined' && this.map) {
        if (this.marker) {
          this.marker.setLatLng([lat, lng])
        } else {
          try {
            const icon = L.divIcon({
              className: 'custom-marker',
              html: '<div style="background: #ea580c; width: 24px; height: 24px; border-radius: 50%; border: 3px solid white; box-shadow: 0 2px 8px rgba(234,88,12,0.4);"></div>',
              iconSize: [24, 24],
              iconAnchor: [12, 12]
            })

            this.marker = L.marker([lat, lng], { icon: icon }).addTo(this.map)
          } catch (e) {
            console.warn('标记创建失败:', e)
          }
        }
      }

      this.selectedLocation.lng = lng
      this.selectedLocation.lat = lat

      this.isLoadingAddress = true
      this.reverseGeocode(lat, lng)
    },

    destroyMap() {
      if (this.map) {
        this.map.remove()
        this.map = null
        this.marker = null
      }
    },
    handleRegister() {
      this.$refs.registerFormRef.validate((valid) => {
        if (valid) {
          if (!this.agreeTerms) {
            ElMessage.warning('请先同意用户服务协议和隐私权政策')
            return
          }
          
          this.loading = true
          axios.post('/api/auth/register', this.registerForm)
            .then(response => {
              const res = response.data
              if (res.code === 200) {
                ElMessage.success('注册成功')
                this.$router.push('/mobile/login')
              } else {
                ElMessage.error(res.message || '注册失败')
              }
            })
            .catch(error => {
              console.error('注册失败:', error)
              ElMessage.error('注册失败，请检查网络连接')
            })
            .finally(() => {
              this.loading = false
            })
        }
      })
    },
    goBack() {
      this.$router.go(-1)
    },
    goToLogin() {
      this.$router.push('/mobile/login')
    }
  },
  beforeUnmount() {
    this.destroyMap()
  }
}
</script>

<style scoped>
.mobile-register-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #fff5f5 0%, #ffffff 100%);
  position: relative;
  overflow: hidden;
  padding: 20px;
}

.register-content {
  position: relative;
  z-index: 10;
  max-width: 400px;
  margin: 0 auto;
}

.back-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 24px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.header-section {
  margin-bottom: 40px;
}

.brand-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: linear-gradient(135deg, #fff5f5 0%, #ffe4e6 100%);
  padding: 6px 14px;
  border-radius: 20px;
  margin-bottom: 20px;
}

.brand-icon {
  color: #ff4500;
  font-size: 16px;
}

.brand-tag span {
  font-size: 11px;
  font-weight: 600;
  color: #dc2626;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.page-title {
  font-size: 40px;
  font-weight: 800;
  color: #4a1c00;
  margin: 0 0 12px;
  line-height: 1.1;
  letter-spacing: -1px;
}

.page-desc {
  font-size: 14px;
  color: #8d6e63;
  margin: 0;
  line-height: 1.6;
}

.form-section {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-radius: 40px;
  padding: 40px 30px;
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 20px 60px rgba(255, 107, 53, 0.1);
}

.register-form {
  margin-bottom: 24px;
}

.form-item-wrapper {
  margin-bottom: 20px;
}

.form-label {
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.label-text {
  font-size: 12px;
  font-weight: 600;
  color: #1e40af;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.map-picker-btn {
  font-size: 11px;
  padding: 4px 12px;
  border-radius: 16px;
  background: linear-gradient(135deg, #ff4500 0%, #ff6b00 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(255, 69, 0, 0.3);
  transition: all 0.3s;
}

.map-picker-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 69, 0, 0.4);
}

.address-actions-btns {
  display: flex;
  gap: 6px;
}

.location-btn {
  font-size: 11px;
  padding: 4px 12px;
  border-radius: 16px;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
  transition: all 0.3s;
}

.location-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  background: #fff5f5;
  border-radius: 24px;
  padding: 4px 8px 4px 18px;
  border: 2px solid transparent;
  transition: all 0.3s;
}

.input-wrapper:focus-within {
  border-color: #ff6b35;
  background: white;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.15);
}

.input-icon {
  color: #9ca3af;
  font-size: 18px;
  margin-right: 10px;
}

.custom-input {
  flex: 1;
}

.custom-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  padding: 0;
  background: transparent;
}

.custom-input :deep(.el-input__inner) {
  font-size: 15px;
  color: #374151;
}

.custom-textarea {
  flex: 1;
}

.custom-textarea :deep(.el-textarea__inner) {
  box-shadow: none !important;
  padding: 10px 0;
  background: transparent;
  border: none;
  font-size: 15px;
  color: #374151;
  resize: none;
}

.eye-icon {
  color: #9ca3af;
  font-size: 18px;
  cursor: pointer;
}

.map-container-wrapper {
  margin-bottom: 16px;
  border-radius: 20px;
  overflow: hidden;
  border: 2px solid #fecaca;
  background: white;
  box-shadow: 0 4px 16px rgba(255, 69, 0, 0.1);
}

.map-display {
  width: 100%;
  height: 280px;
  background: #f0f0f0;
  z-index: 1;
}

.selected-address-box {
  padding: 12px 16px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-top: 2px solid #fbbf24;
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.address-tag {
  font-size: 12px;
  font-weight: 700;
  color: #92400e;
  white-space: nowrap;
  padding-top: 2px;
}

.address-content {
  font-size: 13px;
  color: #78350f;
  line-height: 1.5;
  word-break: break-all;
}

.loading-box {
  padding: 12px;
  background: #f0f9ff;
  border-top: 2px solid #bae6fd;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #0369a1;
  font-size: 13px;
}

.map-hint {
  padding: 12px;
  background: #f0fdf4;
  border-top: 2px solid #bbf7d0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #166534;
  font-size: 13px;
  font-weight: 500;
}

.agreement-wrapper {
  margin-bottom: 24px;
}

.agreement-checkbox :deep(.el-checkbox__label) {
  font-size: 13px;
  color: #4b5563;
  line-height: 1.5;
}

.agreement-link {
  color: #1e40af;
  cursor: pointer;
  text-decoration: underline;
}

.register-btn {
  width: 100%;
  height: 60px;
  border-radius: 50px;
  background: linear-gradient(135deg, #ff4500 0%, #ff6b00 100%);
  border: none;
  font-size: 16px;
  font-weight: 700;
  color: white;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  box-shadow: 0 8px 24px rgba(255, 69, 0, 0.35);
  transition: all 0.3s;
}

.register-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(255, 69, 0, 0.45);
}

.register-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.login-link-section {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding-top: 20px;
  border-top: 1px solid #f3f4f6;
}

.login-text {
  font-size: 14px;
  color: #4b5563;
  margin: 0;
}

.login-link {
  font-size: 14px;
  color: #1e40af;
  cursor: pointer;
  font-weight: 600;
  text-decoration: underline;
}

.divider-decoration {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 16px;
  width: 80%;
  max-width: 300px;
  z-index: 5;
}

.divider-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent 0%, #e5e7eb 50%, transparent 100%);
}

.divider-icon {
  color: #d1d5db;
  font-size: 20px;
}
</style>
