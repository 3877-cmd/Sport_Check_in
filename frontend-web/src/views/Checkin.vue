<template>
  <div class="checkin-container">
    <el-card>
      <div slot="header">运动打卡</div>
      <el-form :model="form" :rules="rules" ref="checkinForm" label-width="120px">
        <el-form-item label="运动类型" prop="sportTypeId">
          <el-select v-model="form.sportTypeId" placeholder="请选择运动类型" style="width: 100%">
            <el-option
              v-for="type in sportTypes"
              :key="type.id"
              :label="type.name"
              :value="type.id"
            >
              <span style="float: left">{{ type.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ type.caloriesPerMinute }}卡/分钟</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="运动时长（分钟）" prop="duration">
          <el-input-number v-model="form.duration" :min="1" :max="600" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="消耗卡路里" prop="calories">
          <el-input-number v-model="form.calories" :min="0" :disabled="true" style="width: 100%"></el-input-number>
          <div style="color: #999; font-size: 12px; margin-top: 5px">
            系统将根据运动类型和时长自动计算
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.remark" :rows="3"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitCheckin" :loading="loading" size="large" style="width: 200px">立即打卡</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Checkin',
  data() {
    return {
      sportTypes: [],
      pendingSportTypeId: null, // 待设置的运动类型ID
      form: {
        sportTypeId: null,
        duration: 30,
        calories: 0,
        remark: ''
      },
      rules: {
        sportTypeId: [{ required: true, message: '请选择运动类型', trigger: 'change' }],
        duration: [{ required: true, message: '请输入运动时长', trigger: 'blur' }]
      },
      loading: false
    }
  },
  mounted() {
    // 先保存推荐的运动类型ID
    const recommendedSportTypeId = this.$route.query.sportTypeId ? parseInt(this.$route.query.sportTypeId) : null
    // 清除query参数，避免刷新时重复设置
    if (recommendedSportTypeId) {
      this.$router.replace({ query: {} })
      // 保存待设置的运动类型ID，等待数据加载完成
      this.pendingSportTypeId = recommendedSportTypeId
    }
    // 加载运动类型列表
    this.loadSportTypes()
  },
  watch: {
    'form.sportTypeId'() {
      this.calculateCalories()
    },
    'form.duration'() {
      this.calculateCalories()
    },
    // 监听运动类型列表，当数据加载完成后设置推荐的运动类型
    sportTypes: {
      handler(newVal) {
        if (newVal && newVal.length > 0 && this.pendingSportTypeId) {
          // 确保ID类型匹配（都转换为数字）
          const targetId = Number(this.pendingSportTypeId)
          const found = newVal.find(t => Number(t.id) === targetId)
          if (found) {
            this.$nextTick(() => {
              this.form.sportTypeId = targetId
              this.calculateCalories()
              this.pendingSportTypeId = null
            })
          }
        }
      },
      immediate: true
    }
  },
  methods: {
    loadSportTypes() {
      this.$http.get('/sport-type/list').then(res => {
        // 确保ID都是数字类型
        this.sportTypes = (res.data || []).filter(item => item.status === 1).map(item => ({
          ...item,
          id: Number(item.id) // 确保ID是数字类型
        }))
        // 如果有待设置的运动类型ID，watch会自动处理
      })
    },
    calculateCalories() {
      if (this.form.sportTypeId && this.form.duration) {
        const type = this.sportTypes.find(t => t.id === this.form.sportTypeId)
        if (type) {
          this.form.calories = type.caloriesPerMinute * this.form.duration
        }
      } else {
        this.form.calories = 0
      }
    },
    submitCheckin() {
      this.$refs.checkinForm.validate(valid => {
        if (valid) {
          const user = JSON.parse(localStorage.getItem('user'))
          if (!user || !user.id) {
            this.$message.error('请先登录')
            return
          }
          this.loading = true
          this.$http.post('/sport-record/checkin', {
            ...this.form,
            userId: user.id
          }).then(() => {
            this.$message.success('打卡成功！')
            this.form = {
              sportTypeId: null,
              duration: 30,
              calories: 0,
              remark: ''
            }
            this.$router.push('/records')
          }).finally(() => {
            this.loading = false
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.checkin-container {
  max-width: 800px;
  margin: 0 auto;
}
</style>

