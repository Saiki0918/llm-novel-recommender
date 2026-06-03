// rating.js
Component({
  options: {
    styleIsolation: 'apply-shared',
    multipleSlots: false
  },
  properties: {
    rating: {
      type: Number,
      value: 0,
      observer: function(newVal) {
        // 确保评分在0-5之间
        if (newVal < 0) {
          this.setData({ rating: 0 });
        } else if (newVal > 5) {
          this.setData({ rating: 5 });
        }
      }
    },
    size: {
      type: String,
      value: 'medium' // small, medium, large
    },
    showText: {
      type: Boolean,
      value: true
    }
  },
  data: {
    // 组件内部数据
  },
  methods: {
    // 组件方法
  }
})