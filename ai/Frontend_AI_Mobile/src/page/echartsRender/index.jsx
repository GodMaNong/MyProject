import { memo, useMemo } from 'react'
import { I18NS } from 'src/utils/i18ns'
import s from '../page.module.scss'

// 创建独立的ECharts渲染组件，使用memo防止不必要的重新渲染
export const EchartsRenderer = memo(({ content, index, plugins, end, sessionId }) => {
  const echartsContent = useMemo(() => {
    try {
      // 检查children是否为空或无效
      if (!content || String(content).trim() === '') {
        return <div className={`b-fx ${s.loadingEcharts}`}>{content}</div>
      }

      const trimmedContent = String(content).trim()

      // 检查是否包含结束标记（```）
      const hasEndMarker = trimmedContent.includes('```')

      // 检查JSON是否完整（检查是否以}或]结尾）
      const isJsonComplete = trimmedContent.endsWith('}') || trimmedContent.endsWith(']')

      // 如果没有结束标记且JSON不完整，显示加载状态
      if (!hasEndMarker && !isJsonComplete) {
        // 生成当前代码块的唯一标识（基于内容和索引）
        const blockId = `${index}_${trimmedContent.substring(0, 20)}`

        // 检查是否已经超过3秒
        const currentTime = Date.now()
        const firstRenderTime = window.echartsBlockTimes?.[blockId] || currentTime

        // 如果是首次渲染，记录时间
        if (!window.echartsBlockTimes) {
          window.echartsBlockTimes = {}
        }
        if (!window.echartsBlockTimes[blockId]) {
          window.echartsBlockTimes[blockId] = currentTime
        }

        // 计算已经过去的时间
        const elapsedTime = currentTime - firstRenderTime

        // 如果超过120秒，显示加载失败
        if (elapsedTime > 120000) {
          return <div className={`b-fx ${s.loadingEcharts}`}>{I18NS.ECHARTS_CHART_LOADING_IN_PROGRESS}</div>
        }

        // 否则显示加载中状态
        return <div className={`b-fx ${s.loadingEcharts}`}>{I18NS.ECHARTS_CHART_LOADING_IN_PROGRESS}</div>
      }

      // 如果有结束标记或JSON完整，尝试解析JSON
      let jsonContent = trimmedContent
      // 如果包含结束标记，提取JSON部分
      if (hasEndMarker) {
        // 移除代码块标记
        jsonContent = trimmedContent.replace(/```/g, '').trim()
      }
      // 修复JSON格式：如果不是以{开头，则添加{  做兼容有时候ai返回的字符{不换行则会被md当做开始标签
      if (!jsonContent.trim().startsWith('{')) {
        jsonContent = '{' + jsonContent
      }
      // 尝试解析JSON
      const chartData = JSON.parse(jsonContent)
      // 验证解析结果是否为对象
      if (!livecloud.isObject(chartData) || chartData === null) {
        return <div className={`b-fx ${s.loadingEcharts}`}>ECharts配置格式错误:{chartData}</div>
      }
      const currentPlugin = plugins?.find(t => t.name === chartData?.name)
      if (!currentPlugin) return console.error('未找到对应的插件', chartData?.name)
      const parma = chartData?.name?.includes('echarts') ? chartData : { ...chartData, ...currentPlugin }
      const obj = { ...parma, sessionId }

      return end
        ?
        <livecloud.LazyPlugin
          pluginUri={currentPlugin?.pluginId}
          key={sessionId}
          {...obj}
        />
        :
        <div className={`b-fx ${s.loadingEcharts}`}>
          {I18NS.ECHARTS_CHART_LOADING_IN_PROGRESS}
          {/* <div className={s.spinLoading}>
            <livecloud.icons.Spin />
          </div> */}
        </div>
    } catch (error) {
      // 错误处理保持不变
      return null
    }
  }, [ content, index ])
  
  return echartsContent
})