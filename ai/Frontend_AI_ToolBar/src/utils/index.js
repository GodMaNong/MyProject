export * from './context'

export const setupListeners = () => {
  console.group('🔧 ToolBar 监听器初始化')
  console.log('✅ 开始设置事件监听器')

  // 监听插件1的数据请求
  window.globalEventBus.subscribe('toolBar', (payload) => {
    console.group('📥 ToolBar 收到插件1的请求')
    // console.log('📥 请求ID:', payload.requestId)
    console.log('📥 请求类型:', payload.type)
    console.log('📥 完整请求数据:', payload)
    console.groupEnd()

    sendDataToPlugin1(payload.type)
  })

  // 监听插件1修改后的数据
  window.globalEventBus.subscribe('toolBar', (payload) => {
    console.group('🔄 ToolBar 收到插件1修改的数据')
    console.log('🔄 请求ID:', payload.requestId)
    console.log('🔄 修改后数据:', payload.data)
    console.groupEnd()
    updateData(payload.data)
  })

  console.log('✅ 事件监听器设置完成')
  console.groupEnd()
}

export const sendDataToPlugin1 = (requestType = 'get_Data') => {
  console.group('📤 ToolBar 发送数据到插件1')
  console.log('📤 请求ID:', requestId)
  console.log('📤 请求类型:', requestType)

  // 获取真实数据
  const realData = { value: '发送的数据' }
  console.log('📤 发送的数据:', realData)

  window.globalEventBus.publish('toolBar-AI', {
    // requestId,
    data:      realData,
    timestamp: new Date().toISOString(),
    source:    'ToolBar'
  })

  console.log('✅ 数据已发送')
  console.groupEnd()
}

export const updateData = (newData) => {
  console.group('🔄 ToolBar 更新数据')
  console.log('🔄 新数据:', newData)

}
// 调试工具
export const debugToolBarDataFlow = () => {
  console.group('🔧 ToolBar 数据流调试')
  console.log('📊 当前时间:', new Date().toISOString())
  console.log('🔗 全局事件总线:', window.globalEventBus ? '已初始化' : '未初始化')
  console.groupEnd()
}