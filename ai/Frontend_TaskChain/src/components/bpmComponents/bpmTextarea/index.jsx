import { useState } from 'react'
import { I18NS } from 'src/utils/i18ns'
import s from './bpmTextarea.module.scss'

const { LazyPlugin } = livecloud
/**
 * 文本框组件
 * @param {*} props 
 * @returns 
 */

export function BpmTextarea(props) {
  const { data, updateSelectedNode, defaultValue, type } = props

  const [ value, setValue ] = useState(data ?? defaultValue)

  return <div className={s.root} >
    <LazyPlugin.Textarea
      value={value}
      placeholder={I18NS.MULTILINE_TEXT}
      onChange={(val) => {
        setValue(val)
        const newOperate = selectedNode.data.operate?.map(item => {
          if (item.name == props.name) {
            return { ...item, data: val }
          } else {
            return item
          }
        })
        const newData = { ...selectedNode.data, operate: newOperate }
        updateSelectedNode({ ...selectedNode, data: newData })
      }}
    />
  </div>

}