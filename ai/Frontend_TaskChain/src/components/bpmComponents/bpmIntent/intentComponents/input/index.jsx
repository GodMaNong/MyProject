import { useState } from 'react'
import s from './input.module.scss'

const { LazyPlugin } = livecloud

export function Input(props) {
  const { defaultValue, placeholder, updateConfigData, index, value: initValue, updateIndex } = props
  const initData = updateIndex !== null ? (initValue ?? defaultValue) : ''
  const [ value, setValue ] = useState(initData)

  return <LazyPlugin.Input
    className={s.input}
    closeSearch={true}
    placeholder={placeholder}
    value={value}
    onChange={(val) => {
      setValue(val)
      updateConfigData({ value: val, index })
    }}
  />
}