import { useContext, useState } from 'react'
import { NodeContext } from 'src/utils'
import { MD } from '../bpmModelRender/paramComponents/md'
import s from './bpmMarkDown.module.scss'
/**
 * MD组件
 * @param {*} props 
 * @returns 
 */

export function BpmMarkDown(props) {

  const { LazyPlugin } = livecloud

  const { data, updateSelectedNode, defaultValue } = props

  const { selectedNode } = useContext(NodeContext)

  const [ value, setValue ] = useState(data ?? defaultValue)

  const onChange = (val) => {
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
  }

  return <div className={s.root}>
    <MD value={value} toSubmit={onChange} />
  </div>
}
