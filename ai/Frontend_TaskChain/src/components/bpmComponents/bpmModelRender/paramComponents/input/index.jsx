import { useState } from 'react'
import s from './input.module.scss'

const { LazyPlugin } = livecloud

export function Input(props) {

  const { defaultValue, updateConfigData, index, value: initValue } = props

  const [ value, setValue ] = useState(initValue ?? defaultValue)

  return <LazyPlugin.Input
    className={s.input}
    closeSearch={true}
    value={value}
    onChange={(val) => {
      setValue(val)
      updateConfigData({ value: val, index })
    }}
  />
}