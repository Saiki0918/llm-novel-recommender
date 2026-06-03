// novelCard.js
Component({
  options: {
    styleIsolation: 'apply-shared',
    multipleSlots: false
  },
  properties: {
    novel: {
      type: Object,
      value: {},
      observer: function(newVal, oldVal) {
        // 监听novel属性变化，初始化coverError属性
        if (newVal && !newVal.hasOwnProperty('coverError')) {
          newVal.coverError = false;
        }
      }
    },
    reason: {
      type: String,
      value: ''
    },
    showReason: {
      type: Boolean,
      value: true
    }
  },
  data: {
    // 组件内部数据
  },
  methods: {
    // 卡片点击事件
    onCardTap: function(e) {
      const novelId = e.currentTarget.dataset.id;
      // 触发自定义事件，通知父组件
      this.triggerEvent('cardtap', { novelId: novelId });
    },
    // 图片加载失败事件
    onImageError: function(e) {
      const novelId = e.currentTarget.dataset.id;
      // 更新novel对象的coverError属性
      const novel = this.properties.novel;
      if (novel && novel.id === novelId) {
        novel.coverError = true;
        this.setData({
          novel: novel
        });
      }
    }
  }
})