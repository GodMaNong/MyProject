import { useContext, useState } from 'react'
import { NodeContext } from 'src/utils'
import s from './bpmInput.module.scss'

const { LazyPlugin } = livecloud

/**
 * 输入框组件
 * @param {*} props 
 * @returns 
 */
export function BpmInput(props) {

  const { data, updateSelectedNode, defaultValue, type } = props

  const { selectedNode } = useContext(NodeContext)
  
  const [ value, setValue ] = useState(selectedNode.data.id === 'start' ? defaultValue : (data ?? defaultValue))

  return <LazyPlugin.Input
    className={selectedNode.data.id === 'start' ? s.disabled : s.input}
    closeSearch={true}
    disabled={selectedNode.data.id === 'start'}
    value={value}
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
}