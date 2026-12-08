import { useState } from 'react'
import s from './selection.module.scss'

const { LazyPlugin } = livecloud

export function Selection(props) {

  const { config, defaultValue, updateConfigData, index, value: initValue = 0 } = props

  // 选项列表
  const options = config.split(';')
    .filter(Boolean)  // 过滤空字符串
    .map(item => {
      const [ value, label ] = item.split('|')
      return { value: value, label }
    })
  // 默认选中项
  const defaultChose = options.find(item => item.value === defaultValue)
  // 初始化选中项
  const initChose = options.find(item => item.value === initValue)

  const [ value, setValue ] = useState(initChose ?? defaultChose)
  
  return <div className={`b-fx ${s.root} bpm-model-page`}>
    <LazyPlugin.Select
      options={options}
      value={{ value }}
      className='bpmPopover'
      onChange={(item) => {
        setValue(item.value)
        updateConfigData({ value: item.value, index })
      }}
    />
  </div> 
}