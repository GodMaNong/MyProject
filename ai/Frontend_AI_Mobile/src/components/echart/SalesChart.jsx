import { memo, useRef, useEffect } from 'react'
import * as echarts from 'echarts'
import s from './SalesChart.module.scss'

export const SalesChart = memo(({ data })=>{
    
  const { debounce } = livecloud

  const EChartRef = useRef()
  const EChartInstance = useRef()

  useEffect(()=>{
    draw()
  }, [ data ])

  const  draw = ()=>{
    if (!EChartInstance.current){
      EChartInstance.current = echarts.init(EChartRef.current)
      // 监听屏幕大小
      window.addEventListener('resize', debounce(EChartInstance.current.resize, 300))
    }
    EChartInstance.current.setOption(
      data
    )
  }

  return (
    <div 
      className={s.ECharts}
      ref={EChartRef}/>
  )
})