import { useContext, useState } from 'react'
import { addLabelValueToNodes, getUpstreamNodesData, NodeContext } from 'src/utils'
import s from './bpmQuestion.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud
/** 问题组件
 * @param {*} props 
 * @returns 
 */
export function BpmQuestion(props) {
  const { data, updateSelectedNode, defaultValue, type } = props
  const { globalParams, selectedNode, nodes, edges } = useContext(NodeContext)
  const tempValue = data ?? (defaultValue ?? '')
  const [ value, setValue ] = useState(tempValue ?? {})

  /** 获取节点变量 */
  const newNodes = selectedNode ? getUpstreamNodesData(selectedNode.id, nodes, edges, false, globalParams) : []
  const questions = addLabelValueToNodes(newNodes)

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

  return <div className={`b-fx ${s.root}`} >
    <LazyPlugin.Select
      options={questions}
      value={value}
      className='bpmPopover'
      onChange={onChange}
      isTree={true}
    />
  </div>
}