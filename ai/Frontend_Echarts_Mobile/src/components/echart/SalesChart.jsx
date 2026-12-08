import { memo, useRef, useEffect } from 'react'
import * as echarts from 'echarts'
import s from './SalesChart.module.scss'

export const SalesChart = memo(({ data }) => {

  const { debounce } = livecloud

  const EChartRef = useRef()
  const EChartInstance = useRef()

  useEffect(() => {
    draw()
  }, [ data ])

  const draw = async() => {
    if (!EChartInstance.current) {
      EChartInstance.current = echarts.init(EChartRef.current)
      // 监听屏幕大小
      window.addEventListener('resize', debounce(EChartInstance.current.resize, 300))
    }
    // 只有地图配置才会有 _mapSource
    if (data?._mapSource) {
      const { name, url } = data._mapSource
      const isRegistered = echarts.getMap(name)
      if (!isRegistered) {
        const response = await fetch(url)
        const geoJSON = await response.json()
        echarts.registerMap(name, geoJSON)
      }
      delete data._mapSource
    }
    EChartInstance.current.setOption(
      data
    )
  }

  return (
    <div
      className={s.ECharts}
      ref={EChartRef} />
  )
})